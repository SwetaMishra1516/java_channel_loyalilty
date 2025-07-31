package com.wincentive.user_panel.models;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.util.Date;
import java.util.List;

@Entity
@Table(name = "users_data")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UsersData extends BaseEntity{
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long autoId;
    private String firstName;
    private String middleName;
    private String lastName;
    private String email;
    private String mobileNumber;
    private String employeeId;
    private String territory;
    @Temporal(TemporalType.DATE)
    private Date dateOfJoining;
    @Column(name = "distributorCodes", columnDefinition = "json")
    private String distributorCodes;
    @Column(name = "profilePicture", columnDefinition = "TEXT")
    private String profilePicture;
    private Integer status;
    private Byte userType;
    private Byte kycStatus;
    private Boolean isProfileUploaded;
    private Boolean registerSource;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "registerBy", referencedColumnName = "autoId", foreignKey = @ForeignKey(name = "fk_registered_by"))
    private UsersData registeredBy;
    private Boolean isWhatApp;
    private String rejectReason;
    @Temporal(TemporalType.TIMESTAMP)
    private Date approvedDate;
    private String approvedBy;
    @Temporal(TemporalType.TIMESTAMP)
    private Date rejectionDate;
    private String rejectedBy;
// change
//    @OneToMany(mappedBy = "user", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
//    private List<BusinessInformation> businessInformationList;

//    @OneToMany(mappedBy = "user", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
//    private List<BusinessInformation> businessInformationList;
//

}