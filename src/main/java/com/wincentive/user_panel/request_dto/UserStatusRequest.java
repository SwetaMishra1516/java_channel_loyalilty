package com.wincentive.user_panel.request_dto;

import lombok.Data;

@Data
public class UserStatusRequest {
    private String name;
    private String from;
    private String body;
    private String type;
    private String wa_id;
    private String timestamp;

    public String extractPhoneNumber() {
        if (from != null && from.length() > 2) {
            // remove first 2 chars (country code 91)
            return from.substring(2);
        }
        return from; // fallback
    }
}
