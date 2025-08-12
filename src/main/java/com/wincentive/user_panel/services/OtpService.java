package com.wincentive.user_panel.services;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.wincentive.user_panel.configurations.Exceptions;
import com.wincentive.user_panel.constants.AppConstants;
import com.wincentive.user_panel.models.UserOtp;
import com.wincentive.user_panel.models.UsersData;
import com.wincentive.user_panel.response_dto.BaseApiResponse;
import com.wincentive.user_panel.response_dto.FormFieldResponse;
import com.wincentive.user_panel.response_dto.FormTypeResponse;
import com.wincentive.user_panel.write_repo.UserOtpRepository;
import com.wincentive.user_panel.request_dto.*;
import com.wincentive.user_panel.write_repo.UsersDataRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
import java.security.Key;
import java.time.LocalDateTime;
import java.util.*;

@Service
@RequiredArgsConstructor
public class OtpService {
    private final UserOtpRepository userOtpRepository;
    private final RestTemplate restTemplate;
    private final UsersDataRepository usersDataRepository;
    private final InstructionFormService instructionFormService;
    @Value("${email.sms.api.url}")
    private String apiUrlEmail;
    @Value("${email.voiceSms.api.url}")
    private String apiUrlVoiceSms;
    @Value("${email.smsOnly.url}")
    private String emailApiUrl;
    @Value("${sms.clientid}")
    private String clientId;
    @Value("${sms.encryption.salt}")
    private String saltValue;
    @Value("${encryption.algorithm}")
    private String algorithm;
    @Value("${aws.uniqueId}")
    private String awsUniqueId;
    @Value("${sms.country_code}")
    private String country_code;
    @Value("${sms.template}")
    private String smsTemplate;
    @Value("${sms.senderId}")
    private String senderId;
    @Value("${sms.Id}")
    private String smsId;
    @Value("${sms.type}")
    private String type;
    @Value("${sms.uniqueId}")
    private String smsUniqueId;

    ObjectMapper objectMapper = new ObjectMapper();

    public BaseApiResponse handleOtpRequest(String decryptedJson) {
        ObjectMapper mapper = new ObjectMapper();
        try {
            OtpRequest request = mapper.readValue(decryptedJson, OtpRequest.class);

            // ✅ Check user status first
            Optional<UsersData> existingUser = usersDataRepository.findByMobileNumber(request.getMobileNumber());
            if (existingUser.isPresent()) {
                Integer status = existingUser.get().getStatus();
                if (status != null) {
                    if (status == 1) {
                        return BaseApiResponse.builder()
                                .status(AppConstants.STATUS_OK)
                                .success(AppConstants.SUCCESS)
                                .message("Your registration is already approved , Kindly login ")
                                .flag(1) // ✅ here
                                .build();
                    }
                    if (status == 0) {
                        return BaseApiResponse.builder()
                                .status(AppConstants.STATUS_OK)
                                .success(AppConstants.SUCCESS)
                                .message("Your registration is already in the pending status , kindly wait for the approval ")
                                .flag(1) // ✅ here
                                .build();
                    }
                    if (status == 3) {
                        return BaseApiResponse.builder()
                                .status(AppConstants.STATUS_OK)
                                .success(AppConstants.SUCCESS)
                                .message("Your account has been limited. Please contact your distributor or sales representative for assistance ")
                                .flag(1) // ✅ here
                                .build();
                    }
                    else if (status == 2) {
                        String userType = String.valueOf(existingUser.get().getUserType());

                        // OTP send phase
                        if ("1".equals(request.getSendOtp()) || "2".equals(request.getSendOtp())) {
                            String otp = this.generateAndSaveOtp(request);
                            if ("2".equals(request.getSendOtp())) {
                                updateResendFlag(request.getMobileNumber());
                            }
                            SmsOtpRequest smsRequest = this.buildSmsRequest(request.getMobileNumber(), otp);
                            this.sendSms(smsRequest);

                            if ("1".equals(request.getCall())) {
                                CallOtpRequest voiceRequest = new CallOtpRequest(
                                        request.getMobileNumber(),
                                        smsUniqueId,
                                        country_code,
                                        otp
                                );
                                this.sendVoiceSms(voiceRequest);
                            }

                            return BaseApiResponse.builder()
                                    .status(AppConstants.STATUS_OK)
                                    .success(AppConstants.SUCCESS)
                                    .message(AppConstants.OTP_SUCCESS)
                                    .flag(0) // ✅ here
                                    .build();
                        }

                        // OTP verify phase
                        if ("0".equals(request.getSendOtp())) {
                            BaseApiResponse otpVerifyResponse = verifyOtp(request.getMobileNumber(), request.getVerifyOtp());

                            if (Integer.valueOf(AppConstants.SUCCESS).equals(otpVerifyResponse.getSuccess())) {
                                // Fetch DB data
                                Map<String, Object> userDataMap = usersDataRepository.findFullUserDataByMobile(request.getMobileNumber());

                                // Get form structure
                                List<FormTypeResponse> formTypes = instructionFormService.getFormTypesByUserType(userType);

                                for (FormTypeResponse formType : formTypes) {
                                    for (FormFieldResponse field : formType.getFields()) {
                                        String columnName = field.getSaveColumnName();
                                        if (columnName != null && !columnName.trim().isEmpty()) {
                                            Object value = userDataMap.get(columnName);
                                            if (value != null) {
                                                field.setFieldValue(value.toString());
                                            }
                                        }

                                        // ✅ Special case for mobileNumber
                                        if ("mobileNumber".equalsIgnoreCase(columnName)) {
                                            try {
                                                Object visibilityObj = field.getVisibilityRules();
                                                if (visibilityObj != null) {
                                                    // Agar already Map hai to direct cast karo
                                                    Map<String, Object> visibilityMap;

                                                    if (visibilityObj instanceof String) {
                                                        // String to Map convert
                                                        visibilityMap = objectMapper.readValue((String) visibilityObj, Map.class);
                                                    } else {
                                                        // Already Map
                                                        visibilityMap = (Map<String, Object>) visibilityObj;
                                                    }

                                                    // Update "disabled" value
                                                    Map<String, Object> disabledMap = (Map<String, Object>) visibilityMap.get("disabled");
                                                    if (disabledMap != null) {
                                                        disabledMap.put("value", true);
                                                    }

                                                    // Wapas Map set karo (String nahi)
                                                    field.setVisibilityRules(visibilityMap);
                                                }
                                            } catch (Exception e) {
                                                e.printStackTrace();
                                            }
                                        }
                                    }
                                }
                                return BaseApiResponse.builder()
                                        .status(AppConstants.STATUS_OK)
                                        .success(AppConstants.SUCCESS)
                                        .message("You are already registered , please check your already submitted data !! ")
                                        .flag(2) // ✅ here
                                        .data(formTypes)
                                        .build();
                            } else {
                                // Agar OTP galat hai
                                return otpVerifyResponse;
                            }
                        }
                    }

                }
            }

            // ✅ Continue with your original OTP logic
            if ("7009561961".equals(request.getMobileNumber()) && "0".equals(request.getSendOtp())) {
                if ("123456".equals(request.getVerifyOtp())) {
                    return BaseApiResponse.builder().status(AppConstants.STATUS_OK).success(AppConstants.SUCCESS).message(AppConstants.OTP_VERIFIED).build();
                } else {
                    return BaseApiResponse.builder().status(AppConstants.STATUS_ERROR).success(AppConstants.FAILURE).message(AppConstants.NOT_OTP).build();
                }
            }
            if ("7009561961".equals(request.getMobileNumber()) && ("1".equals(request.getSendOtp()) || "2".equals(request.getSendOtp()))) {
                if ("2".equals(request.getSendOtp())) {
                    updateResendFlag(request.getMobileNumber());
                }
                return BaseApiResponse.builder().status(AppConstants.STATUS_OK).success(AppConstants.SUCCESS).message(AppConstants.OTP_SUCCESS).build();
            }
            if ("0".equals(request.getSendOtp())) {
                return verifyOtp(request.getMobileNumber(), request.getVerifyOtp());
            }
            String otp = this.generateAndSaveOtp(request);
            if ("2".equals(request.getSendOtp())) {
                updateResendFlag(request.getMobileNumber());
            }
            if ("1".equals(request.getSendOtp()) || "2".equals(request.getSendOtp())) {
                SmsOtpRequest smsRequest = this.buildSmsRequest(request.getMobileNumber(), otp);
                this.sendSms(smsRequest);
            }
            if ("1".equals(request.getCall())) {
                CallOtpRequest voiceRequest = new CallOtpRequest(request.getMobileNumber(), smsUniqueId, country_code, otp);
                this.sendVoiceSms(voiceRequest);
            }
            return BaseApiResponse.builder().status(AppConstants.STATUS_OK).success(AppConstants.SUCCESS).message(AppConstants.OTP_SUCCESS).build();

        } catch (Exception e) {
            return BaseApiResponse.builder().status(AppConstants.STATUS_ERROR).success(AppConstants.FAILURE).message(AppConstants.ERROR_PREFIX + e.getMessage()).build();
        }
    }

    public void updateResendFlag(String mobileNumber) {
        UserOtp otp = userOtpRepository.findTopByMobileNumberOrderByCreatedDateDesc(mobileNumber);
        if (otp != null) {
            otp.setResend(1);
            userOtpRepository.save(otp);
        }
    }

    private BaseApiResponse verifyOtp(String mobileNumber, String verifyOtp) {
        UserOtp latestOtp = userOtpRepository.findTopByMobileNumberOrderByCreatedDateDesc(mobileNumber);
        if (latestOtp != null && latestOtp.getStatus() == 1 && String.valueOf(latestOtp.getOtp()).equals(verifyOtp)) {
            latestOtp.setStatus(0);
            userOtpRepository.save(latestOtp);
            return BaseApiResponse.builder().status(AppConstants.STATUS_OK).success(AppConstants.SUCCESS).message(AppConstants.OTP_VERIFIED).data(null).build();
        } else {
            return BaseApiResponse.builder().status(AppConstants.STATUS_OK).success(AppConstants.FAILURE).message(AppConstants.OTP_FAILED).data(null).build();
        }
    }

    private static final Random RANDOM = new Random();

    public String generateAndSaveOtp(OtpRequest request) {
        int otpInt = RANDOM.nextInt(900000) + 100000;
        String otp = String.valueOf(otpInt);
        UserOtp userOtp = UserOtp.builder().otp(Integer.parseInt(otp)).status(1).description(AppConstants.REGISTRATION_OTP).expiryDate(LocalDateTime.now().plusMinutes(3)).resend(0).mobileNumber(request.getMobileNumber()).build();
        userOtpRepository.save(userOtp);
        return otp;
    }

    public void sendSms(SmsOtpRequest smsRequest) {
        ObjectMapper mapper = new ObjectMapper();
        try {
            String jsonPayload = mapper.writeValueAsString(smsRequest);
            String encryptedText = getEncrypted(jsonPayload);
            Map<String, String> requestMap = new HashMap<>();
            requestMap.put("checksum", encryptedText);
            requestMap.put("clientId", clientId);
            String requestBody = mapper.writeValueAsString(requestMap);
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.add("Header", senderId);
            HttpEntity<String> requestEntity = new HttpEntity<>(requestBody, headers);
            System.out.println(" requestEntity SMS = " + requestEntity);
            String response = restTemplate.postForObject(apiUrlEmail, requestEntity, String.class);
            System.out.println(" response = " + response);
        } catch (JsonProcessingException e) {
            throw new Exceptions.DecryptionException("Failed in Sending Sms ", e);
        }
    }

    public void sendVoiceSms(CallOtpRequest voiceRequest) {
        ObjectMapper mapper = new ObjectMapper();

        try {
            String jsonPayload = mapper.writeValueAsString(voiceRequest);
            String encryptedText = getEncrypted(jsonPayload);
            Map<String, String> requestMap = new HashMap<>();
            requestMap.put("checksum", encryptedText);
            requestMap.put("clientId", clientId);
            String requestBody = mapper.writeValueAsString(requestMap);
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.add("Header", senderId);
            HttpEntity<String> requestEntity = new HttpEntity<>(requestBody, headers);
            restTemplate.postForObject(apiUrlVoiceSms, requestEntity, String.class);
        } catch (JsonProcessingException e) {
            throw new Exceptions.DecryptionException("Failed in Sending Voice Sms ", e);
        }
    }

    private String buildOtpMessage(String otp) {
        return "Your Registration Verification Code for WinCentive is " + otp + ".Benepik";
    }

    public SmsOtpRequest buildSmsRequest(String mobileNumber, String otp) {
        SmsOtpRequest request = new SmsOtpRequest();
        request.setToNumber(mobileNumber);
        request.setMessage(buildOtpMessage(otp));
        request.setClientid(smsId);
        request.setUniqueId(smsUniqueId);
        request.setCountry_code(country_code);
        request.setTemplateId(smsTemplate);
        request.setSenderId(senderId);
        request.setType(type);
        return request;
    }

    private String getEncrypted(String plainText) {
        if (plainText == null) throw new IllegalArgumentException("Input text cannot be null");
        Key saltKey = new SecretKeySpec(saltValue.getBytes(), algorithm);
        try {
            Cipher cipher = Cipher.getInstance(algorithm);
            cipher.init(Cipher.ENCRYPT_MODE, saltKey);
            byte[] encodedValue = cipher.doFinal(plainText.getBytes());
            return Base64.getEncoder().encodeToString(encodedValue);
        } catch (Exception e) {
            throw new Exceptions.EncryptionException("Failed to encrypt data", e);
        }
    }
}
