package com.novaplay.module.operation.domain.model;

import com.novaplay.module.operation.domain.model.vo.LinkTarget;
import com.novaplay.module.operation.domain.model.vo.TimeWindow;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import java.time.LocalDateTime;

@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class StartupPage {
    private Long id;
    private String platform;
    private String title;
    private String mediaUrl;
    private String mediaType;
    private int displaySeconds;
    private int skipSeconds;
    private LinkTarget linkTarget;
    private TimeWindow timeWindow;
    private String status;
    private int sortOrder;
    private String extJson;
    private boolean deleted;

    public boolean isActive(LocalDateTime now) {
        return "ONLINE".equals(status) && timeWindow != null && timeWindow.contains(now);
    }
}
