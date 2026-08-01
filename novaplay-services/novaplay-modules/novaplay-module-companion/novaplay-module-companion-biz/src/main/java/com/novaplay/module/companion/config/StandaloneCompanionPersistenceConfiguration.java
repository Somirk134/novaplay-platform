package com.novaplay.module.companion.config;

import com.novaplay.module.companion.domain.model.*;
import com.novaplay.module.companion.domain.repository.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

import java.util.List;
import java.util.Optional;

@Configuration
@Profile("standalone")
public class StandaloneCompanionPersistenceConfiguration {

    @Bean
    public CompanionRepository companionRepository() {
        return new CompanionRepository() {
            @Override public Optional<Companion> findById(Long id) { return Optional.empty(); }
            @Override public Optional<Companion> findByUserId(Long userId) { return Optional.empty(); }
            @Override public boolean existsByUserId(Long userId) { return false; }
            @Override public List<Companion> findCertified(int limit) { return List.of(); }
            @Override public Companion save(Companion companion) { return companion; }
            @Override public void update(Companion companion) { }
        };
    }

    @Bean
    public CompanionApplyRepository companionApplyRepository() {
        return new CompanionApplyRepository() {
            @Override public Optional<CompanionApply> findById(Long id) { return Optional.empty(); }
            @Override public Optional<CompanionApply> findPendingByUserId(Long userId) { return Optional.empty(); }
            @Override public CompanionApply save(CompanionApply apply) { return apply; }
            @Override public void update(CompanionApply apply) { }
        };
    }

    @Bean
    public CompanionGameRepository companionGameRepository() {
        return new CompanionGameRepository() {
            @Override public Optional<CompanionGame> findById(Long id) { return Optional.empty(); }
            @Override public List<CompanionGame> findByCompanionId(Long companionId) { return List.of(); }
            @Override public Optional<CompanionGame> findByCompanionIdAndGameId(Long c, Long g) { return Optional.empty(); }
            @Override public CompanionGame save(CompanionGame game) { return game; }
            @Override public void update(CompanionGame game) { }
        };
    }

    @Bean
    public CompanionServiceRepository companionServiceRepository() {
        return new CompanionServiceRepository() {
            @Override public Optional<CompanionService> findById(Long id) { return Optional.empty(); }
            @Override public List<CompanionService> findByCompanionId(Long companionId) { return List.of(); }
            @Override public CompanionService save(CompanionService service) { return service; }
            @Override public void update(CompanionService service) { }
        };
    }

    @Bean
    public CompanionScheduleRepository companionScheduleRepository() {
        return new CompanionScheduleRepository() {
            @Override public Optional<CompanionSchedule> findById(Long id) { return Optional.empty(); }
            @Override public List<CompanionSchedule> findByCompanionId(Long companionId) { return List.of(); }
            @Override public CompanionSchedule save(CompanionSchedule schedule) { return schedule; }
            @Override public void update(CompanionSchedule schedule) { }
        };
    }

    @Bean
    public OnlineStatusRepository onlineStatusRepository() {
        return new OnlineStatusRepository() {
            @Override public Optional<OnlineStatus> findByCompanionId(Long companionId) { return Optional.empty(); }
            @Override public OnlineStatus save(OnlineStatus status) { return status; }
            @Override public void update(OnlineStatus status) { }
        };
    }

    @Bean
    public AcceptStatusRepository acceptStatusRepository() {
        return new AcceptStatusRepository() {
            @Override public Optional<AcceptStatus> findByCompanionId(Long companionId) { return Optional.empty(); }
            @Override public AcceptStatus save(AcceptStatus status) { return status; }
            @Override public void update(AcceptStatus status) { }
        };
    }

    @Bean
    public CompanionTagRepository companionTagRepository() {
        return new CompanionTagRepository() {
            @Override public Optional<CompanionTag> findById(Long id) { return Optional.empty(); }
            @Override public List<CompanionTag> findAllEnabled() { return List.of(); }
            @Override public List<TagRelation> findRelationsByTarget(String t, Long id) { return List.of(); }
            @Override public CompanionTag save(CompanionTag tag) { return tag; }
            @Override public TagRelation saveRelation(TagRelation relation) { return relation; }
            @Override public void deleteRelation(Long relationId) { }
        };
    }

    @Bean
    public CompanionStatisticsRepository companionStatisticsRepository() {
        return new CompanionStatisticsRepository() {
            @Override public Optional<CompanionStatistics> findByCompanionId(Long companionId) { return Optional.empty(); }
            @Override public CompanionStatistics save(CompanionStatistics statistics) { return statistics; }
            @Override public void update(CompanionStatistics statistics) { }
        };
    }
}
