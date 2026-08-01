package com.novaplay.module.social.domain.model;

import com.novaplay.module.social.domain.model.vo.FollowTarget;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import java.time.LocalDateTime;

@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class Follow {
    private Long id;
    private Long followerId;
    private FollowTarget target;
    private boolean mutual;
    private LocalDateTime followedAt;
    private boolean deleted;

    public static Follow create(Long followerId, FollowTarget target, LocalDateTime now) {
        return Follow.builder().followerId(followerId).target(target).mutual(false)
                .followedAt(now).deleted(false).build();
    }

    public void unfollow() { deleted = true; mutual = false; }
    public void restore(LocalDateTime now) { deleted = false; followedAt = now; }
    public void markMutual(boolean mutual) { this.mutual = mutual; }
}
