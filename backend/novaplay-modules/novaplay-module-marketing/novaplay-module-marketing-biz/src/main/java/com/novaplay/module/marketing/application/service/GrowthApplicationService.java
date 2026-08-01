package com.novaplay.module.marketing.application.service;

import com.novaplay.module.marketing.api.dto.AdjustGrowthRequest;
import com.novaplay.module.marketing.api.event.MarketingEventTopics;
import com.novaplay.module.marketing.domain.enums.GrowthOwnerType;
import com.novaplay.module.marketing.domain.gateway.MarketingCacheGateway;
import com.novaplay.module.marketing.domain.model.GrowthLevel;
import com.novaplay.module.marketing.domain.model.UserGrowth;
import com.novaplay.module.marketing.domain.repository.GrowthLevelRepository;
import com.novaplay.module.marketing.domain.repository.UserGrowthRepository;
import com.novaplay.module.marketing.domain.service.GrowthDomainService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@Profile("!standalone")
@RequiredArgsConstructor
public class GrowthApplicationService {
    private static final String AGGREGATE_USER_GROWTH = "UserGrowth";

    private final UserGrowthRepository userGrowthRepository;
    private final GrowthLevelRepository growthLevelRepository;
    private final GrowthDomainService growthDomainService;
    private final MarketingCacheGateway cacheGateway;
    private final OutboxApplicationService outboxService;

    @Transactional(rollbackFor = Exception.class)
    public void adjustGrowth(AdjustGrowthRequest request) {
        LocalDateTime now = LocalDateTime.now();
        UserGrowth growth = growthDomainService.findUserGrowth(request.getUserId(), GrowthOwnerType.USER)
                .orElseGet(() -> {
                    String initialLevel = resolveLevelCode(0);
                    return userGrowthRepository.save(UserGrowth.create(request.getUserId(),
                            GrowthOwnerType.USER, initialLevel, now));
                });
        int delta = request.getDelta() == null ? 0 : request.getDelta();
        String newLevel = resolveLevelCode(Math.max(0, growth.getGrowthValue() + delta));
        growth.adjust(delta, newLevel, now);
        userGrowthRepository.update(growth);

        Map<String, Object> payload = new HashMap<>();
        payload.put("userId", growth.getUserId());
        payload.put("growthValue", growth.getGrowthValue());
        payload.put("levelCode", growth.getLevelCode());
        payload.put("timestamp", now);
        outboxService.enqueue("UserGrowthChanged", MarketingEventTopics.USER_GROWTH_CHANGED,
                AGGREGATE_USER_GROWTH, String.valueOf(growth.getUserId()), payload);
        cacheGateway.evictUserGrowth(growth.getUserId());
    }

    private String resolveLevelCode(int growthValue) {
        List<GrowthLevel> levels = growthLevelRepository.findByOwnerType(GrowthOwnerType.USER);
        return levels.stream()
                .filter(level -> level.matches(growthValue))
                .max(Comparator.comparingInt(GrowthLevel::getMinGrowthValue))
                .map(GrowthLevel::getLevelCode)
                .orElse(levels.stream()
                        .min(Comparator.comparingInt(GrowthLevel::getSortOrder))
                        .map(GrowthLevel::getLevelCode)
                        .orElse("L0"));
    }
}
