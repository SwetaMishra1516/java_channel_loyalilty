package com.wincentive.user_panel.response_dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class BaseApiResponseAdminPanel {
    private String status;
    private int success;
    private String message;
    private Integer pending;
    private Integer approved;
    private Integer rejected;
    private Integer blocked;
    private Integer totalData;
    private Integer totalPage;
    private List<UserDTO> data;
}