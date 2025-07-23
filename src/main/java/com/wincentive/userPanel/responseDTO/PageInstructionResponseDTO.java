package com.wincentive.userPanel.responseDTO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PageInstructionResponseDTO {
    private String mainPageInstructions;
    private String userType;
}
