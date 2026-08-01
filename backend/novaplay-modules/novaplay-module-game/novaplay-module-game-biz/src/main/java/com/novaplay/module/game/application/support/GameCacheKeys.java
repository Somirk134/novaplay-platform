package com.novaplay.module.game.application.support;

import com.novaplay.common.constant.CacheKeyConstants;

import java.time.Duration;

/**
 * Game domain cache keys and TTLs.
 */
public final class GameCacheKeys {

    private GameCacheKeys() {
    }

    private static final String PREFIX = CacheKeyConstants.GLOBAL_PREFIX + "game:";

    /** 游戏列表缓存 */
    public static final String GAME_LIST = PREFIX + "list";
    public static final Duration GAME_LIST_TTL = Duration.ofHours(1);

    /** 热门游戏缓存 */
    public static final String GAME_HOT = PREFIX + "hot";
    public static final Duration GAME_HOT_TTL = Duration.ofMinutes(10);

    /** 分类列表缓存 */
    public static final String CATEGORY_LIST = PREFIX + "list:category";
    public static final Duration CATEGORY_LIST_TTL = Duration.ofHours(1);

    /** 游戏详情缓存前缀 */
    public static final String GAME_DETAIL = PREFIX + "detail:";
    public static final Duration GAME_DETAIL_TTL = Duration.ofMinutes(30);

    public static String gameDetail(Long gameId) {
        return GAME_DETAIL + gameId;
    }
}
