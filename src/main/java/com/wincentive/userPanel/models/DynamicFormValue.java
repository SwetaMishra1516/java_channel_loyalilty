package com.wincentive.userPanel.models;

import lombok.*;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "dynamic_form_values")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DynamicFormValue {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long autoId;

    @Column(columnDefinition = "TEXT")
    private String fieldValues;

    private LocalDateTime createdAt;
    private LocalDateTime updatedDate;

    @Column(length = 100)
    private String createdBy;

    @Column(length = 100)
    private String updatedBy;

    private Integer formTypeId;
    private Integer formFieldId;
    private Integer userId;

}
