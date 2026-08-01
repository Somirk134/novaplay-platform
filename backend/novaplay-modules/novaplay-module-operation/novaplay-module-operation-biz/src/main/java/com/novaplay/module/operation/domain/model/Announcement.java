package com.novaplay.module.operation.domain.model;

import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.operation.domain.enums.AnnouncementStatus;
import com.novaplay.module.operation.domain.enums.OperationErrorCode;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import java.time.LocalDateTime;

@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class Announcement {
    private Long id;
    private String title;
    private String content;
    private String category;
    private AnnouncementStatus status;
    private boolean pinned;
    private int pinOrder;
    private LocalDateTime publishedAt;
    private LocalDateTime withdrawnAt;
    private long readCount;
    private String coverUrl;
    private String extJson;
    private boolean deleted;

    public static Announcement draft(String title, String content, String category, String coverUrl) {
        return Announcement.builder()
                .title(title).content(content).category(category == null ? "SYSTEM" : category)
                .status(AnnouncementStatus.DRAFT).pinned(false).pinOrder(0).readCount(0L)
                .coverUrl(coverUrl).deleted(false).build();
    }

    public void publish(LocalDateTime now) {
        if (status == AnnouncementStatus.PUBLISHED) {
            throw new BusinessException(OperationErrorCode.INVALID_ANNOUNCEMENT_STATUS);
        }
        status = AnnouncementStatus.PUBLISHED;
        publishedAt = now;
        withdrawnAt = null;
    }

    public void withdraw(LocalDateTime now) {
        if (status != AnnouncementStatus.PUBLISHED) {
            throw new BusinessException(OperationErrorCode.INVALID_ANNOUNCEMENT_STATUS);
        }
        status = AnnouncementStatus.WITHDRAWN;
        withdrawnAt = now;
        pinned = false;
    }

    public void pin(boolean pinned, int pinOrder) {
        this.pinned = pinned;
        this.pinOrder = pinned ? pinOrder : 0;
    }

    public void recordRead() {
        readCount++;
    }

    public void markDeleted() {
        deleted = true;
    }
}
