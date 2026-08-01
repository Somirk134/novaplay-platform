package com.novaplay.module.companion.api.event;

/**
 * Companion domain event routing keys on the unified domain events exchange.
 */
public final class CompanionEventTopics {

    private CompanionEventTopics() {
    }

    public static final String APPLY_SUBMITTED = "companion.apply.submitted";
    public static final String CERTIFIED = "companion.certified";
    public static final String REJECTED = "companion.rejected";
    public static final String BANNED = "companion.banned";
    public static final String RESTORED = "companion.restored";
    public static final String QUIT = "companion.quit";
    public static final String GAME_CERTIFIED = "companion.game.certified";
    public static final String SKILL_SUBMITTED = "companion.skill.submitted";
    public static final String SKILL_CERTIFIED = "companion.skill.certified";
    public static final String MATERIAL_UPLOADED = "companion.material.uploaded";
    public static final String SERVICE_PUBLISHED = "companion.service.published";
    public static final String SERVICE_UNPUBLISHED = "companion.service.unpublished";
    public static final String SERVICE_CHANGED = "companion.service.changed";
    public static final String PRICE_CHANGED = "companion.price.changed";
    public static final String GAME_CHANGED = "companion.game.changed";
    public static final String SKILL_CHANGED = "companion.skill.changed";
    public static final String ONLINE_CHANGED = "companion.online.changed";
    public static final String ACCEPT_CHANGED = "companion.accept.changed";
    public static final String SCHEDULE_CHANGED = "companion.schedule.changed";
}
