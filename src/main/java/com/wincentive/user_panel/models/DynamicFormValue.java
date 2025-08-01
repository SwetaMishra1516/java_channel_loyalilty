package com.wincentive.user_panel.models;

import com.fasterxml.jackson.annotation.JsonIgnore;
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
    private Long formTypeId;
    private Long formFieldId;
    @Column(name = "userId", insertable = false, updatable = false)
    private Long userId;
    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "userId", referencedColumnName = "autoId", foreignKey = @ForeignKey(name = "fk_userId_for_Map_user"))
    private UsersData user;
}
