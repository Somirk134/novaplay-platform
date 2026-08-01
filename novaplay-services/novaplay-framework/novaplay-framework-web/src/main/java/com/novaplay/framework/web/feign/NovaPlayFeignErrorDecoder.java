package com.novaplay.framework.web.feign;

import com.novaplay.common.enums.GlobalErrorCode;
import com.novaplay.common.exception.BusinessException;
import com.novaplay.common.exception.SystemException;
import com.novaplay.common.pojo.Result;
import com.novaplay.common.util.JsonUtils;
import feign.Response;
import feign.codec.ErrorDecoder;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

/**
 * Decodes downstream {@link Result} error payloads into NovaPlay
 * exceptions so callers handle remote failures uniformly.
 */
@Slf4j
public class NovaPlayFeignErrorDecoder implements ErrorDecoder {

    private final ErrorDecoder fallback = new Default();

    @Override
    public Exception decode(String methodKey, Response response) {
        String body = readBody(response);
        log.warn("Feign call failed: method={}, status={}, body={}", methodKey, response.status(), body);
        if (body != null && !body.isBlank()) {
            try {
                Result<?> result = JsonUtils.fromJson(body, Result.class);
                if (result != null && result.getCode() != GlobalErrorCode.SUCCESS.getCode()) {
                    return new BusinessException(result.getCode(), result.getMessage());
                }
            } catch (Exception ignored) {
                // Non-Result payload: fall through to generic handling.
            }
        }
        if (response.status() >= 500) {
            return new SystemException("Remote service error: " + methodKey);
        }
        return fallback.decode(methodKey, response);
    }

    private String readBody(Response response) {
        if (response.body() == null) {
            return null;
        }
        try {
            return new String(response.body().asInputStream().readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            return null;
        }
    }
}
