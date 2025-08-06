package com.wincentive.user_panel.constants;

public class AppConstants {

    public static final String BASE_API = "/channelLoyality";

    public static final String GET_INSTRUCTIONS = "/getInstructions";
    public static final String GET_FORM_DATA = "/getFormDataByUserType";
    public static final String SEND_OTP = "/sendOtp";
    public static final String SAVE_FORM_DATA = "/saveFormData";
    public static final String DEALER_SEARCH = "/dealerSearch";
    public static final String GET_FOOTER = "/getFooter";
    public static final String FILE_UPLOAD = "/fileUpload";
    public static final String GET_PIN_CODE = "/getLocationFromPinCode";
    public static final String HANDLE_ADMIN_ACTIONS = "/handlingAdminAction";
    public static final String GET_USER_DETAILS = "/getUserDetails";
    public static final String UPDATE_USER_DETAILS = "/updateUserStatus";

    public static final String SUCCESS_MESSAGE = "Successfully Fetched";
    public static final String OTP_SUCCESS = "OTP sent successfully";
    public static final String OTP_VERIFIED = "Your OTP is verified, thank you";
    public static final String OTP_FAILED = "Invalid or expired OTP";
    public static final String SAVE_SUCCESS = "Your registration request is sent for approval.";
    public static final String ERROR_PREFIX = "Error: ";
    public static final String MISSING_USER_TYPE = "userType is missing";
    public static final String MISSING_DEALER_SEARCH_TEXT = "please serach the dealer";
    public static final String FETCH_SUCCESS = "Footer fetched successfully";
    public static final String NO_FOOTER = "No active footer found";
    public static final String STATUS_MISSING = "Status is missing";
    public static final String CREATED_DATA = "Create Data SuccessFully";
    public static final String RETURN_STATUS = "External API returned status: ";
    public static final String NO_PIN_CODE = "No data found for given pinCode";
    public static final String FETCH_LOCATION = "Fetched location successfully";
    public static final String EXCEPTIONS = "Exception: ";
    public static final String WENT_WRONG = "Something went wrong";
    public static final String UPDATED = "User status updated successfully";
    public static final String USER_NOT_FOUND = "User not found with ID: ";
    public static final String APPROVED = "User approved successfully";
    public static final String PENDING = "User pending successfully";
    public static final String REJECTED = "User rejected successfully";
    public static final String BLOCKED = "User blocked successfully";
    public static final String INVALID_OTP = "Invalid request — sendOtp must be 0 or 1";
    public static final String NO_VALID = "No uniqueIds provided";
    public static final String STATIC_OTP = "OTP is only supported for static mobile number 7009561961";
    public static final String OTP_SENT = "Otp sent to your mobile number successfully";
    public static final String NOT_OTP = "Invalid OTP";
    public static final String NO_DATA_FOUND = "No instruction found";
    public static final String EMAIL_SUBJECT = "Registration Verification Code for WinCentive";
    public static final String CHECKSUM = "checksum";
    public static final String VALIDATION_FAILED = "Validation failed";
    public static final String REGISTRATION_OTP = "WinCentive App Registration Otp";
    public static final String NO_DATA = "No data found";
    public static final String DIGIT_PIN_CODE = "Invalid Pin Code. Please enter a valid 6-digit pin code.";

    public static final String STATUS_OK = "200";
    public static final String STATUS_BAD = "400";
    public static final String STATUS_ERROR = "500";

    public static final int SUCCESS = 1;
    public static final int FAILURE = 0;

    private AppConstants() {

    }
}