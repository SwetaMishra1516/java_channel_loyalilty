package com.wincentive.userPanel.models;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "user_data")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserData {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long autoId;

    private Integer formId;

    private String firstName;

    private String middleName;

    private String lastName;

    private String email;

    @Column(length = 10)
    private String mobile;

    @Column(columnDefinition = "TINYINT")
    private Integer status;

    private String formType;

    private LocalDateTime createdAt;

    private LocalDateTime updatedDate;

    private String createdBy;

    private String updatedBy;

    private Long typeId;

    private String userType;
}
