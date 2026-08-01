package com.novaplay.module.operation.domain.model;

import com.novaplay.module.operation.domain.model.vo.LinkTarget;
import com.novaplay.module.operation.domain.model.vo.TimeWindow;
import java.time.LocalDateTime;

public final class StartupPageFactory {
    private StartupPageFactory() {}

    public static StartupPage create(String platform, String title, String mediaUrl, String mediaType,
                                     int displaySeconds, int skipSeconds,
                                     String linkType, String linkValue,
                                     LocalDateTime startAt, LocalDateTime endAt, int sortOrder) {
        return StartupPage.builder()
                .platform(platform).title(title).mediaUrl(mediaUrl).mediaType(mediaType)
                .displaySeconds(displaySeconds).skipSeconds(skipSeconds)
                .linkTarget(LinkTarget.of(linkType, linkValue))
                .timeWindow(TimeWindow.of(startAt, endAt))
                .status("OFFLINE").sortOrder(sortOrder).deleted(false).build();
    }
}
