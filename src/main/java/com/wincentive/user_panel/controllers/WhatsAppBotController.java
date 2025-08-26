package com.wincentive.user_panel.controllers;

import com.wincentive.user_panel.constants.AppConstants;
import com.wincentive.user_panel.request_dto.ChecksumRequest;
import com.wincentive.user_panel.response_dto.BaseApiResponse;
import com.wincentive.user_panel.services.WhatsAppBotService;
import com.wincentive.user_panel.utilities.ResponseUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@CrossOrigin(origins = "*")
@RestController
@RequestMapping(AppConstants.BASE_API)
@RequiredArgsConstructor
public class WhatsAppBotController {

    private final WhatsAppBotService whatsAppBotService;

    @PostMapping(AppConstants.WHATSAPP_REPLY)
    public ResponseEntity<BaseApiResponse> getUserStatus(@RequestBody ChecksumRequest request) {
        try {
            whatsAppBotService.processUserStatus(request);
            return ResponseUtil.success(null, "Sent Successfully");
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseUtil.error("Decryption failed: " + e.getMessage());
        }
    }
}
