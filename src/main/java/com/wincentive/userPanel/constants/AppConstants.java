package com.wincentive.userPanel.constants;

public class AppConstants {

    // Base URL
    public static final String BASE_API = "/channelLoyality";

    // Controller Paths
    public static final String GET_INSTRUCTIONS = "/getInstructions";
    public static final String GET_FORM_DATA = "/getFormDataByUserType";
    public static final String SEND_OTP = "/sendOtp";
    public static final String SAVE_FORM_DATA = "/saveFormData";
    public static final String DEALER_SEARCH = "/dealerSearch";

    // Success and Error Messages
    public static final String SUCCESS_MESSAGE = "Successfully Fetched";
    public static final String OTP_SUCCESS = "OTP sent successfully";
    public static final String OTP_VERIFIED = "Your OTP is verified, thank you";
    public static final String OTP_FAILED = "Invalid or expired OTP";
    public static final String SAVE_SUCCESS = "Your registration request is sent for approval.";
    public static final String ERROR_PREFIX = "Error: ";
    public static final String MISSING_USER_TYPE = "userType is missing";
    public static final String MISSING_STATUS = "Status is missing";
    public static final String MISSING_DEALER_SEARCH_TEXT = "please serach the dealer";

    // Status Codes
    public static final String STATUS_OK = "200";
    public static final String STATUS_BAD = "400";
    public static final String STATUS_ERROR = "500";

    // Common flags
    public static final int SUCCESS = 1;
    public static final int FAILURE = 0;

    // Other
    public static final String NO_DATA_FOUND = "No instruction found";

    private AppConstants() {
        // Prevent instantiation
    }
}