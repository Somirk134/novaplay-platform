package com.novaplay.module.social.domain.model.vo;

import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.social.domain.enums.FollowType;
import com.novaplay.module.social.domain.enums.SocialErrorCode;
import lombok.EqualsAndHashCode;
import lombok.Getter;

@Getter
@EqualsAndHashCode
public final class FollowTarget {
    private final FollowType followType;
    private final Long targetId;

    private FollowTarget(FollowType followType, Long targetId) {
        this.followType = followType;
        this.targetId = targetId;
    }

    public static FollowTarget of(String type, Long targetId) {
        if (targetId == null) {
            throw new BusinessException(SocialErrorCode.INVALID_FOLLOW_TYPE);
        }
        try {
            return new FollowTarget(FollowType.valueOf(type), targetId);
        } catch (Exception ex) {
            throw new BusinessException(SocialErrorCode.INVALID_FOLLOW_TYPE);
        }
    }
}
