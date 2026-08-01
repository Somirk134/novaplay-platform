package com.novaplay.module.operation.domain.service;

import com.novaplay.module.operation.domain.enums.AnnouncementStatus;
import com.novaplay.module.operation.domain.model.Announcement;

public final class AnnouncementSpecification {
    private AnnouncementSpecification() {}

    public static boolean isVisible(Announcement announcement) {
        return announcement != null && !announcement.isDeleted()
                && announcement.getStatus() == AnnouncementStatus.PUBLISHED;
    }
}
