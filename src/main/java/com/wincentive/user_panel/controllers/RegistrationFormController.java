package com.wincentive.user_panel.controllers;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.wincentive.user_panel.configurations.EncryptDecrypt;
import com.wincentive.user_panel.constants.AppConstants;
import com.wincentive.user_panel.responseDTO.FooterSectionResponseDTO;
import com.wincentive.user_panel.requestDTO.*;
import com.wincentive.user_panel.responseDTO.BaseApiResponse;
import com.wincentive.user_panel.responseDTO.DealerSearchResponse;
import com.wincentive.user_panel.responseDTO.FormTypeResponse;
import com.wincentive.user_panel.services.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@CrossOrigin(origins = "*")
@RestController
@RequestMapping(AppConstants.BASE_API)
@RequiredArgsConstructor
public class RegistrationFormController {

    private final PageInstructionService pageInstructionService;
    private final InstructionFormService instructionFormService;
    private final EncryptDecrypt encryptDecrypt;
    private final OtpService otpService;
    private final FormDataService formDataService;
    private final UserService userService;
    private final FooterService footerService;
    private final PinCodeService pincodeService;
    private final DynamicFormValidator dynamicFormValidator;

    @PostMapping(AppConstants.GET_INSTRUCTIONS)
    public ResponseEntity<BaseApiResponse> getInstructions(@RequestBody Map<String, String> requestBody) {
        try {
            String checksum = requestBody.get(AppConstants.CHECKSUM);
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
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(BaseApiResponse.builder().status(AppConstants.STATUS_ERROR).success(AppConstants.FAILURE).message(AppConstants.ERROR_PREFIX + e.getMessage()).data(null).build());
        }
    }

    @PostMapping(AppConstants.GET_FORM_DATA)
    public ResponseEntity<BaseApiResponse> getFormData(@RequestBody Map<String, String> requestBody) {
        try {
            String checksum = requestBody.get(AppConstants.CHECKSUM);
            String decryptedJson = encryptDecrypt.decryptText(checksum);
            ObjectMapper mapper = new ObjectMapper();
            InstructionPageRequest request = mapper.readValue(decryptedJson, InstructionPageRequest.class);
            if (request.getUserType() == null || request.getUserType().trim().isEmpty()) {
                throw new IllegalArgumentException(AppConstants.MISSING_USER_TYPE);
            }
            List<FormTypeResponse> data = instructionFormService.getFormTypesByUserType(request.getUserType());
            return ResponseEntity.ok(BaseApiResponse.builder().status(AppConstants.STATUS_OK).success(AppConstants.SUCCESS).message(AppConstants.SUCCESS_MESSAGE).data(data).build());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(BaseApiResponse.builder().status(AppConstants.STATUS_ERROR).success(AppConstants.FAILURE).message(AppConstants.ERROR_PREFIX + e.getMessage()).data(null).build());
        }
    }

    @PostMapping(AppConstants.SEND_OTP)
    public ResponseEntity<BaseApiResponse> sendOtp(@RequestBody Map<String, Object> body) {
        try {
            String checksum = body.get(AppConstants.CHECKSUM).toString();
            String decryptedJson = encryptDecrypt.decryptText(checksum);
            BaseApiResponse response = otpService.handleOtpRequest(decryptedJson);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            BaseApiResponse errorResponse = BaseApiResponse.builder().status(AppConstants.STATUS_ERROR).success(AppConstants.FAILURE).message(AppConstants.ERROR_PREFIX + e.getMessage()).data(null).build();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    @PostMapping(AppConstants.SAVE_FORM_DATA)
    public ResponseEntity<BaseApiResponse> saveFormData(@RequestBody Map<String, Object> requestBody) {
        try {
            String checksum = requestBody.get(AppConstants.CHECKSUM).toString();
            String decryptedJson = encryptDecrypt.decryptText(checksum);
            ObjectMapper mapper = new ObjectMapper();
            InstructionFormWrapperDTO wrapper = mapper.readValue(decryptedJson, InstructionFormWrapperDTO.class);
            List<String> validationErrors = dynamicFormValidator.validateDynamicFields(wrapper.getData());
            if (!validationErrors.isEmpty()) {
                return ResponseEntity.badRequest().body(BaseApiResponse.builder().status(AppConstants.STATUS_BAD).success(AppConstants.FAILURE).message(AppConstants.VALIDATION_FAILED).data(validationErrors).build());
            }
            formDataService.saveDynamicFormData(wrapper.getData());
            return ResponseEntity.ok(BaseApiResponse.builder().status(AppConstants.STATUS_OK).success(AppConstants.SUCCESS).message(AppConstants.SAVE_SUCCESS).build());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(BaseApiResponse.builder().status(AppConstants.STATUS_ERROR).success(AppConstants.FAILURE).message(AppConstants.ERROR_PREFIX + e.getMessage()).build());
        }
    }

    @PostMapping(AppConstants.DEALER_SEARCH)
    public ResponseEntity<BaseApiResponse> dealerSearch(@RequestBody Map<String, String> requestBody){
        try {
            String checksum = requestBody.get(AppConstants.CHECKSUM);
            String decryptedJson = encryptDecrypt.decryptText(checksum);
            ObjectMapper mapper = new ObjectMapper();
            DealerSearchRequest body = mapper.readValue(decryptedJson, DealerSearchRequest.class);
            if (body.getSearchText() == null || body.getSearchText().trim().isEmpty()) {
                throw new IllegalArgumentException(AppConstants.MISSING_DEALER_SEARCH_TEXT);
            }
            List<DealerSearchResponse> dealerSearchResponses = userService.searchDealerUnified(body.getSearchText());
            return ResponseEntity.ok(BaseApiResponse.builder().status(AppConstants.STATUS_OK).success(AppConstants.SUCCESS).message(AppConstants.SUCCESS_MESSAGE).data(dealerSearchResponses != null ? dealerSearchResponses : AppConstants.NO_DATA_FOUND).build());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(BaseApiResponse.builder().status(AppConstants.STATUS_ERROR).success(AppConstants.FAILURE).message(AppConstants.ERROR_PREFIX + e.getMessage()).data(null).build());
        }
    }

    @PostMapping(AppConstants.GET_FOOTER)
    public ResponseEntity<BaseApiResponse> getFooter(@RequestBody Map<String, String> requestBody) {
        try {
            String checksum = requestBody.get(AppConstants.CHECKSUM);
            String decryptedJson = encryptDecrypt.decryptText(checksum);
            ObjectMapper mapper = new ObjectMapper();
            InstructionPageRequest body = mapper.readValue(decryptedJson, InstructionPageRequest.class);
            if (body.getStatus() == null || body.getStatus().trim().isEmpty()) {
                throw new IllegalArgumentException(AppConstants.STATUS_MISSING);
            }
            List<FooterSectionResponseDTO> footer = footerService.getActiveFooter();
            return ResponseEntity.ok(BaseApiResponse.builder().status(AppConstants.STATUS_OK).success(AppConstants.SUCCESS).message(AppConstants.FETCH_SUCCESS).data(footer.isEmpty() ? AppConstants.NO_FOOTER : footer).build());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(BaseApiResponse.builder().status(AppConstants.STATUS_ERROR).success(AppConstants.FAILURE).message(AppConstants.ERROR_PREFIX + e.getMessage()).data(null).build());
        }
    }

    @PostMapping(AppConstants.GET_PIN_CODE)
    public ResponseEntity<BaseApiResponse> getLocationFromPinCode(@RequestBody Map<String, Object> body) {
        try {
            String checksum = body.get(AppConstants.CHECKSUM).toString();
            String decryptedJson = encryptDecrypt.decryptText(checksum);
            return pincodeService.fetchLocationFromPin(decryptedJson);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(BaseApiResponse.builder().status(AppConstants.STATUS_ERROR).success(AppConstants.FAILURE).message(AppConstants.EXCEPTIONS + e.getMessage()).data(null).build());
        }
    }

}