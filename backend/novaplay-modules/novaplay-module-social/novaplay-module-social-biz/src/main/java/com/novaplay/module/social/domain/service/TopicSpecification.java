package com.novaplay.module.social.domain.service;

import com.novaplay.module.social.domain.model.*;

public final class TopicSpecification {
    private TopicSpecification() {}

    public static boolean isOnline(Topic topic) {
        return topic != null && !topic.isDeleted()
                && topic.getStatus() == com.novaplay.module.social.domain.enums.TopicStatus.ONLINE;
    }

}
