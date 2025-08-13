package com.wincentive.user_panel.models;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "dynamic_form_fields")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DynamicFormField extends BaseEntity{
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
    @Column(columnDefinition = "TEXT")
    private String validationRules;
    @Column(columnDefinition = "TEXT")
    private String visibilityRules;
    private Integer typeId;
    private Integer sequence;
    private String formShowType;
    private String formSaveType;
    private String saveColumnName;
    @Column(columnDefinition = "TEXT")
    private String fieldValue;
    private String isEditable;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "typeId", referencedColumnName = "autoId", insertable = false, updatable = false)
    private DynamicFormType formType;
}
