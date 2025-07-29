package com.wincentive.user_panel.models;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "footer_items")
@Data
public class FooterItem extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "autoId")
    private Long autoId;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sectionId", referencedColumnName = "autoId")
    private FooterSection section;
    @Column(name = "itemLabel", length = 255)
    private String itemLabel;
    @Column(name = "itemType", columnDefinition = "ENUM('link', 'text', 'image', 'icon', 'email', 'phone')")
    private String itemType;
    @Column(name = "itemValue", columnDefinition = "TEXT")
    private String itemValue;
    @Column(name = "displayOrder")
    private Integer displayOrder;
    @Column(name = "status", columnDefinition = "TINYINT COMMENT '0: Inactive, 1: active'")
    private Integer status;
}
