package com.wincentive.user_panel.request_dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class OtpRequest extends CommonRequest {
    private String userType;
    private String sendOtp;
    private String verifyOtp;
    private String call;
    private String mobileNumber;
}
