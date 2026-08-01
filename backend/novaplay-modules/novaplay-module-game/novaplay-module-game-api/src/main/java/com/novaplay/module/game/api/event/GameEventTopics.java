package com.novaplay.module.game.api.event;

/**
 * Game domain event routing keys on the unified domain events exchange.
 */
public final class GameEventTopics {

    private GameEventTopics() {
    }

    public static final String GAME_CREATED = "game.created";
    public static final String GAME_ENABLED = "game.enabled";
    public static final String GAME_DISABLED = "game.disabled";
    public static final String GAME_UPDATED = "game.updated";
    public static final String AREA_CREATED = "game.area.created";
    public static final String RANK_CREATED = "game.rank.created";
    public static final String HERO_CREATED = "game.hero.created";
    public static final String TAG_CREATED = "game.tag.created";
    public static final String VERSION_PUBLISHED = "game.version.published";
}
