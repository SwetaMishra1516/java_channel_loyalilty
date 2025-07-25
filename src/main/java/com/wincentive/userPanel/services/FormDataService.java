package com.wincentive.userPanel.services;

import com.wincentive.userPanel.models.BusinessInformation;
import com.wincentive.userPanel.models.UserKycDocuments;
import com.wincentive.userPanel.models.UsersData;
import com.wincentive.userPanel.repositories.BusinessInformationRepository;
import com.wincentive.userPanel.repositories.UserKycDocumentsRepository;
import com.wincentive.userPanel.repositories.UsersDataRepository;
import com.wincentive.userPanel.requestDTO.FormFieldDTO;
import com.wincentive.userPanel.requestDTO.InstructionFormRequestDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class FormDataService {

    @Autowired
    private UsersDataRepository usersDataRepository;
    @Autowired private BusinessInformationRepository businessInfoRepository;
    @Autowired private UserKycDocumentsRepository kycRepository;

    public void saveDynamicFormData(List<InstructionFormRequestDTO> formList) {
        UsersData userData = new UsersData();
        BusinessInformation businessInfo = new BusinessInformation();
        UserKycDocuments kycDocuments = new UserKycDocuments();

        for (InstructionFormRequestDTO form : formList) {
            for (FormFieldDTO field : form.getFields()) {
                String formSaveType = field.getFormSaveType();
                String label = field.getLabel().toLowerCase().trim();
                String value = String.valueOf(field.getFieldValue());

                switch (formSaveType) {
                    case "1": // users_data
                        mapToUsersData(userData, label, value);
                        break;
                    case "2": // business_information
                        mapToBusinessInfo(businessInfo, label, value);
                        break;
                    case "3": // user_kyc_documents
                        mapToKycData(kycDocuments, label, value);
                        break;
                    default:
                        break;
                }
            }
        }

        usersDataRepository.save(userData);
        businessInfo.setUserId(userData.getAutoId());
        businessInfoRepository.save(businessInfo);
        kycDocuments.setUserId(userData.getAutoId());
        kycRepository.save(kycDocuments);
    }

    private void mapToUsersData(UsersData user, String label, String value) {
        switch (label) {
            case "first name": user.setFirstName(value); break;
            case "middle name": user.setMiddleName(value); break;
            case "last name": user.setLastName(value); break;
            case "email address": user.setEmail(value); break;
            case "mobile number": user.setMobileNumber(value); break;
            case "employee id": user.setEmployeeId(value); break;
            case "territory": user.setTerritory(value); break;
            case "profile picture": user.setProfilePicture(value); break;
            case "status": user.setStatus(parseByte(value)); break;
            case "user type": user.setUserType(parseByte(value)); break;
            case "kyc status": user.setKycStatus(parseByte(value)); break;
            case "is profile uploaded": user.setIsProfileUploaded(parseBoolean(value)); break;
            case "register source": user.setRegisterSource(parseBoolean(value)); break;
            case "register by": user.setRegisterBy(parseLong(value)); break;
            case "is whatapp": user.setIsWhatApp(parseBoolean(value)); break;
        }
    }

    private void mapToBusinessInfo(BusinessInformation business, String label, String value) {
        switch (label) {
            case "shop name": business.setShopName(value); break;
            case "ownership type": business.setOwnershipType(value); break;
            case "address line1": business.setAddressLine1(value); break;
            case "address line2": business.setAddressLine2(value); break;
            case "pincode": business.setPincode(value); break;
            case "state": business.setState(value); break;
            case "city": business.setCity(value); break;
            case "Zone": business.setZone(value);break;
            case "address line 1": business.setAddressLine1(value); break;
            case "address line 2": business.setAddressLine2(value); break;
            case "pin code": business.setPincode(value); break;
            case "distributor code": business.setDistributorCode(value); break;
            case "distributor name": business.setDistributorName(value); break;
            case "gst number": business.setGstNumber(value); break;
            case "gst certificate": business.setGstCertificate(value); break;
            case "shop image": business.setShopImage(value); break;

        }
    }

    private void mapToKycData(UserKycDocuments kyc, String label, String value) {
        switch (label) {
            case "aadhaar card number": kyc.setAadharCardNumber(value); break;
            case "pan card number": kyc.setPanCardNumber(value); break;
            case "upload the front side of your aadhaar card": kyc.setAadharFrontImage(value); break;
            case "upload the back side of your aadhaar card": kyc.setAadharBackImage(value); break;
            case "upload your pan card image": kyc.setPanCardImage(value); break;

        }
    }

    private Byte parseByte(String value) {
        try {
            return Byte.valueOf(value.trim());
        } catch (Exception e) {
            return 0;
        }
    }

    private Long parseLong(String value) {
        try {
            return Long.parseLong(value.trim());
        } catch (Exception e) {
            return null;
        }
    }

    private Boolean parseBoolean(String value) {
        return "1".equals(value.trim()) || "true".equalsIgnoreCase(value.trim());
    }


}
