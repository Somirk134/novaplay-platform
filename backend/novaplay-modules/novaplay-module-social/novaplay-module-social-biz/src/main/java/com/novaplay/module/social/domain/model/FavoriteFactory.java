package com.novaplay.module.social.domain.model;

import java.time.LocalDateTime;

public final class FavoriteFactory {
    private FavoriteFactory() {}
    public static Favorite create(Long userId, Long postId, LocalDateTime now) {
        return Favorite.create(userId, postId, now);
    }
}
