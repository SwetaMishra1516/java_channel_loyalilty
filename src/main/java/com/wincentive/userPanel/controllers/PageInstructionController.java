package com.wincentive.userPanel.controllers;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.wincentive.userPanel.configurations.EncryptDecrypt;
import com.wincentive.userPanel.repositories.UserOtpRepository;
import com.wincentive.userPanel.requestDTO.*;
import com.wincentive.userPanel.responseDTO.BaseApiResponse;
import com.wincentive.userPanel.responseDTO.FormTypeResponse;
import com.wincentive.userPanel.services.InstructionFormService;
import com.wincentive.userPanel.services.OtpService;
import com.wincentive.userPanel.services.PageInstructionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
import java.security.Key;
import java.util.*;

@CrossOrigin(origins = "*")
@RestController
@RequestMapping("/channelLoyality")
public class PageInstructionController {

    @Autowired
    private PageInstructionService pageInstructionService;
    @Autowired
    private InstructionFormService instructionFormService;
    @Autowired
    private EncryptDecrypt encryptDecrypt;
    @Autowired
    private UserOtpRepository userOtpRepository;
    @Autowired
    private OtpService otpService;
    @Autowired
    private RestTemplate restTemplate;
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

    @CrossOrigin(origins = "*")
    @PostMapping("/getInstructions")
    public ResponseEntity<BaseApiResponse> getInstructions(@RequestBody Map<String, String> requestBody) {
        try {
            String checksum = requestBody.get("checksum");
            String decryptedJson = encryptDecrypt.decryptText(checksum);

            ObjectMapper mapper = new ObjectMapper();
            InstructionPageRequest body = mapper.readValue(decryptedJson, InstructionPageRequest.class);

            if (body.getStatus() == null || body.getStatus().trim().isEmpty()) {
                throw new IllegalArgumentException("Status is missing");
            }
            Integer status = Integer.parseInt(body.getStatus());
            String instruction = pageInstructionService.getMainInstructionByUserTypeAndStatus(body.getUserType(), status);

            return ResponseEntity.ok(
                    BaseApiResponse.builder().status("200").success(1).message("Successfully Fetched").data(instruction != null ? instruction : "No instruction found").build());
        } catch (Exception e) {
            e.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(
                    BaseApiResponse.builder().status("500").success(0).message("Error: " + e.getMessage()).data(null).build());
        }
    }

    @CrossOrigin(origins = "*")
    @PostMapping("/getFormDataByUserType")
    public ResponseEntity<BaseApiResponse> getFormData(@RequestBody Map<String, String> requestBody) {
        try {
            String checksum = requestBody.get("checksum");
            String decryptedJson = encryptDecrypt.decryptText(checksum);
            ObjectMapper mapper = new ObjectMapper();

            InstructionPageRequest request = mapper.readValue(decryptedJson, InstructionPageRequest.class);

            if (request.getUserType() == null || request.getUserType().trim().isEmpty()) {
                throw new IllegalArgumentException("userType is missing");
            }
            List<FormTypeResponse> data = instructionFormService.getFormTypesByUserType(request.getUserType());
            return ResponseEntity.ok(BaseApiResponse.builder().status("200").success(1).message("Successfully Fetched").data(data).build());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(BaseApiResponse.builder().status("500").success(0).message("Error: " + e.getMessage()).data(null).build());
        }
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

    private Key getSalt() {
        return new SecretKeySpec(saltValue.getBytes(), algorithm);
    }

    private String getEncrypted(String plainText) {
        if (plainText == null) {
            throw new IllegalArgumentException("Input text cannot be null");
        }
        Key saltKey = getSalt();
        try {
            Cipher cipher = Cipher.getInstance(algorithm);
            cipher.init(Cipher.ENCRYPT_MODE, saltKey);
            byte[] encodedValue = cipher.doFinal(plainText.getBytes());
            return Base64.getEncoder().encodeToString(encodedValue);
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("Failed to encrypt data", e);
        }
    }

    public String sendVoiceSms(VoiceSmsRequest voiceSmsRequest) {
        try {
            ObjectMapper mapper = new ObjectMapper();

            // Convert DTO to JSON string
            String jsonPayload = mapper.writeValueAsString(voiceSmsRequest);

            // Encrypt the payload
            String encryptedText = getEncrypted(jsonPayload);

            // Prepare request body as a Map instead of JSONObject
            Map<String, String> requestMap = new HashMap<>();
            requestMap.put("checksum", encryptedText);
            requestMap.put("clientId", "141"); // from config or service

            // Convert map to JSON string
            String requestBody = mapper.writeValueAsString(requestMap);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.add("Header", "Benepk");

            HttpEntity<String> requestEntity = new HttpEntity<>(requestBody, headers);
            System.out.println(" requestEntity = " + requestEntity );
            String a = restTemplate.postForObject(apiUrlVoiceSms, requestEntity, String.class);
            System.out.println(" a Response = " + a);
            return a;

        } catch (Exception e) {
            return "Voice SMS Error: " + e.getMessage();
        }
    }


//    @CrossOrigin(origins = "*")
//    @PostMapping("/sendOtp")
//    public ResponseEntity<Map<String, Object>> sendOtp(@RequestBody Map<String, Object> body)
//    {
//        Map<String, Object> response = new HashMap<>();
//        ObjectMapper mapper = new ObjectMapper();
//
//        try {
//            String checksum = body.get("checksum").toString();
//            String decryptedJson = encryptDecrypt.decryptText(checksum);
//
//            UserOtpRequest request = mapper.readValue(decryptedJson, UserOtpRequest.class);
//
//            String otp = otpService.generateAndSaveOtp(request);
//
//            // Email via
//            if ("1".equals(String.valueOf(body.get("sendOtp")))) {
//                System.out.println(" yahaaa tkk toh aaya atleast");
//                String userEmail = request.getEmail();
//                System.out.println(" userEmail = " + userEmail);
//                if (userEmail != null && !userEmail.isEmpty()) {
//                    sendEmail(userEmail, otp);
//                    System.out.println(" email chalaa gyaa ");
//                }
//            }
//
//            // SMS via
//            if ("1".equals(String.valueOf(body.get("call")))) {
//                System.out.println(" yaahaa OTP  m aaya ");
//                VoiceSmsRequest voiceRequest = new VoiceSmsRequest();
//                voiceRequest.setOtp(otp);
//                voiceRequest.setMobileNumber(request.getMobileNumber());
//                voiceRequest.setClientId(request.getClientId());
//                voiceRequest.setAdminId(request.getAdminId());
//                sendVoiceSms(voiceRequest);
//            }
//
//            // Voice Call via
////            if ("1".equals(String.valueOf(body.get("call")))) {
////                JSONObject callJson = new JSONObject();
////                callJson.put("otp", otp);
////                callJson.put("mobileNumber", request.getMobileNumber());
////                callJson.put("clientId", request.getClientId());
////                callJson.put("adminId", request.getAdminId());
////                // Add other necessary fields
////                sendVoiceSms(callJson);
////            }
//
//            response.put("success", 1);
//            response.put("message", "OTP sent successfully");
//            response.put("status", "200");
//        } catch (Exception e) {
//            response.put("success", 0);
//            response.put("message", "Failed to send OTP: " + e.getMessage());
//            response.put("status", "500");
//        }
//
//        return ResponseEntity.ok(response);
//    }

@CrossOrigin(origins = "*")
@PostMapping("/sendOtp")
public ResponseEntity<Map<String, Object>> sendOtp(@RequestBody Map<String, Object> body)
{
    Map<String, Object> response = new HashMap<>();
    ObjectMapper mapper = new ObjectMapper();

    try {
        System.out.println("Step 1: Getting checksum");
        String checksum = body.get("checksum").toString();

        System.out.println("Step 2: Decrypting checksum");
        String decryptedJson = encryptDecrypt.decryptText(checksum);
        System.out.println("Decrypted JSON = " + decryptedJson);

        System.out.println("Step 3: Mapping to UserOtpRequest");
        UserOtpRequest request = mapper.readValue(decryptedJson, UserOtpRequest.class);

        System.out.println("Step 4: Generating OTP");
        String otp = otpService.generateAndSaveOtp(request);

        if ("1".equals(String.valueOf(body.get("sendOtp")))) {
            System.out.println(" yahaaa tkk toh aaya atleast");
            String userEmail = request.getEmail();
            System.out.println(" userEmail = " + userEmail);
            if (userEmail != null && !userEmail.isEmpty()) {
                sendEmail(userEmail, otp);
                System.out.println(" email chalaa gyaa ");
            }
        }

        if ("1".equals(String.valueOf(body.get("call")))) {
            System.out.println(" yaahaa OTP  m aaya ");
            VoiceSmsRequest voiceRequest = new VoiceSmsRequest();
            voiceRequest.setOtp(otp);
            voiceRequest.setMobileNumber(request.getMobileNumber());
            voiceRequest.setClientId(request.getClientId());
            voiceRequest.setAdminId(Integer.valueOf(request.getAdminId()));
            sendVoiceSms(voiceRequest);
        }

        response.put("success", 1);
        response.put("message", "OTP sent successfully");
        response.put("status", "200");

    } catch (Exception e) {
        e.printStackTrace();
        response.put("success", 0);
        response.put("message", "Failed to send OTP: " + e.getMessage());
        response.put("status", "500");
    }

    return ResponseEntity.ok(response);
}



}
