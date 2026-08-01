package com.novaplay.common.ai;

import java.util.Map;

/**
 * Prompt template abstraction.
 *
 * <p>Templates are identified by a stable ID and rendered with named
 * variables; storage and rendering strategy are decided by later phases.
 */
public interface PromptTemplate {

    /**
     * Stable template identifier, e.g. "companion.greeting".
     */
    String getTemplateId();

    /**
     * Render the template with the given variables.
     */
    String render(Map<String, Object> variables);
}
