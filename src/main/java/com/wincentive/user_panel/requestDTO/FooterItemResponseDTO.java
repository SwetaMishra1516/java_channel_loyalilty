package com.wincentive.user_panel.requestDTO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class FooterItemResponseDTO{
    private String itemLabel;
    private String itemType;
    private String itemValue;
    private Integer displayOrder;
}