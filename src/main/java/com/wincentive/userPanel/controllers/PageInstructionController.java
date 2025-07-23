package com.wincentive.userPanel.controllers;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.wincentive.userPanel.configurations.EncryptDecrypt;
import com.wincentive.userPanel.requestDTO.CommonRequest;
import com.wincentive.userPanel.responseDTO.PageInstructionResponseDTO;
import com.wincentive.userPanel.services.PageInstructionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/instruction")
public class PageInstructionController {

    @Autowired
    private PageInstructionService pageInstructionService;

    @Autowired
    private EncryptDecrypt encryptDecrypt;

    @PostMapping("/get")
    public ResponseEntity<Map<String, Object>> getInstructions(@RequestBody Map<String, String> body) {
        Map<String, Object> response = new HashMap<>();
        ObjectMapper mapper = new ObjectMapper();

        try {
            String checksum = body.get("checksum");
            String decryptedJson = encryptDecrypt.decryptText(checksum);

            CommonRequest request = mapper.readValue(decryptedJson, CommonRequest.class);
            String userType = request.getUserType();

            List<PageInstructionResponseDTO> instructions = pageInstructionService.getInstructionsByUserType(userType);

            response.put("status", "200");
            response.put("success", 1);
            response.put("message", "Successfully Created");
            response.put("data", instructions);
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            e.printStackTrace();
            response.put("status", "500");
            response.put("success", 0);
            response.put("message", "Error: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
}
