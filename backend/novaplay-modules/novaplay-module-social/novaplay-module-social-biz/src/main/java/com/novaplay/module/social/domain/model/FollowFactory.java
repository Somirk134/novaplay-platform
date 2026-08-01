package com.novaplay.module.social.domain.model;

import com.novaplay.module.social.domain.model.vo.FollowTarget;
import java.time.LocalDateTime;

public final class FollowFactory {
    private FollowFactory() {}
    public static Follow create(Long followerId, String followType, Long targetId, LocalDateTime now) {
        return Follow.create(followerId, FollowTarget.of(followType, targetId), now);
    }
}
