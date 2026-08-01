package com.novaplay.module.social.domain.model;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import java.time.LocalDateTime;

@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class Favorite {
    private Long id;
    private Long userId;
    private Long postId;
    private LocalDateTime favoritedAt;
    private boolean deleted;

    public static Favorite create(Long userId, Long postId, LocalDateTime now) {
        return Favorite.builder().userId(userId).postId(postId).favoritedAt(now).deleted(false).build();
    }

    public void cancel() { deleted = true; }
    public void restore(LocalDateTime now) { deleted = false; favoritedAt = now; }
}
