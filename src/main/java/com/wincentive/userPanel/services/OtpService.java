package com.wincentive.userPanel.services;

import com.fasterxml.jackson.databind.ObjectMapper;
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

    public String generateAndSaveOtp(UserOtpRequest request) {
        // OTP generate (6-digit)
        int otpInt = new Random().nextInt(900000) + 100000;
        String otp = String.valueOf(otpInt);

        System.out.println("OTP for mobile " + request.getMobileNumber() + " is: " + otp);

        // Save in DB
        UserOtp userOtp = UserOtp.builder()
                .userId(Long.valueOf(request.getUserId()))
                .adminId(Integer.valueOf(request.getAdminId()))
                .otp(Integer.parseInt(otp))
                .status(1)
                .createdDate(LocalDateTime.now())
                .createdBy(request.getClientId())
                .description("OTP sent to user")
                .expiryDate(LocalDateTime.now().plusMinutes(5))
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
        mailer.setFrom("no-reply@wincentive.com");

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

//    private Key getSalt() {
//        return new SecretKeySpec(saltValue.getBytes(), algorithm);
//    }
//
//    private String getEncrypted(String plainText) {
//        if (plainText == null) {
//            throw new IllegalArgumentException("Input text cannot be null");
//        }
//        Key saltKey = getSalt();
//        try {
//            Cipher cipher = Cipher.getInstance(algorithm);
//            cipher.init(Cipher.ENCRYPT_MODE, saltKey);
//            byte[] encodedValue = cipher.doFinal(plainText.getBytes());
//            return Base64.getEncoder().encodeToString(encodedValue);
//        } catch (Exception e) {
//            e.printStackTrace();
//            throw new RuntimeException("Failed to encrypt data", e);
//        }
//    }
//    public String sendVoiceSms(VoiceSmsRequest voiceSmsRequest) {
//        try {
//            ObjectMapper mapper = new ObjectMapper();
//            String jsonPayload = mapper.writeValueAsString(voiceSmsRequest);
//            String encryptedText = getEncrypted(jsonPayload);
//            Map<String, String> requestMap = new HashMap<>();
//            requestMap.put("checksum", encryptedText);
//            requestMap.put("clientId", "141");
//            String requestBody = mapper.writeValueAsString(requestMap);
//            HttpHeaders headers = new HttpHeaders();
//            headers.setContentType(MediaType.APPLICATION_JSON);
//            headers.add("Header", "Benepk");
//
//            HttpEntity<String> requestEntity = new HttpEntity<>(requestBody, headers);
//            System.out.println(" requestEntity Voice walaa = " + requestEntity );
//            String a = restTemplate.postForObject(apiUrlVoiceSms, requestEntity, String.class);
//            System.out.println(" a Response = " + a);
//            return a;
//
//        } catch (Exception e) {
//            return "Voice SMS Error: " + e.getMessage();
//        }
//    }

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
            System.out.println(" requestEntity = " + requestEntity);
            String response = restTemplate.postForObject(apiUrlEmail, requestEntity, String.class);
            System.out.println(" sms response == " + response);
            return response;
        } catch (Exception e) {
            return "SMS Error: " + e.getMessage();
        }
    }


    public String sendVoiceSms(CallOtpRequest voiceRequest) {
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
            return response;
        } catch (Exception e) {
            return "Voice SMS Error: " + e.getMessage();
        }
    }

    public TextOtpRequest buildSmsRequest(String mobileNumber, String otp) {
        TextOtpRequest request = new TextOtpRequest();
        request.setToNumber(mobileNumber);
        request.setMessage(buildOtpMessage(otp));
        request.setClientId(clientId);
        request.setUniqueId("CERTIFICATE@#$%^&*(*&^%$");
        request.setCountryCode("91");
        request.setTemplateId("1207161518162477039");
        request.setSenderId("Benepk");
        return request;
    }

    private String buildOtpMessage(String otp) {
        return "Dear User, your OTP is: " + otp + ". Valid for 5 minutes.";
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
