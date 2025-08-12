package com.wincentive.user_panel.services;

import com.wincentive.user_panel.configurations.Exceptions;
import com.wincentive.user_panel.models.*;
import com.wincentive.user_panel.write_repo.BusinessInformationRepository;
import com.wincentive.user_panel.write_repo.FormValueRepository;
import com.wincentive.user_panel.write_repo.UserKycDocumentsRepository;
import com.wincentive.user_panel.write_repo.UsersDataRepository;
import com.wincentive.user_panel.request_dto.FormFieldRequest;
import com.wincentive.user_panel.request_dto.InstructionFormRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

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

        // Step 3: Process form data
        for (InstructionFormRequest form : formList) {
            if (form.getUserType() != null) {
                setFieldValueByColumnName(userData, "userType", form.getUserType());
            }

            for (FormFieldRequest field : form.getFields()) {
                String formSaveType = field.getFormSaveType();
                String columnName = field.getSaveColumnName();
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
    }

    private void setFieldValueByColumnName(Object targetObject, String columnName, String value) {
        try {
            Field field = Arrays.stream(targetObject.getClass().getDeclaredFields())
                    .filter(f -> f.getName().equals(columnName))
                    .findFirst()
                    .orElse(null);

            if (field == null) {
                throw new Exceptions.FieldAssignmentException("Field not found: " + columnName + " in class: " + targetObject.getClass().getSimpleName(), null);
            }

            field.setAccessible(true);
            Class<?> fieldType = field.getType();

            if (fieldType == String.class) {
                field.set(targetObject, value);
            } else if (fieldType == Byte.class || fieldType == byte.class) {
                field.set(targetObject, Byte.parseByte(value));
            } else if (fieldType == Long.class || fieldType == long.class) {
                field.set(targetObject, Long.parseLong(value));
            } else if (fieldType == Integer.class || fieldType == int.class) {
                field.set(targetObject, Integer.parseInt(value));
            } else if (fieldType == Boolean.class || fieldType == boolean.class) {
                field.set(targetObject, Boolean.parseBoolean(value));
            } else {
                throw new Exceptions.FieldAssignmentException("Unsupported field type: " + fieldType.getName() + " for column: " + columnName, null);
            }
        } catch (Exception e) {
            throw new Exceptions.FieldAssignmentException("❌ Failed to set field: " + columnName, e);
        }
    }

}