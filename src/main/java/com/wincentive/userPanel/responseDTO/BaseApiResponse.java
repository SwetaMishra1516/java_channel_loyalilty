package com.wincentive.userPanel.responseDTO;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BaseApiResponse {
    private String status;
    private int success;
    private String message;
    private Object data;
}
