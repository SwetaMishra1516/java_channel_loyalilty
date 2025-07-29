package com.wincentive.user_panel.models;

import lombok.*;
import jakarta.persistence.*;

@Entity
@Table(name = "dynamic_form_values")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DynamicFormValue extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long autoId;
    @Column(columnDefinition = "TEXT")
    private String fieldValues;
    private Integer formTypeId;
    private Integer formFieldId;
    private Integer userId;
}
