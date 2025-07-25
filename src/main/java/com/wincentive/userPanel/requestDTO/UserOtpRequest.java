package com.wincentive.userPanel.requestDTO;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

@JsonIgnoreProperties(ignoreUnknown = true)
@Data
public class UserOtpRequest {
    private String mobileNumber;
    private String email;
    private String adminId;
    private String clientId;
    private String userId;
    private String adminCode;
    private String device;
    private String deviceId;
}