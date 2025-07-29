package com.wincentive.user_panel.models;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.util.List;

@Entity
@Table(name = "footer_sections")
@Getter
@Setter
public class FooterSection extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "autoId")
    private Long autoId;
    @Column(name = "sectionName", length = 100)
    private String sectionName;
    @Column(name = "displayOrder")
    private Integer displayOrder;
    @Column(name = "status", columnDefinition = "TINYINT COMMENT '0: Inactive, 1: active'")
    private Integer status;
    @OneToMany(mappedBy = "section", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<FooterItem> items;

}