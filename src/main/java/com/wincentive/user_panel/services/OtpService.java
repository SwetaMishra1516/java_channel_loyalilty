package com.wincentive.user_panel.services;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.wincentive.user_panel.utilities.Exceptions;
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
    @Value("${sms.clientid}")
    private String clientId;
    @Value("${sms.encryption.salt}")
    private String saltValue;
    @Value("${encryption.algorithm}")
    private String algorithm;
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

    public BaseApiResponse handleOtpRequest(OtpRequest request) {
        try {
            if (isOtpLimitExceeded(request)) {
                return buildResponse(String.valueOf(AppConstants.FAILURE), "Too many OTP requests. Please try after 5 minute(s).", AppConstants.STATUS_OK, null, null, null);
            }
            Optional<UsersData> userOpt = usersDataRepository.findByMobileNumber(request.getMobileNumber());
            if (userOpt.isPresent()) {
                return handleExistingUser(userOpt.get(), request);
            }
            else {
                return handleNewUserOtpFlow(request);
            }
        } catch (Exception e) {
            return buildResponse(String.valueOf(AppConstants.FAILURE), AppConstants.ERROR_PREFIX + e.getMessage(), AppConstants.STATUS_ERROR, null, null, null);
        }
    }

    private boolean isOtpLimitExceeded(OtpRequest request) {
        int maxRequests = 3;
        int limitMinutes = 5;
        LocalDateTime limitTime = LocalDateTime.now().minusMinutes(limitMinutes);
        int requestCount = userOtpRepository.countByMobileNumberAndCreatedDateAfter(request.getMobileNumber(), limitTime);
        return requestCount >= maxRequests;
    }

    private BaseApiResponse handleExistingUser(UsersData user, OtpRequest request) {
        Integer status = user.getStatus();
        if (status == null) return handleNewUserOtpFlow(request);
        switch (status) {
            case 1: return buildResponse(String.valueOf(AppConstants.SUCCESS), AppConstants.APPROVED_LOGIN, AppConstants.STATUS_OK, 1, null, null);
            case 0: return buildResponse(String.valueOf(AppConstants.SUCCESS), AppConstants.ALREADY_PENDING, AppConstants.STATUS_OK, 1, null, null);
            case 3: return buildResponse(String.valueOf(AppConstants.SUCCESS), AppConstants.BLOCKED_PAGE, AppConstants.STATUS_OK, 1, null, null);
            case 2: return handleActiveUserOtpFlow(user, request);
            default: return handleNewUserOtpFlow(request);
        }
    }

    private BaseApiResponse handleActiveUserOtpFlow(UsersData user, OtpRequest request) {
        String userType = String.valueOf(user.getUserType());
        if ("1".equals(request.getSendOtp()) || "2".equals(request.getSendOtp())) {
            sendOtpFlow(request);
            return buildResponse(String.valueOf(AppConstants.SUCCESS), AppConstants.OTP_SUCCESS, AppConstants.STATUS_OK, 0, null, null);
        }
        if ("0".equals(request.getSendOtp())) {
            BaseApiResponse verifyResp = verifyOtp(request.getMobileNumber(), request.getVerifyOtp());
            if (Integer.valueOf(AppConstants.SUCCESS).equals(verifyResp.getSuccess())) {
                return handleOtpVerifiedSuccess(userType, request.getMobileNumber());
            }
            return verifyResp;
        }
        return handleNewUserOtpFlow(request);
    }

    private BaseApiResponse handleNewUserOtpFlow(OtpRequest request) {
        if ("0".equals(request.getSendOtp())) {
            return verifyOtp(request.getMobileNumber(), request.getVerifyOtp());
        }
        sendOtpFlow(request);
        return buildResponse(String.valueOf(AppConstants.SUCCESS), AppConstants.OTP_SUCCESS, AppConstants.STATUS_OK, null, null, null);
    }

    private void sendOtpFlow(OtpRequest request) {
        String otp = generateAndSaveOtp(request);
        if ("2".equals(request.getSendOtp())) {
            updateResendFlag(request.getMobileNumber());
        }
        if ("1".equals(request.getSendOtp()) || "2".equals(request.getSendOtp())) {
            sendSms(buildSmsRequest(request.getMobileNumber(), otp));
        }
        if ("1".equals(request.getCall())) {
            sendVoiceSms(new CallOtpRequest(request.getMobileNumber(), smsUniqueId, country_code, otp));
        }
    }

    private BaseApiResponse handleOtpVerifiedSuccess(String userType, String mobileNumber) {
        Map<String, Object> userDataMap = usersDataRepository.findFullUserDataByMobile(mobileNumber);
        List<FormTypeResponse> formTypes = instructionFormService.getFormTypesByUserType(userType);
        populateFormFields(formTypes, userDataMap);
        return buildResponse(String.valueOf(AppConstants.SUCCESS), AppConstants.REJECTED_CASE, AppConstants.STATUS_OK, 2, formTypes, null);
    }

    private void populateFormFields(List<FormTypeResponse> formTypes, Map<String, Object> userDataMap) {
        for (FormTypeResponse formType : formTypes) {
            for (FormFieldResponse field : formType.getFields()) {
                String columnName = field.getSaveColumnName();
                if (columnName != null && !columnName.trim().isEmpty()) {
                    Object value = userDataMap.get(columnName);
                    if (value != null) {
                        field.setFieldValue(value.toString());
                    }
                }
                if ("mobileNumber".equalsIgnoreCase(columnName)) {
                    applyVisibilityRules(field);
                }
            }
        }
    }

    private void applyVisibilityRules(FormFieldResponse field) {
        try {
            Object visibilityObj = field.getVisibilityRules();
            if (visibilityObj != null) {
                Map<String, Object> visibilityMap = (visibilityObj instanceof String) ? objectMapper.readValue((String) visibilityObj, Map.class) : (Map<String, Object>) visibilityObj;
                Map<String, Object> disabledMap = (Map<String, Object>) visibilityMap.get("disabled");
                if (disabledMap != null) {
                    disabledMap.put("value", true);
                }
                field.setVisibilityRules(visibilityMap);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private BaseApiResponse buildResponse(String success, String message, String status, Integer flag, Object data, Object extra) {
        return BaseApiResponse.builder().success(Integer.parseInt(success)).message(message).status(status).flag(flag).data(data).build();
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
        if (latestOtp == null) {
            return BaseApiResponse.builder().status(AppConstants.STATUS_OK).success(AppConstants.FAILURE).message(AppConstants.OTP_FAILED).data(null).build();
        }
        boolean isOtpValid = latestOtp.getStatus() == 1 && String.valueOf(latestOtp.getOtp()).equals(verifyOtp) && LocalDateTime.now().isBefore(latestOtp.getExpiryDate());
        if (isOtpValid) {
            latestOtp.setStatus(0);
            userOtpRepository.save(latestOtp);
            return BaseApiResponse.builder().status(AppConstants.STATUS_OK).success(AppConstants.SUCCESS).message(AppConstants.OTP_VERIFIED).data(null).build();
        } else {
            String message = LocalDateTime.now().isAfter(latestOtp.getExpiryDate()) ? AppConstants.OTP_EXPIRED : AppConstants.OTP_FAILED;
            return BaseApiResponse.builder().status(AppConstants.STATUS_OK).success(AppConstants.FAILURE).message(message).data(null).build();
        }
    }

    private static final Random RANDOM = new Random();

    public String generateAndSaveOtp(OtpRequest request) {
        int otpInt = RANDOM.nextInt(900000) + 100000;
        String otp = String.valueOf(otpInt);
        UserOtp userOtp = UserOtp.builder().otp(Integer.parseInt(otp)).status(1).description(AppConstants.REGISTRATION_OTP).expiryDate(LocalDateTime.now().plusMinutes(1)).resend(0).mobileNumber(request.getMobileNumber()).build();
        userOtpRepository.save(userOtp);
        return otp;
    }

    public void sendSms(SmsOtpRequest smsRequest) {
        try {
            String jsonPayload = objectMapper.writeValueAsString(smsRequest);
            String encryptedText = getEncrypted(jsonPayload);
            Map<String, String> requestMap = new HashMap<>();
            requestMap.put("checksum", encryptedText);
            requestMap.put("clientId", clientId);
            String requestBody = objectMapper.writeValueAsString(requestMap);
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
        try {
            String jsonPayload = objectMapper.writeValueAsString(voiceRequest);
            String encryptedText = getEncrypted(jsonPayload);
            Map<String, String> requestMap = new HashMap<>();
            requestMap.put("checksum", encryptedText);
            requestMap.put("clientId", clientId);
            String requestBody = objectMapper.writeValueAsString(requestMap);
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
