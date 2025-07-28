package com.wincentive.userPanel.services;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.wincentive.userPanel.constants.AppConstants;
import com.wincentive.userPanel.models.UserOtp;
import com.wincentive.userPanel.repositories.UserOtpRepository;
import com.wincentive.userPanel.requestDTO.*;
import org.springframework.beans.factory.annotation.Autowired;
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
public class OtpService {

    @Autowired
    private UserOtpRepository userOtpRepository;
    @Value("${email.sms.api.url}")
    private String apiUrlEmail;
    @Value("${email.voiceSms.api.url}")
    private String apiUrlVoiceSms;
    @Value("${email.smsOnly.url}")
    private String emailApiUrl;
    @Value("${sms.clientid}")
    private String clientId;
    @Value("${encryption.salt}")
    private String saltValue;
    @Value("${encryption.algorithm}")
    private String algorithm;
    @Autowired
    private RestTemplate restTemplate;

    public Map<String, Object> handleOtpRequest(String decryptedJson) {
        Map<String, Object> response = new HashMap<>();
        ObjectMapper mapper = new ObjectMapper();

        try {
            Map<String, Object> decryptedMap = mapper.readValue(decryptedJson, Map.class);

            String sendOtpFlag = String.valueOf(decryptedMap.get("sendOtp"));
            String verifyOtp = String.valueOf(decryptedMap.get("veriftOtp"));
            String mobileNumber = String.valueOf(decryptedMap.get("mobileNumber"));

            if ("0".equals(sendOtpFlag)) {
                return verifyOtp(mobileNumber, verifyOtp);
            }

            UserOtpRequest request = mapper.convertValue(decryptedMap, UserOtpRequest.class);
            String otp = this.generateAndSaveOtp(request);

            if ("1".equals(sendOtpFlag)) {
                if (request.getEmail() != null && !request.getEmail().isEmpty()) {
                    this.sendEmail(request.getEmail(), otp);
                }
                TextOtpRequest smsRequest = this.buildSmsRequest(request.getMobileNumber(), otp);
                this.sendSms(smsRequest);
            }

            if ("1".equals(String.valueOf(decryptedMap.get("call")))) {
                CallOtpRequest voiceRequest = new CallOtpRequest(
                        request.getMobileNumber(), "WINCENTIVE(*&^%$#$%$^&*()_%$", "91", otp);
                this.sendVoiceSms(voiceRequest);
            }

            response.put("success", AppConstants.SUCCESS);
            response.put("message", AppConstants.OTP_SUCCESS);
            response.put("status", AppConstants.STATUS_OK);

        } catch (Exception e) {
            response.put("success", AppConstants.FAILURE);
            response.put("message", AppConstants.ERROR_PREFIX + e.getMessage());
            response.put("status", AppConstants.STATUS_ERROR);
        }

        return response;
    }

    private Map<String, Object> verifyOtp(String mobileNumber, String verifyOtp) {
        Map<String, Object> response = new HashMap<>();

        UserOtp latestOtp = userOtpRepository.findTopByMobileNumberOrderByCreatedDateDesc(mobileNumber);

        if (latestOtp != null && latestOtp.getStatus() == 1 && String.valueOf(latestOtp.getOtp()).equals(verifyOtp)) {
            latestOtp.setStatus(0);
            userOtpRepository.save(latestOtp);
            response.put("success", AppConstants.SUCCESS);
            response.put("message", AppConstants.OTP_VERIFIED);
            response.put("status", AppConstants.STATUS_OK);
        } else {
            response.put("success", AppConstants.FAILURE);
            response.put("message", AppConstants.OTP_FAILED);
            response.put("status", AppConstants.STATUS_BAD);
        }

        return response;
    }

    public String generateAndSaveOtp(UserOtpRequest request) {
        int otpInt = new Random().nextInt(900000) + 100000;
        String otp = String.valueOf(otpInt);
        UserOtp userOtp = UserOtp.builder()
                .otp(Integer.parseInt(otp))
                .status(1)
                .description("OTP sent to user")
                .expiryDate(LocalDateTime.now().plusMinutes(1))
                .resend(0)
                .mobileNumber(request.getMobileNumber())
                .build();
        userOtpRepository.save(userOtp);
        return otp;
    }

    public void sendEmail(String toEmail, String otp) {
        Mailer mailer = new Mailer();
        mailer.setTo(Collections.singletonList(toEmail));
        mailer.setCc(Collections.singletonList(""));
        mailer.setBcc(Collections.singletonList(""));
        mailer.setSubject("Registration Verification Code for WinCentive");
        mailer.setMessage("Dear User, " + otp + " is your verification code for registration to your WinCentive App.");

        EmailRequest emailRequest = new EmailRequest();
        emailRequest.setSesMailers(Collections.singletonList(mailer));
        emailRequest.setProjectId(clientId);

        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.add("x-api-key", "Benepk"); // Update if needed

            HttpEntity<EmailRequest> requestEntity = new HttpEntity<>(emailRequest, headers);
            String response = restTemplate.postForObject(emailApiUrl, requestEntity, String.class);
            System.out.println(" response milaa " + response);
        } catch (Exception e) {
            System.err.println("Failed to send email: " + e.getMessage());
        }
    }

    public String sendSms(TextOtpRequest smsRequest) {
        try {
            ObjectMapper mapper = new ObjectMapper();
            String jsonPayload = mapper.writeValueAsString(smsRequest);
            String encryptedText = getEncrypted(jsonPayload);

            Map<String, String> requestMap = new HashMap<>();
            requestMap.put("checksum", encryptedText);
            requestMap.put("clientId", clientId);

            String requestBody = mapper.writeValueAsString(requestMap);
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.add("Header", "Benepk");

            HttpEntity<String> requestEntity = new HttpEntity<>(requestBody, headers);
            System.out.println(" sms requestEntity = " + requestEntity);
            String response = restTemplate.postForObject(apiUrlEmail, requestEntity, String.class);
            System.out.println(" sms response == " + response);
            return response;
        } catch (Exception e) {
            return "SMS Error: " + e.getMessage();
        }
    }

    public void sendVoiceSms(CallOtpRequest voiceRequest) {
        try {
            ObjectMapper mapper = new ObjectMapper();
            String jsonPayload = mapper.writeValueAsString(voiceRequest);
            String encryptedText = getEncrypted(jsonPayload);

            Map<String, String> requestMap = new HashMap<>();
            requestMap.put("checksum", encryptedText);
            requestMap.put("clientId", clientId);

            String requestBody = mapper.writeValueAsString(requestMap);
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.add("Header", "Benepk");

            HttpEntity<String> requestEntity = new HttpEntity<>(requestBody, headers);
            System.out.println( " Voice requestEntity = " + requestEntity);
            String response = restTemplate.postForObject(apiUrlVoiceSms, requestEntity, String.class);
            System.out.println(" Voice response == " + response);
        } catch (Exception e) {
        }
    }

    public TextOtpRequest buildSmsRequest(String mobileNumber, String otp) {
        TextOtpRequest request = new TextOtpRequest();
        request.setToNumber(mobileNumber);
        request.setMessage(buildOtpMessage(otp));
        request.setClientId(clientId);
        request.setUniqueId("WINCENTIVE(*&^%$#$%$^&*()_%$");
        request.setCountryCode("91");
        request.setTemplateId("1207175335004391823");
        request.setSenderId("Benepk");
        return request;
    }

    private String buildOtpMessage(String otp) {
        return "Dear User, your OTP is: " + otp + ". Valid for 1 minutes.";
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
