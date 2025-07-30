package com.wincentive.user_panel.responseDTO;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class GetUserDetailsResponse {
    private UserDto user;
    private BusinessInformationDto businessInformation;
    private UserKycDocumentsDto userKycDocuments;
}
