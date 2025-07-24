package com.wincentive.userPanel.models;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import java.util.Date;

@Entity
@Table(name = "user_kyc_documents")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserKycDocuments {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "autoId")
    private Integer autoId;

    @Column(name = "userId")
    private Long userId;

    @Column(name = "aadharCardNumber")
    private String aadharCardNumber;

    @Column(name = "panCardNumber")
    private String panCardNumber;

    @Column(name = "aadharFrontImage", columnDefinition = "TEXT")
    private String aadharFrontImage;

    @Column(name = "aadharBackImage", columnDefinition = "TEXT")
    private String aadharBackImage;

    @Column(name = "panCardImage", columnDefinition = "TEXT")
    private String panCardImage;

    @CreationTimestamp
    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "createdDate", updatable = false)
    private Date createdDate;

    @UpdateTimestamp
    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "updatedDate")
    private Date updatedDate;
}
