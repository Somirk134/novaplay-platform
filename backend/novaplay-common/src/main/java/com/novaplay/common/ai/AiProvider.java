package com.novaplay.common.ai;

/**
 * Abstraction over a single AI model provider (OpenAI, DashScope, ...).
 *
 * <p>Interface only in this phase; no concrete provider may be integrated.
 */
public interface AiProvider {

    /**
     * Unique provider name, e.g. "openai".
     */
    String getName();

    /**
     * Whether this provider serves the given model ID.
     */
    boolean supports(String modelId);

    /**
     * Execute a chat completion through this provider.
     */
    AiGatewayService.AiResponse chat(AiGatewayService.AiRequest request);
}
