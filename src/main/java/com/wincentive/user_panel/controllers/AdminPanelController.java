package com.wincentive.user_panel.controllers;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.wincentive.user_panel.configurations.EncryptDecrypt;
import com.wincentive.user_panel.constants.AppConstants;
import com.wincentive.user_panel.request_dto.UpdateUserStatusRequest;
import com.wincentive.user_panel.response_dto.BaseApiResponse;
import com.wincentive.user_panel.response_dto.BaseApiResponseAdminPanel;
import com.wincentive.user_panel.services.AdminActionService;
import com.wincentive.user_panel.services.UserDetailsService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@CrossOrigin(origins = "*")
@RestController
@RequestMapping(AppConstants.BASE_API)
@RequiredArgsConstructor
public class AdminPanelController {

    private final EncryptDecrypt encryptDecrypt;
    private final AdminActionService adminActionService;
    private final UserDetailsService userDetailsService;

    @PostMapping(AppConstants.HANDLE_ADMIN_ACTIONS)
    public ResponseEntity<BaseApiResponseAdminPanel> handlingAdminAction(@RequestBody Map<String, Object> body) {
        try {
            String checksum = body.get(AppConstants.CHECKSUM).toString();
            String decryptedJson = encryptDecrypt.decryptText(checksum);
            return adminActionService.handleAdminAction(decryptedJson);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(BaseApiResponseAdminPanel.builder().status(AppConstants.STATUS_ERROR).success(AppConstants.FAILURE).message(AppConstants.EXCEPTIONS + e.getMessage()).data(null).build());
        }
    }

    @PostMapping(AppConstants.GET_USER_DETAILS)
    public ResponseEntity<BaseApiResponse> getUserDetails(@RequestBody Map<String, Object> body) {
        try {
            String checksum = body.get(AppConstants.CHECKSUM).toString();
            String decryptedJson = encryptDecrypt.decryptText(checksum);
            return userDetailsService.getUserDetails(decryptedJson);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(BaseApiResponse.builder().status(AppConstants.STATUS_ERROR).success(AppConstants.FAILURE).message(AppConstants.EXCEPTIONS+ e.getMessage()).data(null).build());
        }
    }

    @PostMapping(AppConstants.UPDATE_USER_DETAILS)
    public ResponseEntity<BaseApiResponse> updateUserStatus(@RequestBody Map<String, Object> body) {
        try {
            String checksum = body.get(AppConstants.CHECKSUM).toString();
            String decryptedJson = encryptDecrypt.decryptText(checksum);
            ObjectMapper mapper = new ObjectMapper();
            UpdateUserStatusRequest request = mapper.readValue(decryptedJson, UpdateUserStatusRequest.class);
            return userDetailsService.updateUserStatus(request);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(new BaseApiResponse(AppConstants.STATUS_ERROR, AppConstants.FAILURE, AppConstants.WENT_WRONG, null));
        }
    }
}
