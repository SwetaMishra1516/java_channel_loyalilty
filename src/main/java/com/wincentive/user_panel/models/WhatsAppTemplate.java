package com.wincentive.user_panel.models;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "whatsApp_templates")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class WhatsAppTemplate {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "autoId")
    private Long autoId;

    @Column(name = "templatesName", length = 100)
    private String templatesName;

    @Column(name = "intraktRegisteredTemplate", length = 100)
    private String intraktRegisteredTemplate;

    @Column(name = "templateMessage", columnDefinition = "json")
    private String templateMessage;

    @Column(name = "templateFormat", length = 20)
    private String templateFormat;

    @Column(name = "whatsAppTextsKeys", length = 100)
    private String whatsAppTextsKeys;

    @Column(name = "dynamicVariablesForTemplate", length = 10)
    private String dynamicVariablesForTemplate;

    @Column(name = "templateCategory", length = 100)
    private String templateCategory;

    @Column(name = "status")
    private Boolean status;
}