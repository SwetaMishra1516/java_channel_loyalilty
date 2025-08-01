package com.wincentive.user_panel.responseDTO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class FooterSectionResponseDTO {
    private String sectionName;
    private Integer displayOrder;
    private List<FooterItemResponse> items;
}