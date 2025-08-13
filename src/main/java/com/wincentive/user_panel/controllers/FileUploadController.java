package com.wincentive.user_panel.controllers;

import com.wincentive.user_panel.constants.AppConstants;
import com.wincentive.user_panel.response_dto.BaseApiResponse;
import com.wincentive.user_panel.services.FileUploadService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.util.List;

@CrossOrigin(origins = "*")
@RestController
@RequiredArgsConstructor
@RequestMapping(AppConstants.BASE_API)
public class FileUploadController {

    private final FileUploadService fileUploadService;

    @PostMapping(AppConstants.FILE_UPLOAD)
    public ResponseEntity<BaseApiResponse> uploadOnS3(@RequestParam(value = "file", required = false) List<MultipartFile> myList, @RequestParam(value = "uniqueId", required = false) String uniqueId) {
        try {
            BaseApiResponse uploadedData = fileUploadService.uploadFiles(myList, uniqueId);
            return ResponseEntity.ok(uploadedData);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(BaseApiResponse.builder().status(AppConstants.STATUS_ERROR).success(AppConstants.FAILURE).message("Error while uploading files: " + e.getMessage()).build());
        }
    }
}