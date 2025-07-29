package com.wincentive.user_panel.requestDTO;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;
import java.util.Map;

@JsonIgnoreProperties(ignoreUnknown = true)
@Data
public class FormFieldDTO {
    private Long autoId;
    private String label;
    private String type;
    private Long typeId;
    private String placeHolder;
    private String options;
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
