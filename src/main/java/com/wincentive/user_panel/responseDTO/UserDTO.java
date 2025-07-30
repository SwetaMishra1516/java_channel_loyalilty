package com.wincentive.user_panel.responseDTO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.Date;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserDTO {
    private String firstName;
    private String lastName;
    private String mobileNumber;
    private Long uniqueId;
    private Date registrationDate;
    private String shopName;
    private String state;
    private String ownershipType;
    private String distributorCode;
}
