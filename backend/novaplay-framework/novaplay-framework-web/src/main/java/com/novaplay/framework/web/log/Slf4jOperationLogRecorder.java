package com.novaplay.framework.web.log;

import com.novaplay.common.log.OperationLogRecord;
import com.novaplay.common.log.OperationLogRecorder;
import lombok.extern.slf4j.Slf4j;

/**
 * Default recorder that writes operation logs to the application log.
 *
 * <p>The audit module can replace it later with a persistent
 * implementation by exposing its own {@link OperationLogRecorder} bean.
 */
@Slf4j
public class Slf4jOperationLogRecorder implements OperationLogRecorder {

    @Override
    public void record(OperationLogRecord record) {
        log.info("OPERATION module={} action={} operatorId={} success={} cost={}ms ip={} params={}",
                record.getModule(), record.getAction(), record.getOperatorId(),
                record.isSuccess(), record.getCostMillis(), record.getClientIp(), record.getParams());
    }
}
