package com.novaplay.module.social.domain.model;

import com.novaplay.module.social.domain.model.vo.SortOrder;

public final class TopicFactory {
    private TopicFactory() {}
    public static Topic create(String code, String name, String description, String coverUrl, Integer sortOrder) {
        return Topic.create(code, name, description, coverUrl, SortOrder.of(sortOrder));
    }
}
