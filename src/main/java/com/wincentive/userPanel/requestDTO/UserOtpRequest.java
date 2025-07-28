package com.wincentive.userPanel.requestDTO;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class UserOtpRequest  extends CommonRequest {
    private String mobileNumber;
    private String email;
    private String userId;
}
