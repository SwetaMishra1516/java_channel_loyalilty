package com.wincentive.user_panel.services;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.wincentive.user_panel.request_dto.ChecksumRequest;
import com.wincentive.user_panel.utilities.CipherEncryption;
import com.wincentive.user_panel.utilities.Exceptions;
import com.wincentive.user_panel.models.*;
import com.wincentive.user_panel.utilities.RequestDecryptor;
import com.wincentive.user_panel.write_repo.BusinessInformationRepository;
import com.wincentive.user_panel.write_repo.FormValueRepository;
import com.wincentive.user_panel.write_repo.UserKycDocumentsRepository;
import com.wincentive.user_panel.write_repo.UsersDataRepository;
import com.wincentive.user_panel.request_dto.FormFieldRequest;
import com.wincentive.user_panel.request_dto.InstructionFormRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class FormDataService {

    private final UsersDataRepository usersDataRepository;
    private final BusinessInformationRepository businessInfoRepository;
    private final UserKycDocumentsRepository kycRepository;
    private final FormValueRepository formValueRepository;

    public void saveDynamicFormData(List<InstructionFormRequest> formList) {
        UsersData userData = new UsersData();
        userData.setStatus(0);

        BusinessInformation businessInfo = new BusinessInformation();
        UserKycDocuments kycDocuments = new UserKycDocuments();
        List<DynamicFormValue> dynamicFormValueList = new ArrayList<>();

        String mobileNumberFromRequest = null;

        // Step 1: First loop to get mobile number from formList
        for (InstructionFormRequest form : formList) {
            for (FormFieldRequest field : form.getFields()) {
                if ("mobileNumber".equalsIgnoreCase(field.getSaveColumnName())) {
                    mobileNumberFromRequest = String.valueOf(field.getFieldValue());
                    break;
                }
            }
            if (mobileNumberFromRequest != null) break;
        }

        // Step 2: Check if user exists with same mobile number
        UsersData existingUser = null;
        if (mobileNumberFromRequest != null) {
            existingUser = usersDataRepository.findByMobileNumber(mobileNumberFromRequest).orElse(null);
        }

        Long existingUserId = null;
        boolean isUpdateFlow = false;

        if (existingUser != null && existingUser.getStatus() == 2) {
            existingUserId = existingUser.getAutoId();
            isUpdateFlow = true;
            userData = existingUser; // We'll update this record
            userData.setStatus(0);   // Update status to 0
        }

        Long distributorUserId = null;

        // Step 3: Process form data
        for (InstructionFormRequest form : formList) {
            if (form.getUserType() != null) {
                setFieldValueByColumnName(userData, "userType", form.getUserType());
            }
            if (form.getIsWhatApp() != null) {
                setFieldValueByColumnName(userData, "isWhatApp", form.getIsWhatApp().toString());
            }
            for (FormFieldRequest field : form.getFields()) {
                String formSaveType = field.getFormSaveType();
                String columnName = field.getSaveColumnName();
                String value = String.valueOf(field.getFieldValue());

                // Detect distributorName
                if ("distributorName".equalsIgnoreCase(columnName) && value != null && !value.isBlank()) {
                    distributorUserId = findDistributorIdByName(value);
                }

                switch (formSaveType) {
                    case "1": // users_data
                        setFieldValueByColumnName(userData, columnName, value);
                        break;
                    case "2": // business_information
                        setFieldValueByColumnName(businessInfo, columnName, value);
                        break;
                    case "3": // user_kyc_documents
                        setFieldValueByColumnName(kycDocuments, columnName, value);
                        break;
                    case "4": // dynamic_form_values
                        DynamicFormValue dynamicFormValue = DynamicFormValue.builder()
                                .fieldValues(value)
                                .formFieldId(field.getAutoId())
                                .formTypeId(Long.valueOf(field.getFormShowType()))
                                .build();
                        dynamicFormValueList.add(dynamicFormValue);
                        break;
                    default:
                        break;
                }
            }
        }

        // If distributor found, save distributorCodes
        if (distributorUserId != null) {
            // Assuming distributorCodes is stored as JSON array
            userData.setDistributorCodes("[\"" + distributorUserId + "\"]");
        }

        // Step 4: Save or update user_data
        usersDataRepository.save(userData);

        // Step 5: Set relationship and save/update other tables
        businessInfo.setUser(userData);
        kycDocuments.setUser(userData);

        if (isUpdateFlow) {
            // Update existing related data (business_info & kyc_docs)
            BusinessInformation existingBiz = businessInfoRepository.findByUserAutoId(existingUserId).orElse(null);
            if (existingBiz != null) {
                businessInfo.setAutoId(existingBiz.getAutoId());
            }

            UserKycDocuments existingKyc = kycRepository.findByUserAutoId(existingUserId).orElse(null);
            if (existingKyc != null) {
                kycDocuments.setAutoId(existingKyc.getAutoId());
            }
        }

        businessInfoRepository.save(businessInfo);
        kycRepository.save(kycDocuments);

        for (DynamicFormValue dynamicFormValue : dynamicFormValueList) {
            dynamicFormValue.setUser(userData);
        }
        formValueRepository.saveAll(dynamicFormValueList);

        // ✅ After save, trigger WhatsApp
// ✅ Send WhatsApp chatbot message
        if (userData.getMobileNumber() != null) {
            try {
                // Build inner JSON (the actual WhatsApp message data)
                Map<String, Object> innerPayload = new LinkedHashMap<>();
                innerPayload.put("name", userData.getFirstName());
                innerPayload.put("from", userData.getMobileNumber());
                innerPayload.put("body", "Registration successful");
                innerPayload.put("type", "text");
                innerPayload.put("wa_id", userData.getMobileNumber());
                innerPayload.put("timestamp", String.valueOf(System.currentTimeMillis() / 1000));

                // Convert to JSON
                String jsonPayload = objectMapper.writeValueAsString(innerPayload);

                // Encrypt with your saltKey
                CipherEncryption cipher = new CipherEncryption(saltKey);
                String encryptedChecksum = cipher.encrypt(jsonPayload);

                // ✅ Build ChecksumRequest (the correct input type for processUserStatus)
                ChecksumRequest checksumRequest = new ChecksumRequest();
                checksumRequest.setChecksum(encryptedChecksum);
                //checksumRequest.setProjectId(projId); // only if required

                // ✅ Call your WhatsApp service
                whatsAppBotService.processUserStatus(checksumRequest);

            } catch (Exception e) {
                System.err.println("Failed to send WhatsApp chatbot message: " + e.getMessage());
            }
        }



    }

    @Value("${chatBot.encryption.saltKey}")
    private String saltKey;
    private final WhatsAppBotService whatsAppBotService;
    private final ObjectMapper objectMapper; // ✅ inject ObjectMapper
    private final RequestDecryptor requestDecryptor;
    private void setFieldValueByColumnName(Object targetObject, String columnName, String value) {
        try {
            Field field = targetObject.getClass().getDeclaredField(columnName);
            field.setAccessible(true);
            field.set(targetObject, parseValue(field.getType(), value));
        } catch (NoSuchFieldException e) {
            throw new Exceptions.FieldAssignmentException("Field not found: " + columnName, e);
        } catch (Exception e) {
            throw new Exceptions.FieldAssignmentException(":x: Failed to set field: " + columnName, e);
        }
    }

    private Object parseValue(Class<?> type, String value) {
        if (type == String.class) return value;
        if (type == Integer.class || type == int.class) return Integer.parseInt(value);
        if (type == Long.class || type == long.class) return Long.parseLong(value);
        if (type == Byte.class || type == byte.class) return Byte.parseByte(value);
        if (type == Boolean.class || type == boolean.class) {
            return "1".equals(value) || "true".equalsIgnoreCase(value);
        }
        throw new IllegalArgumentException("Unsupported type: " + type.getName());
    }

    private Long findDistributorIdByName(String distributorName) {
        String[] nameParts = distributorName.trim().split("\\s+");
        String firstName = nameParts.length > 0 ? nameParts[0] : null;
        String middleName = nameParts.length == 3 ? nameParts[1] : null;
        String lastName = nameParts.length >= 2 ? nameParts[nameParts.length - 1] : null;

        return usersDataRepository
                .findByName(firstName, middleName, lastName)
                .map(UsersData::getAutoId)
                .orElse(null);
    }

}