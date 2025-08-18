package com.wincentive.user_panel.utilities;

import com.wincentive.user_panel.request_dto.ChecksumRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class RequestUtil {

    @Autowired
    private RequestDecryptor requestDecryptor;

    public <T> T decrypt(ChecksumRequest request, Class<T> clazz) throws Exception {
        return requestDecryptor.decryptRequest(request.getChecksum(), clazz);
    }
}
