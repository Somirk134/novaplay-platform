package com.novaplay.common.log;

/**
 * Pluggable sink for operation log records.
 *
 * <p>The framework provides a logging-based default; the audit module may
 * later provide a persistent implementation without touching the aspect.
 */
public interface OperationLogRecorder {

    void record(OperationLogRecord record);
}
