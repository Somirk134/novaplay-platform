package com.novaplay.module.social.domain.model.vo;

import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.social.domain.enums.SocialErrorCode;
import com.novaplay.module.social.domain.enums.TargetType;
import lombok.EqualsAndHashCode;
import lombok.Getter;

@Getter
@EqualsAndHashCode
public final class TargetRef {
    private final TargetType targetType;
    private final Long targetId;

    private TargetRef(TargetType targetType, Long targetId) {
        this.targetType = targetType;
        this.targetId = targetId;
    }

    public static TargetRef of(String type, Long targetId) {
        if (targetId == null) {
            throw new BusinessException(SocialErrorCode.INVALID_TARGET_TYPE);
        }
        try {
            return new TargetRef(TargetType.valueOf(type), targetId);
        } catch (Exception ex) {
            throw new BusinessException(SocialErrorCode.INVALID_TARGET_TYPE);
        }
    }
}
