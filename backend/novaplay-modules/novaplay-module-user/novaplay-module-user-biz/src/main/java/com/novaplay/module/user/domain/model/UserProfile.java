package com.novaplay.module.user.domain.model;

import com.novaplay.module.user.domain.enums.Gender;
import com.novaplay.module.user.domain.model.vo.Region;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDate;

/**
 * User profile entity (user_profile, 003 §5.2), one-to-one with the user
 * aggregate by user_id.
 */
@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class UserProfile {

    public static final String DEFAULT_LANGUAGE = "zh-CN";
    public static final String DEFAULT_TIMEZONE = "Asia/Shanghai";

    private Long id;
    private Long userId;
    private String avatarUrl;
    private Long avatarOssId;
    private Gender gender;
    private LocalDate birthday;
    private String signature;
    private Region region;
    private String language;
    private String timezone;

    /**
     * Default profile created together with the user aggregate.
     */
    public static UserProfile defaultsFor(Long userId) {
        return UserProfile.builder()
                .userId(userId)
                .gender(Gender.UNKNOWN)
                .region(Region.empty())
                .language(DEFAULT_LANGUAGE)
                .timezone(DEFAULT_TIMEZONE)
                .build();
    }

    public void changeAvatar(String avatarUrl, Long avatarOssId) {
        this.avatarUrl = avatarUrl;
        this.avatarOssId = avatarOssId;
    }

    /**
     * Update the editable basic attributes in one shot; {@code null}
     * keeps the current value.
     */
    public void updateBasic(Gender gender, LocalDate birthday, Region region, String signature) {
        if (gender != null) {
            this.gender = gender;
        }
        if (birthday != null) {
            this.birthday = birthday;
        }
        if (region != null) {
            this.region = region;
        }
        if (signature != null) {
            this.signature = signature;
        }
    }

    public void changeLanguage(String language) {
        this.language = language;
    }

    public void changeTimezone(String timezone) {
        this.timezone = timezone;
    }
}
