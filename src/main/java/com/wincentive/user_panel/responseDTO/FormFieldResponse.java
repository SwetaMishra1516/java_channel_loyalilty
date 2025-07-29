package com.wincentive.user_panel.responseDTO;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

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
//    private String options;
//    private Map<String, Object> options;
private List<Map<String, Object>> options;
    private Integer status;
    private String formShowType;
    private String formSaveType;
    private String isEditable;
    private Map<String, Object> visibilityRules;
    private Map<String, Object> validationRules;
    private Integer sequence;
    private String fieldValue;
    private String saveColumnName;
}
