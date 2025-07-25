package com.wincentive.userPanel.models;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import java.sql.Timestamp;
import java.util.Date;

@Entity
@Table(name = "users_data")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UsersData {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "autoId")
    private Long autoId;

    @Column(name = "firstName")
    private String firstName;

    @Column(name = "middleName")
    private String middleName;

    @Column(name = "lastName")
    private String lastName;

    @Column(name = "email")
    private String email;

    @Column(name = "mobileNumber")
    private String mobileNumber;

    @Column(name = "employeeId")
    private String employeeId;

    @Column(name = "territory")
    private String territory;

    @Column(name = "dateOfJoining")
    @Temporal(TemporalType.DATE)
    private Date dateOfJoining;

    @Column(name = "distributorCodes", columnDefinition = "json")
    private String distributorCodes;

    @Column(name = "profilePicture", columnDefinition = "TEXT")
    private String profilePicture;

    @Column(name = "status")
    private Byte status;

    @Column(name = "userType")
    private Byte userType;

    @Column(name = "kycStatus")
    private Byte kycStatus;

    @Column(name = "isProfileUploaded")
    private Boolean isProfileUploaded;

    @Column(name = "registerSource")
    private Boolean registerSource;

    @Column(name = "registerBy")
    private Long registerBy;

    @Column(name = "isWhatApp")
    private Boolean isWhatApp;

    @CreationTimestamp
    @Column(name = "createdAt", updatable = false)
    private Timestamp createdAt;

    @UpdateTimestamp
    @Column(name = "updatedAt")
    private Timestamp updatedAt;
}
