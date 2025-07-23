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
import java.util.stream.Collectors;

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
                            .label(field.getLabel())
                            .type(field.getType())
                            .placeHolder(field.getPlaceHolder())
                            .options(field.getOptions())
                            .status(field.getStatus())
                            .fieldValue(field.getFieldValue())
                            .formShowType(field.getFormShowType())
                            .formSaveType(field.getFormSaveType())
                            .isEditable(field.getIsEditable())
                            .build()
            ).collect(Collectors.toList());

            FormTypeResponse response = FormTypeResponse.builder()
                    .autoId(formType.getAutoId())
                    .formName(formType.getFormName())
                    .type(formType.getType())
                    .descriptions(formType.getDescriptions())
                    .sequence(formType.getSequence())
                    .status(formType.getStatus())
                    .userType(formType.getUserType())
                    .fields(fieldResponses)
                    .build();

            responseList.add(response);
        }

        return responseList;
    }
}
