package com.novaplay.module.marketing.domain.model;

import com.novaplay.module.marketing.domain.enums.GrowthOwnerType;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class UserGrowth {
    private Long id;
    private Long userId;
    private GrowthOwnerType ownerType;
    private int growthValue;
    private String levelCode;
    private LocalDateTime updatedAt;

    public static UserGrowth create(Long userId, GrowthOwnerType ownerType, String initialLevelCode,
                                    LocalDateTime now) {
        return UserGrowth.builder()
                .userId(userId)
                .ownerType(ownerType == null ? GrowthOwnerType.USER : ownerType)
                .growthValue(0)
                .levelCode(initialLevelCode)
                .updatedAt(now)
                .build();
    }

    public void adjust(int delta, String newLevelCode, LocalDateTime now) {
        growthValue = Math.max(0, growthValue + delta);
        if (newLevelCode != null) {
            levelCode = newLevelCode;
        }
        updatedAt = now;
    }

    public void upgradeLevel(String newLevelCode, LocalDateTime now) {
        if (newLevelCode != null) {
            levelCode = newLevelCode;
            updatedAt = now;
        }
    }
}
