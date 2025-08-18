package com.wincentive.user_panel.request_dto;

import lombok.Data;
import java.util.List;

@Data
public class InstructionFormRequest {
    private Long autoId;
    private String formName;
    private String type;
    private String descriptions;
    private int sequence;
    private int status;
    private String userType;
    private Integer isWhatApp;
    private List<FormFieldRequest> fields;
}
