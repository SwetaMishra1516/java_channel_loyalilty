package com.wincentive.user_panel.responseDTO;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class BusinessInformationDto {
    private Integer autoId;
    private String shopName;
    private String ownershipType;
    private String addressLine1;
    private String addressLine2;
    private String pinCode;
    private String state;
    private String city;
    private String gstNumber;
    private String distributorCode;
    private String distributorName;
    private String gstCertificate;
    private String shopImage;
    private Long userId;
    private String zone;
}
