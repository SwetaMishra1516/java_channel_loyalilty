package com.wincentive.user_panel.requestDTO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UpdateUserStatusRequest extends CommonRequest{
    private List<Long> uniqueIds;
    private Integer status;
    private Integer sendOtp;
    private String verifyOtp;
    private String mobileNumber;
    private String rejectReason;
    private String adminCode;
    private String device;
    private String deviceId;
    private String adminID;
    private String clientId;
}
