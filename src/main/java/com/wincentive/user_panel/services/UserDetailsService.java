package com.wincentive.user_panel.services;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.wincentive.user_panel.constants.AppConstants;
import com.wincentive.user_panel.models.*;
import com.wincentive.user_panel.write_repo.UserActivityAnalyticsRepository;
import com.wincentive.user_panel.write_repo.UsersDataRepository;
import com.wincentive.user_panel.request_dto.GetUserDetailsRequest;
import com.wincentive.user_panel.request_dto.UpdateUserStatusRequest;
import com.wincentive.user_panel.response_dto.*;
import com.wincentive.user_panel.write_repo.BusinessInformationRepository;
import com.wincentive.user_panel.write_repo.UserKycDocumentsRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import java.util.*;

@Service
@RequiredArgsConstructor
public class UserDetailsService {

    private final UsersDataRepository usersDataRepository;
    private final BusinessInformationRepository businessInformationRepository;
    private final UserKycDocumentsRepository userKycDocumentsRepository;
    private final UserActivityAnalyticsRepository userActivityAnalyticsRepository;

    @Transactional
    public ResponseEntity<BaseApiResponse> getUserDetails(String decryptedJson) {
        try {
            ObjectMapper objectMapper = new ObjectMapper();
            GetUserDetailsRequest request = objectMapper.readValue(decryptedJson, GetUserDetailsRequest.class);
            Long userId = request.getUniqueId();

            Optional<UsersData> userOpt = usersDataRepository.findById(userId);
            if (!userOpt.isPresent()) {
                return ResponseEntity.ok(BaseApiResponse.builder().status(AppConstants.STATUS_BAD).success(AppConstants.FAILURE).message(AppConstants.USER_NOT_FOUND).data(null).build());
            }

            UsersData user = userOpt.get();
            BusinessInformation businessInfo = businessInformationRepository.findTopByUserId(userId);
            UserKycDocuments kycDocs = userKycDocumentsRepository.findTopByUserId(userId);

            Optional<UserActivityAnalytics> latestBlockedActionOpt = userActivityAnalyticsRepository.findTopByUserIdAndActionNameOrderByActionDateDesc(userId, "BLOCKED");

            Date dateOfApproval = latestBlockedActionOpt.map(UserActivityAnalytics::getActionDate).orElse(null);

            PersonalDetailsResponseDto userDto = PersonalDetailsResponseDto.builder()
                    .firstName(user.getFirstName())
                    .middleName(user.getMiddleName())
                    .lastName(user.getLastName())
                    .email(user.getEmail())
                    .mobileNumber(user.getMobileNumber())
                    .profilePicture(user.getProfilePicture())
                    .build();

            BusinessInformationDto businessDto = null;
            if (businessInfo != null) {
                businessDto = BusinessInformationDto.builder()
                        .shopName(businessInfo.getShopName())
                        .ownershipType(businessInfo.getOwnershipType())
                        .addressLine1(businessInfo.getAddressLine1())
                        .addressLine2(businessInfo.getAddressLine2())
                        .pinCode(businessInfo.getPinCode())
                        .state(businessInfo.getState())
                        .city(businessInfo.getCity())
                        .distributorCode(businessInfo.getDistributorCode())
                        .distributorName(businessInfo.getDistributorName())
                        .shopImage(businessInfo.getShopImage())
                        .build();
            }

            UserKycDocumentsDto kycDto = null;
            if (kycDocs != null) {
                kycDto = UserKycDocumentsDto.builder()
                        .aadharCardNumber(kycDocs.getAadharCardNumber())
                        .panCardNumber(kycDocs.getPanCardNumber())
                        .aadharFrontImage(kycDocs.getAadharFrontImage())
                        .aadharBackImage(kycDocs.getAadharBackImage())
                        .panCardImage(kycDocs.getPanCardImage())
                        .gstCertificate(businessInfo != null ? businessInfo.getGstCertificate() : null)
                        .kycGSTNumber(businessInfo != null ? businessInfo.getGstNumber() : null)
                        .kycAadharType("Aadhaar Card")
                        .kycPanType("PAN")
                        .kycGSTType("GST Number")
                        .build();
            }

            RequestHistoryDto requestHistoryDto = RequestHistoryDto.builder().dateOfRequest(user.getCreatedDate())
                    .actionDate(user.getActionDate())
                    .actionReason(user.getActionReason())
                    .actionBy(user.getActionBy())
                    .dateOfApproval(dateOfApproval)
                    .build();
            GetUserDetailsResponse response = GetUserDetailsResponse.builder().personalDetails(userDto).shopInformation(businessDto).kycDetails(kycDto).requestHistory(requestHistoryDto).build();
            return ResponseEntity.ok(BaseApiResponse.builder().status(AppConstants.STATUS_OK).success(AppConstants.SUCCESS).message(AppConstants.SUCCESS_MESSAGE).data(response).build());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(
                    BaseApiResponse.builder().status(AppConstants.STATUS_ERROR).success(AppConstants.FAILURE).message("Error: " + e.getMessage()).data(null).build());
        }
    }

    @Transactional
    public ResponseEntity<BaseApiResponse> updateUserStatus(UpdateUserStatusRequest request) {
        List<Long> userIds = request.getUniqueIds();

        if (userIds == null || userIds.isEmpty()) {
            return ResponseEntity.badRequest().body(new BaseApiResponse(AppConstants.STATUS_BAD, AppConstants.FAILURE, AppConstants.NO_VALID, null));
        }
        if (request.getSendOtp() == 1) {
            if (!"7009561961".equals(request.getMobileNumber())) {
                return ResponseEntity.badRequest().body(new BaseApiResponse(AppConstants.STATUS_BAD, AppConstants.FAILURE, AppConstants.STATIC_OTP, null));
            }
            return ResponseEntity.ok(new BaseApiResponse(AppConstants.STATUS_OK, AppConstants.SUCCESS, AppConstants.OTP_SENT, null));
        }
        if (request.getSendOtp() == 0) {
            if (!"7009561961".equals(request.getMobileNumber())) {
                return ResponseEntity.badRequest().body(new BaseApiResponse(AppConstants.STATUS_BAD, AppConstants.FAILURE, AppConstants.STATIC_OTP, null));
            }
            if (!"123456".equals(request.getVerifyOtp())) {
                return ResponseEntity.badRequest().body(new BaseApiResponse(AppConstants.STATUS_BAD, AppConstants.FAILURE, AppConstants.NOT_OTP, null));
            }
            int updatedCount = 0;
            for (Long id : userIds) {
                Optional<UsersData> optionalUser = usersDataRepository.findById(id);

                if (optionalUser.isPresent()) {
                    UsersData user = optionalUser.get();
                    if (user.getStatus() == null || !user.getStatus().equals(request.getStatus())) {
                        user.setStatus(request.getStatus());
                        user.setUpdatedDate(new Date());
                        user.setUpdatedBy(request.getAdminID());

                        usersDataRepository.save(user);
                        updatedCount++;

                        if (request.getStatus() == 1 || request.getStatus() == 2 || request.getStatus() == 3) {
                            user.setActionBy("Rudra");
                            user.setActionDate(new Date());
                            user.setActionReason(request.getReason());
                            usersDataRepository.save(user);
                            UserActivityAnalytics activity = new UserActivityAnalytics();
                            activity.setUserId(user.getAutoId());
                            activity.setActionBy("Rudra");
                            activity.setActionDate(new Date());
                            activity.setActionReason(request.getReason());
                            String actionName;
                            switch (request.getStatus()) {
                                case 1: actionName = "APPROVED"; break;
                                case 2: actionName = "REJECTED"; break;
                                case 3: actionName = "BLOCKED"; break;
                                default: actionName = "UPDATED";
                            }
                            activity.setActionName(actionName);
                            userActivityAnalyticsRepository.save(activity);
                        }
                    }
                }
            }
            String statusMsg;
            switch (request.getStatus()) {
                case 0: statusMsg = AppConstants.PENDING; break;
                case 1: statusMsg = AppConstants.APPROVED; break;
                case 2: statusMsg = AppConstants.REJECTED; break;
                case 3: statusMsg = AppConstants.BLOCKED; break;
                default: statusMsg = AppConstants.UPDATED; break;
            }
            return ResponseEntity.ok(new BaseApiResponse(AppConstants.STATUS_OK, AppConstants.SUCCESS, statusMsg, null));
        }
        return ResponseEntity.badRequest().body(new BaseApiResponse(AppConstants.STATUS_BAD, AppConstants.FAILURE, AppConstants.INVALID_OTP, null));
    }
}