package com.wincentive.userPanel.requestDTO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CallOtpRequest {
    private String toNumber;
    private String uniqueId;
    private String country_code;
    private String otp;
}
