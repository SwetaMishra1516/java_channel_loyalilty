package com.wincentive.userPanel.models;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "user_otp")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserOtp {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long autoId;

    private Long userId;

    private Integer adminId;

    private Integer otp;

    @Column(columnDefinition = "TINYINT")
    private Integer status;

    private LocalDateTime createdDate;

    private Integer createdBy;

    private String description;

    private LocalDateTime expiryDate;

    @Column(columnDefinition = "TINYINT")
    private Integer resend;

    private String mobileNumber;
}
