package com.wincentive.userPanel.requestDTO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CallOtpRequest {
    private String mobileNumber;
    private String uniqueId;
    private String countryCode;
    private String otp;
}
