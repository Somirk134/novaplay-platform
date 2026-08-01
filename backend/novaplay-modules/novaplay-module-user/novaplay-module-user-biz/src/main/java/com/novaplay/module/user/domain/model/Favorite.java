package com.novaplay.module.user.domain.model;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

/**
 * Companion favorite entity (user_favorite, 003 §5.2). The favorite
 * target is restricted to companions by the database design.
 */
@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class Favorite {

    private Long id;
    private Long userId;
    private Long companionId;
    private LocalDateTime createdAt;

    public static Favorite of(Long userId, Long companionId) {
        return Favorite.builder()
                .userId(userId)
                .companionId(companionId)
                .build();
    }
}
