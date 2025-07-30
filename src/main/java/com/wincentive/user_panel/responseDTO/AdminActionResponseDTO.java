package com.wincentive.user_panel.responseDTO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AdminActionResponseDTO {
    private Integer status;
    private Integer totalCount;
    private List<UserDTO> data;
}
