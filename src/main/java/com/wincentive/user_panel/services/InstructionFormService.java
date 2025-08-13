package com.wincentive.user_panel.services;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.wincentive.user_panel.models.DynamicFormType;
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
    private final ObjectMapper objectMapper;

    public List<FormTypeResponse> getFormTypesByUserType(String userType) {
        List<DynamicFormType> formTypes = formTypeRepository.findWithFieldsByUserTypeAndStatus(userType, 1);

        return formTypes.stream().map(formType -> {
            List<FormFieldResponse> fieldResponses = formType.getFields().stream().map(field -> {
                Map<String, Object> validationMap = parseJson(field.getValidationRules());
                Map<String, Object> visibilityMap = parseJson(field.getVisibilityRules());

                return FormFieldResponse.builder()
                        .autoId(field.getAutoId())
                        .label(Optional.ofNullable(field.getLabel()).orElse(""))
                        .type(Optional.ofNullable(field.getType()).orElse(""))
                        .placeHolder(Optional.ofNullable(field.getPlaceHolder()).orElse(""))
                        .options(parseOptions(field.getOptions()))
                        .status(Optional.ofNullable(field.getStatus()).orElse(0))
                        .formShowType(Optional.ofNullable(field.getFormShowType()).orElse(""))
                        .formSaveType(Optional.ofNullable(field.getFormSaveType()).orElse(""))
                        .isEditable(Optional.ofNullable(field.getIsEditable()).orElse("0"))
                        .visibilityRules(visibilityMap)
                        .validationRules(validationMap)
                        .sequence(Optional.ofNullable(field.getSequence()).orElse(0))
                        .typeId(field.getFormType().getAutoId().intValue())
                        .fieldValue(Optional.ofNullable(field.getFieldValue()).orElse(""))
                        .saveColumnName(Optional.ofNullable(field.getSaveColumnName()).orElse(""))
                        .build();
            }).toList();

            return FormTypeResponse.builder()
                    .autoId(formType.getAutoId())
                    .formName(Optional.ofNullable(formType.getFormName()).orElse(""))
                    .type(Optional.ofNullable(formType.getType()).orElse(""))
                    .descriptions(Optional.ofNullable(formType.getDescriptions()).orElse(""))
                    .sequence(Optional.ofNullable(formType.getSequence()).orElse(0))
                    .status(Optional.ofNullable(formType.getStatus()).orElse(0))
                    .userType(Optional.ofNullable(formType.getUserType()).orElse(""))
                    .fields(fieldResponses)
                    .build();
        }).toList();
    }

    private Map<String, Object> parseJson(String json) {
        if (json == null || json.trim().isEmpty()) return new HashMap<>();
        try {
            return objectMapper.readValue(json, Map.class);
        } catch (Exception e) {
            return new HashMap<>();
        }
    }

    private List<Map<String, Object>> parseOptions(String optionsJson) {
        if (optionsJson == null || optionsJson.trim().isEmpty()) {
            return new ArrayList<>();
        }
        try {
            return objectMapper.readValue(optionsJson, List.class);
        } catch (Exception e) {
            return new ArrayList<>();
        }
    }
}
