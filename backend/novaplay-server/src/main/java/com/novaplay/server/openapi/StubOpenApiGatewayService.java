package com.novaplay.server.openapi;

import com.novaplay.common.openapi.OpenApiGatewayService;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.Map;

/**
 * OpenAPI gateway stub for scaffold phase.
 */
@Service
public class StubOpenApiGatewayService implements OpenApiGatewayService {

    @Override
    public boolean verifySignature(String accessKeyId, String timestamp, String nonce, String signature, String body) {
        return false;
    }

    @Override
    public boolean checkRateLimit(String accessKeyId, String apiPath) {
        return true;
    }

    @Override
    public Map<String, Object> getAppCredentials(String accessKeyId) {
        return Collections.emptyMap();
    }
}
