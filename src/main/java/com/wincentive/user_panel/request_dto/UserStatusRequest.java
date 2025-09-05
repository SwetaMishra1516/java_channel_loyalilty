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

//    public String extractPhoneNumber() {
//        if (from != null && from.length() > 2) {
//            // remove first 2 chars (country code 91)
//            return from.substring(2);
//        }
//        return from; // fallback
//    }

    public String extractPhoneNumber() {
        if (from != null) {
            if (from.length() > 10) {
                // assume country code present, remove first 2 chars
                return from.substring(2);
            } else if (from.length() == 10) {
                // already a valid 10-digit number
                return from;
            }
        }
        return from; // fallback
    }

}
