package com.wincentive.user_panel.services;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.wincentive.user_panel.models.DynamicVarForWhatsAppTemplates;
import com.wincentive.user_panel.models.WhatsAppTemplate;
import com.wincentive.user_panel.read_repo.DynamicVarForWhatsAppTemplatesRepository;
import com.wincentive.user_panel.read_repo.WhatsAppTemplateRepository;
import com.wincentive.user_panel.request_dto.ChecksumRequest;
import com.wincentive.user_panel.request_dto.UserStatusRequest;
import com.wincentive.user_panel.utilities.CipherEncryption;
import com.wincentive.user_panel.utilities.RequestDecryptor;
import com.wincentive.user_panel.write_repo.UsersDataRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import java.lang.reflect.Field;
import java.util.*;

@Service
@RequiredArgsConstructor
public class WhatsAppBotService {

    private final RequestDecryptor requestDecryptor;
    private final UserService userService;
    private final WhatsAppTemplateRepository templateRepository;
    private final ObjectMapper objectMapper;
    private final UsersDataRepository usersDataRepository;
    private final DynamicVarForWhatsAppTemplatesRepository dynamicVarForWhatsAppTemplatesRepository;

    @Value("${whatsAppChatBot.api.url}")
    private String chatBotUrl;
    @Value("${chatBot.encryption.saltKey}")
    private String saltKey;
    @Value("${chatBot.projectId}")
    private String projId;

    public void processUserStatus(ChecksumRequest request) throws Exception {
        UserStatusRequest body = requestDecryptor.decryptWithFixedKey(request.getChecksum(), UserStatusRequest.class);
        String phoneNumber = body.extractPhoneNumber();
        String statusCode = userService.getUserStatusByPhoneNumber(phoneNumber);
        String templateName = mapStatusToTemplate(statusCode);

        if ("approved".equals(templateName)) {
            usersDataRepository.findByMobileNumber(phoneNumber).ifPresent(user -> {
            });
        }

        Optional<WhatsAppTemplate> templateOpt = templateRepository.findByTemplatesName(templateName);

        String intraktRegisteredTemplate = templateOpt.map(WhatsAppTemplate::getIntraktRegisteredTemplate).orElse("NO_TEMPLATE_FOUND");

        int dynamicVars = templateOpt.map(WhatsAppTemplate::getDynamicVariablesForTemplate).map(val -> {
                    try {
                        return Integer.parseInt(val);
                    } catch (NumberFormatException e) {
                        return 0;
                    }
                }).orElse(0);

        Map<String, Object> requestBody = new LinkedHashMap<>();
        requestBody.put("type", "message_received");
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("user", Map.of("phone_number", phoneNumber));
        Map<String, Object> message = new LinkedHashMap<>();
        message.put("template", intraktRegisteredTemplate);

        if (dynamicVars == 0) {
            message.put("templateType", "static");
            message.put("components", new ArrayList<>());
        } else {
            message.put("templateType", "dynamic_Variables");
            List<Map<String, Object>> components = new ArrayList<>();
            Map<String, Object> bodyComponent = new LinkedHashMap<>();
            bodyComponent.put("type", "body");

            List<Map<String, Object>> parameters = new ArrayList<>();

            Long templateId = templateOpt.map(WhatsAppTemplate::getAutoId).orElse(null);
            if (templateId != null) {
                List<DynamicVarForWhatsAppTemplates> vars = dynamicVarForWhatsAppTemplatesRepository.findByTemplateIdOrderByVarIndexAsc(templateId);
                usersDataRepository.findByMobileNumber(phoneNumber).ifPresent(user -> {
                    for (DynamicVarForWhatsAppTemplates var : vars) {
                        try {
                            Field field = user.getClass().getDeclaredField(var.getVarName());
                            field.setAccessible(true);
                            Object value = field.get(user);
                            parameters.add(Map.of("type", "text", "text", value != null ? value.toString() : ""));
                        } catch (NoSuchFieldException | IllegalAccessException e) {
                            parameters.add(Map.of("type", "text", "text", ""));
                        }
                    }
                });
            }
            bodyComponent.put("parameters", parameters);
            components.add(bodyComponent);
            message.put("components", components);
        }

        data.put("message", message);
        requestBody.put("data", data);
        String jsonPayload = objectMapper.writeValueAsString(requestBody);
        CipherEncryption cipher = new CipherEncryption(saltKey);
        String encryptedChecksum = cipher.encrypt(jsonPayload);

        Map<String, Object> finalEncryptedRequest = new LinkedHashMap<>();
        finalEncryptedRequest.put("checksum", encryptedChecksum);
        finalEncryptedRequest.put("projectId", projId);
        String encryptedJsonPayload = objectMapper.writeValueAsString(finalEncryptedRequest);
        sendToExternalApi(encryptedJsonPayload);
    }

    private ResponseEntity<String> sendToExternalApi(String encryptedJsonPayload) {
        RestTemplate restTemplate = new RestTemplate();
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<String> entity = new HttpEntity<>(encryptedJsonPayload, headers);
        try {
            ResponseEntity<String> externalResponse = restTemplate.postForEntity(chatBotUrl, entity, String.class);
            return ResponseEntity.ok(externalResponse.getBody());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error while calling external API: " + e.getMessage());
        }
    }

    private String mapStatusToTemplate(String statusCode) {
//        if (statusCode == null) return "NO_DATA_FOUND";

        switch (statusCode) {
            case "0": return "pending";
            case "1": return "approved";
            case "2": return "reject";
            case "3": return "blocked";
            default: return "newUserRegistered";
        }
    }
}
