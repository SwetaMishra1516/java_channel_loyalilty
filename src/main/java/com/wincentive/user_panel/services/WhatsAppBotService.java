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
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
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

    public void processUserStatus(ChecksumRequest request) throws Exception {
        UserStatusRequest body = requestDecryptor.decryptWithFixedKey(request.getChecksum(), UserStatusRequest.class);
        String phoneNumber = body.extractPhoneNumber();
        String statusCode = userService.getUserStatusByPhoneNumber(phoneNumber);
        String templateName = mapStatusToTemplate(statusCode);

        // ✅ Agar approved mila toh user ka pura data console pe sout karo
        if ("approved".equals(templateName)) {
            usersDataRepository.findByMobileNumber(phoneNumber).ifPresent(user -> {
                System.out.println("✅ Approved User Full Data = " + user);
            });
        }

        Optional<WhatsAppTemplate> templateOpt = templateRepository.findByTemplatesName(templateName);

        String intraktRegisteredTemplate = templateOpt.map(WhatsAppTemplate::getIntraktRegisteredTemplate)
                .orElse("NO_TEMPLATE_FOUND");

        int dynamicVars = templateOpt
                .map(WhatsAppTemplate::getDynamicVariablesForTemplate)
                .map(val -> {
                    try {
                        return Integer.parseInt(val);
                    } catch (NumberFormatException e) {
                        return 0;
                    }
                })
                .orElse(0);

        Map<String, Object> requestBody = new LinkedHashMap<>();
        requestBody.put("type", "message_received");

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("user", Map.of("phone_number", phoneNumber));

        Map<String, Object> message = new LinkedHashMap<>();
        message.put("template", intraktRegisteredTemplate);

        if (dynamicVars == 0) {
            // ✅ Static Template
            message.put("templateType", "static");
            message.put("components", new ArrayList<>()); // empty list
        } else {
            // ✅ Dynamic Template
            message.put("templateType", "dynamic_Variables");

            List<Map<String, Object>> components = new ArrayList<>();
            Map<String, Object> bodyComponent = new LinkedHashMap<>();
            bodyComponent.put("type", "body");

            List<Map<String, Object>> parameters = new ArrayList<>();

            // yaha templateId lo
            Long templateId = templateOpt.map(WhatsAppTemplate::getAutoId).orElse(null);
            if (templateId != null) {
                List<DynamicVarForWhatsAppTemplates> vars =
                        dynamicVarForWhatsAppTemplatesRepository.findByTemplateIdOrderByVarIndexAsc(templateId);

                usersDataRepository.findByMobileNumber(phoneNumber).ifPresent(user -> {
                    for (DynamicVarForWhatsAppTemplates var : vars) {
                        try {
                            Field field = user.getClass().getDeclaredField(var.getVarName());
                            field.setAccessible(true);
                            Object value = field.get(user);

                            parameters.add(Map.of(
                                    "type", "text",
                                    "text", value != null ? value.toString() : ""
                            ));
                        } catch (NoSuchFieldException | IllegalAccessException e) {
                            parameters.add(Map.of(
                                    "type", "text",
                                    "text", ""   // agar field missing hai toh blank bhej do
                            ));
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
