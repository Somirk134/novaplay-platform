package com.novaplay.framework.ai.service;

import com.novaplay.common.ai.AiGatewayService;

/**
 * Stub AI gateway for scaffold phase.
 */
public class StubAiGatewayService implements AiGatewayService {

    @Override
    public AiResponse chat(AiRequest request) {
        return new AiResponse("AI gateway stub - not implemented", request.model(), 0, 0);
    }
}
