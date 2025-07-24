package com.wincentive.userPanel.requestDTO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TextOtpRequest {
    private String toNumber;
    private String message;
    private String clientId;
    private String uniqueId;
    private String countryCode;
    private String templateId;
    private String senderId;

    // Getters and Setters
}
