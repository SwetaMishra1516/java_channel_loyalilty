package com.wincentive.userPanel.services;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.wincentive.userPanel.models.DynamicFormField;
import com.wincentive.userPanel.models.DynamicFormType;
import com.wincentive.userPanel.repositories.FormFieldRepository;
import com.wincentive.userPanel.repositories.FormTypeRepository;
import com.wincentive.userPanel.responseDTO.FormFieldResponse;
import com.wincentive.userPanel.responseDTO.FormTypeResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.*;

@Service
@RequiredArgsConstructor
public class InstructionFormService {

    private final FormTypeRepository formTypeRepository;
    private final FormFieldRepository formFieldRepository;

    @Autowired
    private ObjectMapper objectMapper;

    public List<FormTypeResponse> getFormTypesByUserType(String userType) {
        List<DynamicFormType> formTypes = formTypeRepository.findByUserType(userType);
        List<FormTypeResponse> responseList = new ArrayList<>();

        for (DynamicFormType formType : formTypes) {
            List<DynamicFormField> fields = formFieldRepository.findByTypeId(formType.getAutoId().intValue());

            List<FormFieldResponse> fieldResponses = fields.stream().map(field -> {
                Map<String, Object> validationMap = null;
                Map<String, Object> visibilityMap = null;
                try {
                    String rules = field.getValidationRules();
                    String ruless = field.getVisibilityRules();
                    if (rules != null && !rules.trim().isEmpty()) {
                        validationMap = objectMapper.readValue(rules, Map.class);
                    }
                    if (ruless != null && !ruless.trim().isEmpty()) {
                        visibilityMap = objectMapper.readValue(ruless, Map.class);
                    }
                } catch (Exception e) {
                    validationMap = new HashMap<>();
                    visibilityMap = new HashMap<>();
                }
                return FormFieldResponse.builder()
                        .autoId(field.getAutoId())
                        .label(Optional.ofNullable(field.getLabel()).orElse(""))
                        .type(Optional.ofNullable(field.getType()).orElse(""))
                        .placeHolder(Optional.ofNullable(field.getPlaceHolder()).orElse(""))
                        .options(Optional.ofNullable(field.getOptions()).orElse(""))
                        .status(field.getStatus() != null ? field.getStatus() : 0)
                        .formShowType(Optional.ofNullable(field.getFormShowType()).orElse(""))
                        .formSaveType(Optional.ofNullable(field.getFormSaveType()).orElse(""))
                        .isEditable(Optional.ofNullable(field.getIsEditable()).orElse("0"))
                        .visibilityRules(visibilityMap)
                        .validationRules(validationMap)
                        .sequence(field.getSequence() != null ? field.getSequence() : 0)
                        .typeId(field.getTypeId())
                        .fieldValue(Optional.ofNullable(field.getFieldValue()).orElse(""))
                        .saveColumnName(Optional.ofNullable(field.getSaveColumnName()).orElse(""))
                        .build();
            }).toList();
            FormTypeResponse response = FormTypeResponse.builder()
                    .autoId(formType.getAutoId())
                    .formName(Optional.ofNullable(formType.getFormName()).orElse(""))
                    .type(Optional.ofNullable(formType.getType()).orElse(""))
                    .descriptions(Optional.ofNullable(formType.getDescriptions()).orElse(""))
                    .sequence(formType.getSequence() != null ? formType.getSequence() : 0)
                    .status(formType.getStatus() != null ? formType.getStatus() : 0)
                    .userType(Optional.ofNullable(formType.getUserType()).orElse(""))
                    .fields(fieldResponses)
                    .build();
            responseList.add(response);
        }
        return responseList;
    }

}
