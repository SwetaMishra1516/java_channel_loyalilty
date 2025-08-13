package com.wincentive.user_panel.services;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.wincentive.user_panel.utilities.Exceptions;
import com.wincentive.user_panel.constants.AppConstants;
import com.wincentive.user_panel.response_dto.BaseApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;
import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
import java.io.File;
import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Collections;
import java.util.List;

@Service
@RequiredArgsConstructor
public class FileUploadService {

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

    private final RestTemplate restTemplate;

    public BaseApiResponse uploadFiles(List<MultipartFile> myList, String uniqueId) {
        List<File> tempFiles = new ArrayList<>();

        try {
            if (uniqueId == null) {
                uniqueId = awsUniqueId;
            }
            String jsonPayload = String.format("{\"uniqueId\": \"%s\"}", uniqueId);
            String encryptedClientData = getEncrypted(jsonPayload);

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
                    tempFiles.add(tempFile);
                }
            }

            HttpEntity<MultiValueMap<String, Object>> requestEntity = new HttpEntity<>(body, headers);
            ResponseEntity<String> response = restTemplate.postForEntity(awsBaseUrl, requestEntity, String.class);

            if (response.getStatusCode() == HttpStatus.OK) {
                ObjectMapper objectMapper = new ObjectMapper();
                JsonNode listNode = objectMapper.readTree(response.getBody()).path("data").path("list");

                return BaseApiResponse.builder().success(AppConstants.SUCCESS).status(AppConstants.STATUS_OK).message(AppConstants.CREATED_DATA).data(Collections.singletonMap("list", listNode)).build();
            } else {
                throw new Exceptions.ExternalServiceCallException(AppConstants.RETURN_STATUS + response.getStatusCode());
            }
        } catch (Exception e) {
            return BaseApiResponse.builder().message(e.getMessage()).status(AppConstants.STATUS_BAD).success(AppConstants.FAILURE).build();
        } finally {
            for (File file : tempFiles) {
                if (file.exists()) {
                    file.delete();
                }
            }
        }
    }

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
}