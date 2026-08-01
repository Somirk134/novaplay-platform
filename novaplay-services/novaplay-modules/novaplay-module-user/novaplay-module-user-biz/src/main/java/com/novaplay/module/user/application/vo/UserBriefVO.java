package com.novaplay.module.user.application.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;

/**
 * Lightweight user card used in follow / fan / blacklist lists.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserBriefVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long userId;
    private String nickname;
    private String avatarUrl;
    private Integer userLevel;
    private boolean companion;
    private boolean online;
    /** 互关标记，仅关注/粉丝列表填充 */
    private Boolean mutual;
}
