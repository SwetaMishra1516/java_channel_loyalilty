package com.wincentive.user_panel.request_dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class MailerRequest {
    private List<String> to;
    private List<String> cc;
    private List<String> bcc;
    private String message;
    private String subject;
    private String from;
}
