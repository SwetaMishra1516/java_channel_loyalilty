package com.wincentive.user_panel.request_dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class EmailOtpRequest {
    private String toNumber;
    private String message;
    private String clientId;
    private String uniqueId;
    private String countryCode;
    private String templateId;
    private String senderId;
}
