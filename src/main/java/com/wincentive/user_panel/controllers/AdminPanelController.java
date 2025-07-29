package com.wincentive.user_panel.controllers;

import com.wincentive.user_panel.configurations.EncryptDecrypt;
import com.wincentive.user_panel.constants.AppConstants;
import com.wincentive.user_panel.responseDTO.BaseApiResponse;
import com.wincentive.user_panel.services.AdminActionService;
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

    @PostMapping("/handlingAdminAction")
    public ResponseEntity<BaseApiResponse> handlingAdminAction(@RequestBody Map<String, Object> body) {
        try {
            String checksum = body.get(AppConstants.CHECKSUM).toString();
            String decryptedJson = encryptDecrypt.decryptText(checksum);
            return adminActionService.handleAdminAction(decryptedJson);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(BaseApiResponse.builder()
                    .status(AppConstants.STATUS_ERROR)
                    .success(AppConstants.FAILURE)
                    .message("Exception: " + e.getMessage())
                    .data(null)
                    .build());
        }
    }

}
