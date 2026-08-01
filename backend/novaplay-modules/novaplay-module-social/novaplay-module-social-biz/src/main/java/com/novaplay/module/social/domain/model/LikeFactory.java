package com.novaplay.module.social.domain.model;

import com.novaplay.module.social.domain.model.vo.TargetRef;

public final class LikeFactory {
    private LikeFactory() {}
    public static Like create(Long userId, String targetType, Long targetId) {
        return Like.create(userId, TargetRef.of(targetType, targetId));
    }
}
