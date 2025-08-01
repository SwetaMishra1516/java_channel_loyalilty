package com.wincentive.user_panel.requestDTO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class GetUserDetailsRequest extends CommonRequest{
    private Long uniqueId;
    private Integer userId;
}
