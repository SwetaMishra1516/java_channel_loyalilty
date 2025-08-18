package com.wincentive.user_panel.utilities;

import com.wincentive.user_panel.constants.AppConstants;
import com.wincentive.user_panel.response_dto.BaseApiResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

public class ResponseUtil {

    public static ResponseEntity<BaseApiResponse> success(Object data, String message) {
        return ResponseEntity.ok(BaseApiResponse.builder().status(AppConstants.STATUS_OK).success(AppConstants.SUCCESS).message(message).data(data).build());
    }

    public static ResponseEntity<BaseApiResponse> success(String message) {
        return success(null, message);
    }

    public static ResponseEntity<BaseApiResponse> error(String errorMessage) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(BaseApiResponse.builder().status(AppConstants.STATUS_ERROR).success(AppConstants.FAILURE).message(AppConstants.ERROR_PREFIX + errorMessage).data(null).build());
    }

    public static ResponseEntity<BaseApiResponse> badRequest(Object data, String message) {
        return ResponseEntity.badRequest().body(BaseApiResponse.builder().status(AppConstants.STATUS_BAD).success(AppConstants.FAILURE).message(message).data(data).build());
    }
}
