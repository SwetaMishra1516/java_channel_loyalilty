package com.wincentive.userPanel.controllers;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.wincentive.userPanel.requestDTO.CommonRequest;
import com.wincentive.userPanel.configurations.EncryptDecrypt;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import java.util.Map;

@RestController
public class HealthCheck {
    @GetMapping("channelLoyality/healthcheck")
    public String healthCheck() {
        return "I'm healthy project";
    }

    @Autowired
    EncryptDecrypt encryptDecrypt;

    @PostMapping("/all")
    public String healthCheck(@RequestBody Map<String, String> body) {
        String checksum = body.get("checksum");
        String decryptedJson = encryptDecrypt.decryptText(checksum);
        ObjectMapper mapper = new ObjectMapper();
        try {
            CommonRequest request = mapper.readValue(decryptedJson, CommonRequest.class);
            System.out.println("adminCode: " + request.getAdminCode());
            return "All are good";
        } catch (Exception e) {
            e.printStackTrace();
            return "Failed to parse decrypted data: " + e.getMessage();
        }
    }

}
