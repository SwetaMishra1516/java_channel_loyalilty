package com.wincentive.user_panel.response_dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class DealerSearchResponse {
    private String distributorCode;
    private String mobileNumber;
    private String shopName;
    private String distributorName;
}
