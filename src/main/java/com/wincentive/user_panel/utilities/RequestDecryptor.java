package com.wincentive.user_panel.utilities;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import java.io.IOException;

@Component
@RequiredArgsConstructor
public class RequestDecryptor {

    private final EncryptDecrypt encryptDecrypt;
    private final ObjectMapper objectMapper;

    public <T> T decryptRequest(String checksum, Class<T> clazz) throws IOException {
        String decryptedJson = encryptDecrypt.decryptText(checksum);
        return objectMapper.readValue(decryptedJson, clazz);
    }
}
