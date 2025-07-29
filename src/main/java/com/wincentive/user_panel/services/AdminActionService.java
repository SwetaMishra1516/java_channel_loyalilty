package com.wincentive.user_panel.services;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.wincentive.user_panel.constants.AppConstants;
import com.wincentive.user_panel.models.UsersData;
import com.wincentive.user_panel.read_repo.UsersDataRepository;
import com.wincentive.user_panel.requestDTO.AdminActionRequest;
import com.wincentive.user_panel.responseDTO.BaseApiResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class AdminActionService {

    @Autowired
    private UsersDataRepository usersDataRepository;

    public ResponseEntity<BaseApiResponse> handleAdminAction(String decryptedJson) {
        try {
            ObjectMapper objectMapper = new ObjectMapper();
            AdminActionRequest request = objectMapper.readValue(decryptedJson, AdminActionRequest.class);

            Integer userType = request.getUserType();

            // Get all users with given userType
            List<UsersData> allUsers = usersDataRepository.findByUserType(userType);

            // Group by status
            Map<Integer, List<UsersData>> groupedByStatus = allUsers.stream().collect(Collectors.groupingBy(UsersData::getStatus));

            // Build response list
            List<Map<String, Object>> groupedResponseList = new ArrayList<>();

            for (Map.Entry<Integer, List<UsersData>> entry : groupedByStatus.entrySet()) {
                Integer status = entry.getKey();
                List<UsersData> users = entry.getValue();

                List<Map<String, Object>> userList = users.stream().map(user -> {
                    Map<String, Object> map = new HashMap<>();
                    map.put("firstName", user.getFirstName());
                    map.put("lastName", user.getLastName());
                    map.put("mobileNumber", user.getMobileNumber());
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
