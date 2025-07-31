package com.wincentive.user_panel.models;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "user_otp")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserOtp extends BaseEntity{
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long autoId;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "userId", referencedColumnName = "autoId", foreignKey = @ForeignKey(name = "fk_userId"))
    private UsersData userId;
    private Integer adminId;
    private Integer otp;
    @Column(columnDefinition = "TINYINT")
    private Integer status;
    private String description;
    private LocalDateTime expiryDate;
    @Column(columnDefinition = "TINYINT")
    private Integer resend;
    private String mobileNumber;
}