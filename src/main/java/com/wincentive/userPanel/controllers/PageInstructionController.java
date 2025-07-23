package com.wincentive.userPanel.controllers;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.wincentive.userPanel.configurations.EncryptDecrypt;
import com.wincentive.userPanel.models.UserOtp;
import com.wincentive.userPanel.repositories.UserOtpRepository;
import com.wincentive.userPanel.requestDTO.InstructionPageRequest;
import com.wincentive.userPanel.requestDTO.UserOtpRequest;
import com.wincentive.userPanel.responseDTO.BaseApiResponse;
import com.wincentive.userPanel.responseDTO.FormTypeResponse;
import com.wincentive.userPanel.services.InstructionFormService;
import com.wincentive.userPanel.services.PageInstructionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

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

    @PostMapping("/sendOtp")
    public ResponseEntity<Map<String, Object>> sendOtp(@RequestBody Map<String, String> body) {
        Map<String, Object> response = new HashMap<>();
        ObjectMapper mapper = new ObjectMapper();

        try {
            String checksum = body.get("checksum");
            String decryptedJson = encryptDecrypt.decryptText(checksum); // Tumhara decrypt method
            UserOtpRequest request = mapper.readValue(decryptedJson, UserOtpRequest.class);

            Integer otp = new Random().nextInt(900000) + 100000; // 6 digit OTP
            System.out.println("OTP for mobile " + request.getMobileNumber() + " is: " + otp);

            UserOtp userOtp = UserOtp.builder()
                    .userId(request.getUserId())
                    .adminId(request.getAdminId())
                    .otp(otp)
                    .status(1)
                    .createdDate(LocalDateTime.now())
                    .createdBy(request.getCreatedBy())
                    .description(request.getDescription())
                    .expiryDate(LocalDateTime.now().plusMinutes(5)) // 5 min expiry
                    .resend(0)
                    .mobileNumber(request.getMobileNumber())
                    .build();

            userOtpRepository.save(userOtp);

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
