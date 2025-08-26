package com.wincentive.user_panel.services;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.wincentive.user_panel.models.WhatsAppTemplate;
import com.wincentive.user_panel.read_repo.WhatsAppTemplateRepository;
import com.wincentive.user_panel.request_dto.ChecksumRequest;
import com.wincentive.user_panel.request_dto.UserStatusRequest;
import com.wincentive.user_panel.utilities.CipherEncryption;
import com.wincentive.user_panel.utilities.RequestDecryptor;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import java.util.LinkedHashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class WhatsAppBotService {

    private final RequestDecryptor requestDecryptor;
    private final UserService userService;
    private final WhatsAppTemplateRepository templateRepository;
    private final ObjectMapper objectMapper;

    public void processUserStatus(ChecksumRequest request) throws Exception {
        UserStatusRequest body = requestDecryptor.decryptWithFixedKey(request.getChecksum(), UserStatusRequest.class);
        String phoneNumber = body.extractPhoneNumber();
        String statusCode = userService.getUserStatusByPhoneNumber(phoneNumber);
        String templateName = mapStatusToTemplate(statusCode);

        String intraktRegisteredTemplate = templateRepository.findByTemplatesName(templateName).map(WhatsAppTemplate::getIntraktRegisteredTemplate).orElse("NO_TEMPLATE_FOUND");

        Map<String, Object> requestBody = new LinkedHashMap<>();
        requestBody.put("type", "message_received");

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("user", Map.of("phone_number", phoneNumber));
        data.put("message", Map.of("template", intraktRegisteredTemplate));
        requestBody.put("data", data);

        String jsonPayload = objectMapper.writeValueAsString(requestBody);
        System.out.println("Plain JSON Payload = " + jsonPayload);

        CipherEncryption cipher = new CipherEncryption("tHeApAcHe2578934");
        String encryptedChecksum = cipher.encrypt(jsonPayload);

        Map<String, Object> finalEncryptedRequest = new LinkedHashMap<>();
        finalEncryptedRequest.put("checksum", encryptedChecksum);
        finalEncryptedRequest.put("projectId", 141);

        String encryptedJsonPayload = objectMapper.writeValueAsString(finalEncryptedRequest);
        System.out.println("Encrypted Payload = " + encryptedJsonPayload);

        sendToExternalApi(encryptedJsonPayload);
    }

    private void sendToExternalApi(String encryptedJsonPayload) {
        String targetUrl = "https://benepik.in/javaWhatsAppBot/commonProjectsChatReply";
        RestTemplate restTemplate = new RestTemplate();
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<String> entity = new HttpEntity<>(encryptedJsonPayload, headers);
        ResponseEntity<String> externalResponse = restTemplate.postForEntity(targetUrl, entity, String.class);

        System.out.println(" externalResponse = " + externalResponse);
    }

    private String mapStatusToTemplate(String statusCode) {
        if (statusCode == null) return "NO_DATA_FOUND";

        switch (statusCode) {
            case "0": return "pending";
            case "1": return "approved";
            case "2": return "reject";
            case "3": return "blocked";
            default: return "newUserRegistered";
        }
    }
}
