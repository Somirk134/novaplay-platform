package com.novaplay.module.social.domain.model.vo;

import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.social.domain.enums.SocialErrorCode;
import lombok.EqualsAndHashCode;
import lombok.Getter;

@Getter
@EqualsAndHashCode
public final class ContentBody {
    private final String value;

    private ContentBody(String value) { this.value = value; }

    public static ContentBody of(String value) {
        if (value == null || value.isBlank()) {
            throw new BusinessException(SocialErrorCode.CONTENT_EMPTY);
        }
        return new ContentBody(value.trim());
    }
}
