package com.novaplay.module.studio.api.event;

/**
 * Studio domain event routing keys on the unified domain events exchange.
 */
public final class StudioEventTopics {

    private StudioEventTopics() {
    }

    public static final String CREATED = "studio.created";
    public static final String APPROVED = "studio.approved";
    public static final String REJECTED = "studio.rejected";
    public static final String ENABLED = "studio.enabled";
    public static final String DISABLED = "studio.disabled";
    public static final String MEMBER_JOINED = "studio.member.joined";
    public static final String MEMBER_QUIT = "studio.member.quit";
    public static final String LEADER_CHANGED = "studio.leader.changed";
    public static final String NOTICE_CHANGED = "studio.notice.changed";
    public static final String PROFILE_CHANGED = "studio.profile.changed";
}
