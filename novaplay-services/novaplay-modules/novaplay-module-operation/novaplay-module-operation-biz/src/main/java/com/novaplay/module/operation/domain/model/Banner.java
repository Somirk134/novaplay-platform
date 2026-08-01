package com.novaplay.module.operation.domain.model;

import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.operation.domain.enums.BannerStatus;
import com.novaplay.module.operation.domain.enums.OperationErrorCode;
import com.novaplay.module.operation.domain.model.vo.LinkTarget;
import com.novaplay.module.operation.domain.model.vo.SortOrder;
import com.novaplay.module.operation.domain.model.vo.TimeWindow;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import java.time.LocalDateTime;

@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class Banner {
    private Long id;
    private String slotCode;
    private String title;
    private String imageUrl;
    private LinkTarget linkTarget;
    private SortOrder sortOrder;
    private TimeWindow timeWindow;
    private BannerStatus status;
    private String extJson;
    private boolean deleted;

    public static Banner create(String slotCode, String title, String imageUrl,
                                LinkTarget linkTarget, TimeWindow timeWindow, SortOrder sortOrder) {
        return Banner.builder()
                .slotCode(slotCode)
                .title(title)
                .imageUrl(imageUrl)
                .linkTarget(linkTarget)
                .timeWindow(timeWindow)
                .sortOrder(sortOrder)
                .status(BannerStatus.OFFLINE)
                .deleted(false)
                .build();
    }

    public void update(String title, String imageUrl, LinkTarget linkTarget,
                       TimeWindow timeWindow, SortOrder sortOrder) {
        if (title != null) this.title = title;
        if (imageUrl != null) this.imageUrl = imageUrl;
        if (linkTarget != null) this.linkTarget = linkTarget;
        if (timeWindow != null) this.timeWindow = timeWindow;
        if (sortOrder != null) this.sortOrder = sortOrder;
    }

    public void publish() {
        if (status == BannerStatus.ONLINE) {
            throw new BusinessException(OperationErrorCode.INVALID_BANNER_STATUS);
        }
        status = BannerStatus.ONLINE;
    }

    public void unpublish() {
        if (status == BannerStatus.OFFLINE) {
            throw new BusinessException(OperationErrorCode.INVALID_BANNER_STATUS);
        }
        status = BannerStatus.OFFLINE;
    }

    public void markDeleted() {
        deleted = true;
        status = BannerStatus.OFFLINE;
    }

    public boolean isActive(LocalDateTime now) {
        return status == BannerStatus.ONLINE && timeWindow != null && timeWindow.contains(now);
    }
}
