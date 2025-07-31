package com.wincentive.user_panel.requestDTO;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

@JsonIgnoreProperties(ignoreUnknown = true)
@Data
public class OptionDTO {
    private String key;
    private String value;
}