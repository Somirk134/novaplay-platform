package com.novaplay.common.ai;

import java.util.Map;

/**
 * Unified AI gateway service contract.
 */
public interface AiGatewayService {

    AiResponse chat(AiRequest request);

    record AiRequest(String model, String prompt, Map<String, Object> parameters) {
    }

    record AiResponse(String content, String model, long tokensUsed, long latencyMs) {
    }
}
