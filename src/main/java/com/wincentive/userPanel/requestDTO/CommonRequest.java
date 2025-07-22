package com.wincentive.userPanel.requestDTO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@AllArgsConstructor
@Data
public class CommonRequest {
    private String adminCode;
    private String device;
    private String deviceId;
    private String adminID;
    private String clientId;
    private String userType;
}
