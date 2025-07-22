package com.wincentive.userPanel.models;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "user_login_analytic")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserLoginAnalytic {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long autoId;

    private String clientId;

    private Integer adminId;

    private String browser;

    private String version;

    private String platform;

    private String device;

    private String ip;

    private LocalDateTime loginDate;

    private LocalDateTime activityDate;

    private LocalDateTime logoutDate;

    @Column(columnDefinition = "TINYINT")
    private Integer logStatus;

    private String loginToken;

    private String encKey;

    @Lob
    private byte[] ipDetails;

    @Lob
    private String jwtToken;

    private Long userId;
}
