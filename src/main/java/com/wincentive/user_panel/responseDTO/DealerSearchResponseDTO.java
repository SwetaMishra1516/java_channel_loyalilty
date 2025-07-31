package com.wincentive.user_panel.responseDTO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DealerSearchResponseDTO {
    private String distributorCode;
    private String mobileNumber;
    private String shopName;
}
