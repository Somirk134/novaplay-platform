package com.novaplay.module.studio.application.support;

import com.novaplay.common.constant.CacheKeyConstants;

import java.time.Duration;

public final class StudioCacheKeys {

    private StudioCacheKeys() {
    }

    private static final String PREFIX = CacheKeyConstants.GLOBAL_PREFIX + "studio:";

    public static final String DETAIL = PREFIX + "detail:";
    public static final Duration DETAIL_TTL = Duration.ofMinutes(15);

    public static final String MEMBER = PREFIX + "member:";
    public static final Duration MEMBER_TTL = Duration.ofMinutes(15);

    public static final String NOTICE = PREFIX + "notice:";
    public static final Duration NOTICE_TTL = Duration.ofMinutes(30);

    public static final String STATISTICS = PREFIX + "statistics:";
    public static final Duration STATISTICS_TTL = Duration.ofMinutes(10);

    public static final String RECOMMEND = PREFIX + "recommend";
    public static final Duration RECOMMEND_TTL = Duration.ofMinutes(30);

    public static final String HOT = PREFIX + "hot";
    public static final Duration HOT_TTL = Duration.ofMinutes(30);

    public static String detail(Long studioId) { return DETAIL + studioId; }
    public static String member(Long studioId) { return MEMBER + studioId; }
    public static String notice(Long studioId) { return NOTICE + studioId; }
    public static String statistics(Long studioId) { return STATISTICS + studioId; }
}
