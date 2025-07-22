package com.wincentive.userPanel.models;

import lombok.*;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "page_instructions")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PageInstruction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long autoId;

    @Column(columnDefinition = "TEXT")
    private String mainPageInstructions;

    @Column(name = "userType")
    private String userType;

    @Column(columnDefinition = "TINYINT")
    private Integer status;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    private String createdBy;

    private String updatedBy;
}
