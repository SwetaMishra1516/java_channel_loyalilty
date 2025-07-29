package com.wincentive.user_panel.services;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.wincentive.user_panel.constants.AppConstants;
import com.wincentive.user_panel.models.BusinessInformation;
import com.wincentive.user_panel.models.UsersData;
import com.wincentive.user_panel.read_repo.UsersDataRepository;
import com.wincentive.user_panel.requestDTO.AdminActionRequest;
import com.wincentive.user_panel.responseDTO.BaseApiResponse;
import com.wincentive.user_panel.write_repo.BusinessInformationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class AdminActionService {

    @Autowired
    private UsersDataRepository usersDataRepository;
    @Autowired
    private BusinessInformationRepository businessInformationRepository;

//    public ResponseEntity<BaseApiResponse> handleAdminAction(String decryptedJson) {
//        try {
//            ObjectMapper objectMapper = new ObjectMapper();
//            AdminActionRequest request = objectMapper.readValue(decryptedJson, AdminActionRequest.class);
//
//            Integer userType = request.getUserType();
//
//            // Get all users with given userType
//            List<UsersData> allUsers = usersDataRepository.findByUserType(userType);
//
//            // Group by status
//            Map<Integer, List<UsersData>> groupedByStatus = allUsers.stream().collect(Collectors.groupingBy(UsersData::getStatus));
//
//            // Build response list
//            List<Map<String, Object>> groupedResponseList = new ArrayList<>();
//
//            for (Map.Entry<Integer, List<UsersData>> entry : groupedByStatus.entrySet()) {
//                Integer status = entry.getKey();
//                List<UsersData> users = entry.getValue();
//
//                List<Map<String, Object>> userList = users.stream().map(user -> {
//                    Map<String, Object> map = new HashMap<>();
//                    map.put("firstName", user.getFirstName());
//                    map.put("lastName", user.getLastName());
//                    map.put("mobileNumber", user.getMobileNumber());
//                    map.put("uniqueId", user.getAutoId());
//                    map.put("registrationDate", user.getCreatedDate());
//
//                    Optional<BusinessInformation> businessOpt = businessInformationRepository.findByUserId(user.getAutoId());
//
//                    if (businessOpt.isPresent()) {
//                        BusinessInformation business = businessOpt.get();
//                        map.put("shopName", business.getShopName());
//                        map.put("state", business.getState());
//                        map.put("ownershipType", business.getOwnershipType());
//                        map.put("distributorCode", business.getDistributorCode());
//                    } else {
//                        map.put("shopName", null);
//                        map.put("state", null);
//                        map.put("ownershipType", null);
//                        map.put("distributorCode", null);
//                        map.put("createdDate", null);
//                    }
//
//                    return map;
//                }).collect(Collectors.toList());
//
//                Map<String, Object> statusGroup = new HashMap<>();
//                statusGroup.put("status", status);
//                statusGroup.put("totalCount", userList.size());
//                statusGroup.put("data", userList);
//
//                groupedResponseList.add(statusGroup);
//            }
//
//
//            return ResponseEntity.ok(BaseApiResponse.builder()
//                    .status(AppConstants.STATUS_OK)
//                    .success(AppConstants.SUCCESS)
//                    .message("Users fetched successfully")
//                    .data(groupedResponseList)
//                    .build());
//
//        } catch (Exception e) {
//            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(BaseApiResponse.builder()
//                    .status(AppConstants.STATUS_ERROR)
//                    .success(AppConstants.FAILURE)
//                    .message("Exception: " + e.getMessage())
//                    .data(null)
//                    .build());
//        }
//    }


    public ResponseEntity<BaseApiResponse> handleAdminAction(String decryptedJson) {
        try {
            ObjectMapper objectMapper = new ObjectMapper();
            AdminActionRequest request = objectMapper.readValue(decryptedJson, AdminActionRequest.class);

            Integer userType = request.getUserType();
            String fromDateStr = request.getFromDate();
            String toDateStr = request.getToDate();
            String search = request.getSearch();

            List<UsersData> allUsers = usersDataRepository.findByUserType(userType);

            // Apply filters
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
            LocalDate fromDate = (fromDateStr != null && !fromDateStr.isEmpty()) ? LocalDate.parse(fromDateStr, formatter) : null;
            LocalDate toDate = (toDateStr != null && !toDateStr.isEmpty()) ? LocalDate.parse(toDateStr, formatter) : null;

            List<UsersData> filteredUsers = allUsers.stream()
                    .filter(user -> {
                        boolean match = true;

                        if (fromDate != null && toDate != null) {
//                            LocalDate created = user.getCreatedDate() != null ? user.getCreatedDate().toLocalDate() : null;
//                            match = created != null && !created.isBefore(fromDate) && !created.isAfter(toDate);
                        }

                        if (search != null && !search.isEmpty()) {
                            match = match && user.getFirstName() != null &&
                                    user.getFirstName().toLowerCase().contains(search.toLowerCase());
                        }

                        return match;
                    })
                    .collect(Collectors.toList());

            // Group by status
            Map<Integer, List<UsersData>> groupedByStatus = filteredUsers.stream()
                    .collect(Collectors.groupingBy(UsersData::getStatus));

            List<Map<String, Object>> groupedResponseList = new ArrayList<>();

            for (Map.Entry<Integer, List<UsersData>> entry : groupedByStatus.entrySet()) {
                Integer status = entry.getKey();
                List<UsersData> users = entry.getValue();

                List<Map<String, Object>> userList = users.stream().map(user -> {
                    Map<String, Object> map = new HashMap<>();
                    map.put("firstName", user.getFirstName());
                    map.put("lastName", user.getLastName());
                    map.put("mobileNumber", user.getMobileNumber());
                    map.put("uniqueId", user.getAutoId());
                    map.put("registrationDate", user.getCreatedDate());

                    Optional<BusinessInformation> businessOpt = businessInformationRepository.findByUserId(user.getAutoId());

                    if (businessOpt.isPresent()) {
                        BusinessInformation business = businessOpt.get();
                        map.put("shopName", business.getShopName());
                        map.put("state", business.getState());
                        map.put("ownershipType", business.getOwnershipType());
                        map.put("distributorCode", business.getDistributorCode());
                    } else {
                        map.put("shopName", null);
                        map.put("state", null);
                        map.put("ownershipType", null);
                        map.put("distributorCode", null);
                        map.put("createdDate", null);
                    }

                    return map;
                }).collect(Collectors.toList());

                Map<String, Object> statusGroup = new HashMap<>();
                statusGroup.put("status", status);
                statusGroup.put("totalCount", userList.size());
                statusGroup.put("data", userList);

                groupedResponseList.add(statusGroup);
            }

            return ResponseEntity.ok(BaseApiResponse.builder()
                    .status(AppConstants.STATUS_OK)
                    .success(AppConstants.SUCCESS)
                    .message("Users fetched successfully")
                    .data(groupedResponseList)
                    .build());

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(BaseApiResponse.builder()
                    .status(AppConstants.STATUS_ERROR)
                    .success(AppConstants.FAILURE)
                    .message("Exception: " + e.getMessage())
                    .data(null)
                    .build());
        }
    }

}
