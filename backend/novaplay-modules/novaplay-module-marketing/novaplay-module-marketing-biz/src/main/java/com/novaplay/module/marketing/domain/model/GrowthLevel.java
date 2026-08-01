package com.novaplay.module.marketing.domain.model;

import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.marketing.domain.enums.GrowthLevelStatus;
import com.novaplay.module.marketing.domain.enums.GrowthOwnerType;
import com.novaplay.module.marketing.domain.enums.MarketingErrorCode;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class GrowthLevel {
    private Long id;
    private String levelCode;
    private String levelName;
    private int minGrowthValue;
    private Integer maxGrowthValue;
    private GrowthOwnerType ownerType;
    private String privilegesJson;
    private int sortOrder;
    private GrowthLevelStatus status;

    public static GrowthLevel create(String levelCode, String levelName, int minGrowthValue,
                                     GrowthOwnerType ownerType) {
        return GrowthLevel.builder()
                .levelCode(levelCode)
                .levelName(levelName)
                .minGrowthValue(minGrowthValue)
                .ownerType(ownerType == null ? GrowthOwnerType.USER : ownerType)
                .sortOrder(0)
                .status(GrowthLevelStatus.ENABLED)
                .build();
    }

    public void update(String levelName, int minGrowthValue, Integer maxGrowthValue,
                       String privilegesJson, int sortOrder) {
        if (levelName != null) this.levelName = levelName;
        this.minGrowthValue = minGrowthValue;
        this.maxGrowthValue = maxGrowthValue;
        if (privilegesJson != null) this.privilegesJson = privilegesJson;
        this.sortOrder = sortOrder;
    }

    public void enable() {
        status = GrowthLevelStatus.ENABLED;
    }

    public void disable() {
        status = GrowthLevelStatus.DISABLED;
    }

    public boolean matches(int growthValue) {
        if (status != GrowthLevelStatus.ENABLED) {
            return false;
        }
        if (growthValue < minGrowthValue) {
            return false;
        }
        return maxGrowthValue == null || growthValue <= maxGrowthValue;
    }

    public void assertMonotonicThreshold(int previousMax) {
        if (minGrowthValue <= previousMax) {
            throw new BusinessException(MarketingErrorCode.COUPON_STATUS_INVALID);
        }
    }
}
