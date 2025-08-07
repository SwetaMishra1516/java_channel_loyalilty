package com.wincentive.user_panel.write_repo;

import com.wincentive.user_panel.models.UsersData;
import com.wincentive.user_panel.response_dto.DealerSearchResponse;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface UsersDataRepository extends JpaRepository<UsersData, Long> {
//    @Query(value = "SELECT b.distributorCode AS distributorCode, " +
//            "u.mobileNumber AS mobileNumber, " +
//            "b.shopName AS shopName, " +
//            "b.distributorName AS distributorName " +
//            "FROM users_data u " +
//            "JOIN business_information b ON b.userId = u.autoId " +
//            "WHERE b.distributorCode LIKE %:query% " +
//            "OR u.firstName LIKE %:query% " +
//            "OR u.mobileNumber LIKE %:query% " +
//            "OR b.addressLine1 LIKE %:query% " +
//            "OR b.shopName LIKE %:query%" +
//            " OR b.distributorName LIKE %:query% " ,
//            nativeQuery = true)
//    List<DealerSearchResponse> searchDealers(@Param("query") String query);
//    @Query(value = "SELECT b.distributorCode AS distributorCode, " +
//            "u.mobileNumber AS mobileNumber, " +
//            "b.shopName AS shopName, " +
//            "b.distributorName AS distributorName " +
//            "FROM users_data u " +
//            "JOIN business_information b ON b.userId = u.autoId " +
//            "WHERE u.userType = 2 AND (" +
//            "b.distributorCode LIKE %:query% " +
//            "OR u.firstName LIKE %:query% " +
//            "OR u.mobileNumber LIKE %:query% " +
//            "OR b.addressLine1 LIKE %:query% " +
//            "OR b.shopName LIKE %:query% " +
//            "OR b.distributorName LIKE %:query%)",
//            nativeQuery = true)
//    List<DealerSearchResponse> searchDealers(@Param("query") String query);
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

}