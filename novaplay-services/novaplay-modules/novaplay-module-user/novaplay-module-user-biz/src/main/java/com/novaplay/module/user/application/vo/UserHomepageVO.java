package com.novaplay.module.user.application.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * Public homepage view (主页展示VO); cached under
 * {@code UserCacheKeys.HOMEPAGE}. Cross-domain statistics come from
 * {@code HomepageStatsGateway}.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserHomepageVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long userId;
    private String userNo;
    private String nickname;
    private String avatarUrl;
    private String signature;
    /** 0 unknown / 1 male / 2 female */
    private Integer gender;
    private String province;
    private String city;
    private Integer userLevel;
    private boolean realNamed;
    private boolean companion;

    /** 统计信息（跨域） */
    private long orderCount;
    private long completedOrderCount;
    private long reviewCount;
    private double rating;
    private long likeCount;

    /** 社交统计 */
    private long followingCount;
    private long followerCount;
    private long favoriteCount;

    /** 在线状态；受隐私开关控制 */
    private Boolean online;
    private LocalDateTime lastOnlineAt;

    /** 观察者视角（自己看自己时为 null） */
    private Boolean followedByMe;
    private Boolean mutual;

    private LocalDateTime createdAt;
}
