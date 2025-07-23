package com.wincentive.userPanel.requestDTO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserOtpRequest {
    private Long userId;
    private String mobileNumber;
    private Integer adminId;
    private Integer createdBy;
    private String description;
}
