package com.wincentive.user_panel.response_dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class GetUserDetailsResponse {
    private PersonalDetailsResponseDto personalDetails;
    private BusinessInformationDto shopInformation;
    private UserKycDocumentsDto kycDetails;
    private RequestHistoryDto requestHistory;
}
