package com.wincentive.userPanel.controllers;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.wincentive.userPanel.configurations.EncryptDecrypt;
import com.wincentive.userPanel.requestDTO.InstructionPageRequest;
import com.wincentive.userPanel.responseDTO.BaseApiResponse;
import com.wincentive.userPanel.responseDTO.FormTypeResponse;
import com.wincentive.userPanel.services.InstructionFormService;
import com.wincentive.userPanel.services.PageInstructionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/channelLoyality")
public class PageInstructionController {

    @Autowired
    private PageInstructionService pageInstructionService;
    @Autowired
    private InstructionFormService instructionFormService;
    @Autowired
    private EncryptDecrypt encryptDecrypt;

    @PostMapping("/getInstructions")
    public ResponseEntity<BaseApiResponse> getInstructions(@RequestBody Map<String, String> requestBody) {
        try {
            String checksum = requestBody.get("checksum");
            String decryptedJson = encryptDecrypt.decryptText(checksum);

            ObjectMapper mapper = new ObjectMapper();
            InstructionPageRequest body = mapper.readValue(decryptedJson, InstructionPageRequest.class);

            if (body.getStatus() == null || body.getStatus().trim().isEmpty()) {
                throw new IllegalArgumentException("Status is missing");
            }
            Integer status = Integer.parseInt(body.getStatus());
            String instruction = pageInstructionService.getMainInstructionByUserTypeAndStatus(body.getUserType(), status);

            return ResponseEntity.ok(
                    BaseApiResponse.builder().status("200").success(1).message("Successfully Fetched").data(instruction != null ? instruction : "No instruction found").build());
        } catch (Exception e) {
            e.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(
                    BaseApiResponse.builder().status("500").success(0).message("Error: " + e.getMessage()).data(null).build());
        }
    }

    @PostMapping("/getFormDataByUserType")
    public ResponseEntity<BaseApiResponse> getFormData(@RequestBody Map<String, String> requestBody) {
        try {
            String checksum = requestBody.get("checksum");
            if (checksum == null || checksum.trim().isEmpty()) {
                throw new IllegalArgumentException("Checksum is missing");
            }

            String decryptedJson = encryptDecrypt.decryptText(checksum); // 🟢 Decrypt checksum
            ObjectMapper mapper = new ObjectMapper();

            // 🟢 Map decrypted JSON to a request DTO
            InstructionPageRequest request = mapper.readValue(decryptedJson, InstructionPageRequest.class);

            if (request.getUserType() == null || request.getUserType().trim().isEmpty()) {
                throw new IllegalArgumentException("userType is missing");
            }

            // 🟢 Get data from service
            List<FormTypeResponse> data = instructionFormService.getFormTypesByUserType(request.getUserType());

            return ResponseEntity.ok(
                    BaseApiResponse.builder()
                            .status("200")
                            .success(1)
                            .message("Successfully Fetched")
                            .data(data)
                            .build()
            );
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(
                    BaseApiResponse.builder()
                            .status("500")
                            .success(0)
                            .message("Error: " + e.getMessage())
                            .data(null)
                            .build()
            );
        }
    }

}
