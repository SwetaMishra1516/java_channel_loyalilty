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
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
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
            return ResponseEntity.ok(BaseApiResponse.builder().status("200").success(1).message("Successfully Fetched").data(instruction != null ? instruction : "No instruction found").build());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(BaseApiResponse.builder().status("500").success(0).message("Error: " + e.getMessage()).data(null).build());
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

    @CrossOrigin(origins = "*")
    @PostMapping("/sendOtp")
    public ResponseEntity<Map<String, Object>> sendOtp(@RequestBody Map<String, Object> body) {
        Map<String, Object> response = new HashMap<>();
        ObjectMapper mapper = new ObjectMapper();

        try {
            String checksum = body.get("checksum").toString();
            String decryptedJson = encryptDecrypt.decryptText(checksum);
            Map<String, Object> decryptedMap = mapper.readValue(decryptedJson, Map.class);
            UserOtpRequest request = mapper.convertValue(decryptedMap, UserOtpRequest.class);
            String otp = otpService.generateAndSaveOtp(request);

            if ("1".equals(String.valueOf(decryptedMap.get("sendOtp")))) {
                String userEmail = request.getEmail();
                if (userEmail != null && !userEmail.isEmpty()) {
                    otpService.sendEmail(userEmail, otp);
                }
                TextOtpRequest smsRequest = otpService.buildSmsRequest(request.getMobileNumber(), otp);
                System.out.println(" smsRequest = " + smsRequest);
                otpService.sendSms(smsRequest);
            }
            if ("1".equals(String.valueOf(decryptedMap.get("call")))) {
                CallOtpRequest voiceRequest = new CallOtpRequest(request.getMobileNumber(),"CERTIFICATE@#$%^&*(*&^%$", "91",otp);
                System.out.println(" voiceRequest == " + voiceRequest);
                otpService.sendVoiceSms(voiceRequest);
            }
            response.put("success", 1);
            response.put("message", "OTP sent successfully");
            response.put("status", "200");

        } catch (Exception e) {
            response.put("success", 0);
            response.put("message", "Failed to send OTP: " + e.getMessage());
            response.put("status", "500");
        }
        return ResponseEntity.ok(response);
    }

}