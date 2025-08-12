package com.wincentive.user_panel.controllers;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.wincentive.user_panel.configurations.EncryptDecrypt;
import com.wincentive.user_panel.constants.AppConstants;
import com.wincentive.user_panel.response_dto.*;
import com.wincentive.user_panel.request_dto.*;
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

    @GetMapping(AppConstants.HEALTH_CHECK)
    public String healthCheck() {
        return AppConstants.HEALTHY_MESSAGE;
    }

    @PostMapping(AppConstants.GET_INSTRUCTIONS)
    public ResponseEntity<BaseApiResponse> getInstructions(@RequestBody Map<String, String> requestBody) {
        try {
            String checksum = requestBody.get(AppConstants.CHECKSUM);
            String decryptedJson = encryptDecrypt.decryptText(checksum);
            ObjectMapper mapper = new ObjectMapper();
            InstructionPageRequest body = mapper.readValue(decryptedJson, InstructionPageRequest.class);
            if (body.getUserType() == null || body.getUserType().trim().isEmpty()) {
                throw new IllegalArgumentException(AppConstants.MISSING_USER_TYPE);
            }else if (!body.getUserType().trim().matches("\\d+")) {
                throw new IllegalArgumentException(AppConstants.INVALID_USER_TYPE);
            }
            int status = 1;
            String instruction = pageInstructionService.getMainInstructionByUserTypeAndStatus(body.getUserType(), status);
            InstructionResponse response = new InstructionResponse(instruction != null ? instruction : AppConstants.NO_DATA_FOUND);
            return ResponseEntity.ok(BaseApiResponse.builder().status(AppConstants.STATUS_OK).success(AppConstants.SUCCESS).message(AppConstants.SUCCESS_MESSAGE).data(response).build());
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
            }else if (!request.getUserType().trim().matches("\\d+")) {
                throw new IllegalArgumentException(AppConstants.INVALID_USER_TYPE);
            }
            List<FormTypeResponse> data = instructionFormService.getFormTypesByUserType(request.getUserType());
            if (data.isEmpty()) {
                return ResponseEntity.ok(BaseApiResponse.builder().status(AppConstants.STATUS_OK).success(AppConstants.SUCCESS).message(AppConstants.NO_DATA).build());
            }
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
            InstructionFormWrapper wrapper = mapper.readValue(decryptedJson, InstructionFormWrapper.class);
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
    public ResponseEntity<BaseApiResponse> dealerSearch(@RequestBody Map<String, String> requestBody) {
        try {
            String checksum = requestBody.get(AppConstants.CHECKSUM);
            String decryptedJson = encryptDecrypt.decryptText(checksum);
            ObjectMapper mapper = new ObjectMapper();
            DealerSearchRequest body = mapper.readValue(decryptedJson, DealerSearchRequest.class);
            if (body.getSearchText() == null || body.getSearchText().trim().isEmpty()) {
                throw new IllegalArgumentException(AppConstants.MISSING_DEALER_SEARCH_TEXT);
            }
            List<DealerSearchResponse> dealerSearchResponses = userService.searchDealerUnified(body.getSearchText());
            boolean hasData = dealerSearchResponses != null && !dealerSearchResponses.isEmpty();
            String message = hasData ? AppConstants.SUCCESS_MESSAGE : AppConstants.NO_DEALER;
            return ResponseEntity.ok(BaseApiResponse.builder().status(AppConstants.STATUS_OK).success(AppConstants.SUCCESS).message(message).data(hasData ? dealerSearchResponses : null).build());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(BaseApiResponse.builder().status(AppConstants.STATUS_ERROR).success(AppConstants.FAILURE).message(AppConstants.ERROR_PREFIX + e.getMessage()).data(null).build());
        }
    }

    @PostMapping(AppConstants.GET_FOOTER)
    public ResponseEntity<BaseApiResponse> getFooter(@RequestBody Map<String, String> requestBody) {
        try {
            List<FooterSectionResponseDTO> footer = footerService.getActiveFooter();
            if (footer == null || footer.isEmpty()) {
                return ResponseEntity.ok(BaseApiResponse.builder().status(AppConstants.STATUS_OK).success(AppConstants.SUCCESS).message(AppConstants.NO_DATA).data(null).build());
            }
            return ResponseEntity.ok(BaseApiResponse.builder().status(AppConstants.STATUS_OK).success(AppConstants.SUCCESS).message(AppConstants.FETCH_SUCCESS).data(footer).build());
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