package com.novaplay.module.operation.domain.model;

import com.novaplay.module.operation.domain.model.vo.LinkTarget;
import com.novaplay.module.operation.domain.model.vo.SortOrder;
import com.novaplay.module.operation.domain.model.vo.TimeWindow;
import java.time.LocalDateTime;

public final class BannerFactory {
    private BannerFactory() {}

    public static Banner create(String slotCode, String title, String imageUrl,
                                String linkType, String linkValue,
                                LocalDateTime startAt, LocalDateTime endAt, Integer sortOrder) {
        return Banner.create(slotCode, title, imageUrl,
                LinkTarget.of(linkType, linkValue),
                TimeWindow.of(startAt, endAt),
                SortOrder.of(sortOrder));
    }
}
