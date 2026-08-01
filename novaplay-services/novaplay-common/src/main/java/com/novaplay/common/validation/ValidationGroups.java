package com.novaplay.common.validation;

/**
 * Standard validation groups for Jakarta Bean Validation.
 */
public interface ValidationGroups {

    /**
     * Validation applied when creating a resource.
     */
    interface Create {
    }

    /**
     * Validation applied when updating a resource.
     */
    interface Update {
    }

    /**
     * Validation applied when querying resources.
     */
    interface Query {
    }

    /**
     * Validation applied when deleting a resource.
     */
    interface Delete {
    }
}
