package com.novaplay.module.companion.config;

import com.novaplay.module.companion.domain.model.*;
import com.novaplay.module.companion.domain.enums.*;
import com.novaplay.module.companion.domain.model.vo.CompanionNo;
import com.novaplay.module.companion.domain.model.vo.Intro;
import com.novaplay.module.companion.domain.repository.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Configuration
@Profile("standalone")
public class StandaloneCompanionPersistenceConfiguration {

    @Bean
    public CompanionRepository companionRepository() {
        Map<Long, Companion> companions = new ConcurrentHashMap<>();
        AtomicLong ids = new AtomicLong(186600L);
        Companion certified = Companion.builder()
                .id(186541L)
                .userId(762929L)
                .companionNo(CompanionNo.of("NP20250528003"))
                .status(CompanionStatus.CERTIFIED)
                .intro(Intro.ofNullable("全能型上分陪玩，擅长团队沟通。"))
                .companionLevel(7)
                .recommended(true)
                .certifiedAt(LocalDateTime.of(2025, 5, 26, 11, 30))
                .build();
        companions.put(certified.getId(), certified);
        return new CompanionRepository() {
            @Override public Optional<Companion> findById(Long id) { return Optional.ofNullable(companions.get(id)); }
            @Override public Optional<Companion> findByUserId(Long userId) {
                return companions.values().stream().filter(c -> userId.equals(c.getUserId())).findFirst();
            }
            @Override public boolean existsByUserId(Long userId) { return findByUserId(userId).isPresent(); }
            @Override public List<Companion> findCertified(int limit) {
                return companions.values().stream().filter(Companion::isCertified).limit(limit).toList();
            }
            @Override public Companion save(Companion companion) {
                Companion saved = companion.getId() == null ? withId(companion, ids.incrementAndGet()) : companion;
                companions.put(saved.getId(), saved);
                return saved;
            }
            @Override public void update(Companion companion) { companions.put(companion.getId(), companion); }
        };
    }

    @Bean
    public CompanionApplyRepository companionApplyRepository() {
        Map<Long, CompanionApply> applies = new ConcurrentHashMap<>();
        AtomicLong ids = new AtomicLong(71100L);
        CompanionApply first = seedApply(71001L, 762931L, "NP20250528001", "希望认证王者荣耀上分陪玩");
        first.addMaterial(seedMaterial(91001L, MaterialType.ID_CARD, "id-card-front.jpg", 612L * 1024));
        first.addMaterial(seedMaterial(91002L, MaterialType.VIDEO, "intro-video.mp4", 8L * 1024 * 1024));
        CompanionApply second = seedApply(71002L, 762930L, "NP20250528002", "擅长和平精英，申请语音陪玩认证");
        second.addMaterial(seedMaterial(91003L, MaterialType.SCREENSHOT, "rank-proof.png", 1100L * 1024));
        CompanionApply approved = CompanionApply.builder()
                .id(71003L).userId(762929L).companionId(186541L).applyNo("NP20250528003")
                .applyReason("全能游戏陪玩认证").realNameVerified(true).status(ApplyStatus.APPROVED)
                .approvedAt(LocalDateTime.of(2025, 5, 26, 11, 30)).materials(List.of()).build();
        List.of(first, second, approved).forEach(apply -> applies.put(apply.getId(), apply));
        return new CompanionApplyRepository() {
            @Override public Optional<CompanionApply> findById(Long id) { return Optional.ofNullable(applies.get(id)); }
            @Override public Optional<CompanionApply> findPendingByUserId(Long userId) {
                return applies.values().stream().filter(a -> userId.equals(a.getUserId()) && a.isPending()).findFirst();
            }
            @Override public List<CompanionApply> search(ApplyStatus status, Long userId, String applyNo, int offset, int limit) {
                return filtered(status, userId, applyNo).stream().skip(offset).limit(limit).toList();
            }
            @Override public long count(ApplyStatus status, Long userId, String applyNo) {
                return filtered(status, userId, applyNo).size();
            }
            @Override public CompanionApply save(CompanionApply apply) {
                CompanionApply saved = apply.getId() == null ? withId(apply, ids.incrementAndGet()) : apply;
                applies.put(saved.getId(), saved);
                return saved;
            }
            @Override public void update(CompanionApply apply) { applies.put(apply.getId(), apply); }

            private List<CompanionApply> filtered(ApplyStatus status, Long userId, String applyNo) {
                return applies.values().stream()
                        .filter(a -> status == null || a.getStatus() == status)
                        .filter(a -> userId == null || userId.equals(a.getUserId()))
                        .filter(a -> applyNo == null || applyNo.isBlank() || a.getApplyNo().contains(applyNo))
                        .sorted(Comparator.comparing(CompanionApply::getId).reversed())
                        .toList();
            }
        };
    }

    private static Companion withId(Companion c, Long id) {
        return Companion.builder()
                .id(id).userId(c.getUserId()).companionNo(c.getCompanionNo()).status(c.getStatus())
                .studioId(c.getStudioId()).intro(c.getIntro()).voiceUrl(c.getVoiceUrl()).voiceOssId(c.getVoiceOssId())
                .genderDisplay(c.getGenderDisplay()).companionLevel(c.getCompanionLevel()).recommended(c.isRecommended())
                .certifiedAt(c.getCertifiedAt()).bannedAt(c.getBannedAt()).bannedReason(c.getBannedReason())
                .extJson(c.getExtJson()).build();
    }

    private static CompanionApply withId(CompanionApply a, Long id) {
        return CompanionApply.builder()
                .id(id).userId(a.getUserId()).companionId(a.getCompanionId()).applyNo(a.getApplyNo())
                .applyReason(a.getApplyReason()).realNameVerified(a.isRealNameVerified()).status(a.getStatus())
                .auditTaskId(a.getAuditTaskId()).rejectReason(a.getRejectReason()).approvedAt(a.getApprovedAt())
                .rejectedAt(a.getRejectedAt()).materials(a.materials()).build();
    }

    private static CompanionApply seedApply(Long id, Long userId, String applyNo, String reason) {
        return CompanionApply.builder().id(id).userId(userId).applyNo(applyNo).applyReason(reason)
                .realNameVerified(true).status(ApplyStatus.PENDING).build();
    }

    private static VerifyMaterial seedMaterial(Long id, MaterialType type, String fileName, long fileSize) {
        return VerifyMaterial.builder().id(id).bizType(MaterialBizType.APPLY).materialType(type)
                .fileUrl("/demo/companion-materials/" + fileName).fileName(fileName).fileSize(fileSize)
                .auditStatus(MaterialAuditStatus.PENDING).build();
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
