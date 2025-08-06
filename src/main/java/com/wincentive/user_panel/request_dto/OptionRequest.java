package com.wincentive.user_panel.request_dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

@JsonIgnoreProperties(ignoreUnknown = true)
@Data
public class OptionRequest {
    private String key;
    private String value;
}