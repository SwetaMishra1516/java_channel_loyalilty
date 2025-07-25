package com.wincentive.userPanel.controllers;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.wincentive.userPanel.configurations.EncryptDecrypt;
import com.wincentive.userPanel.models.UserOtp;
import com.wincentive.userPanel.repositories.UserOtpRepository;
import com.wincentive.userPanel.requestDTO.*;
import com.wincentive.userPanel.responseDTO.BaseApiResponse;
import com.wincentive.userPanel.responseDTO.DealerSearchResponse;
import com.wincentive.userPanel.responseDTO.FormTypeResponse;
import com.wincentive.userPanel.services.*;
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
    @Autowired
    private FormDataService formDataService;
    @Autowired
    private UserService userService;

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

            String sendOtpFlag = String.valueOf(decryptedMap.get("sendOtp"));
            String verifyOtp = String.valueOf(decryptedMap.get("veriftOtp"));
            String mobileNumber = String.valueOf(decryptedMap.get("mobileNumber"));

            if ("0".equals(sendOtpFlag)) {
                UserOtp latestOtp = userOtpRepository.findTopByMobileNumberOrderByCreatedDateDesc(mobileNumber);

                if (latestOtp != null && latestOtp.getStatus() == 1 && String.valueOf(latestOtp.getOtp()).equals(verifyOtp)) {
                    latestOtp.setStatus(0);
                    userOtpRepository.save(latestOtp);
                    response.put("success", 1);
                    response.put("message", "Your OTP is verified, thank you");
                    response.put("status", "200");
                } else {
                    response.put("success", 0);
                    response.put("message", "Invalid or expired OTP");
                    response.put("status", "400");
                }
                return ResponseEntity.ok(response);
            }
            UserOtpRequest request = mapper.convertValue(decryptedMap, UserOtpRequest.class);
            String otp = otpService.generateAndSaveOtp(request);

            if ("1".equals(sendOtpFlag)) {
                if (request.getEmail() != null && !request.getEmail().isEmpty()) {
                    otpService.sendEmail(request.getEmail(), otp);
                }
                TextOtpRequest smsRequest = otpService.buildSmsRequest(request.getMobileNumber(), otp);
                otpService.sendSms(smsRequest);
            }

            if ("1".equals(String.valueOf(decryptedMap.get("call")))) {
                CallOtpRequest voiceRequest = new CallOtpRequest(
                        request.getMobileNumber(), "WINCENTIVE(*&^%$#$%$^&*()_%$", "91", otp);
                otpService.sendVoiceSms(voiceRequest);
            }

            response.put("success", 1);
            response.put("message", "OTP sent successfully");
            response.put("status", "200");
        } catch (Exception e) {
            response.put("success", 0);
            response.put("message", "Failed to process request: " + e.getMessage());
            response.put("status", "500");
        }

        return ResponseEntity.ok(response);
    }

    @PostMapping("/saveFormData")
    public ResponseEntity<?> saveFormData(@RequestBody Map<String, Object> requestBody) {
        try {
            String checksum = requestBody.get("checksum").toString();
            String decryptedJson = encryptDecrypt.decryptText(checksum);
            ObjectMapper mapper = new ObjectMapper();
            InstructionFormWrapperDTO wrapper = mapper.readValue(decryptedJson, InstructionFormWrapperDTO.class);
            formDataService.saveDynamicFormData(wrapper.getData());
            return ResponseEntity.ok(BaseApiResponse.builder().status("200").success(1).message("Your registration request is sent for approval.").build());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(BaseApiResponse.builder().status("500").success(0).message("Error: " + e.getMessage()).build());
        }
    }

    @CrossOrigin(origins = "*")
    @PostMapping("/dealerSearch")
    public ResponseEntity<BaseApiResponse> dealerSearch(@RequestBody Map<String, String> requestBody){
        try {
            String checksum = requestBody.get("checksum");
            String decryptedJson = encryptDecrypt.decryptText(checksum);
            ObjectMapper mapper = new ObjectMapper();
            DealerSearchRequest body = mapper.readValue(decryptedJson, DealerSearchRequest.class);
            if (body.getSearchText() == null || body.getSearchText().trim().isEmpty()) {
                throw new IllegalArgumentException("please serach the dealer");
            }
            List<DealerSearchResponse> dealerSearchResponses = userService.searchDealerUnified(body.getSearchText());
            return ResponseEntity.ok(BaseApiResponse.builder().status("200").success(1).message("Successfully Fetched").data(dealerSearchResponses != null ? dealerSearchResponses : "No instruction found").build());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(BaseApiResponse.builder().status("500").success(0).message("Error: " + e.getMessage()).data(null).build());
        }
    }
}