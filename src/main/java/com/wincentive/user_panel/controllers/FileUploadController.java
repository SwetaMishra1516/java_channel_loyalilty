package com.wincentive.user_panel.controllers;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.wincentive.user_panel.configurations.Exceptions;
import com.wincentive.user_panel.constants.AppConstants;
import com.wincentive.user_panel.response_dto.BaseApiResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.http.*;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;
import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
import java.io.File;
import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.util.Base64;
import java.util.Collections;
import java.util.List;

@RestController
@RequestMapping(AppConstants.BASE_API)
public class FileUploadController {
    @Value("${aws.baseUrl}")
    private String awsBaseUrl;

    @Value("${aws.uniqueId}")
    private String awsUniqueId;

    @Value("${aws.pathName}")
    private String awsPathName;

    @Value("${aws.clientId}")
    private String awsClientId;

    @Value("${encryption.cipher.algorithm.file}")
    private String encryptionCipherAlgorithm;

    @Value("${encryption.file.salt}")
    private String saltValue;

    @Value("${encryption.algorithm}")
    private String algorithm;

    private String getEncrypted(String plainText) {
        if (plainText == null) {
            throw new IllegalArgumentException("Input text cannot be null");
        }
        Key saltKey = getSalt();
        try {
            Cipher cipher = Cipher.getInstance(encryptionCipherAlgorithm);
            cipher.init(Cipher.ENCRYPT_MODE, saltKey);
            byte[] encodedValue = cipher.doFinal(plainText.getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(encodedValue);
        } catch (Exception e) {
            throw new Exceptions.EncryptionException("Failed to encrypt data", e);
        }
    }

    private Key getSalt() {
        return new SecretKeySpec(saltValue.getBytes(StandardCharsets.UTF_8), algorithm);
    }

    @RequestMapping(AppConstants.FILE_UPLOAD)
    public ResponseEntity<BaseApiResponse> uploadOnS3(
            @RequestParam(value = "file", required = false) List<MultipartFile> myList,
            @RequestParam(value = "uniqueId", required = false) String uniqueId) {
        try {
            String url = awsBaseUrl;

            if (uniqueId == null) {
                uniqueId = awsUniqueId;
            }
            String jsonPayload = "{\"uniqueId\": \"" + uniqueId + "\"}";

            String encryptedClientData = getEncrypted(jsonPayload);

            RestTemplate restTemplate = new RestTemplate();
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.MULTIPART_FORM_DATA);

            MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
            body.add("pathName", awsPathName);
            body.add("clientId", awsClientId);
            body.add("clientData", encryptedClientData);

            if (myList != null && !myList.isEmpty()) {
                for (MultipartFile multipartFile : myList) {
                    File tempFile = File.createTempFile("upload", multipartFile.getOriginalFilename());
                    multipartFile.transferTo(tempFile);
                    body.add("list", new FileSystemResource(tempFile));
                }
            }

            HttpEntity<MultiValueMap<String, Object>> requestEntity = new HttpEntity<>(body, headers);
            ResponseEntity<String> response = restTemplate.postForEntity(url, requestEntity, String.class);

            if (response.getStatusCode() == HttpStatus.OK) {
                ObjectMapper objectMapper = new ObjectMapper();
                JsonNode responseData = objectMapper.readTree(response.getBody());

                JsonNode listNode = responseData.path("data").path("list");
                BaseApiResponse baseApiResponse = new BaseApiResponse();
                baseApiResponse.setSuccess(AppConstants.SUCCESS);
                baseApiResponse.setStatus(AppConstants.STATUS_OK);
                baseApiResponse.setMessage(AppConstants.CREATED_DATA);
                baseApiResponse.setData(Collections.singletonMap("list", listNode));

                return new ResponseEntity<>(baseApiResponse, HttpStatus.OK);
            } else {
                throw new Exceptions.ExternalServiceCallException(AppConstants.RETURN_STATUS + response.getStatusCode());
            }
        } catch (Exception e) {
            BaseApiResponse baseApiResponse = new BaseApiResponse();
            baseApiResponse.setMessage(e.getMessage());
            baseApiResponse.setStatus(AppConstants.STATUS_BAD);
            baseApiResponse.setSuccess(AppConstants.FAILURE);
            return new ResponseEntity<>(baseApiResponse, HttpStatus.CONFLICT);
        }
    }
}