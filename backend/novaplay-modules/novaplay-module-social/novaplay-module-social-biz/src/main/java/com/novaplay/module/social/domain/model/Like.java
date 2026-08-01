package com.novaplay.module.social.domain.model;

import com.novaplay.module.social.domain.model.vo.TargetRef;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class Like {
    private Long id;
    private Long userId;
    private TargetRef target;
    private boolean active;
    private boolean deleted;

    public static Like create(Long userId, TargetRef target) {
        return Like.builder().userId(userId).target(target).active(true).deleted(false).build();
    }

    public void like() { active = true; deleted = false; }
    public void unlike() { active = false; }
}
