package com.wincentive.user_panel.requestDTO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AdminActionRequest extends CommonRequest {
    private Integer userType;
    private String fromDate;
    private String toDate;
    private String search;
    private Integer userStatus;
    private Integer size;
    private Integer pageValue;
}
