package com.novaplay.module.operation.api.event;

/**
 * Operation domain outbound routing keys (frozen per docs/002 §21.5.2 / §21.6.4).
 */
public final class OperationEventTopics {

    private OperationEventTopics() {
    }

    public static final String BANNER_CHANGED = "operation.banner.changed";
    public static final String ANNOUNCEMENT_CHANGED = "operation.announcement.changed";
    public static final String CAMPAIGN_CHANGED = "operation.campaign.changed";
    public static final String RECOMMENDATION_CHANGED = "operation.recommendation.changed";
    public static final String HOME_CHANGED = "operation.home.changed";
    public static final String VERSION_CHANGED = "operation.version.changed";
}
