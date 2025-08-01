package com.wincentive.user_panel.models;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Entity
@Table(name = "user_kyc_documents")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserKycDocuments extends BaseEntity{
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer autoId;
//    private Long userId;
    private String aadharCardNumber;
    private String panCardNumber;
    @Column(name = "aadharFrontImage", columnDefinition = "TEXT")
    private String aadharFrontImage;
    @Column(name = "aadharBackImage", columnDefinition = "TEXT")
    private String aadharBackImage;
    @Column(name = "panCardImage", columnDefinition = "TEXT")
    private String panCardImage;
    @Column(name = "userId", insertable = false, updatable = false)
    private Long userId;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "userId", referencedColumnName = "autoId", foreignKey = @ForeignKey(name = "fk_userId_for_table_relation"))
    private UsersData user;
}
