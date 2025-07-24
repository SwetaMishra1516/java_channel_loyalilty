package com.wincentive.userPanel.requestDTO;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;
//
//@Data
//public class UserOtpRequest {
////    private int sendOtp;
////    private int call;
////    private int sms;
////    private int userId;
////    private String mobileNumber;
////    private int adminId;
////    private String adminCode;
////    private String device;
////    private String deviceId;
////    private String clientId;
////    private String email;
//
//    private String mobileNumber;
//    private String email;
//    private String adminId;
//    private String clientId;
//    private String userId;
//    private String adminCode;
//    private String device;
//    private String deviceId;
//}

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