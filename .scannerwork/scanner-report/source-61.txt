package com.wincentive.user_panel.response_dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class FooterItemResponse {
    private String itemLabel;
    private String itemType;
    private String itemValue;
    private Integer displayOrder;
}