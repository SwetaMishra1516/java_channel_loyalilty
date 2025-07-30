package com.wincentive.user_panel.services;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.wincentive.user_panel.constants.AppConstants;
import com.wincentive.user_panel.models.BusinessInformation;
import com.wincentive.user_panel.models.UserKycDocuments;
import com.wincentive.user_panel.models.UsersData;
import com.wincentive.user_panel.read_repo.UsersDataRepository;
import com.wincentive.user_panel.requestDTO.GetUserDetailsRequest;
import com.wincentive.user_panel.requestDTO.UpdateUserStatusRequest;
import com.wincentive.user_panel.responseDTO.*;
import com.wincentive.user_panel.write_repo.BusinessInformationRepository;
import com.wincentive.user_panel.write_repo.UserKycDocumentsRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import java.util.Date;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class UserDetailsService {

    private final UsersDataRepository usersDataRepository;

    private final BusinessInformationRepository businessInformationRepository;

    private final UserKycDocumentsRepository userKycDocumentsRepository;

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

            UserDto userDto = UserDto.builder()
                    .autoId(user.getAutoId())
                    .firstName(user.getFirstName())
                    .middleName(user.getMiddleName())
                    .lastName(user.getLastName())
                    .email(user.getEmail())
                    .mobileNumber(user.getMobileNumber())
                    .status(user.getStatus())
                    .build();

            BusinessInformationDto businessDto = null;
            if (businessInfo != null) {
                businessDto = BusinessInformationDto.builder()
                        .autoId(businessInfo.getAutoId())
                        .shopName(businessInfo.getShopName())
                        .ownershipType(businessInfo.getOwnershipType())
                        .addressLine1(businessInfo.getAddressLine1())
                        .addressLine2(businessInfo.getAddressLine2())
                        .pinCode(businessInfo.getPincode())
                        .state(businessInfo.getState())
                        .city(businessInfo.getCity())
                        .gstNumber(businessInfo.getGstNumber())
                        .distributorCode(businessInfo.getDistributorCode())
                        .distributorName(businessInfo.getDistributorName())
                        .gstCertificate(businessInfo.getGstCertificate())
                        .shopImage(businessInfo.getShopImage())
                        .userId(businessInfo.getUserId())
                        .zone(businessInfo.getZone())
                        .build();
            }

            UserKycDocumentsDto kycDto = null;
            if (kycDocs != null) {
                kycDto = UserKycDocumentsDto.builder()
                        .autoId(kycDocs.getAutoId())
                        .userId(kycDocs.getUserId())
                        .aadharCardNumber(kycDocs.getAadharCardNumber())
                        .panCardNumber(kycDocs.getPanCardNumber())
                        .aadharFrontImage(kycDocs.getAadharFrontImage())
                        .aadharBackImage(kycDocs.getAadharBackImage())
                        .panCardImage(kycDocs.getPanCardImage())
                        .build();
            }

            GetUserDetailsResponse response = GetUserDetailsResponse.builder().user(userDto).businessInformation(businessDto).userKycDocuments(kycDto).build();
            return ResponseEntity.ok(BaseApiResponse.builder().status(AppConstants.STATUS_OK).success(AppConstants.SUCCESS).message(AppConstants.SUCCESS_MESSAGE).data(response).build());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(BaseApiResponse.builder().status(AppConstants.STATUS_ERROR).success(AppConstants.FAILURE).message("Error: " + e.getMessage()).data(null).build());
        }
    }

    public ResponseEntity<BaseApiResponse> updateUserStatus(UpdateUserStatusRequest request) {
        List<Long> userIds = request.getUniqueIds();

        if (userIds == null || userIds.isEmpty()) {
            return ResponseEntity.badRequest().body(new BaseApiResponse(
                    AppConstants.STATUS_BAD,
                    AppConstants.FAILURE,
                    "No uniqueIds provided",
                    null
            ));
        }

        // ✅ Step 1: Send OTP → Just return message
        if (request.getSendOtp() == 1) {
            if (!"7009561961".equals(request.getMobileNumber())) {
                return ResponseEntity.badRequest().body(new BaseApiResponse(
                        AppConstants.STATUS_BAD,
                        AppConstants.FAILURE,
                        "OTP is only supported for static mobile number 7009561961",
                        null
                ));
            }

            return ResponseEntity.ok(new BaseApiResponse(
                    AppConstants.STATUS_OK,
                    AppConstants.SUCCESS,
                    "Otp sent to your mobile number successfully",
                    null
            ));
        }

        // ✅ Step 2: Verify OTP and update status
        if (request.getSendOtp() == 0) {
            if (!"7009561961".equals(request.getMobileNumber())) {
                return ResponseEntity.badRequest().body(new BaseApiResponse(
                        AppConstants.STATUS_BAD,
                        AppConstants.FAILURE,
                        "OTP is only supported for static mobile number 7009561961",
                        null
                ));
            }

            if (!"123456".equals(request.getVerifyOtp())) {
                return ResponseEntity.badRequest().body(new BaseApiResponse(
                        AppConstants.STATUS_BAD,
                        AppConstants.FAILURE,
                        "Invalid OTP",
                        null
                ));
            }

            // ✅ OTP verified → Update status for all users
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
                    }
                }
            }

            // ✅ Status Message
            String statusMsg;
            switch (request.getStatus()) {
                case 0: statusMsg = "User form successfully pending"; break;
                case 1: statusMsg = "User form successfully approved"; break;
                case 2: statusMsg = "User form successfully rejected"; break;
                case 3: statusMsg = "User form successfully blocked"; break;
                default: statusMsg = "User form successfully updated"; break;
            }

            return ResponseEntity.ok(new BaseApiResponse(
                    AppConstants.STATUS_OK,
                    AppConstants.SUCCESS,
                    statusMsg,
                    null
            ));
        }

        // ⚠ If neither sendOtp 1 nor 0
        return ResponseEntity.badRequest().body(new BaseApiResponse(
                AppConstants.STATUS_BAD,
                AppConstants.FAILURE,
                "Invalid request — sendOtp must be 0 or 1",
                null
        ));
    }

}
