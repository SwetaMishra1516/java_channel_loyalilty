package com.wincentive.userPanel.services;

import com.wincentive.userPanel.models.FormField;
import com.wincentive.userPanel.models.FormType;
import com.wincentive.userPanel.repositories.FormFieldRepository;
import com.wincentive.userPanel.repositories.FormTypeRepository;
import com.wincentive.userPanel.responseDTO.FormFieldResponse;
import com.wincentive.userPanel.responseDTO.FormTypeResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class InstructionFormService {

    private final FormTypeRepository formTypeRepository;
    private final FormFieldRepository formFieldRepository;

    public List<FormTypeResponse> getFormTypesByUserType(String userType) {
        List<FormType> formTypes = formTypeRepository.findByUserType(userType);
        List<FormTypeResponse> responseList = new ArrayList<>();

        for (FormType formType : formTypes) {
            List<FormField> fields = formFieldRepository.findByTypeId(formType.getAutoId().intValue());

            List<FormFieldResponse> fieldResponses = fields.stream().map(field ->
                    FormFieldResponse.builder()
                            .autoId(field.getAutoId())
                            .label(Optional.ofNullable(field.getLabel()).orElse(""))
                            .type(Optional.ofNullable(field.getType()).orElse(""))
                            .placeHolder(Optional.ofNullable(field.getPlaceHolder()).orElse(""))
                            .options(Optional.ofNullable(field.getOptions()).orElse(""))
                            .status(field.getStatus() != null ? field.getStatus() : 0)
                            .formShowType(Optional.ofNullable(field.getFormShowType()).orElse(""))
                            .formSaveType(Optional.ofNullable(field.getFormSaveType()).orElse(""))
                            .isEditable(Optional.ofNullable(field.getIsEditable()).orElse("0"))
                            .visibilityRules(Optional.ofNullable(field.getVisibilityRules()).orElse(""))
                            .validationRules(Optional.ofNullable(field.getValidationRules()).orElse(""))
                            .sequence(field.getSequence() != null ? field.getSequence() : 0)
                            .typeId(field.getTypeId())
                            .build()
            ).toList();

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
