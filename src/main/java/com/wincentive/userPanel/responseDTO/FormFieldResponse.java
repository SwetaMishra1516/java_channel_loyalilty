package com.wincentive.userPanel.responseDTO;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class FormFieldResponse {
    private Long autoId;
    private String label;
    private String type;
    private Integer typeId;
    private String placeHolder;
    private String options;
    private Integer status;
    private String formShowType;
    private String formSaveType;
    private String isEditable;
    private String visibilityRules;
    private String validationRules;
    private Integer sequence;
    private String fieldValue;
}
