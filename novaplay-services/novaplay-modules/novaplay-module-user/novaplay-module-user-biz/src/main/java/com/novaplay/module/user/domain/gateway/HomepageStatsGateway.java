package com.novaplay.module.user.domain.gateway;

import com.novaplay.module.user.domain.model.vo.UserExternalStats;

/**
 * Anti-corruption port for homepage statistics owned by other domains
 * (orders, reviews, likes). The companion/order domains are not built in
 * this phase, so the default implementation returns zeros - see the
 * Design Gap Report.
 */
public interface HomepageStatsGateway {

    /**
     * Cross-domain statistics for the user's homepage; never {@code null}.
     */
    UserExternalStats statsOf(Long userId);
}
