package com.wincentive.user_panel.services;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.wincentive.user_panel.models.DynamicVarForWhatsAppTemplates;
import com.wincentive.user_panel.models.UsersData;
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
import com.fasterxml.jackson.core.JsonProcessingException;


//@Service
//@RequiredArgsConstructor
//public class WhatsAppBotService {
//
//    private final RequestDecryptor requestDecryptor;
//    private final UserService userService;
//    private final WhatsAppTemplateRepository templateRepository;
//    private final ObjectMapper objectMapper;
//    private final UsersDataRepository usersDataRepository;
//    private final DynamicVarForWhatsAppTemplatesRepository dynamicVarForWhatsAppTemplatesRepository;
//
//    @Value("${whatsAppChatBot.api.url}")
//    private String chatBotUrl;
//    @Value("${chatBot.encryption.saltKey}")
//    private String saltKey;
//    @Value("${chatBot.projectId}")
//    private String projId;
//
//    public void processUserStatus(ChecksumRequest request) throws Exception {
//        UserStatusRequest body = requestDecryptor.decryptWithFixedKey(request.getChecksum(), UserStatusRequest.class);
//        String phoneNumber = body.extractPhoneNumber();
//        String statusCode = userService.getUserStatusByPhoneNumber(phoneNumber);
//        String templateName = mapStatusToTemplate(statusCode);
//
//        if ("approved".equals(templateName)) {
//            usersDataRepository.findByMobileNumber(phoneNumber).ifPresent(user -> {
//            });
//        }
//
//        Optional<WhatsAppTemplate> templateOpt = templateRepository.findByTemplatesName(templateName);
//
//        String intraktRegisteredTemplate = templateOpt.map(WhatsAppTemplate::getIntraktRegisteredTemplate).orElse("NO_TEMPLATE_FOUND");
//
//        int dynamicVars = templateOpt.map(WhatsAppTemplate::getDynamicVariablesForTemplate).map(val -> {
//                    try {
//                        return Integer.parseInt(val);
//                    } catch (NumberFormatException e) {
//                        return 0;
//                    }
//                }).orElse(0);
//
//        Map<String, Object> requestBody = new LinkedHashMap<>();
//        requestBody.put("type", "message_received");
//        Map<String, Object> data = new LinkedHashMap<>();
//        data.put("user", Map.of("phone_number", phoneNumber));
//        Map<String, Object> message = new LinkedHashMap<>();
//        message.put("template", intraktRegisteredTemplate);
//
//        if (dynamicVars == 0) {
//            message.put("templateType", "static");
//            message.put("components", new ArrayList<>());
//        } else {
//            message.put("templateType", "dynamic_Variables");
//            List<Map<String, Object>> components = new ArrayList<>();
//            Map<String, Object> bodyComponent = new LinkedHashMap<>();
//            bodyComponent.put("type", "body");
//
//            List<Map<String, Object>> parameters = new ArrayList<>();
//
//            Long templateId = templateOpt.map(WhatsAppTemplate::getAutoId).orElse(null);
//            if (templateId != null) {
//                List<DynamicVarForWhatsAppTemplates> vars = dynamicVarForWhatsAppTemplatesRepository.findByTemplateIdOrderByVarIndexAsc(templateId);
//                usersDataRepository.findByMobileNumber(phoneNumber).ifPresent(user -> {
//                    for (DynamicVarForWhatsAppTemplates var : vars) {
//                        try {
//                            Field field = user.getClass().getDeclaredField(var.getVarName());
//                            field.setAccessible(true);
//                            Object value = field.get(user);
//                            parameters.add(Map.of("type", "text", "text", value != null ? value.toString() : ""));
//                        } catch (NoSuchFieldException | IllegalAccessException e) {
//                            parameters.add(Map.of("type", "text", "text", ""));
//                        }
//                    }
//                });
//            }
//            bodyComponent.put("parameters", parameters);
//            components.add(bodyComponent);
//            message.put("components", components);
//        }
//
//        data.put("message", message);
//        requestBody.put("data", data);
//        String jsonPayload = objectMapper.writeValueAsString(requestBody);
//        CipherEncryption cipher = new CipherEncryption(saltKey);
//        String encryptedChecksum = cipher.encrypt(jsonPayload);
//
//        Map<String, Object> finalEncryptedRequest = new LinkedHashMap<>();
//        finalEncryptedRequest.put("checksum", encryptedChecksum);
//        finalEncryptedRequest.put("projectId", projId);
//        String encryptedJsonPayload = objectMapper.writeValueAsString(finalEncryptedRequest);
//        sendToExternalApi(encryptedJsonPayload);
//    }
//
//    private ResponseEntity<String> sendToExternalApi(String encryptedJsonPayload) {
//        RestTemplate restTemplate = new RestTemplate();
//        HttpHeaders headers = new HttpHeaders();
//        headers.setContentType(MediaType.APPLICATION_JSON);
//        HttpEntity<String> entity = new HttpEntity<>(encryptedJsonPayload, headers);
//        try {
//            ResponseEntity<String> externalResponse = restTemplate.postForEntity(chatBotUrl, entity, String.class);
//            return ResponseEntity.ok(externalResponse.getBody());
//        } catch (Exception e) {
//            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error while calling external API: " + e.getMessage());
//        }
//    }
//
//    private String mapStatusToTemplate(String statusCode) {
////        if (statusCode == null) return "NO_DATA_FOUND";
//
//        switch (statusCode) {
//            case "0": return "pending";
//            case "1": return "approved";
//            case "2": return "reject";
//            case "3": return "blocked";
//            default: return "newUserRegistered";
//        }
//    }
//}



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

//    public void processUserStatus(ChecksumRequest request) throws Exception {
//        System.out.println(">>> Entered processUserStatus()");
//
//        // Step 1: Decrypt incoming request
//        UserStatusRequest body = requestDecryptor.decryptWithFixedKey(request.getChecksum(), UserStatusRequest.class);
//        System.out.println(">>> Decrypted UserStatusRequest: " + body);
//
//        // Step 2: Extract phone number and status
//        String phoneNumber = body.extractPhoneNumber();
//        String statusCode = userService.getUserStatusByPhoneNumber(phoneNumber);
//        System.out.println(">>> Phone Number: " + phoneNumber + ", Status Code: " + statusCode);
//
//        // Step 3: Map status code to template
//        String templateName = mapStatusToTemplate(statusCode);
//        System.out.println(">>> Mapped Template Name: " + templateName);
//
//        if ("approved".equals(templateName)) {
//            usersDataRepository.findByMobileNumber(phoneNumber).ifPresent(user -> {
//                System.out.println(">>> Found approved user in DB: " + user);
//            });
//        }
//
//        // Step 4: Get WhatsApp template from DB
//        Optional<WhatsAppTemplate> templateOpt = templateRepository.findByTemplatesName(templateName);
//        System.out.println(">>> Template Found: " + templateOpt.isPresent());
//
//        String intraktRegisteredTemplate = templateOpt.map(WhatsAppTemplate::getIntraktRegisteredTemplate).orElse("NO_TEMPLATE_FOUND");
//        System.out.println(">>> Template Value: " + intraktRegisteredTemplate);
//
//        int dynamicVars = templateOpt.map(WhatsAppTemplate::getDynamicVariablesForTemplate).map(val -> {
//            try {
//                return Integer.parseInt(val);
//            } catch (NumberFormatException e) {
//                System.out.println(">>> Invalid dynamic var value: " + val);
//                return 0;
//            }
//        }).orElse(0);
//
//        System.out.println(">>> Dynamic Variables Count: " + dynamicVars);
//
//        // Step 5: Build request body for chatbot API
//        Map<String, Object> requestBody = new LinkedHashMap<>();
//        requestBody.put("type", "message_received");
//
//        Map<String, Object> data = new LinkedHashMap<>();
//        data.put("user", Map.of("phone_number", phoneNumber));
//
//        Map<String, Object> message = new LinkedHashMap<>();
//        message.put("template", intraktRegisteredTemplate);
//
////        if (dynamicVars == 0) {
////            System.out.println(">>> Using Static Template");
////            message.put("templateType", "static");
////            message.put("components", new ArrayList<>());
////        } else {
////            System.out.println(">>> Using Dynamic Template");
////            message.put("templateType", "dynamic_Variables");
////
////            List<Map<String, Object>> components = new ArrayList<>();
////            Map<String, Object> bodyComponent = new LinkedHashMap<>();
////            bodyComponent.put("type", "body");
////
////            List<Map<String, Object>> parameters = new ArrayList<>();
////            Long templateId = templateOpt.map(WhatsAppTemplate::getAutoId).orElse(null);
////
////            if (templateId != null) {
////                System.out.println(">>> Fetching dynamic vars for Template ID: " + templateId);
////                List<DynamicVarForWhatsAppTemplates> vars = dynamicVarForWhatsAppTemplatesRepository.findByTemplateIdOrderByVarIndexAsc(templateId);
////
////                usersDataRepository.findByMobileNumber(phoneNumber).ifPresent(user -> {
////                    System.out.println(">>> Populating dynamic variables for user: " + user);
////                    for (DynamicVarForWhatsAppTemplates var : vars) {
////                        try {
////                            Field field = user.getClass().getDeclaredField(var.getVarName());
////                            field.setAccessible(true);
////                            Object value = field.get(user);
////                            parameters.add(Map.of("type", "text", "text", value != null ? value.toString() : ""));
////                            System.out.println(">>> Dynamic Var: " + var.getVarName() + " = " + value);
////                        } catch (NoSuchFieldException | IllegalAccessException e) {
////                            System.out.println(">>> Error reading dynamic var: " + var.getVarName() + " => " + e.getMessage());
////                            parameters.add(Map.of("type", "text", "text", ""));
////                        }
////                    }
////                });
////            }
////
////            bodyComponent.put("parameters", parameters);
////            components.add(bodyComponent);
////            message.put("components", components);
////        }
//
//
//        if (dynamicVars == 0) {
//            System.out.println(">>> Using Static Template");
//            message.put("templateType", "static");
//            message.put("components", new ArrayList<>());
//        } else {
//            System.out.println(">>> Using Dynamic Template");
//            message.put("templateType", "dynamic_Variables");
//
//            List<Map<String, Object>> components = new ArrayList<>();
//            Long templateId = templateOpt.map(WhatsAppTemplate::getAutoId).orElse(null);
//
//            System.out.println(">>> Template ID: " + templateId);
//
//            if (templateId != null) {
//                System.out.println(">>> Template ID inside: " + templateId);
//                List<DynamicVarForWhatsAppTemplates> vars =
//                        dynamicVarForWhatsAppTemplatesRepository.findByTemplateIdOrderByVarIndexAsc(templateId);
//                System.out.println(">>> Dynamic vars: " + vars);
//                Optional<UsersData> userOpt = usersDataRepository.findByMobileNumber(phoneNumber);
//
//                if (userOpt.isPresent()) {
//                    UsersData user = userOpt.get();
//                    System.out.println(">>> Populating dynamic variables for user: " + user);
//
//                    Map<String, List<Map<String, Object>>> groupedParams = new LinkedHashMap<>();
//
//                    for (DynamicVarForWhatsAppTemplates var : vars) {
//                        try {
//                            Field field = user.getClass().getDeclaredField(var.getVarName());
//                            field.setAccessible(true);
//                            Object value = field.get(user);
//
//                            String componentType = var.getComponentType();
//                            String paramType = var.getParamType();
//
//                            Map<String, Object> param = new LinkedHashMap<>();
//                            param.put("type", paramType);
//
//                            if ("text".equals(paramType)) {
//                                param.put("text", value != null ? value.toString() : "");
//                            } else if ("payload".equals(paramType)) {
//                                param.put("payload", value != null ? value.toString() : "");
//                            } else if ("url".equals(paramType)) {
//                                param.put("url", value != null ? value.toString() : "");
//                            }
//
//                            groupedParams
//                                    .computeIfAbsent(componentType + "_" + var.getVarIndex(), k -> new ArrayList<>())
//                                    .add(param);
//
//                        } catch (Exception e) {
//                            // fallback if field not found
//                            String fallbackValue = "[NOT_FOUND:" + var.getVarName() + "]";
//                            Map<String, Object> param = new LinkedHashMap<>();
//                            param.put("type", var.getParamType());
//                            param.put(var.getParamType(), fallbackValue);
//
//                            groupedParams
//                                    .computeIfAbsent(var.getComponentType() + "_" + var.getVarIndex(), k -> new ArrayList<>())
//                                    .add(param);
//                        }
//                    }
//
//                    // Build final components list
//                    for (Map.Entry<String, List<Map<String, Object>>> entry : groupedParams.entrySet()) {
//                        String[] keyParts = entry.getKey().split("_");
//                        String compType = keyParts[0];
//                        String compIndex = keyParts.length > 1 ? keyParts[1] : "0";
//
//                        Map<String, Object> comp = new LinkedHashMap<>();
//                        comp.put("type", compType);
//
//                        if ("button".equals(compType)) {
//                            comp.put("sub_type", "url"); // can come from DB later
//                            comp.put("index", compIndex);
//                        }
//
//                        comp.put("parameters", entry.getValue());
//                        components.add(comp);
//                    }
//
//                } else {
//                    Map<String, Object> payload = new LinkedHashMap<>();
//                    payload.put("messaging_product", "whatsapp");
//                    payload.put("recipient_type", "individual");
//                    payload.put("to", phoneNumber); // example: "917732993995"
//                    payload.put("type", "template");
//
//// Template object
//                    Map<String, Object> template = new LinkedHashMap<>();
//                    template.put("name", "bandhan_registration");
//
//                    Map<String, Object> language = new LinkedHashMap<>();
//                    language.put("code", "en");
//                    template.put("language", language);
//
//// Button component
//                    Map<String, Object> buttonComp = new LinkedHashMap<>();
//                    buttonComp.put("type", "button");
//                    buttonComp.put("sub_type", "url");
//                    buttonComp.put("index", "0");
//
//                    List<Map<String, Object>> buttonParams = new ArrayList<>();
//                    Map<String, Object> buttonParam = new LinkedHashMap<>();
//                    buttonParam.put("type", "payload");
//                    buttonParam.put("payload", "https://benepik.com"); // fixed URL
//                    buttonParams.add(buttonParam);
//
//                    buttonComp.put("parameters", buttonParams);
//
//// Add component into template
//                    template.put("components", List.of(buttonComp));
//
//// Add template into main payload
//                    payload.put("template", template);
//
//// 🔹 Final JSON
//                    String finalJson = new ObjectMapper().writeValueAsString(payload);
//                    System.out.println(">>> Final WhatsApp Payload: " + finalJson);
//
//                }
//
//                message.put("components", components);
//            }
//
//
//            data.put("message", message);
//            requestBody.put("data", data);
//
//            // Step 6: Convert to JSON
//            String jsonPayload = objectMapper.writeValueAsString(requestBody);
//            System.out.println(">>> Final JSON Payload (Before Encryption): " + jsonPayload);
//
//            // Step 7: Encrypt payload
//            CipherEncryption cipher = new CipherEncryption(saltKey);
//            String encryptedChecksum = cipher.encrypt(jsonPayload);
//            System.out.println(">>> Encrypted Payload: " + encryptedChecksum);
//
//            Map<String, Object> finalEncryptedRequest = new LinkedHashMap<>();
//            finalEncryptedRequest.put("checksum", encryptedChecksum);
//            finalEncryptedRequest.put("projectId", projId);
//
//            String encryptedJsonPayload = objectMapper.writeValueAsString(finalEncryptedRequest);
//            System.out.println(">>> Final Encrypted Request Sent to API: " + encryptedJsonPayload);
//
//            // Step 8: Call external API
//            sendToExternalApi(encryptedJsonPayload);
//        }
//    }








@Value("${app.name}")
private String appName;

public void processUserStatus(ChecksumRequest request) throws Exception {
    System.out.println(">>> Entered processUserStatus()");

    // Step 1: Decrypt incoming request
    UserStatusRequest body = requestDecryptor.decryptWithFixedKey(
            request.getChecksum(), UserStatusRequest.class);
    System.out.println(">>> Decrypted UserStatusRequest: " + body);

    // Step 2: Extract phone number & status
    String phoneNumber = body.extractPhoneNumber();
    String statusCode = userService.getUserStatusByPhoneNumber(phoneNumber);
    System.out.println(">>> Phone Number: " + phoneNumber + ", Status Code: " + statusCode);

    // Step 3: Map status to template
    String templateName;
    if("Registration successful".equals(body.getBody())){
        templateName = "succesfulRegistered";
    }else {
        templateName  = mapStatusToTemplate(statusCode);
    }

    System.out.println(">>> Mapped Template Name: " + templateName);


    if ("approved".equals(templateName)) {
        usersDataRepository.findByMobileNumber(phoneNumber)
                .ifPresent(user -> System.out.println(">>> Found approved user in DB: " + user));
    }

    // Step 4: Fetch WhatsApp template from DB
    Optional<WhatsAppTemplate> templateOpt = templateRepository.findByTemplatesName(templateName);
    System.out.println(">>> Template Found: " + templateOpt.isPresent());

    String intraktRegisteredTemplate = templateOpt
            .map(WhatsAppTemplate::getIntraktRegisteredTemplate)
            .orElse("NO_TEMPLATE_FOUND");
    System.out.println(">>> Template Value: " + intraktRegisteredTemplate);

    int dynamicVars = templateOpt
            .map(WhatsAppTemplate::getDynamicVariablesForTemplate)
            .map(this::safeParseInt)
            .orElse(0);
    System.out.println(">>> Dynamic Variables Count: " + dynamicVars);

    // Step 5: Build payload (branch based on user presence + dynamic vars)
    String finalJson;
    Optional<UsersData> userOpt = usersDataRepository.findByMobileNumber(phoneNumber);

    if (userOpt.isEmpty()) {
        System.out.println(">>> User not found -> send registration template");
        // User not found -> send registration template
        finalJson = buildRegistrationPayload(phoneNumber);
    } else if (dynamicVars == 0) {
        System.out.println(">>> Static template (no dynamic vars)");
        // Static template (no dynamic vars)
        finalJson = buildStaticTemplatePayload(phoneNumber, intraktRegisteredTemplate);
    } else {
        // Dynamic template (fetch vars from DB)
        System.out.println(">>> Dynamic template (fetch vars from DB)");
        Long templateId = templateOpt.map(WhatsAppTemplate::getAutoId).orElse(null);
        finalJson = buildDynamicTemplatePayload(phoneNumber, userOpt.get(), templateId, intraktRegisteredTemplate);
    }

    System.out.println(">>> Final JSON Payload (Before Encryption): " + finalJson);

    // Step 6: Encrypt & send
    CipherEncryption cipher = new CipherEncryption(saltKey);
    String encryptedChecksum = cipher.encrypt(finalJson);

    Map<String, Object> finalEncryptedRequest = Map.of(
            "checksum", encryptedChecksum,
            "projectId", projId
    );

    String encryptedJsonPayload = objectMapper.writeValueAsString(finalEncryptedRequest);
    System.out.println(">>> Final Encrypted Request Sent to API: " + encryptedJsonPayload);

    sendToExternalApi(encryptedJsonPayload);
}








    private int safeParseInt(String val) {
        try {
            return Integer.parseInt(val);
        } catch (NumberFormatException e) {
            System.out.println(">>> Invalid dynamic var value: " + val);
            return 0;
        }
    }

    private String buildRegistrationPayload(String phoneNumber) throws JsonProcessingException {
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("messaging_product", "whatsapp");
        payload.put("recipient_type", "individual");
        payload.put("to", phoneNumber);
        payload.put("type", "template");

        Map<String, Object> template = new LinkedHashMap<>();
        template.put("name", "bandhan_registration");
        template.put("language", Map.of("code", "en"));

        Map<String, Object> buttonComp = new LinkedHashMap<>();
        buttonComp.put("type", "button");
        buttonComp.put("sub_type", "url");
        buttonComp.put("index", "0");

        Map<String, Object> buttonParam = new LinkedHashMap<>();
        buttonParam.put("type", "payload");
        buttonParam.put("payload", "https://benepik.in/pwa/WinCentive/?mobile=" + phoneNumber);

        buttonComp.put("parameters", List.of(buttonParam));
        template.put("components", List.of(buttonComp));
        payload.put("template", template);

        return objectMapper.writeValueAsString(payload);
    }


    private String buildStaticTemplatePayload(String phoneNumber, String templateName) throws JsonProcessingException {
        Map<String, Object> requestBody = new LinkedHashMap<>();
        requestBody.put("messaging_product", "whatsapp");
        requestBody.put("recipient_type", "individual");
        requestBody.put("to", phoneNumber.startsWith("+") ? phoneNumber : "+" + phoneNumber);
        requestBody.put("type", "template");

        Map<String, Object> template = new LinkedHashMap<>();
        template.put("name", templateName);

        Map<String, String> language = new LinkedHashMap<>();
        language.put("code", "en");
        template.put("language", language);

        requestBody.put("template", template);

        return objectMapper.writeValueAsString(requestBody);
    }







//    private String buildStaticTemplatePayload(String phoneNumber, String templateName) throws JsonProcessingException {
//        Map<String, Object> requestBody = new LinkedHashMap<>();
//        requestBody.put("type", "message_received");
//
//        Map<String, Object> data = new LinkedHashMap<>();
//        data.put("user", Map.of("phone_number", phoneNumber));
//
//        Map<String, Object> message = new LinkedHashMap<>();
//        message.put("template", templateName);
//        message.put("templateType", "static");
//        message.put("components", new ArrayList<>());
//
//        data.put("message", message);
//        requestBody.put("data", data);
//
//        return objectMapper.writeValueAsString(requestBody);
//    }

//    private String buildDynamicTemplatePayload(
//            String phoneNumber, UsersData user, Long templateId, String templateName) throws JsonProcessingException {
//
//        List<Map<String, Object>> components = new ArrayList<>();
//        if (templateId != null) {
//            List<DynamicVarForWhatsAppTemplates> vars =
//                    dynamicVarForWhatsAppTemplatesRepository.findByTemplateIdOrderByVarIndexAsc(templateId);
//
//            Map<String, List<Map<String, Object>>> groupedParams = new LinkedHashMap<>();
//
//            for (DynamicVarForWhatsAppTemplates var : vars) {
//                try {
//                    Field field = user.getClass().getDeclaredField(var.getVarName());
//                    field.setAccessible(true);
//                    Object value = field.get(user);
//
//                    Map<String, Object> param = new LinkedHashMap<>();
//                    param.put("type", var.getParamType());
//
//                    switch (var.getParamType()) {
//                        case "text" -> param.put("text", value != null ? value.toString() : "");
//                        case "payload" -> param.put("payload", value != null ? value.toString() : "");
//                        case "url" -> param.put("url", value != null ? value.toString() : "");
//                    }
//
//                    groupedParams
//                            .computeIfAbsent(var.getComponentType() + "_" + var.getVarIndex(), k -> new ArrayList<>())
//                            .add(param);
//
//                } catch (Exception e) {
//                    String fallbackValue = "[NOT_FOUND:" + var.getVarName() + "]";
//                    Map<String, Object> param = Map.of("type", var.getParamType(), var.getParamType(), fallbackValue);
//
//                    groupedParams
//                            .computeIfAbsent(var.getComponentType() + "_" + var.getVarIndex(), k -> new ArrayList<>())
//                            .add(param);
//                }
//            }
//
//            // Convert grouped params -> components
//            for (Map.Entry<String, List<Map<String, Object>>> entry : groupedParams.entrySet()) {
//                String[] keyParts = entry.getKey().split("_");
//                String compType = keyParts[0];
//                String compIndex = keyParts.length > 1 ? keyParts[1] : "0";
//
//                Map<String, Object> comp = new LinkedHashMap<>();
//                comp.put("type", compType);
//
//                if ("button".equals(compType)) {
//                    comp.put("sub_type", "url"); // future: make dynamic
//                    comp.put("index", compIndex);
//                }
//
//                comp.put("parameters", entry.getValue());
//                components.add(comp);
//            }
//        }
//
//        Map<String, Object> requestBody = new LinkedHashMap<>();
//        requestBody.put("type", "message_received");
//
//        Map<String, Object> data = new LinkedHashMap<>();
//        data.put("user", Map.of("phone_number", phoneNumber));
//
//        Map<String, Object> message = new LinkedHashMap<>();
//        message.put("template", templateName);
//        message.put("templateType", "dynamic_Variables");
//        message.put("components", components);
//
//        data.put("message", message);
//        requestBody.put("data", data);
//
//        return objectMapper.writeValueAsString(requestBody);
//    }


    private String buildDynamicTemplatePayload(
            String phoneNumber, UsersData user, Long templateId, String templateName) throws JsonProcessingException {

        List<Map<String, Object>> components = new ArrayList<>();
        if (templateId != null) {
            List<DynamicVarForWhatsAppTemplates> vars =
                    dynamicVarForWhatsAppTemplatesRepository.findByTemplateIdOrderByVarIndexAsc(templateId);

            Map<String, List<Map<String, Object>>> groupedParams = new LinkedHashMap<>();

            for (DynamicVarForWhatsAppTemplates var : vars) {
                try {
                    Object value;

                    if ("App Name".equalsIgnoreCase(var.getVarName())) {
                        // ✅ special case: load from properties
                        value = appName;
                    } else {
                        // default: read from UsersData
                        Field field = user.getClass().getDeclaredField(var.getVarName());
                        field.setAccessible(true);
                        value = field.get(user);
                    }

                    Map<String, Object> param = new LinkedHashMap<>();
                    param.put("type", var.getParamType());

                    switch (var.getParamType()) {
                        case "text" -> param.put("text", value != null ? value.toString() : "");
                        case "payload" -> param.put("payload", value != null ? value.toString() : "");
                        case "url" -> param.put("url", value != null ? value.toString() : "");
                    }

//                    groupedParams
//                            .computeIfAbsent(var.getComponentType() + "_" + var.getVarIndex(), k -> new ArrayList<>())
//                            .add(param);

                    String groupKey;
                    if ("button".equalsIgnoreCase(var.getComponentType())) {
                        groupKey = var.getComponentType() + "_" + var.getVarIndex(); // keep index for buttons
                    } else {
                        groupKey = var.getComponentType(); // only one body, header, footer
                    }

                    groupedParams
                            .computeIfAbsent(groupKey, k -> new ArrayList<>())
                            .add(param);

                } catch (Exception e) {
                    String fallbackValue = "[NOT_FOUND:" + var.getVarName() + "]";
                    Map<String, Object> param = Map.of("type", var.getParamType(), var.getParamType(), fallbackValue);

                    groupedParams
                            .computeIfAbsent(var.getComponentType() + "_" + var.getVarIndex(), k -> new ArrayList<>())
                            .add(param);
                }
            }

            // Convert grouped params -> components
            for (Map.Entry<String, List<Map<String, Object>>> entry : groupedParams.entrySet()) {
                String[] keyParts = entry.getKey().split("_");
                String compType = keyParts[0];
                String compIndex = keyParts.length > 1 ? keyParts[1] : "0";

                Map<String, Object> comp = new LinkedHashMap<>();
                comp.put("type", compType);

                if ("button".equals(compType)) {
                    comp.put("sub_type", "url"); // TODO: make dynamic
                    comp.put("index", compIndex);
                }

                comp.put("parameters", entry.getValue());
                components.add(comp);
            }
        }

        // ✅ Build correct WhatsApp payload
        Map<String, Object> template = new LinkedHashMap<>();
        template.put("name", templateName);
        template.put("language", Map.of("code", "en")); // or pass dynamically
        template.put("components", components);

        Map<String, Object> requestBody = new LinkedHashMap<>();
        requestBody.put("messaging_product", "whatsapp");
        requestBody.put("recipient_type", "individual");
        requestBody.put("to", phoneNumber);
        requestBody.put("type", "template");
        requestBody.put("template", template);

        return objectMapper.writeValueAsString(requestBody);
    }






    private ResponseEntity<String> sendToExternalApi(String encryptedJsonPayload) {
        System.out.println(">>> Sending payload to external API: " + chatBotUrl);

        RestTemplate restTemplate = new RestTemplate();
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<String> entity = new HttpEntity<>(encryptedJsonPayload, headers);

        try {
            ResponseEntity<String> externalResponse = restTemplate.postForEntity(chatBotUrl, entity, String.class);
            System.out.println(">>> External API Response: " + externalResponse.getBody());
            return ResponseEntity.ok(externalResponse.getBody());
        } catch (Exception e) {
            System.out.println(">>> Error while calling external API: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error while calling external API: " + e.getMessage());
        }
    }

    private String mapStatusToTemplate(String statusCode) {
        if (statusCode == null) {
            System.out.println(">>> Status Code is NULL, defaulting to newUserRegistered");
            return "newUserRegistered";
        }

        switch (statusCode) {
            case "0": return "pending";
            case "1": return "approved";
            case "2": return "reject";
            case "3": return "blocked";
            default:
                System.out.println(">>> Unknown Status Code: " + statusCode + ", using newUserRegistered");
                return "newUserRegistered";
        }
    }
}
