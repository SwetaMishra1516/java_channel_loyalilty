package com.wincentive.user_panel.response_dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class FormTypeResponse {
    private Long autoId;
    private String formName;
    private String type;
    private String descriptions;
    private Integer sequence;
    private Integer status;
    private String userType;
    private List<FormFieldResponse> fields;
}
