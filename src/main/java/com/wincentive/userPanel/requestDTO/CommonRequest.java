package com.wincentive.userPanel.requestDTO;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CommonRequest {
    private String adminCode;
    private String device;
    private String deviceId;
    private String adminID;
    private String clientId;
}
