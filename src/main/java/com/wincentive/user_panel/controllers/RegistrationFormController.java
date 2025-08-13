package com.wincentive.user_panel.controllers;

import com.wincentive.user_panel.utilities.RequestDecryptor;
import com.wincentive.user_panel.constants.AppConstants;
import com.wincentive.user_panel.response_dto.*;
import com.wincentive.user_panel.request_dto.*;
import com.wincentive.user_panel.services.*;
import com.wincentive.user_panel.utilities.DynamicFormValidator;
import com.wincentive.user_panel.utilities.RequestValidator;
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
    private final OtpService otpService;
    private final FormDataService formDataService;
    private final UserService userService;
    private final FooterService footerService;
    private final PinCodeService pincodeService;
    private final DynamicFormValidator dynamicFormValidator;
    private final RequestDecryptor requestDecryptor;

    @GetMapping(AppConstants.HEALTH_CHECK)
    public String healthCheck() {
        return AppConstants.HEALTHY_MESSAGE;
    }

    @PostMapping(AppConstants.GET_INSTRUCTIONS)
    public ResponseEntity<BaseApiResponse> getInstructions(@RequestBody ChecksumRequest request) {
        try {
            InstructionPageRequest body = requestDecryptor.decryptRequest(request.getChecksum(), InstructionPageRequest.class);
            RequestValidator.validateUserType(body.getUserType());
            String instruction = pageInstructionService.getMainInstructionByUserTypeAndStatus(body.getUserType(), AppConstants.ACTIVE_STATUS);
            InstructionResponse response = new InstructionResponse(instruction != null ? instruction : AppConstants.NO_DATA_FOUND);
            return ResponseEntity.ok(BaseApiResponse.builder().status(AppConstants.STATUS_OK).success(AppConstants.SUCCESS).message(AppConstants.SUCCESS_MESSAGE).data(response).build());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(BaseApiResponse.builder().status(AppConstants.STATUS_ERROR).success(AppConstants.FAILURE).message(AppConstants.ERROR_PREFIX + e.getMessage()).data(null).build());
        }
    }

    @PostMapping(AppConstants.GET_FORM_DATA)
    public ResponseEntity<BaseApiResponse> getFormData(@RequestBody ChecksumRequest request) {
        try {
            InstructionPageRequest body = requestDecryptor.decryptRequest(request.getChecksum(), InstructionPageRequest.class);
            RequestValidator.validateUserType(body.getUserType());
            List<FormTypeResponse> data = instructionFormService.getFormTypesByUserType(body.getUserType());
            if (data.isEmpty()) {
                return ResponseEntity.ok(BaseApiResponse.builder().status(AppConstants.STATUS_OK).success(AppConstants.SUCCESS).message(AppConstants.NO_DATA).build());
            }
            return ResponseEntity.ok(BaseApiResponse.builder().status(AppConstants.STATUS_OK).success(AppConstants.SUCCESS).message(AppConstants.SUCCESS_MESSAGE).data(data).build());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(BaseApiResponse.builder().status(AppConstants.STATUS_ERROR).success(AppConstants.FAILURE).message(AppConstants.ERROR_PREFIX + e.getMessage()).data(null).build());
        }
    }

    @PostMapping(AppConstants.SEND_OTP)
    public ResponseEntity<BaseApiResponse> sendOtp(@RequestBody ChecksumRequest request) {
        try {
            OtpRequest otpRequest = requestDecryptor.decryptRequest(request.getChecksum(), OtpRequest.class);
            BaseApiResponse response = otpService.handleOtpRequest(otpRequest);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            BaseApiResponse errorResponse = BaseApiResponse.builder().status(AppConstants.STATUS_ERROR).success(AppConstants.FAILURE).message(AppConstants.ERROR_PREFIX + e.getMessage()).data(null).build();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    @PostMapping(AppConstants.SAVE_FORM_DATA)
    public ResponseEntity<BaseApiResponse> saveFormData(@RequestBody ChecksumRequest request) {
        try {
            InstructionFormWrapper wrapper = requestDecryptor.decryptRequest(request.getChecksum(), InstructionFormWrapper.class);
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
    public ResponseEntity<BaseApiResponse> dealerSearch(@RequestBody ChecksumRequest request) {
        try {
            DealerSearchRequest body = requestDecryptor.decryptRequest(request.getChecksum(), DealerSearchRequest.class);
            RequestValidator.validateNotBlank(body.getSearchText(), AppConstants.MISSING_DEALER_SEARCH_TEXT);
            List<DealerSearchResponse> dealerSearchResponses = userService.searchDealerUnified(body.getSearchText());
            boolean hasData = dealerSearchResponses != null && !dealerSearchResponses.isEmpty();
            String message = hasData ? AppConstants.SUCCESS_MESSAGE : AppConstants.NO_DEALER;
            return ResponseEntity.ok(BaseApiResponse.builder().status(AppConstants.STATUS_OK).success(AppConstants.SUCCESS).message(message).data(hasData ? dealerSearchResponses : null).build());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(BaseApiResponse.builder().status(AppConstants.STATUS_ERROR).success(AppConstants.FAILURE).message(AppConstants.ERROR_PREFIX + e.getMessage()).data(null).build());
        }
    }

    @PostMapping(AppConstants.GET_FOOTER)
    public ResponseEntity<BaseApiResponse> getFooter(@RequestBody ChecksumRequest request) {
        try {
            List<FooterSectionResponseDTO> footer = footerService.getActiveFooter();
            String message = footer.isEmpty() ? AppConstants.NO_DATA : AppConstants.FETCH_SUCCESS;
            return ResponseEntity.ok(BaseApiResponse.builder().status(AppConstants.STATUS_OK).success(AppConstants.SUCCESS).message(message).data(footer.isEmpty() ? null : footer).build());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(BaseApiResponse.builder().status(AppConstants.STATUS_ERROR).success(AppConstants.FAILURE).message(AppConstants.ERROR_PREFIX + e.getMessage()).data(null).build());
        }
    }

    @PostMapping(AppConstants.GET_PIN_CODE)
    public ResponseEntity<BaseApiResponse> getLocationFromPinCode(@RequestBody ChecksumRequest request) {
        try {
            PinCodeRequest pinCodeRequest = requestDecryptor.decryptRequest(request.getChecksum(), PinCodeRequest.class);
            return pincodeService.fetchLocationFromPin(pinCodeRequest);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(BaseApiResponse.builder().status(AppConstants.STATUS_ERROR).success(AppConstants.FAILURE).message(AppConstants.EXCEPTIONS + e.getMessage()).data(null).build());
        }
    }
}