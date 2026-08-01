package com.novaplay.framework.security.handler;

import cn.dev33.satoken.exception.NotLoginException;
import cn.dev33.satoken.exception.NotPermissionException;
import cn.dev33.satoken.exception.NotRoleException;
import com.novaplay.common.enums.GlobalErrorCode;
import com.novaplay.common.pojo.Result;
import com.novaplay.common.util.TraceUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * Maps Sa-Token exceptions to the unified response contract.
 *
 * <p>Ordered before the generic {@code GlobalExceptionHandler} so its
 * catch-all {@code Exception} handler never swallows auth failures.
 */
@Slf4j
@Order(0)
@RestControllerAdvice
public class SaTokenExceptionHandler {

    @ExceptionHandler(NotLoginException.class)
    @ResponseStatus(HttpStatus.UNAUTHORIZED)
    public Result<Void> handleNotLogin(NotLoginException ex) {
        log.warn("Not login: type={}", ex.getType());
        return buildFail(GlobalErrorCode.UNAUTHORIZED.getCode(), GlobalErrorCode.UNAUTHORIZED.getMessage());
    }

    @ExceptionHandler({NotPermissionException.class, NotRoleException.class})
    @ResponseStatus(HttpStatus.FORBIDDEN)
    public Result<Void> handleNotPermission(Exception ex) {
        log.warn("Permission denied: {}", ex.getMessage());
        return buildFail(GlobalErrorCode.FORBIDDEN.getCode(), GlobalErrorCode.FORBIDDEN.getMessage());
    }

    private Result<Void> buildFail(int code, String message) {
        Result<Void> result = Result.fail(code, message);
        result.setTraceId(TraceUtils.getTraceId());
        return result;
    }
}
