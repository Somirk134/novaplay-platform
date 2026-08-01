package com.novaplay.module.social.domain.model;

import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.social.domain.enums.SocialErrorCode;
import com.novaplay.module.social.domain.enums.TopicStatus;
import com.novaplay.module.social.domain.model.vo.SortOrder;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class Topic {
    private Long id;
    private String topicCode;
    private String name;
    private String description;
    private String coverUrl;
    private TopicStatus status;
    private boolean hotFlag;
    private SortOrder sortOrder;
    private long postCount;
    private long heatScore;
    private boolean deleted;

    public static Topic create(String code, String name, String description, String coverUrl, SortOrder sortOrder) {
        return Topic.builder().topicCode(code).name(name).description(description).coverUrl(coverUrl)
                .status(TopicStatus.ONLINE).hotFlag(false).sortOrder(sortOrder == null ? SortOrder.of(0) : sortOrder)
                .postCount(0).heatScore(0).deleted(false).build();
    }

    public void update(String name, String description, String coverUrl, SortOrder sortOrder) {
        if (name != null) this.name = name;
        if (description != null) this.description = description;
        if (coverUrl != null) this.coverUrl = coverUrl;
        if (sortOrder != null) this.sortOrder = sortOrder;
    }

    public void online() {
        if (status == TopicStatus.ONLINE) throw new BusinessException(SocialErrorCode.INVALID_TOPIC_STATUS);
        status = TopicStatus.ONLINE;
    }

    public void offline() {
        if (status == TopicStatus.OFFLINE) throw new BusinessException(SocialErrorCode.INVALID_TOPIC_STATUS);
        status = TopicStatus.OFFLINE;
    }

    public void markHot(boolean hot, SortOrder order) {
        this.hotFlag = hot;
        if (order != null) this.sortOrder = order;
    }

    public void increasePostCount() { postCount++; }
    public void decreasePostCount() { if (postCount > 0) postCount--; }
    public void adjustHeat(long delta) { heatScore = Math.max(0, heatScore + delta); }
}
