package com.wincentive.user_panel.models;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.Date;

@Entity
@Table(name = "user_activity_analytics")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserActivityAnalytics {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long autoId;
    @Column(nullable = false)
    private Long userId;
    @Column(length = 45)
    private String actionReason;
    @Column(length = 100)
    private String actionBy;
    @Temporal(TemporalType.TIMESTAMP)
    private Date actionDate;
    @Column(length = 100)
    private String actionName;
}