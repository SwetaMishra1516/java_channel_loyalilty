package com.wincentive.userPanel.models;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import java.util.Date;

@Entity
@Table(name = "business_information")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class BusinessInformation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "autoId")
    private Integer autoId;

    @Column(name = "shopName")
    private String shopName;

    @Column(name = "ownershipType")
    private String ownershipType;

    @Column(name = "addressLine1")
    private String addressLine1;

    @Column(name = "addressLine2")
    private String addressLine2;

    @Column(name = "pincode")
    private String pincode;

    @Column(name = "state")
    private String state;

    @Column(name = "city")
    private String city;

    @Column(name = "Zone")
    private String Zone;

    @Column(name = "distributorCode")
    private String distributorCode;

    @Column(name = "distributorName")
    private String distributorName;

    @Column(name = "gstNumber")
    private String gstNumber;

    @Column(name = "gstCertificate")
    private String gstCertificate;

    @Column(name = "shopImage")
    private String shopImage;

    @Column(name = "userId")
    private Long userId;

    @CreationTimestamp
    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "createdDate", updatable = false)
    private Date createdDate;

    @UpdateTimestamp
    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "updatedDate")
    private Date updatedDate;
}