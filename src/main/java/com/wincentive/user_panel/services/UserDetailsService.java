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
        Optional<UsersData> optionalUser = usersDataRepository.findById(request.getUniqueId());

        if (optionalUser.isPresent()) {
            UsersData user = optionalUser.get();
            user.setStatus(request.getStatus());
            user.setUpdatedDate(new Date());
            user.setUpdatedBy(request.getAdminID());
            usersDataRepository.save(user);
            return ResponseEntity.ok(new BaseApiResponse(AppConstants.STATUS_OK, AppConstants.SUCCESS, AppConstants.UPDATED, null));
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new BaseApiResponse(AppConstants.STATUS_BAD, AppConstants.FAILURE, AppConstants.USER_NOT_FOUND + request.getUniqueId(), null));
        }
    }

}
