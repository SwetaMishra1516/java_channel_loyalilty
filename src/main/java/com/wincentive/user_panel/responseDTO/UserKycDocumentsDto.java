package com.wincentive.user_panel.responseDTO;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class UserKycDocumentsDto {
    private Integer autoId;
    private Long userId;
    private String aadharCardNumber;
    private String panCardNumber;
    private String aadharFrontImage;
    private String aadharBackImage;
    private String panCardImage;
}
