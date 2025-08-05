package com.wincentive.user_panel.services;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.wincentive.user_panel.constants.AppConstants;
import com.wincentive.user_panel.models.BusinessInformation;
import com.wincentive.user_panel.models.UsersData;
import com.wincentive.user_panel.responseDTO.*;
import com.wincentive.user_panel.write_repo.UsersDataRepository;
import com.wincentive.user_panel.requestDto.AdminActionRequest;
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
import java.util.stream.Stream;

@Service
@RequiredArgsConstructor
public class AdminActionService {

    private final UsersDataRepository usersDataRepository;
    private final BusinessInformationRepository businessInformationRepository;

    public ResponseEntity<BaseApiResponseAdminPanel> handleAdminAction(String decryptedJson) {
        try {
            ObjectMapper objectMapper = new ObjectMapper();
            AdminActionRequest request = objectMapper.readValue(decryptedJson, AdminActionRequest.class);

            Integer userType = request.getUserType();
            String userStatusStr = String.valueOf(request.getUserStatus());
            String fromDateStr = request.getFromDate();
            String toDateStr = request.getToDate();
            String search = request.getSearch();
            Integer size = request.getSize();
            Integer pageValue = request.getPageValue();

            List<UsersData> allUsers = usersDataRepository.findByUserType(userType);

            int pending = 0, approved = 0, rejected = 0, blocked = 0;
            for (UsersData user : allUsers) {
                if (user.getStatus() != null) {
                    switch (user.getStatus()) {
                        case 0 -> pending++;
                        case 1 -> approved++;
                        case 2 -> rejected++;
                        case 3 -> blocked++;
                    }
                }
            }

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
                    boolean firstNameMatch = user.getFirstName() != null &&
                            user.getFirstName().toLowerCase().contains(search.toLowerCase());

                    boolean mobileMatch = user.getMobileNumber() != null &&
                            user.getMobileNumber().contains(search);
                    Optional<BusinessInformation> businessOpt = businessInformationRepository.findByUserId(user.getAutoId());
                    boolean shopNameMatch = false;
                    if (businessOpt.isPresent()) {
                        String shopName = businessOpt.get().getShopName();
                        shopNameMatch = shopName != null && shopName.toLowerCase().contains(search.toLowerCase());
                    }
                    match = match && (firstNameMatch || mobileMatch || shopNameMatch);
                }

                if (userStatusStr != null && !userStatusStr.isEmpty()) {
                            match = match && user.getStatus() != null &&
                                    user.getStatus().toString().equals(userStatusStr);
                        }
                        return match;
//                    }).sorted(Comparator.comparing(UsersData::getAutoId).reversed()).toList();
            }).sorted((u1, u2) -> {
                if ("2".equals(userStatusStr)) {
                    // Sort by Rejection Date (latest first)
                    Date d1 = u1.getRejectionDate();
                    Date d2 = u2.getRejectionDate();
                    return Comparator.nullsLast(Comparator.<Date>naturalOrder()).reversed().compare(d1, d2);
                } else if ("1".equals(userStatusStr)) {
                    // Sort by Approved Date (latest first)
                    Date d1 = u1.getApprovedDate();
                    Date d2 = u2.getApprovedDate();
                    return Comparator.nullsLast(Comparator.<Date>naturalOrder()).reversed().compare(d1, d2);
                } else {
                    // Default sort by ID (latest first)
                    return u2.getAutoId().compareTo(u1.getAutoId());
                }
            }).toList();

            int totalData = filteredUsers.size();
            int totalPage = (int) Math.ceil((double) totalData / size);
            int startIndex = (pageValue - 1) * size;
            int endIndex = Math.min(startIndex + size, totalData);

            List<UsersData> paginatedUsers = (startIndex >= 0 && startIndex < totalData) ? filteredUsers.subList(startIndex, endIndex) : Collections.emptyList();

            List<UserDTO> allUserDTOs = new ArrayList<>();
            for (UsersData user : paginatedUsers) {
                UserDTO dto = new UserDTO();
                String fullName = Stream.of(user.getFirstName(), user.getMiddleName(), user.getLastName()).filter(Objects::nonNull).collect(Collectors.joining(" "));
                dto.setFirstName(fullName);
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
                    dto.setFirmName(Optional.ofNullable(business.getShopName()).orElse(" "));
                    dto.setState(Optional.ofNullable(business.getState()).orElse(" "));
                    dto.setOwnershipType(Optional.ofNullable(business.getOwnershipType()).orElse(" "));
                    dto.setDistributorCode(Optional.ofNullable(business.getDistributorCode()).orElse(" "));
                } else {
                    dto.setFirmName(null);
                    dto.setState(null);
                    dto.setOwnershipType(null);
                    dto.setDistributorCode(null);
                }
                allUserDTOs.add(dto);
            }
            return ResponseEntity.ok(BaseApiResponseAdminPanel.builder().status(AppConstants.STATUS_OK).success(AppConstants.SUCCESS).message(AppConstants.SUCCESS_MESSAGE)
                    .pending(pending).approved(approved).rejected(rejected)
                    .blocked(blocked).totalData(totalData).totalPage(totalPage).data(allUserDTOs).build());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(
                    BaseApiResponseAdminPanel.builder().status(AppConstants.STATUS_ERROR).success(AppConstants.FAILURE).message(AppConstants.EXCEPTIONS+ e.getMessage()).data(null).build());
        }
    }

}