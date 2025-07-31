package com.wincentive.user_panel.responseDTO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

//@Data
//@AllArgsConstructor
//@NoArgsConstructor
//public class DealerSearchResponse {
//    private String distributorCode;
//    private String mobileNumber;
//    private String shopName;
//}

public interface DealerSearchResponse {
    String getDistributorCode();
    String getMobileNumber();
    String getShopName();
}
