package com.wincentive.user_panel.models;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "dynamic_var_for_whatsApp_templates")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DynamicVarForWhatsAppTemplates {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "autoId")
    private Long autoId;

    @Column(name = "templateId", nullable = false)
    private Long templateId;

    @Column(name = "varIndex")
    private Integer varIndex;

    @Column(name = "varName", length = 20)
    private String varName;

    // New field: component type (body, header, button, footer)
    @Column(name = "componentType", length = 50, nullable = false)
    private String componentType = "body";

    // New field: parameter type (text, payload, url, image, etc.)
    @Column(name = "paramType", length = 50, nullable = false)
    private String paramType = "text";
}