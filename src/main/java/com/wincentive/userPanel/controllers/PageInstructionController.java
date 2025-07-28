package com.wincentive.userPanel.controllers;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.wincentive.userPanel.configurations.EncryptDecrypt;
import com.wincentive.userPanel.constants.AppConstants;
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
@RequestMapping(AppConstants.BASE_API)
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

    @PostMapping(AppConstants.GET_INSTRUCTIONS)
    public ResponseEntity<BaseApiResponse> getInstructions(@RequestBody Map<String, String> requestBody) {
        try {
            String checksum = requestBody.get("checksum");
            String decryptedJson = encryptDecrypt.decryptText(checksum);
            ObjectMapper mapper = new ObjectMapper();
            InstructionPageRequest body = mapper.readValue(decryptedJson, InstructionPageRequest.class);
            if (body.getStatus() == null || body.getStatus().trim().isEmpty()) {
                throw new IllegalArgumentException(AppConstants.MISSING_STATUS);
            }
            Integer status = Integer.parseInt(body.getStatus());
            String instruction = pageInstructionService.getMainInstructionByUserTypeAndStatus(body.getUserType(), status);
            return ResponseEntity.ok(BaseApiResponse.builder().status(AppConstants.STATUS_OK).success(AppConstants.SUCCESS).message(AppConstants.SUCCESS_MESSAGE).data(instruction != null ? instruction : AppConstants.NO_DATA_FOUND).build());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(BaseApiResponse.builder().status(AppConstants.STATUS_ERROR).success(AppConstants.FAILURE).message("Error: " + e.getMessage()).data(null).build());
        }
    }

    @PostMapping(AppConstants.GET_FORM_DATA)
    public ResponseEntity<BaseApiResponse> getFormData(@RequestBody Map<String, String> requestBody) {
        try {
            String checksum = requestBody.get("checksum");
            String decryptedJson = encryptDecrypt.decryptText(checksum);
            ObjectMapper mapper = new ObjectMapper();
            InstructionPageRequest request = mapper.readValue(decryptedJson, InstructionPageRequest.class);
            if (request.getUserType() == null || request.getUserType().trim().isEmpty()) {
                throw new IllegalArgumentException(AppConstants.MISSING_USER_TYPE);
            }
            List<FormTypeResponse> data = instructionFormService.getFormTypesByUserType(request.getUserType());
            return ResponseEntity.ok(BaseApiResponse.builder().status(AppConstants.STATUS_OK).success(AppConstants.SUCCESS).message(AppConstants.SUCCESS_MESSAGE).data(data).build());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(BaseApiResponse.builder().status(AppConstants.STATUS_ERROR).success(AppConstants.FAILURE).message("Error: " + e.getMessage()).data(null).build());
        }
    }

    @PostMapping(AppConstants.SEND_OTP)
    public ResponseEntity<Map<String, Object>> sendOtp(@RequestBody Map<String, Object> body) {
        Map<String, Object> response = new HashMap<>();
        try {
            String checksum = body.get("checksum").toString();
            String decryptedJson = encryptDecrypt.decryptText(checksum);
            response = otpService.handleOtpRequest(decryptedJson);
        } catch (Exception e) {
            response.put("success", AppConstants.FAILURE);
            response.put("message", AppConstants.ERROR_PREFIX + e.getMessage());
            response.put("status", AppConstants.STATUS_ERROR);
        }
        return ResponseEntity.ok(response);
    }

    @PostMapping(AppConstants.SAVE_FORM_DATA)
    public ResponseEntity<?> saveFormData(@RequestBody Map<String, Object> requestBody) {
        try {
            String checksum = requestBody.get("checksum").toString();
            String decryptedJson = encryptDecrypt.decryptText(checksum);
            ObjectMapper mapper = new ObjectMapper();
            InstructionFormWrapperDTO wrapper = mapper.readValue(decryptedJson, InstructionFormWrapperDTO.class);
            formDataService.saveDynamicFormData(wrapper.getData());
            return ResponseEntity.ok(BaseApiResponse.builder().status(AppConstants.STATUS_OK).success(AppConstants.SUCCESS).message(AppConstants.SAVE_SUCCESS).build());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(BaseApiResponse.builder().status(AppConstants.STATUS_ERROR).success(AppConstants.FAILURE).message("Error: " + e.getMessage()).build());
        }
    }

    @PostMapping(AppConstants.DEALER_SEARCH)
    public ResponseEntity<BaseApiResponse> dealerSearch(@RequestBody Map<String, String> requestBody){
        try {
            String checksum = requestBody.get("checksum");
            String decryptedJson = encryptDecrypt.decryptText(checksum);
            ObjectMapper mapper = new ObjectMapper();
            DealerSearchRequest body = mapper.readValue(decryptedJson, DealerSearchRequest.class);
            if (body.getSearchText() == null || body.getSearchText().trim().isEmpty()) {
                throw new IllegalArgumentException(AppConstants.MISSING_DEALER_SEARCH_TEXT);
            }
            List<DealerSearchResponse> dealerSearchResponses = userService.searchDealerUnified(body.getSearchText());
            return ResponseEntity.ok(BaseApiResponse.builder().status(AppConstants.STATUS_OK).success(AppConstants.SUCCESS).message(AppConstants.SUCCESS_MESSAGE).data(dealerSearchResponses != null ? dealerSearchResponses : AppConstants.NO_DATA_FOUND).build());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(BaseApiResponse.builder().status(AppConstants.STATUS_ERROR).success(AppConstants.FAILURE).message("Error: " + e.getMessage()).data(null).build());
        }
    }
}