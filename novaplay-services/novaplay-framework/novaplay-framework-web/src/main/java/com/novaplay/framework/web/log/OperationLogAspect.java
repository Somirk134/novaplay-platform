package com.novaplay.framework.web.log;

import com.novaplay.common.context.UserContext;
import com.novaplay.common.context.UserContextHolder;
import com.novaplay.common.log.OperationLog;
import com.novaplay.common.log.OperationLogRecord;
import com.novaplay.common.log.OperationLogRecorder;
import com.novaplay.common.util.JsonUtils;
import com.novaplay.common.util.TraceUtils;
import com.novaplay.framework.web.support.ServletUtils;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.stream.Collectors;

/**
 * Aspect that turns {@link OperationLog} annotated invocations into
 * {@link OperationLogRecord}s and hands them to the pluggable recorder.
 */
@Slf4j
@Aspect
@RequiredArgsConstructor
public class OperationLogAspect {

    private static final int MAX_PARAM_LENGTH = 2000;

    private final OperationLogRecorder recorder;

    @Around("@annotation(operationLog)")
    public Object around(ProceedingJoinPoint joinPoint, OperationLog operationLog) throws Throwable {
        long start = System.currentTimeMillis();
        Throwable error = null;
        try {
            return joinPoint.proceed();
        } catch (Throwable ex) {
            error = ex;
            throw ex;
        } finally {
            safeRecord(joinPoint, operationLog, start, error);
        }
    }

    private void safeRecord(ProceedingJoinPoint joinPoint, OperationLog operationLog,
                            long start, Throwable error) {
        try {
            OperationLogRecord record = new OperationLogRecord();
            record.setModule(operationLog.module());
            record.setAction(operationLog.action());
            record.setMethod(((MethodSignature) joinPoint.getSignature()).getMethod().toGenericString());
            if (operationLog.recordParams()) {
                record.setParams(serializeParams(joinPoint.getArgs()));
            }
            record.setSuccess(error == null);
            record.setErrorMessage(error == null ? null : error.getMessage());
            record.setCostMillis(System.currentTimeMillis() - start);
            record.setTraceId(TraceUtils.getTraceId());
            record.setOperatedAt(LocalDateTime.now());
            UserContext context = UserContextHolder.get();
            if (context != null) {
                record.setOperatorId(context.getUserId());
                record.setOperatorName(context.getUsername());
                record.setClientIp(context.getClientIp());
            }
            if (record.getClientIp() == null) {
                HttpServletRequest request = ServletUtils.currentRequest();
                if (request != null) {
                    record.setClientIp(ServletUtils.getClientIp(request));
                }
            }
            recorder.record(record);
        } catch (Exception ex) {
            log.warn("Operation log recording failed: {}", ex.getMessage());
        }
    }

    private String serializeParams(Object[] args) {
        if (args == null || args.length == 0) {
            return null;
        }
        String json = Arrays.stream(args)
                .filter(arg -> !(arg instanceof HttpServletRequest)
                        && !(arg instanceof HttpServletResponse)
                        && !(arg instanceof MultipartFile))
                .map(arg -> {
                    try {
                        return JsonUtils.toJson(arg);
                    } catch (Exception ex) {
                        return String.valueOf(arg);
                    }
                })
                .collect(Collectors.joining(","));
        return json.length() > MAX_PARAM_LENGTH ? json.substring(0, MAX_PARAM_LENGTH) : json;
    }
}
