package com.wincentive.user_panel.response_dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class PersonalDetailsResponseDto {
    private String firstName;
    private String middleName;
    private String lastName;
    private String email;
    private String mobileNumber;
    private String profilePicture;
    private Integer status;
}
