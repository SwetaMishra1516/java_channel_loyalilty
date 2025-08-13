package com.wincentive.user_panel.models;

import jakarta.persistence.*;
import lombok.*;
import java.util.List;

@Entity
@Table(name = "dynamic_form_type")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DynamicFormType extends BaseEntity{
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long autoId;
    private String type;
    @Column(length = 100, nullable = false)
    private String formName;
    private Integer sequence;
    private Integer status;
    @Column(columnDefinition = "TEXT")
    private String descriptions;
    @Column(length = 50)
    private String userType;
    @OneToMany(mappedBy = "formType", fetch = FetchType.LAZY)
    private List<DynamicFormField> fields;
}
