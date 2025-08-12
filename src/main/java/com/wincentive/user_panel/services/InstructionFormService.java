package com.wincentive.user_panel.services;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.wincentive.user_panel.models.DynamicFormField;
import com.wincentive.user_panel.models.DynamicFormType;
import com.wincentive.user_panel.read_repo.FormFieldRepository;
import com.wincentive.user_panel.read_repo.FormTypeRepository;
import com.wincentive.user_panel.response_dto.FormFieldResponse;
import com.wincentive.user_panel.response_dto.FormTypeResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.*;

@Service
@RequiredArgsConstructor
public class InstructionFormService {

    private final FormTypeRepository formTypeRepository;
    private final FormFieldRepository formFieldRepository;
    private final ObjectMapper objectMapper;

    public List<FormTypeResponse> getFormTypesByUserType(String userType) {
        List<DynamicFormType> formTypes = formTypeRepository.findByUserTypeAndStatus(userType , 1);
        List<FormTypeResponse> responseList = new ArrayList<>();

        for (DynamicFormType formType : formTypes) {
            List<DynamicFormField> fields = formFieldRepository.findByTypeIdAndStatus(formType.getAutoId().intValue() , 1);

            List<FormFieldResponse> fieldResponses = fields.stream().map(field -> {
                Map<String, Object> validationMap = new HashMap<>();
                Map<String, Object> visibilityMap = new HashMap<>();
                try {
                    String validationRules = field.getValidationRules();
                    String visibilityRules = field.getVisibilityRules();
                    if (validationRules != null && !validationRules.trim().isEmpty()) {
                        validationMap = objectMapper.readValue(validationRules, Map.class);
                    }
                    if (visibilityRules != null && !visibilityRules.trim().isEmpty()) {
                        visibilityMap = objectMapper.readValue(visibilityRules, Map.class);
                    }
                } catch (Exception e) {
//                    return e.getMessage();
                    System.out.println(" //");
                }
                return FormFieldResponse.builder()
                        .autoId(field.getAutoId())
                        .label(Optional.ofNullable(field.getLabel()).orElse(""))
                        .type(Optional.ofNullable(field.getType()).orElse(""))
                        .placeHolder(Optional.ofNullable(field.getPlaceHolder()).orElse(""))
                        .options(parseOptions(field.getOptions()))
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

    private List<Map<String, Object>> parseOptions(String optionsJson) {
        try {
            return objectMapper.readValue(optionsJson, List.class);
        } catch (Exception e) {
            return new ArrayList<>();
        }
    }

}
