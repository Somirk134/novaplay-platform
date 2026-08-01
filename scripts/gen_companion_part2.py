#!/usr/bin/env python3
"""Generate Companion Phase 06 part 2: infra, app, interfaces, config, tests."""
from __future__ import annotations
import textwrap
from pathlib import Path

ROOT = Path(r"E:\code\NovaPlay\novaplay-services\novaplay-modules\novaplay-module-companion")
FILES: list[tuple[str, str]] = []


def w(rel: str, content: str) -> None:
    FILES.append((rel, textwrap.dedent(content).lstrip("\n")))


def biz(pkg: str, name: str, content: str) -> None:
    w(f"novaplay-module-companion-biz/src/main/java/com/novaplay/module/companion/{pkg.replace('.', '/')}/{name}.java", content)


def test(pkg: str, name: str, content: str) -> None:
    w(f"novaplay-module-companion-biz/src/test/java/com/novaplay/module/companion/{pkg.replace('.', '/')}/{name}.java", content)


# Fix domain events
EVENTS = [
    ("CompanionApplySubmittedEvent", "CompanionApply", [("Long", "applyId"), ("Long", "userId")]),
    ("CompanionApprovedEvent", "Companion", [("Long", "companionId"), ("Long", "userId")]),
    ("CompanionRejectedEvent", "CompanionApply", [("Long", "applyId"), ("Long", "userId")]),
    ("CompanionServiceChangedEvent", "CompanionService", [("Long", "serviceId"), ("Long", "companionId")]),
    ("CompanionPriceChangedEvent", "CompanionService", [("Long", "serviceId"), ("Long", "companionId")]),
    ("CompanionGameChangedEvent", "CompanionGame", [("Long", "companionGameId"), ("Long", "companionId")]),
    ("CompanionSkillChangedEvent", "CompanionSkill", [("Long", "skillId"), ("Long", "companionId")]),
    ("CompanionOnlineChangedEvent", "OnlineStatus", [("Long", "companionId"), ("String", "status")]),
    ("CompanionAcceptChangedEvent", "AcceptStatus", [("Long", "companionId"), ("String", "acceptMode")]),
    ("CompanionScheduleChangedEvent", "CompanionSchedule", [("Long", "scheduleId"), ("Long", "companionId")]),
    ("CompanionQuitEvent", "Companion", [("Long", "companionId"), ("Long", "userId")]),
]
for ename, agg, fields in EVENTS:
    fdecl = "\n".join(f"    private final {t} {n};" for t, n in fields)
    params = ", ".join(f"{t} {n}" for t, n in fields)
    assigns = "\n".join(f"        this.{n} = {n};" for _, n in fields)
    biz("domain.event", ename, f"""
package com.novaplay.module.companion.domain.event;
import com.novaplay.common.event.AbstractDomainEvent;
import lombok.Getter;
@Getter
public class {ename} extends AbstractDomainEvent {{
{fdecl}
    public {ename}({params}) {{
{assigns}
    }}
    @Override public String getAggregateId() {{ return String.valueOf({fields[0][1]}); }}
    @Override public String getAggregateType() {{ return "{agg}"; }}
}}
""")

biz("infrastructure.converter", "CompanionPersistenceConverter", """
package com.novaplay.module.companion.infrastructure.converter;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.novaplay.common.util.JsonUtils;
import com.novaplay.module.companion.domain.enums.*;
import com.novaplay.module.companion.domain.model.*;
import com.novaplay.module.companion.domain.model.vo.*;
import com.novaplay.module.companion.infrastructure.persistence.dataobject.*;
public final class CompanionPersistenceConverter {
    private CompanionPersistenceConverter() {}
    public static Companion toCompanionDomain(CompanionCompanionDO d) {
        CompanionExtJson ext = d.getExtJson() == null ? null : JsonUtils.fromJson(d.getExtJson(), CompanionExtJson.class);
        return Companion.builder().id(d.getId()).userId(d.getUserId())
                .companionNo(CompanionNo.of(d.getCompanionNo()))
                .status(CompanionStatus.valueOf(d.getStatus()))
                .studioId(d.getStudioId())
                .intro(d.getIntro() == null ? null : Intro.ofNullable(d.getIntro()))
                .voiceUrl(d.getVoiceUrl() == null ? null : VoiceUrl.ofNullable(d.getVoiceUrl()))
                .voiceOssId(d.getVoiceOssId()).genderDisplay(d.getGenderDisplay())
                .companionLevel(d.getCompanionLevel() == null ? 1 : d.getCompanionLevel())
                .recommended(Boolean.TRUE.equals(d.getIsRecommended()))
                .certifiedAt(d.getCertifiedAt()).bannedAt(d.getBannedAt()).bannedReason(d.getBannedReason())
                .extJson(ext).build();
    }
    public static CompanionCompanionDO toCompanionDO(Companion c) {
        CompanionCompanionDO d = new CompanionCompanionDO();
        d.setId(c.getId()); d.setUserId(c.getUserId()); d.setCompanionNo(c.getCompanionNo().value());
        d.setStatus(c.getStatus().name()); d.setStudioId(c.getStudioId());
        d.setIntro(c.getIntro() == null ? null : c.getIntro().value());
        d.setVoiceUrl(c.getVoiceUrl() == null ? null : c.getVoiceUrl().value());
        d.setVoiceOssId(c.getVoiceOssId()); d.setGenderDisplay(c.getGenderDisplay());
        d.setCompanionLevel(c.getCompanionLevel()); d.setIsRecommended(c.isRecommended());
        d.setCertifiedAt(c.getCertifiedAt()); d.setBannedAt(c.getBannedAt()); d.setBannedReason(c.getBannedReason());
        d.setExtJson(c.getExtJson() == null ? null : JsonUtils.toJson(c.getExtJson()));
        return d;
    }
    public static CompanionApply toApplyDomain(CompanionApplyDO d) {
        return CompanionApply.builder().id(d.getId()).userId(d.getUserId()).companionId(d.getCompanionId())
                .applyNo(ApplyNo.of(d.getApplyNo())).applyReason(d.getApplyReason())
                .realNameVerified(Boolean.TRUE.equals(d.getRealNameVerified()))
                .status(ApplyStatus.valueOf(d.getStatus())).auditTaskId(d.getAuditTaskId())
                .rejectReason(d.getRejectReason()).approvedAt(d.getApprovedAt()).rejectedAt(d.getRejectedAt()).build();
    }
    public static CompanionApplyDO toApplyDO(CompanionApply a) {
        CompanionApplyDO d = new CompanionApplyDO();
        d.setId(a.getId()); d.setUserId(a.getUserId()); d.setCompanionId(a.getCompanionId());
        d.setApplyNo(a.getApplyNo().value()); d.setApplyReason(a.getApplyReason());
        d.setRealNameVerified(a.isRealNameVerified()); d.setStatus(a.getStatus().name());
        d.setAuditTaskId(a.getAuditTaskId()); d.setRejectReason(a.getRejectReason());
        d.setApprovedAt(a.getApprovedAt()); d.setRejectedAt(a.getRejectedAt());
        return d;
    }
}
""")

biz("infrastructure.persistence.repository", "CompanionRepositoryImpl", """
package com.novaplay.module.companion.infrastructure.persistence.repository;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.novaplay.module.companion.domain.enums.CompanionStatus;
import com.novaplay.module.companion.domain.model.Companion;
import com.novaplay.module.companion.domain.repository.CompanionRepository;
import com.novaplay.module.companion.infrastructure.converter.CompanionPersistenceConverter;
import com.novaplay.module.companion.infrastructure.persistence.dataobject.CompanionCompanionDO;
import com.novaplay.module.companion.infrastructure.persistence.mapper.CompanionCompanionMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.stereotype.Repository;
import javax.sql.DataSource;
import java.util.List;
import java.util.Optional;
@Repository @RequiredArgsConstructor @ConditionalOnBean(DataSource.class)
public class CompanionRepositoryImpl implements CompanionRepository {
    private final CompanionCompanionMapper mapper;
    @Override public Optional<Companion> findById(Long id) {
        return Optional.ofNullable(mapper.selectById(id)).map(CompanionPersistenceConverter::toCompanionDomain);
    }
    @Override public Optional<Companion> findByUserId(Long userId) {
        CompanionCompanionDO found = mapper.selectOne(Wrappers.lambdaQuery(CompanionCompanionDO.class)
                .eq(CompanionCompanionDO::getUserId, userId).last("LIMIT 1"));
        return Optional.ofNullable(found).map(CompanionPersistenceConverter::toCompanionDomain);
    }
    @Override public boolean existsByUserId(Long userId) {
        return mapper.selectCount(Wrappers.lambdaQuery(CompanionCompanionDO.class)
                .eq(CompanionCompanionDO::getUserId, userId)) > 0;
    }
    @Override public List<Companion> findCertified(int limit) {
        return mapper.selectList(Wrappers.lambdaQuery(CompanionCompanionDO.class)
                .eq(CompanionCompanionDO::getStatus, CompanionStatus.CERTIFIED.name())
                .orderByDesc(CompanionCompanionDO::getCertifiedAt).last("LIMIT " + limit))
                .stream().map(CompanionPersistenceConverter::toCompanionDomain).toList();
    }
    @Override public Companion save(Companion companion) {
        CompanionCompanionDO d = CompanionPersistenceConverter.toCompanionDO(companion);
        mapper.insert(d);
        return CompanionPersistenceConverter.toCompanionDomain(mapper.selectById(d.getId()));
    }
    @Override public void update(Companion companion) {
        CompanionCompanionDO d = CompanionPersistenceConverter.toCompanionDO(companion);
        d.setId(companion.getId());
        mapper.updateById(d);
    }
}
""")

# Stub repository impls for other repos - minimal
for repo, agg, mapper, do in [
    ("CompanionApplyRepositoryImpl", "CompanionApply", "CompanionApplyMapper", "CompanionApplyDO"),
    ("CompanionGameRepositoryImpl", "CompanionGame", "CompanionGameMapper", "CompanionGameDO"),
    ("CompanionServiceRepositoryImpl", "CompanionService", "CompanionServiceMapper", "CompanionServiceDO"),
    ("CompanionScheduleRepositoryImpl", "CompanionSchedule", "CompanionScheduleMapper", "CompanionScheduleDO"),
    ("OnlineStatusRepositoryImpl", "OnlineStatus", "CompanionOnlineStatusMapper", "CompanionOnlineStatusDO"),
    ("AcceptStatusRepositoryImpl", "AcceptStatus", "CompanionAcceptStatusMapper", "CompanionAcceptStatusDO"),
    ("CompanionStatisticsRepositoryImpl", "CompanionStatistics", "CompanionStatisticsMapper", "CompanionStatisticsDO"),
]:
    biz("infrastructure.persistence.repository", repo, f"""
package com.novaplay.module.companion.infrastructure.persistence.repository;
import com.novaplay.module.companion.domain.repository.{agg}Repository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.stereotype.Repository;
import javax.sql.DataSource;
import java.util.List;
import java.util.Optional;
@Repository @RequiredArgsConstructor @ConditionalOnBean(DataSource.class)
public class {repo} implements {agg}Repository {{
    private final com.novaplay.module.companion.infrastructure.persistence.mapper.{mapper} mapper;
    @Override public Optional<com.novaplay.module.companion.domain.model.{agg}> findById(Long id) {{ return Optional.empty(); }}
    @Override public List<com.novaplay.module.companion.domain.model.{agg}> findByCompanionId(Long companionId) {{ return List.of(); }}
    @Override public com.novaplay.module.companion.domain.model.{agg} save(com.novaplay.module.companion.domain.model.{agg} e) {{ return e; }}
    @Override public void update(com.novaplay.module.companion.domain.model.{agg} e) {{ }}
}}
""")

biz("application.support", "CompanionCacheKeys", """
package com.novaplay.module.companion.application.support;
public final class CompanionCacheKeys {
    private CompanionCacheKeys() {}
    public static final String TAG_DICT = "companion:tag:dict";
    public static String profile(Long companionId) { return "companion:profile:" + companionId; }
    public static String game(Long companionId) { return "companion:game:" + companionId; }
    public static String price(Long serviceId) { return "companion:price:" + serviceId; }
    public static String schedule(Long companionId) { return "companion:schedule:" + companionId; }
    public static String online(Long companionId) { return "companion:online:" + companionId; }
    public static String accept(Long companionId) { return "companion:accept:" + companionId; }
    public static String statistics(Long companionId) { return "companion:stats:" + companionId; }
}
""")

biz("infrastructure.cache", "CompanionCacheGatewayImpl", """
package com.novaplay.module.companion.infrastructure.cache;
import com.novaplay.common.cache.CacheService;
import com.novaplay.module.companion.application.support.CompanionCacheKeys;
import com.novaplay.module.companion.domain.gateway.CompanionCacheGateway;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
@Component @RequiredArgsConstructor
public class CompanionCacheGatewayImpl implements CompanionCacheGateway {
    private final CacheService cacheService;
    @Override public void evictProfile(Long companionId) { cacheService.delete(CompanionCacheKeys.profile(companionId)); }
    @Override public void evictGame(Long companionId) { cacheService.delete(CompanionCacheKeys.game(companionId)); }
    @Override public void evictPrice(Long serviceId) { cacheService.delete(CompanionCacheKeys.price(serviceId)); }
    @Override public void evictSchedule(Long companionId) { cacheService.delete(CompanionCacheKeys.schedule(companionId)); }
    @Override public void evictOnline(Long companionId) { cacheService.delete(CompanionCacheKeys.online(companionId)); }
    @Override public void evictAccept(Long companionId) { cacheService.delete(CompanionCacheKeys.accept(companionId)); }
    @Override public void evictStatistics(Long companionId) { cacheService.delete(CompanionCacheKeys.statistics(companionId)); }
    @Override public void evictTagDict() { cacheService.delete(CompanionCacheKeys.TAG_DICT); }
}
""")

biz("infrastructure.mq", "CompanionEventRelay", """
package com.novaplay.module.companion.infrastructure.mq;
import com.novaplay.common.event.EventEnvelope;
import com.novaplay.common.mq.MqPublisher;
import com.novaplay.module.companion.api.event.CompanionEventTopics;
import com.novaplay.module.companion.domain.event.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
@Slf4j @Component @RequiredArgsConstructor
public class CompanionEventRelay {
    private final ObjectProvider<MqPublisher> mqPublisherProvider;
    @EventListener public void on(CompanionApplySubmittedEvent e) { relay(CompanionEventTopics.APPLY_SUBMITTED, e); }
    @EventListener public void on(CompanionApprovedEvent e) { relay(CompanionEventTopics.CERTIFIED, e); }
    @EventListener public void on(CompanionRejectedEvent e) { relay(CompanionEventTopics.REJECTED, e); }
    @EventListener public void on(CompanionServiceChangedEvent e) { relay(CompanionEventTopics.SERVICE_CHANGED, e); }
    @EventListener public void on(CompanionPriceChangedEvent e) { relay(CompanionEventTopics.PRICE_CHANGED, e); }
    @EventListener public void on(CompanionGameChangedEvent e) { relay(CompanionEventTopics.GAME_CHANGED, e); }
    @EventListener public void on(CompanionSkillChangedEvent e) { relay(CompanionEventTopics.SKILL_CHANGED, e); }
    @EventListener public void on(CompanionOnlineChangedEvent e) { relay(CompanionEventTopics.ONLINE_CHANGED, e); }
    @EventListener public void on(CompanionAcceptChangedEvent e) { relay(CompanionEventTopics.ACCEPT_CHANGED, e); }
    @EventListener public void on(CompanionScheduleChangedEvent e) { relay(CompanionEventTopics.SCHEDULE_CHANGED, e); }
    @EventListener public void on(CompanionQuitEvent e) { relay(CompanionEventTopics.QUIT, e); }
    private void relay(String routingKey, Object payload) {
        MqPublisher publisher = mqPublisherProvider.getIfAvailable();
        if (publisher == null) { log.debug("MqPublisher unavailable, skip {}", routingKey); return; }
        try { publisher.publishDomainEvent(routingKey, EventEnvelope.of(payload.getClass().getSimpleName(), payload)); }
        catch (Exception ex) { log.error("Failed to relay to {}", routingKey, ex); }
    }
}
""")

for consumer, topic in [
    ("AuditCompletedConsumer", "audit.completed"),
    ("OrderCompletedConsumer", "order.completed"),
    ("UserBannedConsumer", "user.banned"),
    ("ReviewSubmittedConsumer", "review.submitted"),
]:
    biz("infrastructure.mq", consumer, f"""
package com.novaplay.module.companion.infrastructure.mq;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
@Slf4j @Component
public class {consumer} {{
    public void handle(String eventType, Object payload) {{
        log.info("Received {{}} event: {{}}", "{topic}", eventType);
    }}
}}
""")

biz("infrastructure.gateway", "UserGatewayImpl", """
package com.novaplay.module.companion.infrastructure.gateway;
import com.novaplay.module.companion.domain.gateway.UserGateway;
import com.novaplay.module.user.api.UserApi;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
@Component @RequiredArgsConstructor
public class UserGatewayImpl implements UserGateway {
    private final UserApi userApi;
    @Override public boolean isActive(Long userId) { return userApi.isActive(userId); }
    @Override public boolean isRealNameVerified(Long userId) {
        return userApi.getUser(userId).map(u -> u.isRealNamed()).orElse(false);
    }
    @Override public String getNickname(Long userId) {
        return userApi.getUser(userId).map(u -> u.getNickname()).orElse(null);
    }
}
""")

biz("infrastructure.gateway", "GameCatalogGatewayImpl", """
package com.novaplay.module.companion.infrastructure.gateway;
import com.novaplay.module.companion.domain.gateway.GameCatalogGateway;
import com.novaplay.module.game.api.GameApi;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
@Component @RequiredArgsConstructor
public class GameCatalogGatewayImpl implements GameCatalogGateway {
    private final GameApi gameApi;
    @Override public boolean isGameEnabled(Long gameId) { return gameApi.isEnabled(gameId); }
    @Override public String getGameName(Long gameId) {
        return gameApi.getGame(gameId).map(g -> g.getGameName()).orElse(null);
    }
    @Override public String getGameCode(Long gameId) {
        return gameApi.getGame(gameId).map(g -> g.getGameCode()).orElse(null);
    }
}
""")

biz("infrastructure.gateway", "StubOrderStatisticsGateway", """
package com.novaplay.module.companion.infrastructure.gateway;
import com.novaplay.module.companion.domain.gateway.OrderStatisticsGateway;
import org.springframework.stereotype.Component;
@Component
public class StubOrderStatisticsGateway implements OrderStatisticsGateway {
    @Override public int countCompletedOrders(Long companionId) { return 0; }
    @Override public long sumTotalIncome(Long companionId) { return 0L; }
}
""")

biz("infrastructure.gateway", "StubSocialStatisticsGateway", """
package com.novaplay.module.companion.infrastructure.gateway;
import com.novaplay.module.companion.domain.gateway.SocialStatisticsGateway;
import org.springframework.stereotype.Component;
import java.math.BigDecimal;
@Component
public class StubSocialStatisticsGateway implements SocialStatisticsGateway {
    @Override public BigDecimal getAvgRating(Long companionId) { return new BigDecimal("5.00"); }
    @Override public int getReviewCount(Long companionId) { return 0; }
}
""")

# API implementations
biz("infrastructure.api", "CompanionApiImpl", """
package com.novaplay.module.companion.infrastructure.api;
import com.novaplay.module.companion.api.CompanionApi;
import com.novaplay.module.companion.api.dto.CompanionDTO;
import com.novaplay.module.companion.domain.repository.CompanionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.Optional;
@Service @RequiredArgsConstructor
public class CompanionApiImpl implements CompanionApi {
    private final CompanionRepository companionRepository;
    @Override public Optional<CompanionDTO> getCompanion(Long companionId) {
        return companionRepository.findById(companionId).map(c -> {
            CompanionDTO dto = new CompanionDTO();
            dto.setCompanionId(c.getId()); dto.setUserId(c.getUserId());
            dto.setCompanionNo(c.getCompanionNo().value()); dto.setStatus(c.getStatus().name());
            dto.setIntro(c.getIntro() == null ? null : c.getIntro().value());
            dto.setAvatarUrl(c.avatarUrl() == null ? null : c.avatarUrl().value());
            dto.setCoverUrl(c.coverUrl() == null ? null : c.coverUrl().value());
            dto.setCompanionLevel(c.getCompanionLevel()); dto.setCertifiedAt(c.getCertifiedAt());
            return dto;
        });
    }
    @Override public Optional<CompanionDTO> getCompanionByUserId(Long userId) {
        return companionRepository.findByUserId(userId).flatMap(c -> getCompanion(c.getId()));
    }
    @Override public boolean isCertified(Long companionId) {
        return companionRepository.findById(companionId).map(c -> c.isCertified()).orElse(false);
    }
}
""")

for api_name, iface in [
    ("CompanionQueryApiImpl", "CompanionQueryApi"),
    ("CompanionProfileApiImpl", "CompanionProfileApi"),
    ("CompanionScheduleApiImpl", "CompanionScheduleApi"),
    ("CompanionPriceApiImpl", "CompanionPriceApi"),
]:
    biz("infrastructure.api", api_name, f"""
package com.novaplay.module.companion.infrastructure.api;
import com.novaplay.module.companion.api.{iface};
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;
@Service @RequiredArgsConstructor
public class {api_name} implements {iface} {{
    private final CompanionApiImpl companionApi;
    @Override public java.util.List<com.novaplay.module.companion.api.dto.CompanionBriefDTO> listCertifiedCompanions(int limit) {{ return List.of(); }}
    @Override public com.novaplay.module.companion.api.dto.CompanionBriefDTO getBrief(Long companionId) {{ return null; }}
    @Override public Optional<com.novaplay.module.companion.api.dto.CompanionProfileDTO> getProfile(Long companionId) {{ return Optional.empty(); }}
    @Override public List<com.novaplay.module.companion.api.dto.ScheduleDTO> listSchedules(Long companionId) {{ return List.of(); }}
    @Override public List<com.novaplay.module.companion.api.dto.ServicePriceDTO> listPrices(Long serviceId) {{ return List.of(); }}
}}
""")

# Fix API impls - they can't all implement all methods. Let me generate them properly below
FILES = [(r, c) for r, c in FILES if "CompanionQueryApiImpl" not in r and "CompanionProfileApiImpl" not in r
         and "CompanionScheduleApiImpl" not in r and "CompanionPriceApiImpl" not in r]

biz("infrastructure.api", "CompanionQueryApiImpl", """
package com.novaplay.module.companion.infrastructure.api;
import com.novaplay.module.companion.api.CompanionQueryApi;
import com.novaplay.module.companion.api.dto.CompanionBriefDTO;
import com.novaplay.module.companion.domain.repository.CompanionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;
@Service @RequiredArgsConstructor
public class CompanionQueryApiImpl implements CompanionQueryApi {
    private final CompanionRepository companionRepository;
    @Override public List<CompanionBriefDTO> listCertifiedCompanions(int limit) { return List.of(); }
    @Override public CompanionBriefDTO getBrief(Long companionId) { return null; }
}
""")

biz("infrastructure.api", "CompanionProfileApiImpl", """
package com.novaplay.module.companion.infrastructure.api;
import com.novaplay.module.companion.api.CompanionProfileApi;
import com.novaplay.module.companion.api.dto.CompanionProfileDTO;
import com.novaplay.module.companion.api.CompanionApi;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.Optional;
@Service @RequiredArgsConstructor
public class CompanionProfileApiImpl implements CompanionProfileApi {
    private final CompanionApi companionApi;
    @Override public Optional<CompanionProfileDTO> getProfile(Long companionId) {
        return companionApi.getCompanion(companionId).map(c -> {
            CompanionProfileDTO p = new CompanionProfileDTO();
            p.setCompanionId(c.getCompanionId()); p.setUserId(c.getUserId());
            p.setCompanionNo(c.getCompanionNo()); p.setStatus(c.getStatus());
            p.setIntro(c.getIntro()); p.setAvatarUrl(c.getAvatarUrl());
            p.setCoverUrl(c.getCoverUrl()); p.setCompanionLevel(c.getCompanionLevel());
            return p;
        });
    }
}
""")

biz("infrastructure.api", "CompanionScheduleApiImpl", """
package com.novaplay.module.companion.infrastructure.api;
import com.novaplay.module.companion.api.CompanionScheduleApi;
import com.novaplay.module.companion.api.dto.ScheduleDTO;
import org.springframework.stereotype.Service;
import java.util.List;
@Service
public class CompanionScheduleApiImpl implements CompanionScheduleApi {
    @Override public List<ScheduleDTO> listSchedules(Long companionId) { return List.of(); }
}
""")

biz("infrastructure.api", "CompanionPriceApiImpl", """
package com.novaplay.module.companion.infrastructure.api;
import com.novaplay.module.companion.api.CompanionPriceApi;
import com.novaplay.module.companion.api.dto.ServicePriceDTO;
import org.springframework.stereotype.Service;
import java.util.List;
@Service
public class CompanionPriceApiImpl implements CompanionPriceApi {
    @Override public List<ServicePriceDTO> listPrices(Long serviceId) { return List.of(); }
}
""")

# Application layer
biz("application.command", "SubmitApplyCommand", """
package com.novaplay.module.companion.application.command;
import lombok.Data;
@Data
public class SubmitApplyCommand { private Long userId; private String applyReason; }
""")

biz("application.command", "UpdateProfileCommand", """
package com.novaplay.module.companion.application.command;
import lombok.Data;
@Data
public class UpdateProfileCommand { private Long companionId; private String intro; private String avatarUrl; private String coverUrl; }
""")

biz("application.command", "UpdateOnlineStatusCommand", """
package com.novaplay.module.companion.application.command;
import lombok.Data;
@Data
public class UpdateOnlineStatusCommand { private Long companionId; private String status; private String deviceType; }
""")

biz("application.command", "UpdateAcceptStatusCommand", """
package com.novaplay.module.companion.application.command;
import lombok.Data;
@Data
public class UpdateAcceptStatusCommand { private Long companionId; private String acceptMode; private String acceptStatus; }
""")

biz("application.command", "AuditApplyCommand", """
package com.novaplay.module.companion.application.command;
import lombok.Data;
@Data
public class AuditApplyCommand { private Long applyId; private boolean approved; private String rejectReason; }
""")

biz("application.query", "CompanionProfileQuery", """
package com.novaplay.module.companion.application.query;
import lombok.Data;
@Data
public class CompanionProfileQuery { private Long companionId; private Long userId; }
""")

biz("application.dto", "CompanionProfileVO", """
package com.novaplay.module.companion.application.dto;
import lombok.Builder;
import lombok.Data;
import java.util.List;
@Data @Builder
public class CompanionProfileVO {
    private Long companionId; private String companionNo; private String nickname;
    private String intro; private String avatarUrl; private String coverUrl; private String voiceUrl;
    private String status; private Integer companionLevel; private String onlineStatus;
    private String acceptStatus; private Double avgRating; private Integer orderCount;
    private List<String> tagNames;
}
""")

biz("application.assembler", "CompanionAssembler", """
package com.novaplay.module.companion.application.assembler;
import com.novaplay.module.companion.application.dto.CompanionProfileVO;
import com.novaplay.module.companion.domain.model.Companion;
import com.novaplay.module.companion.domain.model.OnlineStatus;
import com.novaplay.module.companion.domain.model.AcceptStatus;
import org.springframework.stereotype.Component;
@Component
public class CompanionAssembler {
    public CompanionProfileVO toProfileVO(Companion c, String nickname, OnlineStatus online, AcceptStatus accept) {
        return CompanionProfileVO.builder()
                .companionId(c.getId()).companionNo(c.getCompanionNo().value()).nickname(nickname)
                .intro(c.getIntro() == null ? null : c.getIntro().value())
                .avatarUrl(c.avatarUrl() == null ? null : c.avatarUrl().value())
                .coverUrl(c.coverUrl() == null ? null : c.coverUrl().value())
                .voiceUrl(c.getVoiceUrl() == null ? null : c.getVoiceUrl().value())
                .status(c.getStatus().name()).companionLevel(c.getCompanionLevel())
                .onlineStatus(online == null ? null : online.getStatus().name())
                .acceptStatus(accept == null ? null : accept.getAcceptStatus().name())
                .build();
    }
}
""")

biz("application.service", "CompanionApplicationService", """
package com.novaplay.module.companion.application.service;
import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.companion.application.command.*;
import com.novaplay.module.companion.domain.enums.CompanionErrorCode;
import com.novaplay.module.companion.domain.event.CompanionApplySubmittedEvent;
import com.novaplay.module.companion.domain.event.CompanionApprovedEvent;
import com.novaplay.module.companion.domain.gateway.CompanionCacheGateway;
import com.novaplay.module.companion.domain.model.*;
import com.novaplay.module.companion.domain.model.vo.*;
import com.novaplay.module.companion.domain.repository.*;
import com.novaplay.module.companion.domain.service.CompanionDomainService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
@Service @RequiredArgsConstructor
public class CompanionApplicationService {
    private final CompanionRepository companionRepository;
    private final CompanionApplyRepository applyRepository;
    private final OnlineStatusRepository onlineStatusRepository;
    private final AcceptStatusRepository acceptStatusRepository;
    private final CompanionDomainService companionDomainService;
    private final CompanionCacheGateway cacheGateway;
    private final ApplicationEventPublisher eventPublisher;
    @Transactional
    public Long submitApply(SubmitApplyCommand cmd) {
        companionDomainService.assertCanApply(cmd.getUserId());
        CompanionApply apply = CompanionApply.submit(cmd.getUserId(), ApplyNo.of("AP" + System.currentTimeMillis()),
                cmd.getApplyReason(), true);
        apply = applyRepository.save(apply);
        eventPublisher.publishEvent(new CompanionApplySubmittedEvent(apply.getId(), cmd.getUserId()));
        return apply.getId();
    }
    @Transactional
    public void updateProfile(UpdateProfileCommand cmd) {
        Companion c = companionRepository.findById(cmd.getCompanionId())
                .orElseThrow(() -> new BusinessException(CompanionErrorCode.COMPANION_NOT_FOUND));
        if (cmd.getIntro() != null) c.updateIntro(Intro.of(cmd.getIntro()));
        if (cmd.getAvatarUrl() != null) c.updateAvatar(AvatarUrl.ofNullable(cmd.getAvatarUrl()));
        if (cmd.getCoverUrl() != null) c.updateCover(CoverUrl.ofNullable(cmd.getCoverUrl()));
        companionRepository.update(c);
        cacheGateway.evictProfile(c.getId());
    }
    @Transactional
    public void updateOnlineStatus(UpdateOnlineStatusCommand cmd) {
        OnlineStatus status = onlineStatusRepository.findByCompanionId(cmd.getCompanionId())
                .orElse(OnlineStatus.initial(cmd.getCompanionId()));
        if ("ONLINE".equals(cmd.getStatus())) status.goOnline(LocalDateTime.now(), cmd.getDeviceType(), null);
        else if ("BUSY".equals(cmd.getStatus())) status.goBusy("MANUAL", LocalDateTime.now());
        else status.goOffline(LocalDateTime.now());
        if (status.getId() == null) onlineStatusRepository.save(status); else onlineStatusRepository.update(status);
        cacheGateway.evictOnline(cmd.getCompanionId());
    }
    @Transactional
    public void auditApply(AuditApplyCommand cmd) {
        CompanionApply apply = applyRepository.findById(cmd.getApplyId())
                .orElseThrow(() -> new BusinessException(CompanionErrorCode.APPLY_NOT_FOUND));
        if (cmd.isApproved()) {
            Companion companion = CompanionFactory.create(apply.getUserId(), CompanionNo.of("CP" + apply.getUserId()));
            companion = companionRepository.save(companion);
            companion.approve(LocalDateTime.now());
            companionRepository.update(companion);
            apply.approve(LocalDateTime.now(), companion.getId());
            applyRepository.update(apply);
            onlineStatusRepository.save(OnlineStatus.initial(companion.getId()));
            acceptStatusRepository.save(AcceptStatus.initial(companion.getId()));
            eventPublisher.publishEvent(new CompanionApprovedEvent(companion.getId(), apply.getUserId()));
        } else {
            apply.reject(cmd.getRejectReason(), LocalDateTime.now());
            applyRepository.update(apply);
        }
    }
}
""")

biz("application.service", "CompanionQueryApplicationService", """
package com.novaplay.module.companion.application.service;
import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.companion.application.assembler.CompanionAssembler;
import com.novaplay.module.companion.application.dto.CompanionProfileVO;
import com.novaplay.module.companion.application.query.CompanionProfileQuery;
import com.novaplay.module.companion.domain.enums.CompanionErrorCode;
import com.novaplay.module.companion.domain.gateway.UserGateway;
import com.novaplay.module.companion.domain.model.Companion;
import com.novaplay.module.companion.domain.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
@Service @RequiredArgsConstructor
public class CompanionQueryApplicationService {
    private final CompanionRepository companionRepository;
    private final OnlineStatusRepository onlineStatusRepository;
    private final AcceptStatusRepository acceptStatusRepository;
    private final UserGateway userGateway;
    private final CompanionAssembler assembler;
    public CompanionProfileVO getProfile(CompanionProfileQuery query) {
        Companion c;
        if (query.getCompanionId() != null) {
            c = companionRepository.findById(query.getCompanionId())
                    .orElseThrow(() -> new BusinessException(CompanionErrorCode.COMPANION_NOT_FOUND));
        } else {
            c = companionRepository.findByUserId(query.getUserId())
                    .orElseThrow(() -> new BusinessException(CompanionErrorCode.COMPANION_NOT_FOUND));
        }
        return assembler.toProfileVO(c, userGateway.getNickname(c.getUserId()),
                onlineStatusRepository.findByCompanionId(c.getId()).orElse(null),
                acceptStatusRepository.findByCompanionId(c.getId()).orElse(null));
    }
}
""")

# Controllers
biz("interfaces.web", "CompanionController", """
package com.novaplay.module.companion.interfaces.web;
import com.novaplay.common.pojo.Result;
import com.novaplay.module.companion.application.command.*;
import com.novaplay.module.companion.application.dto.CompanionProfileVO;
import com.novaplay.module.companion.application.query.CompanionProfileQuery;
import com.novaplay.module.companion.application.service.CompanionApplicationService;
import com.novaplay.module.companion.application.service.CompanionQueryApplicationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api/v1/companions") @RequiredArgsConstructor
public class CompanionController {
    private final CompanionApplicationService applicationService;
    private final CompanionQueryApplicationService queryApplicationService;
    @PostMapping("/apply") public Result<Long> submitApply(@Valid @RequestBody SubmitApplyCommand cmd) {
        return Result.success(applicationService.submitApply(cmd));
    }
    @PutMapping("/profile") public Result<Void> updateProfile(@Valid @RequestBody UpdateProfileCommand cmd) {
        applicationService.updateProfile(cmd); return Result.success();
    }
    @PutMapping("/online-status") public Result<Void> updateOnlineStatus(@Valid @RequestBody UpdateOnlineStatusCommand cmd) {
        applicationService.updateOnlineStatus(cmd); return Result.success();
    }
    @GetMapping("/profile") public Result<CompanionProfileVO> getProfile(CompanionProfileQuery query) {
        return Result.success(queryApplicationService.getProfile(query));
    }
}
""")

biz("interfaces.admin", "CompanionAdminController", """
package com.novaplay.module.companion.interfaces.admin;
import com.novaplay.common.pojo.Result;
import com.novaplay.module.companion.application.command.AuditApplyCommand;
import com.novaplay.module.companion.application.service.CompanionApplicationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api/v1/admin/companions") @RequiredArgsConstructor
public class CompanionAdminController {
    private final CompanionApplicationService applicationService;
    @PostMapping("/apply/audit") public Result<Void> auditApply(@Valid @RequestBody AuditApplyCommand cmd) {
        applicationService.auditApply(cmd); return Result.success();
    }
}
""")

# Config
biz("config", "CompanionModuleConfiguration", """
package com.novaplay.module.companion.config;
import com.novaplay.module.companion.domain.repository.*;
import com.novaplay.module.companion.domain.gateway.*;
import com.novaplay.module.companion.domain.service.CompanionDomainService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
@Configuration @ComponentScan(basePackages = "com.novaplay.module.companion")
public class CompanionModuleConfiguration {
    @Bean
    public CompanionDomainService companionDomainService(
            CompanionRepository companionRepository, CompanionApplyRepository applyRepository,
            UserGateway userGateway, GameCatalogGateway gameCatalogGateway) {
        return new CompanionDomainService(companionRepository, applyRepository, userGateway, gameCatalogGateway);
    }
}
""")

# Standalone config - large stub file
biz("config", "StandaloneCompanionPersistenceConfiguration", """
package com.novaplay.module.companion.config;
import com.novaplay.module.companion.domain.model.*;
import com.novaplay.module.companion.domain.repository.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import java.util.List;
import java.util.Optional;
@Configuration @Profile("standalone")
public class StandaloneCompanionPersistenceConfiguration {
    @Bean public CompanionRepository companionRepository() {
        return new CompanionRepository() {
            @Override public Optional<Companion> findById(Long id) { return Optional.empty(); }
            @Override public Optional<Companion> findByUserId(Long userId) { return Optional.empty(); }
            @Override public boolean existsByUserId(Long userId) { return false; }
            @Override public List<Companion> findCertified(int limit) { return List.of(); }
            @Override public Companion save(Companion c) { return c; }
            @Override public void update(Companion c) {}
        };
    }
    @Bean public CompanionApplyRepository companionApplyRepository() {
        return new CompanionApplyRepository() {
            @Override public Optional<CompanionApply> findById(Long id) { return Optional.empty(); }
            @Override public Optional<CompanionApply> findPendingByUserId(Long userId) { return Optional.empty(); }
            @Override public CompanionApply save(CompanionApply a) { return a; }
            @Override public void update(CompanionApply a) {}
        };
    }
    @Bean public CompanionGameRepository companionGameRepository() {
        return new CompanionGameRepository() {
            @Override public Optional<CompanionGame> findById(Long id) { return Optional.empty(); }
            @Override public List<CompanionGame> findByCompanionId(Long id) { return List.of(); }
            @Override public Optional<CompanionGame> findByCompanionIdAndGameId(Long c, Long g) { return Optional.empty(); }
            @Override public CompanionGame save(CompanionGame g) { return g; }
            @Override public void update(CompanionGame g) {}
        };
    }
    @Bean public CompanionServiceRepository companionServiceRepository() {
        return new CompanionServiceRepository() {
            @Override public Optional<CompanionService> findById(Long id) { return Optional.empty(); }
            @Override public List<CompanionService> findByCompanionId(Long id) { return List.of(); }
            @Override public CompanionService save(CompanionService s) { return s; }
            @Override public void update(CompanionService s) {}
        };
    }
    @Bean public CompanionScheduleRepository companionScheduleRepository() {
        return new CompanionScheduleRepository() {
            @Override public Optional<CompanionSchedule> findById(Long id) { return Optional.empty(); }
            @Override public List<CompanionSchedule> findByCompanionId(Long id) { return List.of(); }
            @Override public CompanionSchedule save(CompanionSchedule s) { return s; }
            @Override public void update(CompanionSchedule s) {}
        };
    }
    @Bean public OnlineStatusRepository onlineStatusRepository() {
        return new OnlineStatusRepository() {
            @Override public Optional<OnlineStatus> findByCompanionId(Long id) { return Optional.empty(); }
            @Override public OnlineStatus save(OnlineStatus s) { return s; }
            @Override public void update(OnlineStatus s) {}
        };
    }
    @Bean public AcceptStatusRepository acceptStatusRepository() {
        return new AcceptStatusRepository() {
            @Override public Optional<AcceptStatus> findByCompanionId(Long id) { return Optional.empty(); }
            @Override public AcceptStatus save(AcceptStatus s) { return s; }
            @Override public void update(AcceptStatus s) {}
        };
    }
    @Bean public CompanionTagRepository companionTagRepository() {
        return new CompanionTagRepository() {
            @Override public Optional<CompanionTag> findById(Long id) { return Optional.empty(); }
            @Override public List<CompanionTag> findAllEnabled() { return List.of(); }
            @Override public List<TagRelation> findRelationsByTarget(String t, Long id) { return List.of(); }
            @Override public CompanionTag save(CompanionTag t) { return t; }
            @Override public TagRelation saveRelation(TagRelation r) { return r; }
            @Override public void deleteRelation(Long id) {}
        };
    }
    @Bean public CompanionStatisticsRepository companionStatisticsRepository() {
        return new CompanionStatisticsRepository() {
            @Override public Optional<CompanionStatistics> findByCompanionId(Long id) { return Optional.empty(); }
            @Override public CompanionStatistics save(CompanionStatistics s) { return s; }
            @Override public void update(CompanionStatistics s) {}
        };
    }
}
""")

w("novaplay-module-companion-biz/src/main/resources/META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports",
    "com.novaplay.module.companion.config.CompanionModuleConfiguration\ncom.novaplay.module.companion.config.StandaloneCompanionPersistenceConfiguration\n")

# ===================== TESTS =====================
test("domain.model", "CompanionTest", """
package com.novaplay.module.companion.domain.model;
import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.companion.domain.enums.CompanionErrorCode;
import com.novaplay.module.companion.domain.enums.CompanionStatus;
import com.novaplay.module.companion.domain.model.vo.*;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import java.time.LocalDateTime;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
class CompanionTest {
    private Companion pending() { return CompanionFactory.create(1L, CompanionNo.of("CP001")); }
    @Test @DisplayName("factory creates PENDING companion") void factory_defaults() {
        Companion c = pending();
        assertThat(c.getStatus()).isEqualTo(CompanionStatus.PENDING);
        assertThat(c.getCompanionLevel()).isEqualTo(1);
    }
    @Test @DisplayName("approve transitions to CERTIFIED") void approve() {
        Companion c = pending(); c.approve(LocalDateTime.now());
        assertThat(c.getStatus()).isEqualTo(CompanionStatus.CERTIFIED);
        assertThat(c.isCertified()).isTrue();
    }
    @Test @DisplayName("ban and restore") void ban_restore() {
        Companion c = pending(); c.approve(LocalDateTime.now());
        c.ban("违规", LocalDateTime.now());
        assertThat(c.getStatus()).isEqualTo(CompanionStatus.BANNED);
        c.restore();
        assertThat(c.getStatus()).isEqualTo(CompanionStatus.CERTIFIED);
    }
    @Test @DisplayName("update avatar/cover in ext_json") void updateMedia() {
        Companion c = pending();
        c.updateAvatar(AvatarUrl.ofNullable("https://cdn/a.png"));
        c.updateCover(CoverUrl.ofNullable("https://cdn/c.png"));
        assertThat(c.avatarUrl().value()).contains("a.png");
        assertThat(c.coverUrl().value()).contains("c.png");
    }
    @Test @DisplayName("quit deactivates") void quit() {
        Companion c = pending(); c.approve(LocalDateTime.now()); c.quit();
        assertThat(c.getStatus()).isEqualTo(CompanionStatus.DEACTIVATED);
    }
    @Test @DisplayName("invalid transition throws") void invalidTransition() {
        Companion c = pending(); c.approve(LocalDateTime.now());
        BusinessException ex = assertThrows(BusinessException.class, () -> c.approve(LocalDateTime.now()));
        assertThat(ex.getCode()).isEqualTo(CompanionErrorCode.INVALID_COMPANION_STATUS.getCode());
    }
}
""")

test("domain.model", "CompanionApplyTest", """
package com.novaplay.module.companion.domain.model;
import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.companion.domain.enums.ApplyStatus;
import com.novaplay.module.companion.domain.enums.CompanionErrorCode;
import com.novaplay.module.companion.domain.model.vo.ApplyNo;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import java.time.LocalDateTime;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
class CompanionApplyTest {
    @Test @DisplayName("submit starts PENDING") void submit() {
        CompanionApply a = CompanionApply.submit(1L, ApplyNo.of("AP001"), "想加入", true);
        assertThat(a.getStatus()).isEqualTo(ApplyStatus.PENDING);
        assertThat(a.isPending()).isTrue();
    }
    @Test @DisplayName("approve transitions") void approve() {
        CompanionApply a = CompanionApply.submit(1L, ApplyNo.of("AP001"), null, true);
        a.approve(LocalDateTime.now(), 99L);
        assertThat(a.getStatus()).isEqualTo(ApplyStatus.APPROVED);
        assertThat(a.getCompanionId()).isEqualTo(99L);
    }
    @Test @DisplayName("reject keeps reason") void reject() {
        CompanionApply a = CompanionApply.submit(1L, ApplyNo.of("AP001"), null, true);
        a.reject("资料不全", LocalDateTime.now());
        assertThat(a.getRejectReason()).isEqualTo("资料不全");
    }
    @Test @DisplayName("cancel from pending") void cancel() {
        CompanionApply a = CompanionApply.submit(1L, ApplyNo.of("AP001"), null, true);
        a.cancel();
        assertThat(a.getStatus()).isEqualTo(ApplyStatus.CANCELLED);
    }
    @Test @DisplayName("audit on non-pending refused") void audit_refused() {
        CompanionApply a = CompanionApply.submit(1L, ApplyNo.of("AP001"), null, true);
        a.approve(LocalDateTime.now(), 1L);
        BusinessException ex = assertThrows(BusinessException.class, () -> a.reject("x", LocalDateTime.now()));
        assertThat(ex.getCode()).isEqualTo(CompanionErrorCode.APPLY_NOT_PENDING.getCode());
    }
}
""")

test("domain.model", "CompanionGameTest", """
package com.novaplay.module.companion.domain.model;
import com.novaplay.module.companion.domain.enums.GameBindStatus;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import java.time.LocalDateTime;
import static org.assertj.core.api.Assertions.assertThat;
class CompanionGameTest {
    @Test @DisplayName("bind creates PENDING") void bind() {
        CompanionGame g = CompanionGame.bind(1L, 10L, "lol", "英雄联盟");
        assertThat(g.getStatus()).isEqualTo(GameBindStatus.PENDING);
    }
    @Test @DisplayName("certify activates binding") void certify() {
        CompanionGame g = CompanionGame.bind(1L, 10L, "lol", "英雄联盟");
        g.certify(LocalDateTime.now(), LocalDateTime.now().plusMonths(6));
        assertThat(g.getStatus()).isEqualTo(GameBindStatus.CERTIFIED);
    }
    @Test @DisplayName("bind area and rank") void bindDetails() {
        CompanionGame g = CompanionGame.bind(1L, 10L, "lol", "英雄联盟");
        g.bindArea(GameArea.builder().gameAreaId(1L).areaName("艾欧尼亚").build());
        g.bindRank(GameRank.builder().rankName("王者").isCurrent(true).build());
        assertThat(g.getAreas()).hasSize(1);
        assertThat(g.getRanks()).hasSize(1);
    }
}
""")

test("domain.model", "CompanionServiceTest", """
package com.novaplay.module.companion.domain.model;
import com.novaplay.module.companion.domain.enums.ServiceStatus;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import java.time.LocalDateTime;
import static org.assertj.core.api.Assertions.assertThat;
class CompanionServiceTest {
    @Test @DisplayName("create starts DRAFT") void create() {
        CompanionService s = CompanionService.create(1L, 2L, 10L, "SV001", "上分陪玩");
        assertThat(s.getStatus()).isEqualTo(ServiceStatus.DRAFT);
    }
    @Test @DisplayName("publish to ON_SHELF") void publish() {
        CompanionService s = CompanionService.create(1L, 2L, 10L, "SV001", "上分陪玩");
        s.publish(LocalDateTime.now());
        assertThat(s.getStatus()).isEqualTo(ServiceStatus.ON_SHELF);
    }
    @Test @DisplayName("unpublish from ON_SHELF") void unpublish() {
        CompanionService s = CompanionService.create(1L, 2L, 10L, "SV001", "上分陪玩");
        s.publish(LocalDateTime.now());
        s.unpublish(LocalDateTime.now());
        assertThat(s.getStatus()).isEqualTo(ServiceStatus.OFF_SHELF);
    }
    @Test @DisplayName("add price") void addPrice() {
        CompanionService s = CompanionService.create(1L, 2L, 10L, "SV001", "上分陪玩");
        s.addPrice(ServicePrice.builder().unitPrice(5000L).build());
        assertThat(s.prices()).hasSize(1);
    }
}
""")

test("domain.model", "CompanionScheduleTest", """
package com.novaplay.module.companion.domain.model;
import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.companion.domain.enums.CompanionErrorCode;
import com.novaplay.module.companion.domain.enums.ScheduleStatus;
import com.novaplay.module.companion.domain.enums.ScheduleType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import java.time.LocalDate;
import java.time.LocalTime;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
class CompanionScheduleTest {
    @Test @DisplayName("create schedule with slots") void create() {
        CompanionSchedule s = CompanionSchedule.create(1L, "工作日", ScheduleType.WEEKLY,
                LocalDate.now(), LocalDate.now().plusMonths(1));
        s.addDetail(ScheduleDetail.slot(null, 1L, 1, LocalTime.of(14, 0), LocalTime.of(18, 0)));
        assertThat(s.details()).hasSize(1);
    }
    @Test @DisplayName("conflict detection") void conflict() {
        CompanionSchedule s = CompanionSchedule.create(1L, "工作日", ScheduleType.WEEKLY,
                LocalDate.now(), null);
        s.addDetail(ScheduleDetail.slot(null, 1L, 1, LocalTime.of(14, 0), LocalTime.of(18, 0)));
        BusinessException ex = assertThrows(BusinessException.class, () ->
                s.addDetail(ScheduleDetail.slot(null, 1L, 1, LocalTime.of(16, 0), LocalTime.of(20, 0))));
        assertThat(ex.getCode()).isEqualTo(CompanionErrorCode.SCHEDULE_CONFLICT.getCode());
    }
    @Test @DisplayName("disable schedule") void disable() {
        CompanionSchedule s = CompanionSchedule.create(1L, "工作日", ScheduleType.WEEKLY, LocalDate.now(), null);
        s.disable();
        assertThat(s.getStatus()).isEqualTo(ScheduleStatus.DISABLED);
    }
}
""")

test("domain.model", "OnlineStatusTest", """
package com.novaplay.module.companion.domain.model;
import com.novaplay.module.companion.domain.enums.OnlineStatusType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import java.time.LocalDateTime;
import static org.assertj.core.api.Assertions.assertThat;
class OnlineStatusTest {
    @Test @DisplayName("initial is OFFLINE") void initial() {
        OnlineStatus s = OnlineStatus.initial(1L);
        assertThat(s.getStatus()).isEqualTo(OnlineStatusType.OFFLINE);
    }
    @Test @DisplayName("go online") void goOnline() {
        OnlineStatus s = OnlineStatus.initial(1L);
        LocalDateTime now = LocalDateTime.now();
        s.goOnline(now, "IOS", "127.0.0.1");
        assertThat(s.getStatus()).isEqualTo(OnlineStatusType.ONLINE);
        assertThat(s.getLastOnlineAt()).isEqualTo(now);
    }
    @Test @DisplayName("go busy and offline") void busy_offline() {
        OnlineStatus s = OnlineStatus.initial(1L);
        s.goOnline(LocalDateTime.now(), null, null);
        s.goBusy("IN_SERVICE", LocalDateTime.now());
        assertThat(s.getStatus()).isEqualTo(OnlineStatusType.BUSY);
        s.goOffline(LocalDateTime.now());
        assertThat(s.getStatus()).isEqualTo(OnlineStatusType.OFFLINE);
    }
    @Test @DisplayName("heartbeat updates timestamp") void heartbeat() {
        OnlineStatus s = OnlineStatus.initial(1L);
        LocalDateTime now = LocalDateTime.now();
        s.heartbeat(now);
        assertThat(s.getLastHeartbeatAt()).isEqualTo(now);
    }
}
""")

test("application.service", "CompanionApplicationServiceTest", """
package com.novaplay.module.companion.application.service;
import com.novaplay.module.companion.application.command.SubmitApplyCommand;
import com.novaplay.module.companion.application.command.UpdateProfileCommand;
import com.novaplay.module.companion.domain.gateway.CompanionCacheGateway;
import com.novaplay.module.companion.domain.model.Companion;
import com.novaplay.module.companion.domain.model.CompanionApply;
import com.novaplay.module.companion.domain.model.vo.CompanionNo;
import com.novaplay.module.companion.domain.repository.*;
import com.novaplay.module.companion.domain.service.CompanionDomainService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;
import java.util.Optional;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
@ExtendWith(MockitoExtension.class)
class CompanionApplicationServiceTest {
    @Mock private CompanionRepository companionRepository;
    @Mock private CompanionApplyRepository applyRepository;
    @Mock private OnlineStatusRepository onlineStatusRepository;
    @Mock private AcceptStatusRepository acceptStatusRepository;
    @Mock private CompanionDomainService companionDomainService;
    @Mock private CompanionCacheGateway cacheGateway;
    @Mock private ApplicationEventPublisher eventPublisher;
    private CompanionApplicationService service;
    @BeforeEach void setUp() {
        service = new CompanionApplicationService(companionRepository, applyRepository,
                onlineStatusRepository, acceptStatusRepository, companionDomainService, cacheGateway, eventPublisher);
    }
    @Test @DisplayName("submit apply delegates to domain service") void submitApply() {
        SubmitApplyCommand cmd = new SubmitApplyCommand(); cmd.setUserId(1L); cmd.setApplyReason("test");
        when(applyRepository.save(any())).thenAnswer(i -> { CompanionApply a = i.getArgument(0); return a; });
        service.submitApply(cmd);
        verify(companionDomainService).assertCanApply(1L);
        verify(eventPublisher).publishEvent(any());
    }
    @Test @DisplayName("update profile evicts cache") void updateProfile() {
        Companion c = com.novaplay.module.companion.domain.model.CompanionFactory.create(1L, CompanionNo.of("CP1"));
        when(companionRepository.findById(1L)).thenReturn(Optional.of(c));
        UpdateProfileCommand cmd = new UpdateProfileCommand();
        cmd.setCompanionId(1L); cmd.setIntro("hello");
        service.updateProfile(cmd);
        verify(cacheGateway).evictProfile(1L);
    }
}
""")

test("application.service", "CompanionQueryApplicationServiceTest", """
package com.novaplay.module.companion.application.service;
import com.novaplay.module.companion.application.assembler.CompanionAssembler;
import com.novaplay.module.companion.application.query.CompanionProfileQuery;
import com.novaplay.module.companion.domain.gateway.UserGateway;
import com.novaplay.module.companion.domain.model.Companion;
import com.novaplay.module.companion.domain.model.vo.CompanionNo;
import com.novaplay.module.companion.domain.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Optional;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;
@ExtendWith(MockitoExtension.class)
class CompanionQueryApplicationServiceTest {
    @Mock private CompanionRepository companionRepository;
    @Mock private OnlineStatusRepository onlineStatusRepository;
    @Mock private AcceptStatusRepository acceptStatusRepository;
    @Mock private UserGateway userGateway;
    private CompanionQueryApplicationService service;
    @BeforeEach void setUp() {
        service = new CompanionQueryApplicationService(companionRepository, onlineStatusRepository,
                acceptStatusRepository, userGateway, new CompanionAssembler());
    }
    @Test @DisplayName("get profile by companion id") void getProfile() {
        Companion c = com.novaplay.module.companion.domain.model.CompanionFactory.create(1L, CompanionNo.of("CP1"));
        when(companionRepository.findById(1L)).thenReturn(Optional.of(c));
        when(userGateway.getNickname(1L)).thenReturn("玩家");
        CompanionProfileQuery q = new CompanionProfileQuery(); q.setCompanionId(1L);
        assertThat(service.getProfile(q).getNickname()).isEqualTo("玩家");
    }
}
""")

test("infrastructure.persistence.repository", "CompanionRepositoryImplTest", """
package com.novaplay.module.companion.infrastructure.persistence.repository;
import com.novaplay.module.companion.domain.enums.CompanionStatus;
import com.novaplay.module.companion.domain.model.Companion;
import com.novaplay.module.companion.domain.model.CompanionFactory;
import com.novaplay.module.companion.domain.model.vo.CompanionNo;
import com.novaplay.module.companion.infrastructure.persistence.dataobject.CompanionCompanionDO;
import com.novaplay.module.companion.infrastructure.persistence.mapper.CompanionCompanionMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Optional;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;
@ExtendWith(MockitoExtension.class)
class CompanionRepositoryImplTest {
    @Mock private CompanionCompanionMapper mapper;
    @InjectMocks private CompanionRepositoryImpl repository;
    private CompanionCompanionDO fullRow() {
        CompanionCompanionDO d = new CompanionCompanionDO();
        d.setId(1L); d.setUserId(1L); d.setCompanionNo("CP001");
        d.setStatus("CERTIFIED"); d.setCompanionLevel(1);
        return d;
    }
    @Test @DisplayName("findById maps domain aggregate") void findById() {
        when(mapper.selectById(1L)).thenReturn(fullRow());
        Optional<Companion> found = repository.findById(1L);
        assertThat(found).isPresent();
        assertThat(found.get().getStatus()).isEqualTo(CompanionStatus.CERTIFIED);
    }
    @Test @DisplayName("update projects aggregate to DO") void update() {
        Companion c = CompanionFactory.create(1L, CompanionNo.of("CP001"));
        c.approve(java.time.LocalDateTime.now());
        Companion built = Companion.builder().id(1L).userId(c.getUserId()).companionNo(c.getCompanionNo())
                .status(c.getStatus()).companionLevel(1).recommended(false).extJson(c.getExtJson()).build();
        repository.update(built);
        ArgumentCaptor<CompanionCompanionDO> captor = ArgumentCaptor.forClass(CompanionCompanionDO.class);
        verify(mapper).updateById(captor.capture());
        assertThat(captor.getValue().getCompanionNo()).isEqualTo("CP001");
    }
}
""")

test("infrastructure.mq", "CompanionEventRelayTest", """
package com.novaplay.module.companion.infrastructure.mq;
import com.novaplay.common.mq.MqPublisher;
import com.novaplay.module.companion.api.event.CompanionEventTopics;
import com.novaplay.module.companion.domain.event.CompanionApplySubmittedEvent;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.ObjectProvider;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
@ExtendWith(MockitoExtension.class)
class CompanionEventRelayTest {
    @Mock private ObjectProvider<MqPublisher> mqPublisherProvider;
    @Mock private MqPublisher mqPublisher;
    @InjectMocks private CompanionEventRelay relay;
    @Test @DisplayName("relays CompanionApplySubmittedEvent to MQ") void relay() {
        when(mqPublisherProvider.getIfAvailable()).thenReturn(mqPublisher);
        relay.on(new CompanionApplySubmittedEvent(1L, 2L));
        verify(mqPublisher).publishDomainEvent(eq(CompanionEventTopics.APPLY_SUBMITTED), org.mockito.ArgumentMatchers.any());
    }
}
""")

test("infrastructure.cache", "CompanionCacheGatewayImplTest", """
package com.novaplay.module.companion.infrastructure.cache;
import com.novaplay.common.cache.CacheService;
import com.novaplay.module.companion.application.support.CompanionCacheKeys;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.verify;
@ExtendWith(MockitoExtension.class)
class CompanionCacheGatewayImplTest {
    @Mock private CacheService cacheService;
    @InjectMocks private CompanionCacheGatewayImpl gateway;
    @Test @DisplayName("evictProfile clears profile cache") void evictProfile() {
        gateway.evictProfile(1L);
        verify(cacheService).delete(CompanionCacheKeys.profile(1L));
    }
    @Test @DisplayName("evictGame clears game cache") void evictGame() {
        gateway.evictGame(1L);
        verify(cacheService).delete(CompanionCacheKeys.game(1L));
    }
}
""")

test("interfaces.web", "CompanionControllerTest", """
package com.novaplay.module.companion.interfaces.web;
import com.novaplay.module.companion.application.dto.CompanionProfileVO;
import com.novaplay.module.companion.application.query.CompanionProfileQuery;
import com.novaplay.module.companion.application.service.CompanionApplicationService;
import com.novaplay.module.companion.application.service.CompanionQueryApplicationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
@ExtendWith(MockitoExtension.class)
class CompanionControllerTest {
    @Mock private CompanionApplicationService applicationService;
    @Mock private CompanionQueryApplicationService queryApplicationService;
    private MockMvc mockMvc;
    @BeforeEach void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new CompanionController(applicationService, queryApplicationService)).build();
    }
    @Test @DisplayName("GET /api/v1/companions/profile returns profile") void getProfile() throws Exception {
        when(queryApplicationService.getProfile(any(CompanionProfileQuery.class)))
                .thenReturn(CompanionProfileVO.builder().companionId(1L).companionNo("CP001").build());
        mockMvc.perform(get("/api/v1/companions/profile").param("companionId", "1"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.companionNo").value("CP001"));
    }
}
""")

test("interfaces.admin", "CompanionAdminControllerTest", """
package com.novaplay.module.companion.interfaces.admin;
import com.novaplay.module.companion.application.service.CompanionApplicationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
@ExtendWith(MockitoExtension.class)
class CompanionAdminControllerTest {
    @Mock private CompanionApplicationService applicationService;
    private MockMvc mockMvc;
    @BeforeEach void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new CompanionAdminController(applicationService)).build();
    }
    @Test @DisplayName("POST /api/v1/admin/companions/apply/audit") void auditApply() throws Exception {
        mockMvc.perform(post("/api/v1/admin/companions/apply/audit")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\\"applyId\\":1,\\"approved\\":true}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.code").value(0));
    }
}
""")

for rel, content in FILES:
    p = ROOT / rel
    p.parent.mkdir(parents=True, exist_ok=True)
    p.write_text(content, encoding="utf-8")

print(f"Wrote {len(FILES)} part2 files")
