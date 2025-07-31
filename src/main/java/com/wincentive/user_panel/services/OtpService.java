package com.wincentive.user_panel.services;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.wincentive.user_panel.constants.AppConstants;
import com.wincentive.user_panel.models.UserOtp;
import com.wincentive.user_panel.responseDTO.BaseApiResponse;
import com.wincentive.user_panel.write_repo.UserOtpRepository;
import com.wincentive.user_panel.requestDTO.*;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;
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

//    public BaseApiResponse handleOtpRequest(String decryptedJson) {
//        ObjectMapper mapper = new ObjectMapper();
//        try {
//            OtpRequestDTO request = mapper.readValue(decryptedJson, OtpRequestDTO.class);
//            if ("7009561961".equals(request.getMobileNumber()) && "0".equals(request.getSendOtp())) {
//                if ("123456".equals(request.getVerifyOtp())) {
//                    return BaseApiResponse.builder()
//                            .status(AppConstants.STATUS_OK)
//                            .success(AppConstants.SUCCESS)
//                            .message("Static OTP verified successfully")
//                            .data(null)
//                            .build();
//                } else {
//                    return BaseApiResponse.builder()
//                            .status(AppConstants.STATUS_ERROR)
//                            .success(AppConstants.FAILURE)
//                            .message("Invalid static OTP")
//                            .data(null)
//                            .build();
//                }
//            }
//            if ("0".equals(request.getSendOtp())) {
//                return verifyOtp(request.getMobileNumber(), request.getVerifyOtp());
//            }
//            String otp = this.generateAndSaveOtp(request);
//
//            if ("2".equals(request.getSendOtp())) {
//                updateResendFlag(request.getMobileNumber());
//            }
//            if ("1".equals(request.getSendOtp()) || "2".equals(request.getSendOtp())) {
//                if (request.getEmail() != null && !request.getEmail().isEmpty()) {
//                    this.sendEmail(request.getEmail(), otp);
//                }
//
//                SmsOtpRequest smsRequest = this.buildSmsRequest(request.getMobileNumber(), otp);
//                this.sendSms(smsRequest);
//            }
//
//            if ("1".equals(request.getCall())) {
//                CallOtpRequest voiceRequest = new CallOtpRequest(
//                        request.getMobileNumber(), smsUniqueId, country_code, otp);
//                this.sendVoiceSms(voiceRequest);
//            }
//
//            return BaseApiResponse.builder()
//                    .status(AppConstants.STATUS_OK)
//                    .success(AppConstants.SUCCESS)
//                    .message(AppConstants.OTP_SUCCESS)
//                    .data(null)
//                    .build();
//        } catch (Exception e) {
//            return BaseApiResponse.builder()
//                    .status(AppConstants.STATUS_ERROR)
//                    .success(AppConstants.FAILURE)
//                    .message(AppConstants.ERROR_PREFIX + e.getMessage())
//                    .data(null)
//                    .build();
//        }
//    }

    public BaseApiResponse handleOtpRequest(String decryptedJson) {
        ObjectMapper mapper = new ObjectMapper();
        try {
            OtpRequestDTO request = mapper.readValue(decryptedJson, OtpRequestDTO.class);

            // STATIC OTP verification for specific number
            if ("7009561961".equals(request.getMobileNumber()) && "0".equals(request.getSendOtp())) {
                if ("123456".equals(request.getVerifyOtp())) {
                    return BaseApiResponse.builder()
                            .status(AppConstants.STATUS_OK)
                            .success(AppConstants.SUCCESS)
                            .message("Static OTP verified successfully")
                            .data(null)
                            .build();
                } else {
                    return BaseApiResponse.builder()
                            .status(AppConstants.STATUS_ERROR)
                            .success(AppConstants.FAILURE)
                            .message("Invalid static OTP")
                            .data(null)
                            .build();
                }
            }

            // SKIP actual sending for 7009561961, just mock response
            if ("7009561961".equals(request.getMobileNumber()) &&
                    ("1".equals(request.getSendOtp()) || "2".equals(request.getSendOtp()))) {

                // Still generate and maybe save OTP to DB if needed (optional)
                String otp = this.generateAndSaveOtp(request);

                // Optionally update resend flag
                if ("2".equals(request.getSendOtp())) {
                    updateResendFlag(request.getMobileNumber());
                }

                return BaseApiResponse.builder()
                        .status(AppConstants.STATUS_OK)
                        .success(AppConstants.SUCCESS)
                        .message("OTP sent successfully")
                        .data(null)
                        .build();
            }

            // Actual OTP Verification
            if ("0".equals(request.getSendOtp())) {
                return verifyOtp(request.getMobileNumber(), request.getVerifyOtp());
            }

            // Regular OTP generation
            String otp = this.generateAndSaveOtp(request);

            if ("2".equals(request.getSendOtp())) {
                updateResendFlag(request.getMobileNumber());
            }

            if ("1".equals(request.getSendOtp()) || "2".equals(request.getSendOtp())) {
                if (request.getEmail() != null && !request.getEmail().isEmpty()) {
                    this.sendEmail(request.getEmail(), otp);
                }

                SmsOtpRequest smsRequest = this.buildSmsRequest(request.getMobileNumber(), otp);
                this.sendSms(smsRequest);
            }

            if ("1".equals(request.getCall())) {
                CallOtpRequest voiceRequest = new CallOtpRequest(
                        request.getMobileNumber(), smsUniqueId, country_code, otp);
                this.sendVoiceSms(voiceRequest);
            }

            return BaseApiResponse.builder()
                    .status(AppConstants.STATUS_OK)
                    .success(AppConstants.SUCCESS)
                    .message(AppConstants.OTP_SUCCESS)
                    .data(null)
                    .build();

        } catch (Exception e) {
            return BaseApiResponse.builder()
                    .status(AppConstants.STATUS_ERROR)
                    .success(AppConstants.FAILURE)
                    .message(AppConstants.ERROR_PREFIX + e.getMessage())
                    .data(null)
                    .build();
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
            return BaseApiResponse.builder().status(AppConstants.STATUS_BAD).success(AppConstants.FAILURE).message(AppConstants.OTP_FAILED).data(null).build();
        }
    }

    public String generateAndSaveOtp(OtpRequestDTO request) {
        int otpInt = new Random().nextInt(900000) + 100000;
        String otp = String.valueOf(otpInt);
        UserOtp userOtp = UserOtp.builder().otp(Integer.parseInt(otp)).status(1).description(AppConstants.REGISTRATION_OTP).expiryDate(LocalDateTime.now().plusMinutes(3)).resend(0).mobileNumber(request.getMobileNumber()).build();
        userOtpRepository.save(userOtp);
        return otp;
    }

    public void sendEmail(String toEmail, String otp) {
        try {
            Mailer mailer = new Mailer();
            mailer.setTo(Collections.singletonList(toEmail));
            mailer.setCc(Collections.singletonList(""));
            mailer.setBcc(Collections.singletonList(""));
            mailer.setSubject(AppConstants.EMAIL_SUBJECT);
            mailer.setMessage("Dear User, " + otp + " is your verification code for registration to your WinCentive App.");
            EmailRequest emailRequest = new EmailRequest();
            emailRequest.setSesMailers(Collections.singletonList(mailer));
            emailRequest.setProjectId(clientId);
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.add("x-api-key", senderId);
            HttpEntity<EmailRequest> requestEntity = new HttpEntity<>(emailRequest, headers);
            System.out.println(" email request == " + requestEntity);
            restTemplate.postForObject(emailApiUrl, requestEntity, String.class);
        } catch (HttpClientErrorException | HttpServerErrorException httpEx) {
            System.err.println("HTTP error while sending email: " + httpEx.getStatusCode() + " - " + httpEx.getResponseBodyAsString());
        } catch (ResourceAccessException timeoutEx) {
            System.err.println("Timeout or connection error while sending email: " + timeoutEx.getMessage());
        } catch (Exception e) {
            System.err.println("Unexpected error while sending email: " + e.getMessage());
        }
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
            System.out.println(" SMS requestEntity == " + requestEntity);
            restTemplate.postForObject(apiUrlEmail, requestEntity, String.class);

        } catch (JsonProcessingException e) {
            System.err.println("JSON processing failed in sendSms(): " + e.getMessage());
        } catch (HttpClientErrorException | HttpServerErrorException httpEx) {
            System.err.println("HTTP error in sendSms(): " + httpEx.getStatusCode() + " - " + httpEx.getResponseBodyAsString());
        } catch (Exception e) {
            System.err.println("Unexpected error in sendSms(): " + e.getMessage());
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
            System.out.println(" requestEntity voice == " + requestEntity);
            String response = restTemplate.postForObject(apiUrlVoiceSms, requestEntity, String.class);
            System.out.println(" response Voice = " + response);
        } catch (JsonProcessingException e) {
            System.err.println("JSON processing failed: " + e.getMessage());
        } catch (HttpClientErrorException | HttpServerErrorException httpEx) {
            System.err.println("HTTP error occurred: " + httpEx.getStatusCode() + " - " + httpEx.getResponseBodyAsString());
        } catch (Exception e) {
            System.err.println("An unexpected error occurred while sending voice SMS: " + e.getMessage());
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
            throw new RuntimeException("Failed to encrypt data", e);
        }
    }

}
