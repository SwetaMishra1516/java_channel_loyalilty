package com.wincentive.userPanel.models;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "dynamic_form_fields")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DynamicFormField {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long autoId;

    private String label;
    private String type;
    @Column(columnDefinition = "TEXT")
    private String placeHolder;

    @Column(columnDefinition = "TEXT")
    private String options;

    private Integer status;

    private LocalDateTime createdAt;
    private String createdBy;

    private LocalDateTime updatedDate;
    private String updatedBy;

    @Column(columnDefinition = "TEXT")
    private String validationRules;

    @Column(columnDefinition = "TEXT")
    private String visibilityRules;

    private Integer typeId;
    private Integer sequence;

    private String formShowType;
    private String formSaveType;

    @Column(columnDefinition = "TEXT")
    private String fieldValue;
    private String isEditable;
}
