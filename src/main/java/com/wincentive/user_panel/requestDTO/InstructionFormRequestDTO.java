package com.wincentive.user_panel.requestDTO;

import lombok.Data;
import java.util.List;

@Data
public class InstructionFormRequestDTO {
    private Long autoId;
    private String formName;
    private String type;
    private String descriptions;
    private int sequence;
    private int status;
    private String userType;
    private List<FormFieldDTO> fields;
}
