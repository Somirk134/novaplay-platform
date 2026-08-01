package com.novaplay.module.operation.domain.model;

public final class AnnouncementFactory {
    private AnnouncementFactory() {}

    public static Announcement createDraft(String title, String content, String category, String coverUrl) {
        return Announcement.draft(title, content, category, coverUrl);
    }
}
