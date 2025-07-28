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
import java.lang.reflect.Field;
import java.util.Arrays;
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
                String columnName = field.getSaveColumnName(); // Get dynamic column name
                String value = String.valueOf(field.getFieldValue());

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

    private void setFieldValueByColumnName(Object targetObject, String columnName, String value) {
        try {
            Field field = Arrays.stream(targetObject.getClass().getDeclaredFields())
                    .filter(f -> f.getName().equalsIgnoreCase(columnName))
                    .findFirst()
                    .orElse(null);

            if (field != null) {
                field.setAccessible(true);
                Class<?> fieldType = field.getType();

                if (fieldType == String.class) {
                    field.set(targetObject, value);
                } else if (fieldType == Byte.class || fieldType == byte.class) {
                    field.set(targetObject, parseByte(value));
                } else if (fieldType == Long.class || fieldType == long.class) {
                    field.set(targetObject, parseLong(value));
                } else if (fieldType == Boolean.class || fieldType == boolean.class) {
                    field.set(targetObject, parseBoolean(value));
                }
            }
        } catch (Exception e) {
            System.err.println("Failed to set field: " + columnName + " => " + e.getMessage());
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