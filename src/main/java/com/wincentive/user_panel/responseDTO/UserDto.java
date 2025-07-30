package com.wincentive.user_panel.responseDTO;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class UserDto {
    private Long autoId;
    private String firstName;
    private String middleName;
    private String lastName;
    private String email;
    private String mobileNumber;
    private Integer status;
}
