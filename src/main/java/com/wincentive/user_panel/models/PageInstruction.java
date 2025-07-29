package com.wincentive.user_panel.models;

import lombok.*;
import jakarta.persistence.*;

@Entity
@Table(name = "page_instructions")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PageInstruction extends BaseEntity{
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long autoId;
    @Column(columnDefinition = "TEXT")
    private String mainPageInstructions;
    @Column(name = "userType")
    private String userType;
    @Column(columnDefinition = "TINYINT")
    private Integer status;
}
