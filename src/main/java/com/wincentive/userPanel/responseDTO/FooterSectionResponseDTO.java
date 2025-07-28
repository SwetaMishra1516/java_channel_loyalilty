package com.wincentive.userPanel.responseDTO;

import com.wincentive.userPanel.requestDTO.FooterItemResponseDTO;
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
    private List<FooterItemResponseDTO> items;
}