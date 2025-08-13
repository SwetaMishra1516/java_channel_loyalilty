package com.wincentive.user_panel.utilities;

import com.wincentive.user_panel.constants.AppConstants;

public class RequestValidator {

    public static void validateUserType(String userType) {
        if (userType == null || userType.trim().isEmpty()) {
            throw new IllegalArgumentException(AppConstants.MISSING_USER_TYPE);
        } else if (!userType.trim().matches("\\d+")) {
            throw new IllegalArgumentException(AppConstants.INVALID_USER_TYPE);
        }
    }

    public static void validateNotBlank(String value, String errorMessage) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(errorMessage);
        }
    }

    public static void validateNumeric(String value, String errorMessage) {
        if (value == null || !value.trim().matches("\\d+")) {
            throw new IllegalArgumentException(errorMessage);
        }
    }
}
