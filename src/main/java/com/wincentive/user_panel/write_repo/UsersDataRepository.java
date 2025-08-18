package com.wincentive.user_panel.write_repo;

import com.wincentive.user_panel.models.UsersData;
import com.wincentive.user_panel.response_dto.DealerSearchResponse;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Repository
public interface UsersDataRepository extends JpaRepository<UsersData, Long> {
    @Query(value = "SELECT b.distributorCode AS distributorCode, " +
            "u.mobileNumber AS mobileNumber, " +
            "b.shopName AS shopName, " +
            "CONCAT(COALESCE(u.firstName, ''), ' ', COALESCE(u.middleName, ''), ' ', COALESCE(u.lastName, '')) AS distributorName " +
            "FROM users_data u " +
            "JOIN business_information b ON b.userId = u.autoId " +
            "WHERE u.userType = 2 AND (" +
            "b.distributorCode LIKE %:query% " +
            "OR u.firstName LIKE %:query% " +
            "OR u.mobileNumber LIKE %:query% " +
            "OR b.addressLine1 LIKE %:query% " +
            "OR b.shopName LIKE %:query% " +
            "OR b.distributorName LIKE %:query%)",
            nativeQuery = true)
    List<DealerSearchResponse> searchDealers(@Param("query") String query);

    Optional<UsersData> findByMobileNumber(String mobileNumber);

    @Query(value = """
        SELECT u.*, b.*, k.* 
        FROM users_data u
        LEFT JOIN business_information b 
            ON u.autoId = b.userId
        LEFT JOIN user_kyc_documents k 
            ON u.autoId = k.userId
        WHERE u.mobileNumber = :mobileNumber
    """, nativeQuery = true)
    Map<String, Object> findFullUserDataByMobile(@Param("mobileNumber") String mobileNumber);

    @Query("SELECT u FROM UsersData u WHERE " +
            "(:firstName IS NULL OR u.firstName = :firstName) AND " +
            "(:middleName IS NULL OR u.middleName = :middleName) AND " +
            "(:lastName IS NULL OR u.lastName = :lastName)")
    Optional<UsersData> findByName(@Param("firstName") String firstName,
                                   @Param("middleName") String middleName,
                                   @Param("lastName") String lastName);

}