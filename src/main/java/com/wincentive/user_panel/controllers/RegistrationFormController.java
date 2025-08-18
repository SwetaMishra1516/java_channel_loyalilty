package com.wincentive.user_panel.controllers;

import com.wincentive.user_panel.utilities.*;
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
    private final OtpService otpService;
    private final FormDataService formDataService;
    private final UserService userService;
    private final FooterService footerService;
    private final PinCodeService pincodeService;
    private final DynamicFormValidator dynamicFormValidator;
    private final RequestUtil requestUtil;

    @GetMapping(AppConstants.HEALTH_CHECK)
    public String healthCheck() {
        return AppConstants.HEALTHY_MESSAGE;
    }

    // ==================== GET INSTRUCTIONS ====================
    @PostMapping(AppConstants.GET_INSTRUCTIONS)
    public ResponseEntity<BaseApiResponse> getInstructions(@RequestBody ChecksumRequest request) {
        try {
            InstructionPageRequest body = requestUtil.decrypt(request, InstructionPageRequest.class);
            RequestValidator.validateUserType(body.getUserType());
            String instruction = pageInstructionService.getMainInstructionByUserTypeAndStatus(body.getUserType(), AppConstants.ACTIVE_STATUS);
            return ResponseUtil.success(new InstructionResponse(instruction != null ? instruction : AppConstants.NO_DATA_FOUND), AppConstants.SUCCESS_MESSAGE);
        } catch (Exception e) {
            return ResponseUtil.error(e.getMessage());
        }
    }

    // ==================== GET FORM DATA ====================
    @PostMapping(AppConstants.GET_FORM_DATA)
    public ResponseEntity<BaseApiResponse> getFormData(@RequestBody ChecksumRequest request) {
        try {
            InstructionPageRequest body = requestUtil.decrypt(request, InstructionPageRequest.class);
            RequestValidator.validateUserType(body.getUserType());
            List<FormTypeResponse> data = instructionFormService.getFormTypesByUserType(body.getUserType());
            if (data.isEmpty()) {
                return ResponseUtil.success(AppConstants.NO_DATA);
            }
            return ResponseUtil.success(data, AppConstants.SUCCESS_MESSAGE);
        } catch (Exception e) {
            return ResponseUtil.error(e.getMessage());
        }
    }

    // ==================== SEND OTP ====================
    @PostMapping(AppConstants.SEND_OTP)
    public ResponseEntity<BaseApiResponse> sendOtp(@RequestBody ChecksumRequest request) {
        try {
            OtpRequest otpRequest = requestUtil.decrypt(request, OtpRequest.class);
            return ResponseEntity.ok(otpService.handleOtpRequest(otpRequest));
        } catch (Exception e) {
            return ResponseUtil.error(e.getMessage());
        }
    }

    // ==================== SAVE FORM DATA ====================
    @PostMapping(AppConstants.SAVE_FORM_DATA)
    public ResponseEntity<BaseApiResponse> saveFormData(@RequestBody ChecksumRequest request) {
        try {
            InstructionFormWrapper wrapper = requestUtil.decrypt(request, InstructionFormWrapper.class);
            List<String> errors = dynamicFormValidator.validateDynamicFields(wrapper.getData());
            if (!errors.isEmpty()) {
                return ResponseUtil.badRequest(errors, AppConstants.VALIDATION_FAILED);
            }
            formDataService.saveDynamicFormData(wrapper.getData());
            return ResponseUtil.success(AppConstants.SAVE_SUCCESS);
        } catch (Exception e) {
            return ResponseUtil.error(e.getMessage());
        }
    }

    // ==================== DEALER SEARCH ====================
    @PostMapping(AppConstants.DEALER_SEARCH)
    public ResponseEntity<BaseApiResponse> dealerSearch(@RequestBody ChecksumRequest request) {
        try {
            DealerSearchRequest body = requestUtil.decrypt(request, DealerSearchRequest.class);
            RequestValidator.validateNotBlank(body.getSearchText(), AppConstants.MISSING_DEALER_SEARCH_TEXT);
            List<DealerSearchResponse> dealers = userService.searchDealerUnified(body.getSearchText());
            boolean hasData = dealers != null && !dealers.isEmpty();
            return ResponseUtil.success(hasData ? dealers : null, hasData ? AppConstants.SUCCESS_MESSAGE : AppConstants.NO_DEALER);
        } catch (Exception e) {
            return ResponseUtil.error(e.getMessage());
        }
    }

    // ==================== GET FOOTER ====================
    @PostMapping(AppConstants.GET_FOOTER)
    public ResponseEntity<BaseApiResponse> getFooter(@RequestBody ChecksumRequest request) {
        try {
            List<FooterSectionResponseDTO> footer = footerService.getActiveFooter();
            return ResponseUtil.success(footer.isEmpty() ? null : footer, footer.isEmpty() ? AppConstants.NO_DATA : AppConstants.FETCH_SUCCESS);
        } catch (Exception e) {
            return ResponseUtil.error(e.getMessage());
        }
    }

    // ==================== GET LOCATION FROM PIN CODE ====================
    @PostMapping(AppConstants.GET_PIN_CODE)
    public ResponseEntity<BaseApiResponse> getLocationFromPinCode(@RequestBody ChecksumRequest request) {
        try {
            PinCodeRequest pinCodeRequest = requestUtil.decrypt(request, PinCodeRequest.class);
            return pincodeService.fetchLocationFromPin(pinCodeRequest);
        } catch (Exception e) {
            return ResponseUtil.error(e.getMessage());
        }
    }
}