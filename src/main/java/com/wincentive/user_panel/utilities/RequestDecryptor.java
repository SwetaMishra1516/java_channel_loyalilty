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

    public <T> T decryptWithFixedKey(String checksum, Class<T> clazz) throws Exception {
        CipherEncryption cipher = new CipherEncryption("tHeApAcHe2578934"); // fixed key
        String decryptedJson = cipher.decrypt(checksum);
        return objectMapper.readValue(decryptedJson, clazz);
    }

}
