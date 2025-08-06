package com.wincentive.user_panel.request_dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CommonRequest {
    private String adminCode;
    private String device;
    private String deviceId;
    private String adminID;
    private String clientId;
}
