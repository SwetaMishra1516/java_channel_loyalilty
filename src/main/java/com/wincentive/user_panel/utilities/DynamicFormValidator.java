package com.wincentive.user_panel.utilities;

import com.wincentive.user_panel.constants.AppConstants;
import com.wincentive.user_panel.request_dto.FormFieldRequest;
import com.wincentive.user_panel.request_dto.InstructionFormRequest;
import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

@Service
public class DynamicFormValidator {

    public List<String> validateDynamicFields(List<InstructionFormRequest> formList) {
        List<String> errors = new ArrayList<>();

        for (InstructionFormRequest form : formList) {
            for (FormFieldRequest field : form.getFields()) {
                Map<String, Object> rules = field.getValidationRules();
                Object value = field.getFieldValue();
                String label = field.getLabel();

                if (rules != null) {

                    Map<String, Object> required = (Map<String, Object>) rules.get("required");
                    if (required != null && Boolean.TRUE.equals(required.get(AppConstants.VALUE)) && (value == null || value.toString().trim().isEmpty())) {
                        errors.add(label + ": " + required.getOrDefault(AppConstants.MESSAGE, label + " is required."));
                        continue;
                    }

                    if (value != null && !value.toString().trim().isEmpty()) {
                        String stringValue = value.toString();

                        Map<String, Object> pattern = (Map<String, Object>) rules.get("pattern");
                        if (pattern != null && pattern.containsKey(AppConstants.VALUE)) {
                            String regex = pattern.get(AppConstants.VALUE).toString();
                            if (!Pattern.matches(regex, stringValue)) {
                                errors.add(label + ": " + pattern.getOrDefault(AppConstants.MESSAGE, "Invalid format."));
                            }
                        }

                        Map<String, Object> maxLength = (Map<String, Object>) rules.get("maxLength");
                        if (maxLength != null && maxLength.containsKey(AppConstants.VALUE)) {
                            int max = (int) maxLength.get(AppConstants.VALUE);
                            if (stringValue.length() > max) {
                                errors.add(label + ": " + maxLength.getOrDefault(AppConstants.MESSAGE, "Exceeds max length of " + max));
                            }
                        }

                        Map<String, Object> minLength = (Map<String, Object>) rules.get("minLength");
                        if (minLength != null && minLength.containsKey(AppConstants.VALUE)) {
                            int min = (int) minLength.get(AppConstants.VALUE);
                            if (stringValue.length() < min) {
                                errors.add(label + ": " + minLength.getOrDefault(AppConstants.MESSAGE, "Minimum " + min + " characters required"));
                            }
                        }

                        Map<String, Object> minCharSearch = (Map<String, Object>) rules.get("minCharactersToSearch");
                        if (minCharSearch != null && minCharSearch.containsKey(AppConstants.VALUE)) {
                            int min = (int) minCharSearch.get(AppConstants.VALUE);
                            if (stringValue.length() < min) {
                                errors.add(label + ": " + minCharSearch.getOrDefault(AppConstants.MESSAGE, "Enter at least " + min + " characters"));
                            }
                        }

                        Map<String, Object> selectionRequired = (Map<String, Object>) rules.get("selectionRequired");
                        if (selectionRequired != null && Boolean.TRUE.equals(selectionRequired.get(AppConstants.VALUE)) && stringValue.isEmpty()) {
                            errors.add(label + ": " + selectionRequired.getOrDefault(AppConstants.MESSAGE, "Selection required."));
                        }

//                        Map<String, Object> optionsRule = (Map<String, Object>) rules.get("options");
//                        if (optionsRule != null && optionsRule.containsKey(AppConstants.VALUE)) {
//                            List<String> allowed = (List<String>) optionsRule.get(AppConstants.VALUE);
//                            if (!allowed.contains(stringValue)) {
//                                errors.add(label + ": " + optionsRule.getOrDefault(AppConstants.MESSAGE, "Invalid option selected."));
//                            }
//                        }
                    }
                }
            }
        }

        return errors;
    }
}
