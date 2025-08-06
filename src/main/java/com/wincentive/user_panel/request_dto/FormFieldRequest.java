package com.wincentive.user_panel.request_dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;
import java.util.List;
import java.util.Map;

@JsonIgnoreProperties(ignoreUnknown = true)
@Data
public class FormFieldRequest {
    private Long autoId;
    private String label;
    private String type;
    private Long typeId;
    private String placeHolder;
    private List<OptionRequest> options;
    private int status;
    private String formShowType;
    private String formSaveType;
    private String isEditable;
    private Map<String, Object> visibilityRules;
    private Map<String, Object> validationRules;
    private int sequence;
    private Object fieldValue;
    private String heading;
    private Boolean isEdit;
    private String saveColumnName;
}
