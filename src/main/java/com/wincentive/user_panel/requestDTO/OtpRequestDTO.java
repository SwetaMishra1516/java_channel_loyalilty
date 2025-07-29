package com.wincentive.user_panel.requestDTO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class OtpRequestDTO extends CommonRequest {
    private String sendOtp;
    private String verifyOtp;
    private String call;
    private String sms;
    private String userId;
    private String mobileNumber;
    private String email;
}
