package com.novaplay.common.log;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Marks a method whose invocation should be recorded as an operation log.
 *
 * <p>Interpreted by the operation log aspect in
 * {@code novaplay-framework-web} and forwarded to the pluggable
 * {@link OperationLogRecorder}.
 */
@Documented
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface OperationLog {

    /**
     * Business module name, e.g. "system".
     */
    String module() default "";

    /**
     * Action name, e.g. "create-config".
     */
    String action() default "";

    /**
     * Whether to record method arguments (disable for sensitive payloads).
     */
    boolean recordParams() default true;
}
