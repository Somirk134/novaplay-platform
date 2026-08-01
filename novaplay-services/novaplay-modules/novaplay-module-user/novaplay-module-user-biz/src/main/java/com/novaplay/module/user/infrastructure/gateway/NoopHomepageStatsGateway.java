package com.novaplay.module.user.infrastructure.gateway;

import com.novaplay.module.user.domain.gateway.HomepageStatsGateway;
import com.novaplay.module.user.domain.model.vo.UserExternalStats;
import org.springframework.stereotype.Component;

/**
 * Placeholder homepage statistics: the owning domains (order, review,
 * social likes) are not built in this phase, so every counter is zero.
 * Replaced by a real anti-corruption implementation once those domains
 * ship.
 */
@Component
public class NoopHomepageStatsGateway implements HomepageStatsGateway {

    @Override
    public UserExternalStats statsOf(Long userId) {
        return UserExternalStats.zero();
    }
}
