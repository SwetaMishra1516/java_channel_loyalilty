package com.wincentive.userPanel.requestDTO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class InstructionPageRequest {
    private String userType;
    private String status;
    private String adminCode;
    private String device;
    private String deviceId;
    private String adminID;
    private String clientId;
}

