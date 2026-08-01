package com.novaplay.module.user.application.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Full own-profile view returned to the profile endpoints; cached under
 * {@code UserCacheKeys.PROFILE}.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserProfileDTO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long userId;
    private String userNo;
    private String nickname;
    private String avatarUrl;
    /** 0 unknown / 1 male / 2 female */
    private Integer gender;
    private LocalDate birthday;
    private String province;
    private String city;
    private String signature;
    private String language;
    private String timezone;
    private String status;
    private boolean realNamed;
    private boolean companion;
    private boolean member;
    private Integer userLevel;
    private Integer growthValue;
    private Integer creditScore;
    private LocalDateTime createdAt;
}
