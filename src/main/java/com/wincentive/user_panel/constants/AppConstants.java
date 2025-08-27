package com.wincentive.user_panel.constants;

public class AppConstants {

    public static final String BASE_API = "/channelLoyality";

    public static final String HEALTH_CHECK = "/healthcheck";
    public static final String GET_INSTRUCTIONS = "/getInstructions";
    public static final String GET_FORM_DATA = "/getFormDataByUserType";
    public static final String SEND_OTP = "/sendOtp";
    public static final String SAVE_FORM_DATA = "/saveFormData";
    public static final String DEALER_SEARCH = "/dealerSearch";
    public static final String GET_FOOTER = "/getFooter";
    public static final String FILE_UPLOAD = "/fileUpload";
    public static final String GET_PIN_CODE = "/getLocationFromPinCode";
    public static final String WHATSAPP_REPLY = "/whatsAppChatReply";

    public static final String SUCCESS_MESSAGE = "Successfully Fetched";
    public static final String OTP_SUCCESS = "OTP sent successfully";
    public static final String OTP_VERIFIED = "Your OTP is verified, thank you";
    public static final String OTP_FAILED = "Invalid OTP Code Entered";
    public static final String OTP_EXPIRED = "Your Otp is Expired";
    public static final String SAVE_SUCCESS = "Your registration request is sent for approval.";
    public static final String ERROR_PREFIX = "Error: ";
    public static final String MISSING_USER_TYPE = "userType is missing";
    public static final String MISSING_DEALER_SEARCH_TEXT = "please enter distributorName or shopName or mobileNumber to find data";
    public static final String FETCH_SUCCESS = "Footer fetched successfully";
    public static final String CREATED_DATA = "File Uploaded SuccessFully";
    public static final String RETURN_STATUS = "External API returned status: ";
    public static final String NO_PIN_CODE = "Wrong pinCode Number";
    public static final String FETCH_LOCATION = "Fetched location successfully";
    public static final String EXCEPTIONS = "Exception: ";
    public static final String NO_DATA_FOUND = "No instruction found";
    public static final String VALIDATION_FAILED = "Validation failed";
    public static final String REGISTRATION_OTP = "WinCentive App Registration Otp";
    public static final String NO_DATA = "No data found";
    public static final String NO_DEALER = "No dealer found";
    public static final String DIGIT_PIN_CODE = "Invalid Pin Code. Please enter a valid 6-digit pin code.";
    public static final String INVALID_USER_TYPE = "Invalid user type";
    public static final String VALUE = "value";
    public static final String MESSAGE = "message";
    public static final String APPROVED_LOGIN = "Your registration is already approved , Kindly login ";
    public static final String ALREADY_PENDING = "Your registration is already in the pending status , kindly wait for the approval ";
    public static final String BLOCKED_PAGE = "Your account has been limited. Please contact your distributor or sales representative for assistance ";
    public static final String REJECTED_CASE = "You are already registered , please check your already submitted data !! ";

    public static final String HEALTHY_MESSAGE = " ------------ I'm a healthy project of that person ------------- \uD83C\uDF89 ";

    public static final String STATUS_OK = "200";
    public static final String STATUS_BAD = "400";
    public static final String STATUS_ERROR = "500";

    public static final int SUCCESS = 1;
    public static final int FAILURE = 0;

    public static final int ACTIVE_STATUS = 1;

    private AppConstants() {

    }
}