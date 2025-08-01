package com.wincentive.user_panel.models;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Entity
@Table(name = "business_information")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class BusinessInformation extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer autoId;
    private String shopName;
    private String ownershipType;
    private String addressLine1;
    private String addressLine2;
    private String pinCode;
    private String state;
    private String city;
    private String zone;
    private String gstNumber;
    private String distributorCode;
    private String distributorName;
    private String gstCertificate;
    private String shopImage;
//    private Long userId;
    // Read-only userId field (for direct access if needed)
    @Column(name = "userId", insertable = false, updatable = false)
    private Long userId;

    // Relationship with UsersData
    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "userId", referencedColumnName = "autoId", foreignKey = @ForeignKey(name = "fk_userId_for_Map_user"))
    private UsersData user;
}