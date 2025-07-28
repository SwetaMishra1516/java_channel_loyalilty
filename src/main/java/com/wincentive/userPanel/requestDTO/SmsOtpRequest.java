package com.wincentive.userPanel.requestDTO;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SmsOtpRequest {
    private String toNumber;
    private String message;
    private String clientid;
    private String uniqueId;
    private String country_code;
    private String templateId;
    private String senderId;
    private String type;
}
