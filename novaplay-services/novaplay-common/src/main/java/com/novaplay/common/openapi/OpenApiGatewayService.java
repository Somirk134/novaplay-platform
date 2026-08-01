package com.novaplay.common.openapi;

import java.util.Map;

/**
 * Unified OpenAPI gateway contract for third-party integrations.
 */
public interface OpenApiGatewayService {

    boolean verifySignature(String accessKeyId, String timestamp, String nonce, String signature, String body);

    boolean checkRateLimit(String accessKeyId, String apiPath);

    Map<String, Object> getAppCredentials(String accessKeyId);
}
