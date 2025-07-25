package com.wincentive.userPanel.requestDTO;

import lombok.Data;
import java.util.List;

@Data
public class InstructionFormWrapperDTO {
    private List<InstructionFormRequestDTO> data;
    private String adminCode;
    private String device;
    private String deviceId;
    private String adminID;
    private String clientId;
}
