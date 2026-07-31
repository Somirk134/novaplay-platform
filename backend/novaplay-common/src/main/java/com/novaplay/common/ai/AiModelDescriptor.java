package com.novaplay.common.ai;

import java.io.Serial;
import java.io.Serializable;

/**
 * Model metadata abstraction used for routing and quota control.
 */
public record AiModelDescriptor(
        String provider,
        String modelId,
        String displayName,
        int maxTokens,
        boolean streaming) implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;
}
