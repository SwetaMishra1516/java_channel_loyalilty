package com.wincentive.user_panel.services;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.wincentive.user_panel.constants.AppConstants;
import com.wincentive.user_panel.models.BusinessInformation;
import com.wincentive.user_panel.models.UsersData;
import com.wincentive.user_panel.write_repo.UsersDataRepository;
import com.wincentive.user_panel.requestDTO.AdminActionRequest;
import com.wincentive.user_panel.responseDTO.AdminActionResponseDTO;
import com.wincentive.user_panel.responseDTO.BaseApiResponse;
import com.wincentive.user_panel.responseDTO.UserDTO;
import com.wincentive.user_panel.write_repo.BusinessInformationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AdminActionService {

    private final UsersDataRepository usersDataRepository;
    private final BusinessInformationRepository businessInformationRepository;

    public ResponseEntity<BaseApiResponse> handleAdminAction(String decryptedJson) {
        try {
            ObjectMapper objectMapper = new ObjectMapper();
            AdminActionRequest request = objectMapper.readValue(decryptedJson, AdminActionRequest.class);

            Integer userType = request.getUserType();
            Integer userStatus = request.getUserStatus();
            String fromDateStr = request.getFromDate();
            String toDateStr = request.getToDate();
            String search = request.getSearch();

            List<UsersData> allUsers = usersDataRepository.findByUserType(userType);

            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
            LocalDate fromDate = (fromDateStr != null && !fromDateStr.isEmpty()) ? LocalDate.parse(fromDateStr, formatter) : null;
            LocalDate toDate = (toDateStr != null && !toDateStr.isEmpty()) ? LocalDate.parse(toDateStr, formatter) : null;

            List<UsersData> filteredUsers = allUsers.stream().filter(user -> {
                boolean match = true;
                if (fromDate != null && toDate != null) {
                    Date createdDate = user.getCreatedDate();
                    LocalDate created = (createdDate != null) ? createdDate.toInstant().atZone(ZoneId.systemDefault()).toLocalDate() : null;
                    match = created != null && !created.isBefore(fromDate) && !created.isAfter(toDate);
                }
                if (search != null && !search.isEmpty()) {
                    match = match && user.getFirstName() != null &&
                            user.getFirstName().toLowerCase().contains(search.toLowerCase());
                }
                if (userStatus != null) {
                    match = match && userStatus.equals(user.getStatus());
                }
                return match;
            }).toList();

            Map<Integer, List<UsersData>> groupedByStatus = filteredUsers.stream().collect(Collectors.groupingBy(UsersData::getStatus));

            List<AdminActionResponseDTO> groupedResponseList = new ArrayList<>();
            for (Map.Entry<Integer, List<UsersData>> entry : groupedByStatus.entrySet()) {
                Integer status = entry.getKey();
                List<UserDTO> userDTOs = new ArrayList<>();
                for (UsersData user : entry.getValue()) {
                    UserDTO dto = new UserDTO();
                    dto.setFirstName(user.getFirstName() != null ? user.getFirstName() : " ");
                    dto.setLastName(user.getLastName() != null ? user.getLastName() : " ");
                    dto.setMobileNumber(user.getMobileNumber() != null ? user.getMobileNumber() : " ");
                    dto.setUniqueId(user.getAutoId());
                    dto.setRegistrationDate(user.getCreatedDate());
                    dto.setApprovedDate(user.getApprovedDate());
                    dto.setApprovedBy(user.getApprovedBy() != null ? user.getApprovedBy() : " ");
                    dto.setRejectionDate(user.getRejectionDate());
                    dto.setRejectedBy(user.getRejectedBy() != null ? user.getRejectedBy() : " ");

                    Optional<BusinessInformation> businessOpt = businessInformationRepository.findByUserId(user.getAutoId());
                    if (businessOpt.isPresent()) {
                        BusinessInformation business = businessOpt.get();
                        dto.setFirmName(business.getShopName()  != null ? business.getShopName() : " ");
                        dto.setState(business.getState()  != null ? business.getState() : " ");
                        dto.setOwnershipType(business.getOwnershipType()  != null ? business.getOwnershipType() : " ");
                        dto.setDistributorCode(business.getDistributorCode()  != null ? business.getDistributorCode() : " ");
                    } else {
                        dto.setFirmName(null);
                        dto.setState(null);
                        dto.setOwnershipType(null);
                        dto.setDistributorCode(null);
                    }
                    userDTOs.add(dto);
                }

                AdminActionResponseDTO responseDTO = new AdminActionResponseDTO();
                responseDTO.setStatus(status);
                responseDTO.setTotalCount(userDTOs.size());
                responseDTO.setData(userDTOs);
                groupedResponseList.add(responseDTO);
            }
            return ResponseEntity.ok(BaseApiResponse.builder().status(AppConstants.STATUS_OK).success(AppConstants.SUCCESS).message(AppConstants.SUCCESS_MESSAGE).data(groupedResponseList).build());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(BaseApiResponse.builder().status(AppConstants.STATUS_ERROR).success(AppConstants.FAILURE).message(AppConstants.EXCEPTIONS + e.getMessage()).data(null).build());
        }
    }

}
