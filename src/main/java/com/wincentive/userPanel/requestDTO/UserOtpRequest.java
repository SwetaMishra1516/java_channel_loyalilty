package com.wincentive.userPanel.requestDTO;

import lombok.Data;

@Data
public class UserOtpRequest {
    private int sendOtp;
    private int call;
    private int sms;
    private int userId;
    private String mobileNumber;
    private int adminId;
    private String adminCode;
    private String device;
    private String deviceId;
    private String clientId;
}
