#!/usr/bin/env python3
"""Generate Companion Phase 06 remaining Java source files."""
from __future__ import annotations

import textwrap
from pathlib import Path

ROOT = Path(r"E:\code\NovaPlay\novaplay-services\novaplay-modules\novaplay-module-companion")
FILES: list[tuple[str, str]] = []


def w(rel: str, content: str) -> None:
    FILES.append((rel, textwrap.dedent(content).lstrip("\n")))


def biz(pkg: str, name: str, content: str) -> None:
    w(f"novaplay-module-companion-biz/src/main/java/com/novaplay/module/companion/{pkg.replace('.', '/')}/{name}.java", content)


def api(pkg: str, name: str, content: str) -> None:
    w(f"novaplay-module-companion-api/src/main/java/com/novaplay/module/companion/{pkg.replace('.', '/')}/{name}.java", content)


def test(pkg: str, name: str, content: str) -> None:
    w(f"novaplay-module-companion-biz/src/test/java/com/novaplay/module/companion/{pkg.replace('.', '/')}/{name}.java", content)


# ========== Value Objects ==========
biz("domain.model.vo", "CompanionNo", """
package com.novaplay.module.companion.domain.model.vo;

import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.companion.domain.enums.CompanionErrorCode;

public record CompanionNo(String value) {
    public CompanionNo {
        if (value == null || value.isBlank()) {
            throw new BusinessException(CompanionErrorCode.COMPANION_NOT_FOUND);
        }
    }

    public static CompanionNo of(String value) {
        return new CompanionNo(value);
    }
}
""")

biz("domain.model.vo", "Intro", """
package com.novaplay.module.companion.domain.model.vo;

public record Intro(String value) {
    public static Intro ofNullable(String value) {
        return value == null ? null : new Intro(value);
    }
}
""")

biz("domain.model.vo", "VoiceUrl", """
package com.novaplay.module.companion.domain.model.vo;

public record VoiceUrl(String value) {
    public static VoiceUrl ofNullable(String value) {
        return value == null ? null : new VoiceUrl(value);
    }
}
""")

biz("domain.model.vo", "AvatarUrl", """
package com.novaplay.module.companion.domain.model.vo;

public record AvatarUrl(String value) {
    public static AvatarUrl ofNullable(String value) {
        return value == null ? null : new AvatarUrl(value);
    }
}
""")

biz("domain.model.vo", "CoverUrl", """
package com.novaplay.module.companion.domain.model.vo;

public record CoverUrl(String value) {
    public static CoverUrl ofNullable(String value) {
        return value == null ? null : new CoverUrl(value);
    }
}
""")

biz("domain.model.vo", "CompanionExtJson", """
package com.novaplay.module.companion.domain.model.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CompanionExtJson {
    private String avatarUrl;
    private String coverUrl;
}
""")

# ========== Domain Models ==========
biz("domain.model", "Companion", """
package com.novaplay.module.companion.domain.model;

import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.companion.domain.enums.CompanionErrorCode;
import com.novaplay.module.companion.domain.enums.CompanionStatus;
import com.novaplay.module.companion.domain.model.vo.AvatarUrl;
import com.novaplay.module.companion.domain.model.vo.CompanionExtJson;
import com.novaplay.module.companion.domain.model.vo.CompanionNo;
import com.novaplay.module.companion.domain.model.vo.CoverUrl;
import com.novaplay.module.companion.domain.model.vo.Intro;
import com.novaplay.module.companion.domain.model.vo.VoiceUrl;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class Companion {

    private Long id;
    private Long userId;
    private CompanionNo companionNo;
    private CompanionStatus status;
    private Long studioId;
    private Intro intro;
    private VoiceUrl voiceUrl;
    private Long voiceOssId;
    private Integer genderDisplay;
    private Integer companionLevel;
    private boolean recommended;
    private LocalDateTime certifiedAt;
    private LocalDateTime bannedAt;
    private String bannedReason;
    private CompanionExtJson extJson;

    public void updateIntro(Intro intro) {
        assertCertifiedOrPending();
        this.intro = intro;
    }

    public void updateVoice(VoiceUrl voiceUrl, Long voiceOssId) {
        assertCertifiedOrPending();
        this.voiceUrl = voiceUrl;
        this.voiceOssId = voiceOssId;
    }

    public void updateAvatar(AvatarUrl avatarUrl) {
        assertCertifiedOrPending();
        if (extJson == null) {
            extJson = new CompanionExtJson();
        }
        extJson.setAvatarUrl(avatarUrl == null ? null : avatarUrl.value());
    }

    public void updateCover(CoverUrl coverUrl) {
        assertCertifiedOrPending();
        if (extJson == null) {
            extJson = new CompanionExtJson();
        }
        extJson.setCoverUrl(coverUrl == null ? null : coverUrl.value());
    }

    public void approve(LocalDateTime at) {
        if (status != CompanionStatus.PENDING) {
            throw new BusinessException(CompanionErrorCode.INVALID_COMPANION_STATUS);
        }
        this.status = CompanionStatus.CERTIFIED;
        this.certifiedAt = at;
    }

    public void reject() {
        if (status != CompanionStatus.PENDING) {
            throw new BusinessException(CompanionErrorCode.INVALID_COMPANION_STATUS);
        }
    }

    public void ban(String reason, LocalDateTime at) {
        if (status == CompanionStatus.DEACTIVATED) {
            throw new BusinessException(CompanionErrorCode.INVALID_COMPANION_STATUS);
        }
        this.status = CompanionStatus.BANNED;
        this.bannedReason = reason;
        this.bannedAt = at;
    }

    public void restore() {
        if (status != CompanionStatus.BANNED) {
            throw new BusinessException(CompanionErrorCode.INVALID_COMPANION_STATUS);
        }
        this.status = CompanionStatus.CERTIFIED;
        this.bannedReason = null;
        this.bannedAt = null;
    }

    public void quit() {
        if (status == CompanionStatus.DEACTIVATED) {
            throw new BusinessException(CompanionErrorCode.INVALID_COMPANION_STATUS);
        }
        this.status = CompanionStatus.DEACTIVATED;
    }

    public void reapply() {
        if (status != CompanionStatus.DEACTIVATED && status != CompanionStatus.PENDING) {
            throw new BusinessException(CompanionErrorCode.INVALID_COMPANION_STATUS);
        }
        this.status = CompanionStatus.PENDING;
        this.certifiedAt = null;
    }

    public boolean isCertified() {
        return status == CompanionStatus.CERTIFIED;
    }

    public AvatarUrl avatarUrl() {
        return extJson == null ? null : AvatarUrl.ofNullable(extJson.getAvatarUrl());
    }

    public CoverUrl coverUrl() {
        return extJson == null ? null : CoverUrl.ofNullable(extJson.getCoverUrl());
    }

    private void assertCertifiedOrPending() {
        if (status != CompanionStatus.CERTIFIED && status != CompanionStatus.PENDING) {
            throw new BusinessException(CompanionErrorCode.INVALID_COMPANION_STATUS);
        }
    }
}
""")

biz("domain.model", "CompanionFactory", """
package com.novaplay.module.companion.domain.model;

import com.novaplay.module.companion.domain.enums.CompanionStatus;
import com.novaplay.module.companion.domain.model.vo.CompanionNo;

public final class CompanionFactory {

    private CompanionFactory() {
    }

    public static Companion createPending(Long userId, CompanionNo companionNo) {
        return Companion.builder()
                .userId(userId)
                .companionNo(companionNo)
                .status(CompanionStatus.PENDING)
                .companionLevel(1)
                .recommended(false)
                .build();
    }
}
""")

biz("domain.model", "VerifyMaterial", """
package com.novaplay.module.companion.domain.model;

import com.novaplay.module.companion.domain.enums.MaterialAuditStatus;
import com.novaplay.module.companion.domain.enums.MaterialBizType;
import com.novaplay.module.companion.domain.enums.MaterialType;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class VerifyMaterial {

    private Long id;
    private MaterialBizType bizType;
    private Long bizId;
    private MaterialType materialType;
    private Long ossFileId;
    private String fileUrl;
    private String fileName;
    private Long fileSize;
    private int sortOrder;
    private MaterialAuditStatus auditStatus;

    public static VerifyMaterial create(MaterialBizType bizType, Long bizId, MaterialType type,
                                        Long ossFileId, String fileUrl) {
        return VerifyMaterial.builder()
                .bizType(bizType)
                .bizId(bizId)
                .materialType(type)
                .ossFileId(ossFileId)
                .fileUrl(fileUrl)
                .sortOrder(0)
                .auditStatus(MaterialAuditStatus.PENDING)
                .build();
    }
}
""")

biz("domain.model", "CompanionApply", """
package com.novaplay.module.companion.domain.model;

import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.companion.domain.enums.ApplyStatus;
import com.novaplay.module.companion.domain.enums.CompanionErrorCode;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class CompanionApply {

    private Long id;
    private Long userId;
    private Long companionId;
    private String applyNo;
    private String applyReason;
    private boolean realNameVerified;
    private ApplyStatus status;
    private Long auditTaskId;
    private String rejectReason;
    private LocalDateTime approvedAt;
    private LocalDateTime rejectedAt;
    @Builder.Default
    private List<VerifyMaterial> materials = new ArrayList<>();

    public static CompanionApply submit(Long userId, String applyNo, String reason, boolean realNameVerified) {
        return CompanionApply.builder()
                .userId(userId)
                .applyNo(applyNo)
                .applyReason(reason)
                .realNameVerified(realNameVerified)
                .status(ApplyStatus.PENDING)
                .materials(new ArrayList<>())
                .build();
    }

    public void addMaterial(VerifyMaterial material) {
        materials.add(material);
    }

    public List<VerifyMaterial> materials() {
        return Collections.unmodifiableList(materials);
    }

    public void assertPending() {
        if (status != ApplyStatus.PENDING) {
            throw new BusinessException(CompanionErrorCode.APPLY_NOT_PENDING);
        }
    }

    public void approve(Long companionId, LocalDateTime at) {
        assertPending();
        this.status = ApplyStatus.APPROVED;
        this.companionId = companionId;
        this.approvedAt = at;
        this.rejectReason = null;
    }

    public void reject(String reason, LocalDateTime at) {
        assertPending();
        this.status = ApplyStatus.REJECTED;
        this.rejectReason = reason;
        this.rejectedAt = at;
    }

    public void cancel() {
        assertPending();
        this.status = ApplyStatus.CANCELLED;
    }

    public boolean isPending() {
        return status == ApplyStatus.PENDING;
    }
}
""")

biz("domain.model", "CompanionGame", """
package com.novaplay.module.companion.domain.model;

import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.companion.domain.enums.CompanionErrorCode;
import com.novaplay.module.companion.domain.enums.GameBindStatus;
import com.novaplay.module.companion.domain.enums.SkillStatus;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class CompanionGame {

    private Long id;
    private Long companionId;
    private Long gameId;
    private String gameCode;
    private String gameName;
    private GameBindStatus status;
    private boolean primary;
    private LocalDateTime certifiedAt;
    private LocalDateTime expireAt;
    private int serviceCount;
    @Builder.Default
    private List<GameArea> areas = new ArrayList<>();
    @Builder.Default
    private List<GameRank> ranks = new ArrayList<>();
    @Builder.Default
    private List<GameHero> heroes = new ArrayList<>();
    @Builder.Default
    private List<GamePosition> positions = new ArrayList<>();
    private CompanionSkill skill;

    public static CompanionGame bind(Long companionId, Long gameId, String gameCode, String gameName) {
        return CompanionGame.builder()
                .companionId(companionId)
                .gameId(gameId)
                .gameCode(gameCode)
                .gameName(gameName)
                .status(GameBindStatus.PENDING)
                .primary(false)
                .serviceCount(0)
                .areas(new ArrayList<>())
                .ranks(new ArrayList<>())
                .heroes(new ArrayList<>())
                .positions(new ArrayList<>())
                .build();
    }

    public void certify(LocalDateTime at, LocalDateTime expireAt) {
        if (status != GameBindStatus.PENDING) {
            throw new BusinessException(CompanionErrorCode.INVALID_SKILL_STATUS);
        }
        this.status = GameBindStatus.CERTIFIED;
        this.certifiedAt = at;
        this.expireAt = expireAt;
    }

    public void disable() {
        this.status = GameBindStatus.DISABLED;
    }

    public void unbind() {
        this.status = GameBindStatus.DISABLED;
    }

    public void bindArea(GameArea area) {
        areas.add(area);
    }

    public void bindRank(GameRank rank) {
        ranks.add(rank);
    }

    public void bindHero(GameHero hero) {
        heroes.add(hero);
    }

    public void bindPosition(GamePosition position) {
        positions.add(position);
    }

    public void submitSkill(CompanionSkill skill) {
        this.skill = skill;
    }

    public boolean isCertified() {
        return status == GameBindStatus.CERTIFIED;
    }

    public List<GameArea> areas() { return Collections.unmodifiableList(areas); }
    public List<GameRank> ranks() { return Collections.unmodifiableList(ranks); }
    public List<GameHero> heroes() { return Collections.unmodifiableList(heroes); }
    public List<GamePosition> positions() { return Collections.unmodifiableList(positions); }
}
""")

biz("domain.model", "GameArea", """
package com.novaplay.module.companion.domain.model;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class GameArea {
    private Long id;
    private Long companionGameId;
    private Long companionId;
    private Long gameId;
    private Long gameAreaId;
    private String areaCode;
    private String areaName;
    private String status;

    public static GameArea bind(Long companionGameId, Long companionId, Long gameId,
                                Long gameAreaId, String areaCode, String areaName) {
        return GameArea.builder()
                .companionGameId(companionGameId)
                .companionId(companionId)
                .gameId(gameId)
                .gameAreaId(gameAreaId)
                .areaCode(areaCode)
                .areaName(areaName)
                .status("ENABLED")
                .build();
    }
}
""")

biz("domain.model", "GameRank", """
package com.novaplay.module.companion.domain.model;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class GameRank {
    private Long id;
    private Long companionGameId;
    private Long companionId;
    private Long gameId;
    private Long gameRankId;
    private String rankName;
    private String rankLevel;
    private int rankScore;
    private String rankIconUrl;
    private boolean current;
    private LocalDateTime verifiedAt;

    public static GameRank bind(Long companionGameId, Long companionId, Long gameId,
                                Long gameRankId, String rankName, int rankScore) {
        return GameRank.builder()
                .companionGameId(companionGameId)
                .companionId(companionId)
                .gameId(gameId)
                .gameRankId(gameRankId)
                .rankName(rankName)
                .rankScore(rankScore)
                .current(true)
                .build();
    }
}
""")

biz("domain.model", "GameHero", """
package com.novaplay.module.companion.domain.model;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class GameHero {
    private Long id;
    private Long companionGameId;
    private Long companionId;
    private Long gameId;
    private Long gameHeroId;
    private String heroName;
    private String heroIconUrl;
    private int proficiency;
    private boolean primary;
    private int sortOrder;

    public static GameHero bind(Long companionGameId, Long companionId, Long gameId,
                                Long gameHeroId, String heroName) {
        return GameHero.builder()
                .companionGameId(companionGameId)
                .companionId(companionId)
                .gameId(gameId)
                .gameHeroId(gameHeroId)
                .heroName(heroName)
                .proficiency(3)
                .primary(false)
                .sortOrder(0)
                .build();
    }
}
""")

biz("domain.model", "GamePosition", """
package com.novaplay.module.companion.domain.model;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class GamePosition {
    private Long id;
    private Long companionGameId;
    private Long companionId;
    private Long gameId;
    private Long gamePositionId;
    private String positionCode;
    private String positionName;
    private boolean primary;
    private int sortOrder;

    public static GamePosition bind(Long companionGameId, Long companionId, Long gameId,
                                    Long gamePositionId, String positionCode, String positionName) {
        return GamePosition.builder()
                .companionGameId(companionGameId)
                .companionId(companionId)
                .gameId(gameId)
                .gamePositionId(gamePositionId)
                .positionCode(positionCode)
                .positionName(positionName)
                .primary(false)
                .sortOrder(0)
                .build();
    }
}
""")

biz("domain.model", "CompanionSkill", """
package com.novaplay.module.companion.domain.model;

import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.companion.domain.enums.CompanionErrorCode;
import com.novaplay.module.companion.domain.enums.SkillStatus;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class CompanionSkill {

    private Long id;
    private Long companionGameId;
    private Long companionId;
    private Long gameId;
    private BigDecimal winRate;
    private Integer totalGames;
    private Integer mvpCount;
    private String specialtyDesc;
    private SkillStatus status;
    private Long auditTaskId;
    private String rejectReason;
    private LocalDateTime approvedAt;
    private LocalDateTime expireAt;

    public static CompanionSkill submit(Long companionGameId, Long companionId, Long gameId,
                                        BigDecimal winRate, Integer totalGames) {
        return CompanionSkill.builder()
                .companionGameId(companionGameId)
                .companionId(companionId)
                .gameId(gameId)
                .winRate(winRate)
                .totalGames(totalGames)
                .status(SkillStatus.PENDING)
                .build();
    }

    public void approve(LocalDateTime at, LocalDateTime expireAt) {
        if (status != SkillStatus.PENDING) {
            throw new BusinessException(CompanionErrorCode.INVALID_SKILL_STATUS);
        }
        this.status = SkillStatus.APPROVED;
        this.approvedAt = at;
        this.expireAt = expireAt;
    }

    public void reject(String reason) {
        if (status != SkillStatus.PENDING) {
            throw new BusinessException(CompanionErrorCode.INVALID_SKILL_STATUS);
        }
        this.status = SkillStatus.REJECTED;
        this.rejectReason = reason;
    }
}
""")

biz("domain.model", "CompanionService", """
package com.novaplay.module.companion.domain.model;

import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.companion.domain.enums.CompanionErrorCode;
import com.novaplay.module.companion.domain.enums.ServiceStatus;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class CompanionService {

    private Long id;
    private Long companionId;
    private Long companionGameId;
    private Long gameId;
    private String serviceNo;
    private String serviceTitle;
    private String serviceDesc;
    private String coverUrl;
    private ServiceStatus status;
    private Long auditTaskId;
    private String rejectReason;
    private LocalDateTime onShelfAt;
    private LocalDateTime offShelfAt;
    private int sortOrder;
    @Builder.Default
    private List<ServicePrice> prices = new ArrayList<>();

    public static CompanionService create(Long companionId, Long companionGameId, Long gameId,
                                          String serviceNo, String title) {
        return CompanionService.builder()
                .companionId(companionId)
                .companionGameId(companionGameId)
                .gameId(gameId)
                .serviceNo(serviceNo)
                .serviceTitle(title)
                .status(ServiceStatus.DRAFT)
                .sortOrder(0)
                .prices(new ArrayList<>())
                .build();
    }

    public void updateInfo(String title, String desc, String coverUrl) {
        this.serviceTitle = title;
        this.serviceDesc = desc;
        this.coverUrl = coverUrl;
    }

    public void addPrice(ServicePrice price) {
        prices.add(price);
    }

    public void publish(LocalDateTime at) {
        if (status != ServiceStatus.DRAFT && status != ServiceStatus.OFF_SHELF) {
            throw new BusinessException(CompanionErrorCode.INVALID_SERVICE_STATUS);
        }
        this.status = ServiceStatus.ON_SHELF;
        this.onShelfAt = at;
    }

    public void unpublish(LocalDateTime at) {
        if (status != ServiceStatus.ON_SHELF) {
            throw new BusinessException(CompanionErrorCode.INVALID_SERVICE_STATUS);
        }
        this.status = ServiceStatus.OFF_SHELF;
        this.offShelfAt = at;
    }

    public List<ServicePrice> prices() {
        return Collections.unmodifiableList(prices);
    }
}
""")

biz("domain.model", "ServicePrice", """
package com.novaplay.module.companion.domain.model;

import com.novaplay.module.companion.domain.enums.PriceStatus;
import com.novaplay.module.companion.domain.enums.PricingType;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class ServicePrice {

    private Long id;
    private Long serviceId;
    private Long companionId;
    private PricingType pricingType;
    private String pricingLabel;
    private long unitPrice;
    private Long packagePrice;
    private int minQuantity;
    private Integer maxQuantity;
    private Integer periodMinutes;
    private boolean defaultPrice;
    private PriceStatus status;

    public static ServicePrice create(Long serviceId, Long companionId, PricingType type,
                                      long unitPrice, String label) {
        return ServicePrice.builder()
                .serviceId(serviceId)
                .companionId(companionId)
                .pricingType(type)
                .pricingLabel(label)
                .unitPrice(unitPrice)
                .minQuantity(1)
                .defaultPrice(false)
                .status(PriceStatus.ENABLED)
                .build();
    }
}
""")

biz("domain.model", "ScheduleDetail", """
package com.novaplay.module.companion.domain.model;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalTime;

@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class ScheduleDetail {
    private Long id;
    private Long scheduleId;
    private Long companionId;
    private int dayOfWeek;
    private LocalTime startTime;
    private LocalTime endTime;
    private boolean available;

    public static ScheduleDetail slot(Long scheduleId, Long companionId, int dayOfWeek,
                                      LocalTime start, LocalTime end) {
        return ScheduleDetail.builder()
                .scheduleId(scheduleId)
                .companionId(companionId)
                .dayOfWeek(dayOfWeek)
                .startTime(start)
                .endTime(end)
                .available(true)
                .build();
    }

    public boolean overlaps(ScheduleDetail other) {
        if (dayOfWeek != other.dayOfWeek) {
            return false;
        }
        return startTime.isBefore(other.endTime) && other.startTime.isBefore(endTime);
    }
}
""")

biz("domain.model", "CompanionSchedule", """
package com.novaplay.module.companion.domain.model;

import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.companion.domain.enums.CompanionErrorCode;
import com.novaplay.module.companion.domain.enums.ScheduleStatus;
import com.novaplay.module.companion.domain.enums.ScheduleType;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class CompanionSchedule {

    private Long id;
    private Long companionId;
    private String scheduleName;
    private ScheduleType scheduleType;
    private LocalDate effectiveFrom;
    private LocalDate effectiveTo;
    private String timezone;
    private ScheduleStatus status;
    @Builder.Default
    private List<ScheduleDetail> details = new ArrayList<>();

    public static CompanionSchedule create(Long companionId, String name, ScheduleType type,
                                           LocalDate from, LocalDate to) {
        return CompanionSchedule.builder()
                .companionId(companionId)
                .scheduleName(name)
                .scheduleType(type)
                .effectiveFrom(from)
                .effectiveTo(to)
                .timezone("Asia/Shanghai")
                .status(ScheduleStatus.ENABLED)
                .details(new ArrayList<>())
                .build();
    }

    public void addDetail(ScheduleDetail detail) {
        for (ScheduleDetail existing : details) {
            if (existing.overlaps(detail)) {
                throw new BusinessException(CompanionErrorCode.SCHEDULE_CONFLICT);
            }
        }
        details.add(detail);
    }

    public List<ScheduleDetail> details() {
        return Collections.unmodifiableList(details);
    }

    public void disable() {
        this.status = ScheduleStatus.DISABLED;
    }
}
""")

biz("domain.model", "OnlineStatus", """
package com.novaplay.module.companion.domain.model;

import com.novaplay.module.companion.domain.enums.OnlineStatusType;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class OnlineStatus {

    private Long id;
    private Long companionId;
    private OnlineStatusType status;
    private String busyReason;
    private LocalDateTime lastHeartbeatAt;
    private LocalDateTime lastOnlineAt;
    private LocalDateTime lastOfflineAt;
    private String deviceType;
    private String clientIp;

    public static OnlineStatus offline(Long companionId) {
        return OnlineStatus.builder()
                .companionId(companionId)
                .status(OnlineStatusType.OFFLINE)
                .build();
    }

    public void goOnline(LocalDateTime at, String deviceType, String clientIp) {
        this.status = OnlineStatusType.ONLINE;
        this.lastOnlineAt = at;
        this.lastHeartbeatAt = at;
        this.deviceType = deviceType;
        this.clientIp = clientIp;
    }

    public void goBusy(String reason, LocalDateTime at) {
        this.status = OnlineStatusType.BUSY;
        this.busyReason = reason;
        this.lastHeartbeatAt = at;
    }

    public void goOffline(LocalDateTime at) {
        this.status = OnlineStatusType.OFFLINE;
        this.lastOfflineAt = at;
        this.busyReason = null;
    }

    public void heartbeat(LocalDateTime at) {
        this.lastHeartbeatAt = at;
    }
}
""")

biz("domain.model", "AcceptStatus", """
package com.novaplay.module.companion.domain.model;

import com.novaplay.module.companion.domain.enums.AcceptMode;
import com.novaplay.module.companion.domain.enums.AcceptStatusType;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class AcceptStatus {

    private Long id;
    private Long companionId;
    private AcceptMode acceptMode;
    private AcceptStatusType acceptStatus;
    private int maxConcurrentOrders;
    private String autoAcceptGameIds;
    private String autoAcceptTimeRange;
    private LocalDateTime restUntil;
    private LocalDateTime lastAcceptAt;
    private int todayAcceptCount;

    public static AcceptStatus defaults(Long companionId) {
        return AcceptStatus.builder()
                .companionId(companionId)
                .acceptMode(AcceptMode.MANUAL)
                .acceptStatus(AcceptStatusType.OPEN)
                .maxConcurrentOrders(1)
                .todayAcceptCount(0)
                .build();
    }

    public void setMode(AcceptMode mode) {
        this.acceptMode = mode;
        if (mode == AcceptMode.REST) {
            this.acceptStatus = AcceptStatusType.PAUSED;
        }
    }

    public void open() {
        this.acceptStatus = AcceptStatusType.OPEN;
    }

    public void pause() {
        this.acceptStatus = AcceptStatusType.PAUSED;
    }

    public void close() {
        this.acceptStatus = AcceptStatusType.CLOSED;
    }
}
""")

biz("domain.model", "CompanionTag", """
package com.novaplay.module.companion.domain.model;

import com.novaplay.module.companion.domain.enums.TagStatus;
import com.novaplay.module.companion.domain.enums.TagType;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class CompanionTag {
    private Long id;
    private String tagCode;
    private String tagName;
    private TagType tagType;
    private String tagGroup;
    private String iconUrl;
    private int sortOrder;
    private TagStatus status;

    public static CompanionTag system(String code, String name, String group) {
        return CompanionTag.builder()
                .tagCode(code)
                .tagName(name)
                .tagType(TagType.SYSTEM)
                .tagGroup(group)
                .sortOrder(0)
                .status(TagStatus.ENABLED)
                .build();
    }
}
""")

biz("domain.model", "TagRelation", """
package com.novaplay.module.companion.domain.model;

import com.novaplay.module.companion.domain.enums.TagTargetType;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class TagRelation {
    private Long id;
    private TagTargetType targetType;
    private Long targetId;
    private Long tagId;
    private Long companionId;
    private String source;

    public static TagRelation bind(TagTargetType targetType, Long targetId, Long tagId, Long companionId) {
        return TagRelation.builder()
                .targetType(targetType)
                .targetId(targetId)
                .tagId(tagId)
                .companionId(companionId)
                .source("MANUAL")
                .build();
    }
}
""")

biz("domain.model", "CompanionStatistics", """
package com.novaplay.module.companion.domain.model;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class CompanionStatistics {

    private Long id;
    private Long companionId;
    private BigDecimal avgRating;
    private int reviewCount;
    private int orderCount;
    private int completedOrderCount;
    private long totalIncome;
    private long monthIncome;
    private int creditScore;
    private BigDecimal responseRate;
    private int avgResponseSeconds;
    private BigDecimal completionRate;
    private BigDecimal refundRate;
    private int growthValue;
    private int companionLevel;
    private LocalDateTime lastOrderAt;
    private LocalDateTime statsUpdatedAt;

    public static CompanionStatistics empty(Long companionId) {
        return CompanionStatistics.builder()
                .companionId(companionId)
                .avgRating(new BigDecimal("5.00"))
                .reviewCount(0)
                .orderCount(0)
                .completedOrderCount(0)
                .totalIncome(0L)
                .monthIncome(0L)
                .creditScore(100)
                .responseRate(new BigDecimal("100.00"))
                .avgResponseSeconds(0)
                .completionRate(new BigDecimal("100.00"))
                .refundRate(BigDecimal.ZERO)
                .growthValue(0)
                .companionLevel(1)
                .build();
    }

    public void recordOrderCompleted(long income) {
        this.orderCount++;
        this.completedOrderCount++;
        this.totalIncome += income;
        this.monthIncome += income;
        this.lastOrderAt = LocalDateTime.now();
        this.statsUpdatedAt = LocalDateTime.now();
    }
}
""")

# ========== Domain Events ==========
EVENTS = [
    ("CompanionApplySubmittedEvent", "CompanionApply", "applyId", "Long", "userId", "Long"),
    ("CompanionApprovedEvent", "Companion", "companionId", "Long", "userId", "Long"),
    ("CompanionRejectedEvent", "CompanionApply", "applyId", "Long", "userId", "Long"),
    ("CompanionServiceChangedEvent", "CompanionService", "serviceId", "Long", "companionId", "Long"),
    ("CompanionPriceChangedEvent", "CompanionService", "serviceId", "Long", "companionId", "Long"),
    ("CompanionGameChangedEvent", "CompanionGame", "companionGameId", "Long", "companionId", "Long"),
    ("CompanionSkillChangedEvent", "CompanionSkill", "skillId", "Long", "companionId", "Long"),
    ("CompanionOnlineChangedEvent", "OnlineStatus", "companionId", "Long", "status", "String"),
    ("CompanionAcceptChangedEvent", "AcceptStatus", "companionId", "Long", "acceptMode", "String"),
    ("CompanionScheduleChangedEvent", "CompanionSchedule", "scheduleId", "Long", "companionId", "Long"),
    ("CompanionQuitEvent", "Companion", "companionId", "Long", "userId", "Long"),
]
for ename, agg, f1, type1, f2, type2 in EVENTS:
    biz("domain.event", ename, f"""
package com.novaplay.module.companion.domain.event;

import com.novaplay.common.event.AbstractDomainEvent;
import lombok.Getter;

@Getter
public class {ename} extends AbstractDomainEvent {{

    private final {type1} {f1};
    private final {type2} {f2};

    public {ename}({type1} {f1}, {type2} {f2}) {{
        this.{f1} = {f1};
        this.{f2} = {f2};
    }}

    @Override
    public String getAggregateId() {{
        return String.valueOf({f1});
    }}

    @Override
    public String getAggregateType() {{
        return "{agg}";
    }}
}}
""")

# ========== Repository Interfaces ==========
biz("domain.repository", "CompanionRepository", """
package com.novaplay.module.companion.domain.repository;

import com.novaplay.module.companion.domain.model.Companion;

import java.util.List;
import java.util.Optional;

public interface CompanionRepository {
    Optional<Companion> findById(Long id);
    Optional<Companion> findByUserId(Long userId);
    boolean existsByUserId(Long userId);
    List<Companion> findCertified(int limit);
    Companion save(Companion companion);
    void update(Companion companion);
}
""")

biz("domain.repository", "CompanionApplyRepository", """
package com.novaplay.module.companion.domain.repository;

import com.novaplay.module.companion.domain.model.CompanionApply;

import java.util.Optional;

public interface CompanionApplyRepository {
    Optional<CompanionApply> findById(Long id);
    Optional<CompanionApply> findPendingByUserId(Long userId);
    CompanionApply save(CompanionApply apply);
    void update(CompanionApply apply);
}
""")

biz("domain.repository", "CompanionGameRepository", """
package com.novaplay.module.companion.domain.repository;

import com.novaplay.module.companion.domain.model.CompanionGame;

import java.util.List;
import java.util.Optional;

public interface CompanionGameRepository {
    Optional<CompanionGame> findById(Long id);
    List<CompanionGame> findByCompanionId(Long companionId);
    Optional<CompanionGame> findByCompanionIdAndGameId(Long companionId, Long gameId);
    CompanionGame save(CompanionGame game);
    void update(CompanionGame game);
}
""")

biz("domain.repository", "CompanionServiceRepository", """
package com.novaplay.module.companion.domain.repository;

import com.novaplay.module.companion.domain.model.CompanionService;

import java.util.List;
import java.util.Optional;

public interface CompanionServiceRepository {
    Optional<CompanionService> findById(Long id);
    List<CompanionService> findByCompanionId(Long companionId);
    CompanionService save(CompanionService service);
    void update(CompanionService service);
}
""")

biz("domain.repository", "CompanionScheduleRepository", """
package com.novaplay.module.companion.domain.repository;

import com.novaplay.module.companion.domain.model.CompanionSchedule;

import java.util.List;
import java.util.Optional;

public interface CompanionScheduleRepository {
    Optional<CompanionSchedule> findById(Long id);
    List<CompanionSchedule> findByCompanionId(Long companionId);
    CompanionSchedule save(CompanionSchedule schedule);
    void update(CompanionSchedule schedule);
}
""")

biz("domain.repository", "OnlineStatusRepository", """
package com.novaplay.module.companion.domain.repository;

import com.novaplay.module.companion.domain.model.OnlineStatus;

import java.util.Optional;

public interface OnlineStatusRepository {
    Optional<OnlineStatus> findByCompanionId(Long companionId);
    OnlineStatus save(OnlineStatus status);
    void update(OnlineStatus status);
}
""")

biz("domain.repository", "AcceptStatusRepository", """
package com.novaplay.module.companion.domain.repository;

import com.novaplay.module.companion.domain.model.AcceptStatus;

import java.util.Optional;

public interface AcceptStatusRepository {
    Optional<AcceptStatus> findByCompanionId(Long companionId);
    AcceptStatus save(AcceptStatus status);
    void update(AcceptStatus status);
}
""")

biz("domain.repository", "CompanionTagRepository", """
package com.novaplay.module.companion.domain.repository;

import com.novaplay.module.companion.domain.model.CompanionTag;
import com.novaplay.module.companion.domain.model.TagRelation;

import java.util.List;
import java.util.Optional;

public interface CompanionTagRepository {
    Optional<CompanionTag> findById(Long id);
    List<CompanionTag> findAllEnabled();
    List<TagRelation> findRelationsByTarget(String targetType, Long targetId);
    CompanionTag save(CompanionTag tag);
    TagRelation saveRelation(TagRelation relation);
    void deleteRelation(Long relationId);
}
""")

biz("domain.repository", "CompanionStatisticsRepository", """
package com.novaplay.module.companion.domain.repository;

import com.novaplay.module.companion.domain.model.CompanionStatistics;

import java.util.Optional;

public interface CompanionStatisticsRepository {
    Optional<CompanionStatistics> findByCompanionId(Long companionId);
    CompanionStatistics save(CompanionStatistics statistics);
    void update(CompanionStatistics statistics);
}
""")

# ========== Gateway Interfaces ==========
biz("domain.gateway", "UserGateway", """
package com.novaplay.module.companion.domain.gateway;

public interface UserGateway {
    boolean isActive(Long userId);
    boolean isRealNameVerified(Long userId);
    String getNickname(Long userId);
}
""")

biz("domain.gateway", "GameCatalogGateway", """
package com.novaplay.module.companion.domain.gateway;

public interface GameCatalogGateway {
    boolean isGameEnabled(Long gameId);
    String getGameName(Long gameId);
    String getGameCode(Long gameId);
}
""")

biz("domain.gateway", "OrderStatisticsGateway", """
package com.novaplay.module.companion.domain.gateway;

public interface OrderStatisticsGateway {
    int countCompletedOrders(Long companionId);
    long sumTotalIncome(Long companionId);
}
""")

biz("domain.gateway", "SocialStatisticsGateway", """
package com.novaplay.module.companion.domain.gateway;

import java.math.BigDecimal;

public interface SocialStatisticsGateway {
    BigDecimal getAvgRating(Long companionId);
    int getReviewCount(Long companionId);
}
""")

biz("domain.gateway", "CompanionCacheGateway", """
package com.novaplay.module.companion.domain.gateway;

public interface CompanionCacheGateway {
    void evictProfile(Long companionId);
    void evictGame(Long companionId);
    void evictPrice(Long serviceId);
    void evictSchedule(Long companionId);
    void evictOnline(Long companionId);
    void evictAccept(Long companionId);
    void evictStatistics(Long companionId);
    void evictTagDict();
}
""")

# ========== Domain Services ==========
biz("domain.service", "CompanionDomainService", """
package com.novaplay.module.companion.domain.service;

import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.companion.domain.enums.CompanionErrorCode;
import com.novaplay.module.companion.domain.gateway.GameCatalogGateway;
import com.novaplay.module.companion.domain.gateway.UserGateway;
import com.novaplay.module.companion.domain.model.Companion;
import com.novaplay.module.companion.domain.model.CompanionApply;
import com.novaplay.module.companion.domain.model.CompanionGame;
import com.novaplay.module.companion.domain.repository.CompanionApplyRepository;
import com.novaplay.module.companion.domain.repository.CompanionRepository;

public class CompanionDomainService {

    private final CompanionRepository companionRepository;
    private final CompanionApplyRepository applyRepository;
    private final UserGateway userGateway;
    private final GameCatalogGateway gameCatalogGateway;

    public CompanionDomainService(CompanionRepository companionRepository,
                                  CompanionApplyRepository applyRepository,
                                  UserGateway userGateway,
                                  GameCatalogGateway gameCatalogGateway) {
        this.companionRepository = companionRepository;
        this.applyRepository = applyRepository;
        this.userGateway = userGateway;
        this.gameCatalogGateway = gameCatalogGateway;
    }

    public void assertCanApply(Long userId) {
        if (!userGateway.isActive(userId)) {
            throw new BusinessException(CompanionErrorCode.USER_NOT_ACTIVE);
        }
        if (!userGateway.isRealNameVerified(userId)) {
            throw new BusinessException(CompanionErrorCode.USER_NOT_REAL_NAMED);
        }
        if (companionRepository.existsByUserId(userId)) {
            throw new BusinessException(CompanionErrorCode.COMPANION_ALREADY_EXISTS);
        }
        applyRepository.findPendingByUserId(userId).ifPresent(a -> {
            throw new BusinessException(CompanionErrorCode.APPLY_ALREADY_EXISTS);
        });
    }

    public CompanionGame assertGameBindable(Companion companion, Long gameId) {
        if (!companion.isCertified()) {
            throw new BusinessException(CompanionErrorCode.INVALID_COMPANION_STATUS);
        }
        if (!gameCatalogGateway.isGameEnabled(gameId)) {
            throw new BusinessException(CompanionErrorCode.GAME_NOT_ENABLED);
        }
        return CompanionGame.bind(companion.getId(), gameId,
                gameCatalogGateway.getGameCode(gameId), gameCatalogGateway.getGameName(gameId));
    }
}
""")

biz("domain.service", "ScheduleConflictSpecification", """
package com.novaplay.module.companion.domain.service;

import com.novaplay.module.companion.domain.model.ScheduleDetail;

import java.util.List;

public final class ScheduleConflictSpecification {

    private ScheduleConflictSpecification() {
    }

    public static boolean hasConflict(List<ScheduleDetail> existing, ScheduleDetail candidate) {
        return existing.stream().anyMatch(candidate::overlaps);
    }
}
""")

# ========== DOs ==========
TABLES = [
    ("CompanionCompanionDO", "companion_companion", [
        ("userId", "Long"), ("companionNo", "String"), ("status", "String"),
        ("studioId", "Long"), ("intro", "String"), ("voiceUrl", "String"),
        ("voiceOssId", "Long"), ("genderDisplay", "Integer"), ("companionLevel", "Integer"),
        ("isRecommended", "Boolean"), ("certifiedAt", "LocalDateTime"),
        ("bannedAt", "LocalDateTime"), ("bannedReason", "String"), ("extJson", "String"),
    ]),
    ("CompanionApplyDO", "companion_apply", [
        ("userId", "Long"), ("companionId", "Long"), ("applyNo", "String"),
        ("applyReason", "String"), ("realNameVerified", "Boolean"), ("status", "String"),
        ("auditTaskId", "Long"), ("rejectReason", "String"),
        ("approvedAt", "LocalDateTime"), ("rejectedAt", "LocalDateTime"),
    ]),
    ("CompanionVerifyMaterialDO", "companion_verify_material", [
        ("bizType", "String"), ("bizId", "Long"), ("materialType", "String"),
        ("ossFileId", "Long"), ("fileUrl", "String"), ("fileName", "String"),
        ("fileSize", "Long"), ("sortOrder", "Integer"), ("auditStatus", "String"),
        ("aiAuditResult", "String"),
    ]),
    ("CompanionGameDO", "companion_game", [
        ("companionId", "Long"), ("gameId", "Long"), ("gameCode", "String"),
        ("gameName", "String"), ("status", "String"), ("isPrimary", "Boolean"),
        ("certifiedAt", "LocalDateTime"), ("expireAt", "LocalDateTime"), ("serviceCount", "Integer"),
    ]),
    ("CompanionGameAreaDO", "companion_game_area", [
        ("companionGameId", "Long"), ("companionId", "Long"), ("gameId", "Long"),
        ("gameAreaId", "Long"), ("areaCode", "String"), ("areaName", "String"), ("status", "String"),
    ]),
    ("CompanionRankDO", "companion_rank", [
        ("companionGameId", "Long"), ("companionId", "Long"), ("gameId", "Long"),
        ("gameRankId", "Long"), ("rankName", "String"), ("rankLevel", "String"),
        ("rankScore", "Integer"), ("rankIconUrl", "String"), ("isCurrent", "Boolean"),
        ("verifiedAt", "LocalDateTime"),
    ]),
    ("CompanionHeroDO", "companion_hero", [
        ("companionGameId", "Long"), ("companionId", "Long"), ("gameId", "Long"),
        ("gameHeroId", "Long"), ("heroName", "String"), ("heroIconUrl", "String"),
        ("proficiency", "Integer"), ("isPrimary", "Boolean"), ("sortOrder", "Integer"),
    ]),
    ("CompanionPositionDO", "companion_position", [
        ("companionGameId", "Long"), ("companionId", "Long"), ("gameId", "Long"),
        ("gamePositionId", "Long"), ("positionCode", "String"), ("positionName", "String"),
        ("isPrimary", "Boolean"), ("sortOrder", "Integer"),
    ]),
    ("CompanionSkillDO", "companion_skill", [
        ("companionGameId", "Long"), ("companionId", "Long"), ("gameId", "Long"),
        ("winRate", "java.math.BigDecimal"), ("totalGames", "Integer"), ("mvpCount", "Integer"),
        ("specialtyDesc", "String"), ("status", "String"), ("auditTaskId", "Long"),
        ("rejectReason", "String"), ("approvedAt", "LocalDateTime"), ("expireAt", "LocalDateTime"),
    ]),
    ("CompanionServiceDO", "companion_service", [
        ("companionId", "Long"), ("companionGameId", "Long"), ("gameId", "Long"),
        ("serviceNo", "String"), ("serviceTitle", "String"), ("serviceDesc", "String"),
        ("coverUrl", "String"), ("status", "String"), ("auditTaskId", "Long"),
        ("rejectReason", "String"), ("onShelfAt", "LocalDateTime"), ("offShelfAt", "LocalDateTime"),
        ("sortOrder", "Integer"), ("extJson", "String"),
    ]),
    ("CompanionPriceDO", "companion_price", [
        ("serviceId", "Long"), ("companionId", "Long"), ("pricingType", "String"),
        ("pricingLabel", "String"), ("unitPrice", "Long"), ("packagePrice", "Long"),
        ("minQuantity", "Integer"), ("maxQuantity", "Integer"), ("periodMinutes", "Integer"),
        ("isDefault", "Boolean"), ("status", "String"),
    ]),
    ("CompanionScheduleDO", "companion_schedule", [
        ("companionId", "Long"), ("scheduleName", "String"), ("scheduleType", "String"),
        ("effectiveFrom", "java.time.LocalDate"), ("effectiveTo", "java.time.LocalDate"),
        ("timezone", "String"), ("status", "String"),
    ]),
    ("CompanionScheduleDetailDO", "companion_schedule_detail", [
        ("scheduleId", "Long"), ("companionId", "Long"), ("dayOfWeek", "Integer"),
        ("startTime", "java.time.LocalTime"), ("endTime", "java.time.LocalTime"),
        ("isAvailable", "Boolean"),
    ]),
    ("CompanionOnlineStatusDO", "companion_online_status", [
        ("companionId", "Long"), ("status", "String"), ("busyReason", "String"),
        ("lastHeartbeatAt", "LocalDateTime"), ("lastOnlineAt", "LocalDateTime"),
        ("lastOfflineAt", "LocalDateTime"), ("deviceType", "String"), ("clientIp", "String"),
    ]),
    ("CompanionAcceptStatusDO", "companion_accept_status", [
        ("companionId", "Long"), ("acceptMode", "String"), ("acceptStatus", "String"),
        ("maxConcurrentOrders", "Integer"), ("autoAcceptGameIds", "String"),
        ("autoAcceptTimeRange", "String"), ("restUntil", "LocalDateTime"),
        ("lastAcceptAt", "LocalDateTime"), ("todayAcceptCount", "Integer"),
    ]),
    ("CompanionTagDO", "companion_tag", [
        ("tagCode", "String"), ("tagName", "String"), ("tagType", "String"),
        ("tagGroup", "String"), ("iconUrl", "String"), ("sortOrder", "Integer"), ("status", "String"),
    ]),
    ("CompanionTagRelationDO", "companion_tag_relation", [
        ("targetType", "String"), ("targetId", "Long"), ("tagId", "Long"),
        ("companionId", "Long"), ("source", "String"),
    ]),
    ("CompanionStatisticsDO", "companion_statistics", [
        ("companionId", "Long"), ("avgRating", "java.math.BigDecimal"), ("reviewCount", "Integer"),
        ("orderCount", "Integer"), ("completedOrderCount", "Integer"), ("totalIncome", "Long"),
        ("monthIncome", "Long"), ("creditScore", "Integer"), ("responseRate", "java.math.BigDecimal"),
        ("avgResponseSeconds", "Integer"), ("completionRate", "java.math.BigDecimal"),
        ("refundRate", "java.math.BigDecimal"), ("growthValue", "Integer"),
        ("companionLevel", "Integer"), ("lastOrderAt", "LocalDateTime"),
        ("statsUpdatedAt", "LocalDateTime"),
    ]),
    ("CompanionAiProfileDO", "companion_ai_profile", [
        ("companionId", "Long"), ("profileVersion", "String"), ("featureVector", "String"),
        ("tagScores", "String"), ("matchScoreFactors", "String"),
        ("lastComputedAt", "LocalDateTime"), ("computeSource", "String"),
    ]),
    ("CompanionGrabRecordDO", "companion_grab_record", [
        ("demandId", "Long"), ("companionId", "Long"), ("status", "String"),
        ("grabbedAt", "LocalDateTime"), ("quotePrice", "Long"), ("quoteMessage", "String"),
    ]),
    ("CompanionLevelConfigDO", "companion_level_config", [
        ("level", "Integer"), ("levelName", "String"), ("minGrowthValue", "Integer"),
        ("iconUrl", "String"), ("privileges", "String"), ("status", "String"),
    ]),
]

for do_name, table, fields in TABLES:
    imports = set()
    field_lines = []
    for fname, ftype in fields:
        if "LocalDateTime" in ftype:
            imports.add("java.time.LocalDateTime")
        if "LocalDate" in ftype:
            imports.add("java.time.LocalDate")
        if "LocalTime" in ftype:
            imports.add("java.time.LocalTime")
        if "BigDecimal" in ftype:
            imports.add("java.math.BigDecimal")
        short = ftype.split(".")[-1]
        field_lines.append(f"    private {short} {fname};")
    imp = "\n".join(f"import {i};" for i in sorted(imports))
    if imp:
        imp = imp + "\n"
    biz("infrastructure.persistence.dataobject", do_name, f"""
package com.novaplay.module.companion.infrastructure.persistence.dataobject;

import com.baomidou.mybatisplus.annotation.TableName;
import com.novaplay.common.pojo.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;
{imp}
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("{table}")
public class {do_name} extends BaseEntity {{
{chr(10).join(field_lines)}
}}
""")

    mapper_name = do_name.replace("DO", "Mapper")
    biz("infrastructure.persistence.mapper", mapper_name, f"""
package com.novaplay.module.companion.infrastructure.persistence.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.novaplay.module.companion.infrastructure.persistence.dataobject.{do_name};
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface {mapper_name} extends BaseMapper<{do_name}> {{
}}
""")

# ========== Cache Keys ==========
biz("application.support", "CompanionCacheKeys", """
package com.novaplay.module.companion.application.support;

import com.novaplay.common.constant.CacheKeyConstants;

import java.time.Duration;

public final class CompanionCacheKeys {

    private CompanionCacheKeys() {
    }

    private static final String PREFIX = CacheKeyConstants.GLOBAL_PREFIX + "companion:";

    public static final String PROFILE = PREFIX + "profile:";
    public static final Duration PROFILE_TTL = Duration.ofMinutes(15);

    public static final String GAME = PREFIX + "game:";
    public static final Duration GAME_TTL = Duration.ofMinutes(15);

    public static final String PRICE = PREFIX + "price:";
    public static final Duration PRICE_TTL = Duration.ofMinutes(15);

    public static final String SCHEDULE = PREFIX + "schedule:";
    public static final Duration SCHEDULE_TTL = Duration.ofMinutes(30);

    public static final String ONLINE = PREFIX + "online:";
    public static final Duration ONLINE_TTL = Duration.ofSeconds(120);

    public static final String ACCEPT = PREFIX + "accept:";
    public static final Duration ACCEPT_TTL = Duration.ofMinutes(5);

    public static final String STATISTICS = PREFIX + "statistics:";
    public static final Duration STATISTICS_TTL = Duration.ofMinutes(10);

    public static final String TAG_DICT = PREFIX + "tag:dict";
    public static final Duration TAG_DICT_TTL = Duration.ofHours(1);

    public static String profile(Long companionId) { return PROFILE + companionId; }
    public static String game(Long companionId) { return GAME + companionId; }
    public static String price(Long serviceId) { return PRICE + serviceId; }
    public static String schedule(Long companionId) { return SCHEDULE + companionId; }
    public static String online(Long companionId) { return ONLINE + companionId; }
    public static String accept(Long companionId) { return ACCEPT + companionId; }
    public static String statistics(Long companionId) { return STATISTICS + companionId; }
}
""")

# ========== Persistence Converter (core) ==========
biz("infrastructure.converter", "CompanionPersistenceConverter", """
package com.novaplay.module.companion.infrastructure.converter;

import com.novaplay.common.util.JsonUtils;
import com.novaplay.module.companion.domain.enums.*;
import com.novaplay.module.companion.domain.model.*;
import com.novaplay.module.companion.domain.model.vo.*;
import com.novaplay.module.companion.infrastructure.persistence.dataobject.*;

import java.util.List;

public final class CompanionPersistenceConverter {

    private CompanionPersistenceConverter() {
    }

    public static Companion toCompanionDomain(CompanionCompanionDO d) {
        CompanionExtJson ext = d.getExtJson() == null ? null
                : JsonUtils.fromJson(d.getExtJson(), CompanionExtJson.class);
        return Companion.builder()
                .id(d.getId())
                .userId(d.getUserId())
                .companionNo(CompanionNo.of(d.getCompanionNo()))
                .status(CompanionStatus.valueOf(d.getStatus()))
                .studioId(d.getStudioId())
                .intro(Intro.ofNullable(d.getIntro()))
                .voiceUrl(VoiceUrl.ofNullable(d.getVoiceUrl()))
                .voiceOssId(d.getVoiceOssId())
                .genderDisplay(d.getGenderDisplay())
                .companionLevel(d.getCompanionLevel())
                .recommended(Boolean.TRUE.equals(d.getIsRecommended()))
                .certifiedAt(d.getCertifiedAt())
                .bannedAt(d.getBannedAt())
                .bannedReason(d.getBannedReason())
                .extJson(ext)
                .build();
    }

    public static CompanionCompanionDO toCompanionDO(Companion c) {
        CompanionCompanionDO d = new CompanionCompanionDO();
        d.setUserId(c.getUserId());
        d.setCompanionNo(c.getCompanionNo().value());
        d.setStatus(c.getStatus().name());
        d.setStudioId(c.getStudioId());
        d.setIntro(c.getIntro() == null ? null : c.getIntro().value());
        d.setVoiceUrl(c.getVoiceUrl() == null ? null : c.getVoiceUrl().value());
        d.setVoiceOssId(c.getVoiceOssId());
        d.setGenderDisplay(c.getGenderDisplay());
        d.setCompanionLevel(c.getCompanionLevel());
        d.setIsRecommended(c.isRecommended());
        d.setCertifiedAt(c.getCertifiedAt());
        d.setBannedAt(c.getBannedAt());
        d.setBannedReason(c.getBannedReason());
        d.setExtJson(c.getExtJson() == null ? null : JsonUtils.toJson(c.getExtJson()));
        return d;
    }

    public static CompanionApply toApplyDomain(CompanionApplyDO d, List<VerifyMaterial> materials) {
        return CompanionApply.builder()
                .id(d.getId())
                .userId(d.getUserId())
                .companionId(d.getCompanionId())
                .applyNo(d.getApplyNo())
                .applyReason(d.getApplyReason())
                .realNameVerified(Boolean.TRUE.equals(d.getRealNameVerified()))
                .status(ApplyStatus.valueOf(d.getStatus()))
                .auditTaskId(d.getAuditTaskId())
                .rejectReason(d.getRejectReason())
                .approvedAt(d.getApprovedAt())
                .rejectedAt(d.getRejectedAt())
                .materials(materials)
                .build();
    }

    public static CompanionApplyDO toApplyDO(CompanionApply a) {
        CompanionApplyDO d = new CompanionApplyDO();
        d.setUserId(a.getUserId());
        d.setCompanionId(a.getCompanionId());
        d.setApplyNo(a.getApplyNo());
        d.setApplyReason(a.getApplyReason());
        d.setRealNameVerified(a.isRealNameVerified());
        d.setStatus(a.getStatus().name());
        d.setAuditTaskId(a.getAuditTaskId());
        d.setRejectReason(a.getRejectReason());
        d.setApprovedAt(a.getApprovedAt());
        d.setRejectedAt(a.getRejectedAt());
        return d;
    }

    public static VerifyMaterial toMaterialDomain(CompanionVerifyMaterialDO d) {
        return VerifyMaterial.builder()
                .id(d.getId())
                .bizType(MaterialBizType.valueOf(d.getBizType()))
                .bizId(d.getBizId())
                .materialType(MaterialType.valueOf(d.getMaterialType()))
                .ossFileId(d.getOssFileId())
                .fileUrl(d.getFileUrl())
                .fileName(d.getFileName())
                .fileSize(d.getFileSize())
                .sortOrder(d.getSortOrder() == null ? 0 : d.getSortOrder())
                .auditStatus(MaterialAuditStatus.valueOf(d.getAuditStatus()))
                .build();
    }

    public static CompanionVerifyMaterialDO toMaterialDO(VerifyMaterial m) {
        CompanionVerifyMaterialDO d = new CompanionVerifyMaterialDO();
        d.setBizType(m.getBizType().name());
        d.setBizId(m.getBizId());
        d.setMaterialType(m.getMaterialType().name());
        d.setOssFileId(m.getOssFileId());
        d.setFileUrl(m.getFileUrl());
        d.setFileName(m.getFileName());
        d.setFileSize(m.getFileSize());
        d.setSortOrder(m.getSortOrder());
        d.setAuditStatus(m.getAuditStatus().name());
        return d;
    }

    public static OnlineStatus toOnlineDomain(CompanionOnlineStatusDO d) {
        return OnlineStatus.builder()
                .id(d.getId())
                .companionId(d.getCompanionId())
                .status(OnlineStatusType.valueOf(d.getStatus()))
                .busyReason(d.getBusyReason())
                .lastHeartbeatAt(d.getLastHeartbeatAt())
                .lastOnlineAt(d.getLastOnlineAt())
                .lastOfflineAt(d.getLastOfflineAt())
                .deviceType(d.getDeviceType())
                .clientIp(d.getClientIp())
                .build();
    }

    public static CompanionOnlineStatusDO toOnlineDO(OnlineStatus s) {
        CompanionOnlineStatusDO d = new CompanionOnlineStatusDO();
        d.setCompanionId(s.getCompanionId());
        d.setStatus(s.getStatus().name());
        d.setBusyReason(s.getBusyReason());
        d.setLastHeartbeatAt(s.getLastHeartbeatAt());
        d.setLastOnlineAt(s.getLastOnlineAt());
        d.setLastOfflineAt(s.getLastOfflineAt());
        d.setDeviceType(s.getDeviceType());
        d.setClientIp(s.getClientIp());
        return d;
    }

    public static AcceptStatus toAcceptDomain(CompanionAcceptStatusDO d) {
        return AcceptStatus.builder()
                .id(d.getId())
                .companionId(d.getCompanionId())
                .acceptMode(AcceptMode.valueOf(d.getAcceptMode()))
                .acceptStatus(AcceptStatusType.valueOf(d.getAcceptStatus()))
                .maxConcurrentOrders(d.getMaxConcurrentOrders())
                .autoAcceptGameIds(d.getAutoAcceptGameIds())
                .autoAcceptTimeRange(d.getAutoAcceptTimeRange())
                .restUntil(d.getRestUntil())
                .lastAcceptAt(d.getLastAcceptAt())
                .todayAcceptCount(d.getTodayAcceptCount() == null ? 0 : d.getTodayAcceptCount())
                .build();
    }

    public static CompanionAcceptStatusDO toAcceptDO(AcceptStatus s) {
        CompanionAcceptStatusDO d = new CompanionAcceptStatusDO();
        d.setCompanionId(s.getCompanionId());
        d.setAcceptMode(s.getAcceptMode().name());
        d.setAcceptStatus(s.getAcceptStatus().name());
        d.setMaxConcurrentOrders(s.getMaxConcurrentOrders());
        d.setAutoAcceptGameIds(s.getAutoAcceptGameIds());
        d.setAutoAcceptTimeRange(s.getAutoAcceptTimeRange());
        d.setRestUntil(s.getRestUntil());
        d.setLastAcceptAt(s.getLastAcceptAt());
        d.setTodayAcceptCount(s.getTodayAcceptCount());
        return d;
    }
}
""")

# ========== Repository Impls ==========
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

@Repository
@RequiredArgsConstructor
@ConditionalOnBean(DataSource.class)
public class CompanionRepositoryImpl implements CompanionRepository {

    private final CompanionCompanionMapper mapper;

    @Override
    public Optional<Companion> findById(Long id) {
        return Optional.ofNullable(mapper.selectById(id)).map(CompanionPersistenceConverter::toCompanionDomain);
    }

    @Override
    public Optional<Companion> findByUserId(Long userId) {
        CompanionCompanionDO found = mapper.selectOne(Wrappers.lambdaQuery(CompanionCompanionDO.class)
                .eq(CompanionCompanionDO::getUserId, userId).last("LIMIT 1"));
        return Optional.ofNullable(found).map(CompanionPersistenceConverter::toCompanionDomain);
    }

    @Override
    public boolean existsByUserId(Long userId) {
        return mapper.selectCount(Wrappers.lambdaQuery(CompanionCompanionDO.class)
                .eq(CompanionCompanionDO::getUserId, userId)) > 0;
    }

    @Override
    public List<Companion> findCertified(int limit) {
        return mapper.selectList(Wrappers.lambdaQuery(CompanionCompanionDO.class)
                        .eq(CompanionCompanionDO::getStatus, CompanionStatus.CERTIFIED.name())
                        .orderByDesc(CompanionCompanionDO::getCertifiedAt)
                        .last("LIMIT " + limit))
                .stream().map(CompanionPersistenceConverter::toCompanionDomain).toList();
    }

    @Override
    public Companion save(Companion companion) {
        CompanionCompanionDO d = CompanionPersistenceConverter.toCompanionDO(companion);
        mapper.insert(d);
        return CompanionPersistenceConverter.toCompanionDomain(mapper.selectById(d.getId()));
    }

    @Override
    public void update(Companion companion) {
        CompanionCompanionDO d = CompanionPersistenceConverter.toCompanionDO(companion);
        d.setId(companion.getId());
        mapper.updateById(d);
    }
}
""")

biz("infrastructure.persistence.repository", "CompanionApplyRepositoryImpl", """
package com.novaplay.module.companion.infrastructure.persistence.repository;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.novaplay.module.companion.domain.enums.ApplyStatus;
import com.novaplay.module.companion.domain.model.CompanionApply;
import com.novaplay.module.companion.domain.model.VerifyMaterial;
import com.novaplay.module.companion.domain.repository.CompanionApplyRepository;
import com.novaplay.module.companion.infrastructure.converter.CompanionPersistenceConverter;
import com.novaplay.module.companion.infrastructure.persistence.dataobject.CompanionApplyDO;
import com.novaplay.module.companion.infrastructure.persistence.dataobject.CompanionVerifyMaterialDO;
import com.novaplay.module.companion.infrastructure.persistence.mapper.CompanionApplyMapper;
import com.novaplay.module.companion.infrastructure.persistence.mapper.CompanionVerifyMaterialMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
@ConditionalOnBean(DataSource.class)
public class CompanionApplyRepositoryImpl implements CompanionApplyRepository {

    private final CompanionApplyMapper applyMapper;
    private final CompanionVerifyMaterialMapper materialMapper;

    @Override
    public Optional<CompanionApply> findById(Long id) {
        CompanionApplyDO d = applyMapper.selectById(id);
        if (d == null) return Optional.empty();
        return Optional.of(loadWithMaterials(d));
    }

    @Override
    public Optional<CompanionApply> findPendingByUserId(Long userId) {
        CompanionApplyDO d = applyMapper.selectOne(Wrappers.lambdaQuery(CompanionApplyDO.class)
                .eq(CompanionApplyDO::getUserId, userId)
                .eq(CompanionApplyDO::getStatus, ApplyStatus.PENDING.name())
                .last("LIMIT 1"));
        return Optional.ofNullable(d).map(this::loadWithMaterials);
    }

    private CompanionApply loadWithMaterials(CompanionApplyDO d) {
        List<VerifyMaterial> materials = materialMapper.selectList(
                Wrappers.lambdaQuery(CompanionVerifyMaterialDO.class)
                        .eq(CompanionVerifyMaterialDO::getBizId, d.getId()))
                .stream().map(CompanionPersistenceConverter::toMaterialDomain).toList();
        return CompanionPersistenceConverter.toApplyDomain(d, materials);
    }

    @Override
    public CompanionApply save(CompanionApply apply) {
        CompanionApplyDO d = CompanionPersistenceConverter.toApplyDO(apply);
        applyMapper.insert(d);
        for (VerifyMaterial m : apply.materials()) {
            CompanionVerifyMaterialDO md = CompanionPersistenceConverter.toMaterialDO(m);
            md.setBizId(d.getId());
            materialMapper.insert(md);
        }
        return findById(d.getId()).orElseThrow();
    }

    @Override
    public void update(CompanionApply apply) {
        CompanionApplyDO d = CompanionPersistenceConverter.toApplyDO(apply);
        d.setId(apply.getId());
        applyMapper.updateById(d);
    }
}
""")

# Stub repository impls for other aggregates (simplified)
for repo_name, iface, do_name, mapper_name, extra in [
    ("OnlineStatusRepositoryImpl", "OnlineStatusRepository", "CompanionOnlineStatusDO",
     "CompanionOnlineStatusMapper", "companionId"),
    ("AcceptStatusRepositoryImpl", "AcceptStatusRepository", "CompanionAcceptStatusDO",
     "CompanionAcceptStatusMapper", "companionId"),
]:
    biz("infrastructure.persistence.repository", repo_name, f"""
package com.novaplay.module.companion.infrastructure.persistence.repository;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.novaplay.module.companion.domain.model.*;
import com.novaplay.module.companion.domain.repository.{iface};
import com.novaplay.module.companion.infrastructure.converter.CompanionPersistenceConverter;
import com.novaplay.module.companion.infrastructure.persistence.dataobject.{do_name};
import com.novaplay.module.companion.infrastructure.persistence.mapper.{mapper_name};
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
@ConditionalOnBean(DataSource.class)
public class {repo_name} implements {iface} {{

    private final {mapper_name} mapper;

    @Override
    public Optional<{"OnlineStatus" if "Online" in repo_name else "AcceptStatus"}> findByCompanionId(Long companionId) {{
        {do_name} found = mapper.selectOne(Wrappers.lambdaQuery({do_name}.class)
                .eq({do_name}::getCompanionId, companionId).last("LIMIT 1"));
        if (found == null) return Optional.empty();
        return Optional.of({"CompanionPersistenceConverter.toOnlineDomain(found)" if "Online" in repo_name else "CompanionPersistenceConverter.toAcceptDomain(found)"});
    }}

    @Override
    public {"OnlineStatus" if "Online" in repo_name else "AcceptStatus"} save({"OnlineStatus" if "Online" in repo_name else "AcceptStatus"} status) {{
        {do_name} d = {"CompanionPersistenceConverter.toOnlineDO(status)" if "Online" in repo_name else "CompanionPersistenceConverter.toAcceptDO(status)"};
        mapper.insert(d);
        return {"CompanionPersistenceConverter.toOnlineDomain(mapper.selectById(d.getId()))" if "Online" in repo_name else "CompanionPersistenceConverter.toAcceptDomain(mapper.selectById(d.getId()))"};
    }}

    @Override
    public void update({"OnlineStatus" if "Online" in repo_name else "AcceptStatus"} status) {{
        {do_name} d = {"CompanionPersistenceConverter.toOnlineDO(status)" if "Online" in repo_name else "CompanionPersistenceConverter.toAcceptDO(status)"};
        d.setId(status.getId());
        mapper.updateById(d);
    }}
}}
""")

# ========== Cache Gateway ==========
biz("infrastructure.cache", "CompanionCacheGatewayImpl", """
package com.novaplay.module.companion.infrastructure.cache;

import com.novaplay.common.cache.CacheService;
import com.novaplay.module.companion.application.support.CompanionCacheKeys;
import com.novaplay.module.companion.domain.gateway.CompanionCacheGateway;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class CompanionCacheGatewayImpl implements CompanionCacheGateway {

    private final CacheService cacheService;

    @Override
    public void evictProfile(Long companionId) {
        cacheService.delete(CompanionCacheKeys.profile(companionId));
    }

    @Override
    public void evictGame(Long companionId) {
        cacheService.delete(CompanionCacheKeys.game(companionId));
    }

    @Override
    public void evictPrice(Long serviceId) {
        cacheService.delete(CompanionCacheKeys.price(serviceId));
    }

    @Override
    public void evictSchedule(Long companionId) {
        cacheService.delete(CompanionCacheKeys.schedule(companionId));
    }

    @Override
    public void evictOnline(Long companionId) {
        cacheService.delete(CompanionCacheKeys.online(companionId));
    }

    @Override
    public void evictAccept(Long companionId) {
        cacheService.delete(CompanionCacheKeys.accept(companionId));
    }

    @Override
    public void evictStatistics(Long companionId) {
        cacheService.delete(CompanionCacheKeys.statistics(companionId));
    }

    @Override
    public void evictTagDict() {
        cacheService.delete(CompanionCacheKeys.TAG_DICT);
    }
}
""")

# ========== Event Relay ==========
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

@Slf4j
@Component
@RequiredArgsConstructor
public class CompanionEventRelay {

    private final ObjectProvider<MqPublisher> mqPublisherProvider;

    @EventListener
    public void on(CompanionApplySubmittedEvent e) { relay(CompanionEventTopics.APPLY_SUBMITTED, e); }
    @EventListener
    public void on(CompanionApprovedEvent e) { relay(CompanionEventTopics.CERTIFIED, e); }
    @EventListener
    public void on(CompanionRejectedEvent e) { relay(CompanionEventTopics.REJECTED, e); }
    @EventListener
    public void on(CompanionServiceChangedEvent e) { relay(CompanionEventTopics.SERVICE_CHANGED, e); }
    @EventListener
    public void on(CompanionPriceChangedEvent e) { relay(CompanionEventTopics.PRICE_CHANGED, e); }
    @EventListener
    public void on(CompanionGameChangedEvent e) { relay(CompanionEventTopics.GAME_CHANGED, e); }
    @EventListener
    public void on(CompanionSkillChangedEvent e) { relay(CompanionEventTopics.SKILL_CHANGED, e); }
    @EventListener
    public void on(CompanionOnlineChangedEvent e) { relay(CompanionEventTopics.ONLINE_CHANGED, e); }
    @EventListener
    public void on(CompanionAcceptChangedEvent e) { relay(CompanionEventTopics.ACCEPT_CHANGED, e); }
    @EventListener
    public void on(CompanionScheduleChangedEvent e) { relay(CompanionEventTopics.SCHEDULE_CHANGED, e); }
    @EventListener
    public void on(CompanionQuitEvent e) { relay(CompanionEventTopics.QUIT, e); }

    private void relay(String routingKey, Object event) {
        MqPublisher publisher = mqPublisherProvider.getIfAvailable();
        if (publisher == null) {
            log.debug("MqPublisher unavailable, skip relaying to {}", routingKey);
            return;
        }
        try {
            String type = event.getClass().getSimpleName();
            publisher.publishDomainEvent(routingKey, EventEnvelope.of(type, event));
        } catch (Exception ex) {
            log.error("Failed to relay to {}", routingKey, ex);
        }
    }
}
""")

# ========== Gateway Implementations ==========
biz("infrastructure.gateway", "UserGatewayImpl", """
package com.novaplay.module.companion.infrastructure.gateway;

import com.novaplay.module.companion.domain.gateway.UserGateway;
import com.novaplay.module.user.api.UserApi;
import com.novaplay.module.user.api.dto.UserDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class UserGatewayImpl implements UserGateway {

    private final UserApi userApi;

    @Override
    public boolean isActive(Long userId) {
        return userApi.isActive(userId);
    }

    @Override
    public boolean isRealNameVerified(Long userId) {
        return userApi.getUser(userId)
                .map(UserDTO::isRealNamed)
                .orElse(false);
    }

    @Override
    public String getNickname(Long userId) {
        return userApi.getUser(userId).map(u -> u.getNickname()).orElse(null);
    }
}
""")

biz("infrastructure.gateway", "GameCatalogGatewayImpl", """
package com.novaplay.module.companion.infrastructure.gateway;

import com.novaplay.module.companion.domain.gateway.GameCatalogGateway;
import com.novaplay.module.game.api.GameApi;
import com.novaplay.module.game.api.dto.GameDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class GameCatalogGatewayImpl implements GameCatalogGateway {

    private final GameApi gameApi;

    @Override
    public boolean isGameEnabled(Long gameId) {
        return gameApi.isEnabled(gameId);
    }

    @Override
    public String getGameName(Long gameId) {
        return gameApi.getGame(gameId).map(GameDTO::getGameName).orElse(null);
    }

    @Override
    public String getGameCode(Long gameId) {
        return gameApi.getGame(gameId).map(GameDTO::getGameCode).orElse(null);
    }
}
""")

biz("infrastructure.gateway", "StubOrderStatisticsGateway", """
package com.novaplay.module.companion.infrastructure.gateway;

import com.novaplay.module.companion.domain.gateway.OrderStatisticsGateway;
import org.springframework.stereotype.Component;

@Component
public class StubOrderStatisticsGateway implements OrderStatisticsGateway {
    @Override
    public int countCompletedOrders(Long companionId) { return 0; }
    @Override
    public long sumTotalIncome(Long companionId) { return 0L; }
}
""")

biz("infrastructure.gateway", "StubSocialStatisticsGateway", """
package com.novaplay.module.companion.infrastructure.gateway;

import com.novaplay.module.companion.domain.gateway.SocialStatisticsGateway;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class StubSocialStatisticsGateway implements SocialStatisticsGateway {
    @Override
    public BigDecimal getAvgRating(Long companionId) { return new BigDecimal("5.00"); }
    @Override
    public int getReviewCount(Long companionId) { return 0; }
}
""")

# ========== API Implementations ==========
biz("infrastructure.api", "CompanionApiImpl", """
package com.novaplay.module.companion.infrastructure.api;

import com.novaplay.module.companion.api.CompanionApi;
import com.novaplay.module.companion.api.dto.CompanionDTO;
import com.novaplay.module.companion.domain.model.Companion;
import com.novaplay.module.companion.domain.repository.CompanionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class CompanionApiImpl implements CompanionApi {

    private final CompanionRepository companionRepository;

    @Override
    public Optional<CompanionDTO> getCompanion(Long companionId) {
        return companionRepository.findById(companionId).map(this::toDto);
    }

    @Override
    public Optional<CompanionDTO> getCompanionByUserId(Long userId) {
        return companionRepository.findByUserId(userId).map(this::toDto);
    }

    @Override
    public boolean isCertified(Long companionId) {
        return companionRepository.findById(companionId).map(Companion::isCertified).orElse(false);
    }

    private CompanionDTO toDto(Companion c) {
        CompanionDTO dto = new CompanionDTO();
        dto.setCompanionId(c.getId());
        dto.setUserId(c.getUserId());
        dto.setCompanionNo(c.getCompanionNo().value());
        dto.setStatus(c.getStatus().name());
        dto.setIntro(c.getIntro() == null ? null : c.getIntro().value());
        dto.setAvatarUrl(c.avatarUrl() == null ? null : c.avatarUrl().value());
        dto.setCoverUrl(c.coverUrl() == null ? null : c.coverUrl().value());
        dto.setCompanionLevel(c.getCompanionLevel());
        dto.setCertifiedAt(c.getCertifiedAt());
        return dto;
    }
}
""")

biz("infrastructure.api", "CompanionQueryApiImpl", """
package com.novaplay.module.companion.infrastructure.api;

import com.novaplay.module.companion.api.CompanionQueryApi;
import com.novaplay.module.companion.api.dto.CompanionBriefDTO;
import com.novaplay.module.companion.domain.gateway.UserGateway;
import com.novaplay.module.companion.domain.model.Companion;
import com.novaplay.module.companion.domain.repository.CompanionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CompanionQueryApiImpl implements CompanionQueryApi {

    private final CompanionRepository companionRepository;
    private final UserGateway userGateway;

    @Override
    public List<CompanionBriefDTO> listCertifiedCompanions(int limit) {
        return companionRepository.findCertified(limit).stream().map(this::toBrief).toList();
    }

    @Override
    public CompanionBriefDTO getBrief(Long companionId) {
        return companionRepository.findById(companionId).map(this::toBrief).orElse(null);
    }

    private CompanionBriefDTO toBrief(Companion c) {
        CompanionBriefDTO dto = new CompanionBriefDTO();
        dto.setCompanionId(c.getId());
        dto.setCompanionNo(c.getCompanionNo().value());
        dto.setNickname(userGateway.getNickname(c.getUserId()));
        dto.setAvatarUrl(c.avatarUrl() == null ? null : c.avatarUrl().value());
        dto.setStatus(c.getStatus().name());
        dto.setCompanionLevel(c.getCompanionLevel());
        return dto;
    }
}
""")

biz("infrastructure.api", "CompanionProfileApiImpl", """
package com.novaplay.module.companion.infrastructure.api;

import com.novaplay.module.companion.api.CompanionProfileApi;
import com.novaplay.module.companion.api.dto.CompanionProfileDTO;
import com.novaplay.module.companion.domain.model.Companion;
import com.novaplay.module.companion.domain.model.CompanionStatistics;
import com.novaplay.module.companion.domain.repository.CompanionRepository;
import com.novaplay.module.companion.domain.repository.CompanionStatisticsRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class CompanionProfileApiImpl implements CompanionProfileApi {

    private final CompanionRepository companionRepository;
    private final CompanionStatisticsRepository statisticsRepository;

    @Override
    public Optional<CompanionProfileDTO> getProfile(Long companionId) {
        return companionRepository.findById(companionId).map(c -> {
            CompanionProfileDTO dto = new CompanionProfileDTO();
            dto.setCompanionId(c.getId());
            dto.setUserId(c.getUserId());
            dto.setCompanionNo(c.getCompanionNo().value());
            dto.setStatus(c.getStatus().name());
            dto.setIntro(c.getIntro() == null ? null : c.getIntro().value());
            dto.setAvatarUrl(c.avatarUrl() == null ? null : c.avatarUrl().value());
            dto.setCoverUrl(c.coverUrl() == null ? null : c.coverUrl().value());
            dto.setVoiceUrl(c.getVoiceUrl() == null ? null : c.getVoiceUrl().value());
            dto.setCompanionLevel(c.getCompanionLevel());
            statisticsRepository.findByCompanionId(companionId).ifPresent(s -> fillStats(dto, s));
            return dto;
        });
    }

    private void fillStats(CompanionProfileDTO dto, CompanionStatistics s) {
        dto.setAvgRating(s.getAvgRating() == null ? null : s.getAvgRating().doubleValue());
        dto.setOrderCount(s.getOrderCount());
    }
}
""")

biz("infrastructure.api", "CompanionScheduleApiImpl", """
package com.novaplay.module.companion.infrastructure.api;

import com.novaplay.module.companion.api.CompanionScheduleApi;
import com.novaplay.module.companion.api.dto.ScheduleDTO;
import com.novaplay.module.companion.api.dto.ScheduleSlotDTO;
import com.novaplay.module.companion.domain.model.CompanionSchedule;
import com.novaplay.module.companion.domain.model.ScheduleDetail;
import com.novaplay.module.companion.domain.repository.CompanionScheduleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CompanionScheduleApiImpl implements CompanionScheduleApi {

    private final CompanionScheduleRepository scheduleRepository;

    @Override
    public List<ScheduleDTO> listSchedules(Long companionId) {
        return scheduleRepository.findByCompanionId(companionId).stream().map(this::toDto).toList();
    }

    private ScheduleDTO toDto(CompanionSchedule s) {
        ScheduleDTO dto = new ScheduleDTO();
        dto.setScheduleId(s.getId());
        dto.setCompanionId(s.getCompanionId());
        dto.setScheduleName(s.getScheduleName());
        dto.setScheduleType(s.getScheduleType().name());
        dto.setEffectiveFrom(s.getEffectiveFrom());
        dto.setEffectiveTo(s.getEffectiveTo());
        dto.setStatus(s.getStatus().name());
        dto.setSlots(s.details().stream().map(this::toSlot).toList());
        return dto;
    }

    private ScheduleSlotDTO toSlot(ScheduleDetail d) {
        ScheduleSlotDTO slot = new ScheduleSlotDTO();
        slot.setDayOfWeek(d.getDayOfWeek());
        slot.setStartTime(d.getStartTime());
        slot.setEndTime(d.getEndTime());
        slot.setAvailable(d.isAvailable());
        return slot;
    }
}
""")

biz("infrastructure.api", "CompanionPriceApiImpl", """
package com.novaplay.module.companion.infrastructure.api;

import com.novaplay.module.companion.api.CompanionPriceApi;
import com.novaplay.module.companion.api.dto.ServicePriceDTO;
import com.novaplay.module.companion.domain.model.CompanionService;
import com.novaplay.module.companion.domain.model.ServicePrice;
import com.novaplay.module.companion.domain.repository.CompanionServiceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CompanionPriceApiImpl implements CompanionPriceApi {

    private final CompanionServiceRepository serviceRepository;

    @Override
    public List<ServicePriceDTO> listPrices(Long serviceId) {
        return serviceRepository.findById(serviceId)
                .map(s -> s.prices().stream().map(p -> toDto(s, p)).toList())
                .orElse(Collections.emptyList());
    }

    private ServicePriceDTO toDto(CompanionService s, ServicePrice p) {
        ServicePriceDTO dto = new ServicePriceDTO();
        dto.setPriceId(p.getId());
        dto.setPricingType(p.getPricingType().name());
        dto.setPricingLabel(p.getPricingLabel());
        dto.setUnitPrice(p.getUnitPrice());
        dto.setDefaultPrice(p.isDefaultPrice());
        return dto;
    }
}
""")

# ========== MQ Consumers ==========
for consumer, topic, handler in [
    ("AuditCompletedConsumer", "audit.completed", "handleAuditCompleted"),
    ("OrderCompletedConsumer", "order.completed", "handleOrderCompleted"),
    ("UserBannedConsumer", "user.banned", "handleUserBanned"),
    ("ReviewSubmittedConsumer", "review.submitted", "handleReviewSubmitted"),
]:
    biz("infrastructure.mq", consumer, f"""
package com.novaplay.module.companion.infrastructure.mq;

import com.novaplay.common.event.EventEnvelope;
import com.novaplay.framework.mq.consumer.AbstractEventConsumer;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class {consumer} extends AbstractEventConsumer<{consumer}.Payload> {{

    public static final String QUEUE = "companion.{topic.replace('.', '.')}.queue";

    public {consumer}() {{
        super(Payload.class);
    }}

    @Override
    protected void handleEvent(EventEnvelope<Payload> envelope) {{
        Payload payload = envelope.getPayload();
        if (payload == null) {{
            log.warn("{consumer} received empty payload");
            return;
        }}
        log.info("{consumer} processing: {{}}", payload);
    }}

    @Data
    public static class Payload {{
        private Long companionId;
        private Long userId;
        private Long applyId;
        private Long orderId;
        private String status;
        private String reason;
    }}
}}
""")

# ========== Application Commands ==========
biz("application.command", "ApplyCompanionCommand", """
package com.novaplay.module.companion.application.command;

import lombok.Data;

@Data
public class ApplyCompanionCommand {
    private Long userId;
    private String applyReason;
}
""")

biz("application.command", "UpdateProfileCommand", """
package com.novaplay.module.companion.application.command;

import lombok.Data;

@Data
public class UpdateProfileCommand {
    private Long companionId;
    private String intro;
    private String avatarUrl;
    private String coverUrl;
    private String voiceUrl;
    private Long voiceOssId;
}
""")

biz("application.command", "AuditCompanionCommand", """
package com.novaplay.module.companion.application.command;

import lombok.Data;

@Data
public class AuditCompanionCommand {
    private Long applyId;
    private boolean approved;
    private String rejectReason;
    private Long auditorId;
}
""")

biz("application.command", "BanCompanionCommand", """
package com.novaplay.module.companion.application.command;

import lombok.Data;

@Data
public class BanCompanionCommand {
    private Long companionId;
    private String reason;
}
""")

biz("application.query", "CompanionDetailQuery", """
package com.novaplay.module.companion.application.query;

import lombok.Data;

@Data
public class CompanionDetailQuery {
    private Long companionId;
}
""")

# ========== Application DTOs ==========
biz("application.dto", "CompanionDetailDTO", """
package com.novaplay.module.companion.application.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
public class CompanionDetailDTO {
    private Long companionId;
    private Long userId;
    private String companionNo;
    private String status;
    private String intro;
    private String avatarUrl;
    private String coverUrl;
    private String voiceUrl;
    private Integer companionLevel;
    private LocalDateTime certifiedAt;
    private Double avgRating;
    private Integer orderCount;
    private List<String> tagNames;
}
""")

biz("application.dto", "CompanionHomepageDTO", """
package com.novaplay.module.companion.application.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class CompanionHomepageDTO {
    private Long companionId;
    private String companionNo;
    private String nickname;
    private String avatarUrl;
    private String intro;
    private Integer companionLevel;
    private String onlineStatus;
    private String acceptMode;
}
""")

# ========== Application Services ==========
biz("application.service", "CompanionApplicationService", """
package com.novaplay.module.companion.application.service;

import com.novaplay.common.event.DomainEventPublisher;
import com.novaplay.common.exception.BusinessException;
import com.novaplay.common.id.IdService;
import com.novaplay.module.companion.application.command.*;
import com.novaplay.module.companion.domain.enums.CompanionErrorCode;
import com.novaplay.module.companion.domain.event.*;
import com.novaplay.module.companion.domain.gateway.CompanionCacheGateway;
import com.novaplay.module.companion.domain.model.*;
import com.novaplay.module.companion.domain.model.vo.*;
import com.novaplay.module.companion.domain.repository.*;
import com.novaplay.module.companion.domain.service.CompanionDomainService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class CompanionApplicationService {

    private static final String COMPANION_NO_PREFIX = "C";

    private final CompanionRepository companionRepository;
    private final CompanionApplyRepository applyRepository;
    private final OnlineStatusRepository onlineStatusRepository;
    private final AcceptStatusRepository acceptStatusRepository;
    private final CompanionStatisticsRepository statisticsRepository;
    private final CompanionDomainService companionDomainService;
    private final CompanionCacheGateway cacheGateway;
    private final DomainEventPublisher eventPublisher;
    private final IdService idService;
    private final Clock clock;

    @Transactional(rollbackFor = Exception.class)
    public Long apply(ApplyCompanionCommand cmd) {
        companionDomainService.assertCanApply(cmd.getUserId());
        String applyNo = COMPANION_NO_PREFIX + idService.nextIdStr();
        CompanionApply apply = CompanionApply.submit(cmd.getUserId(), applyNo,
                cmd.getApplyReason(), true);
        apply = applyRepository.save(apply);
        eventPublisher.publish(new CompanionApplySubmittedEvent(apply.getId(), cmd.getUserId()));
        return apply.getId();
    }

    @Transactional(rollbackFor = Exception.class)
    public void cancelApply(Long userId) {
        CompanionApply apply = applyRepository.findPendingByUserId(userId)
                .orElseThrow(() -> new BusinessException(CompanionErrorCode.APPLY_NOT_FOUND));
        apply.cancel();
        applyRepository.update(apply);
    }

    @Transactional(rollbackFor = Exception.class)
    public void updateProfile(UpdateProfileCommand cmd) {
        Companion companion = companionRepository.findById(cmd.getCompanionId())
                .orElseThrow(() -> new BusinessException(CompanionErrorCode.COMPANION_NOT_FOUND));
        if (cmd.getIntro() != null) companion.updateIntro(Intro.ofNullable(cmd.getIntro()));
        if (cmd.getAvatarUrl() != null) companion.updateAvatar(AvatarUrl.ofNullable(cmd.getAvatarUrl()));
        if (cmd.getCoverUrl() != null) companion.updateCover(CoverUrl.ofNullable(cmd.getCoverUrl()));
        if (cmd.getVoiceUrl() != null) companion.updateVoice(VoiceUrl.ofNullable(cmd.getVoiceUrl()), cmd.getVoiceOssId());
        companionRepository.update(companion);
        cacheGateway.evictProfile(companion.getId());
    }

    @Transactional(rollbackFor = Exception.class)
    public void audit(AuditCompanionCommand cmd) {
        CompanionApply apply = applyRepository.findById(cmd.getApplyId())
                .orElseThrow(() -> new BusinessException(CompanionErrorCode.APPLY_NOT_FOUND));
        LocalDateTime now = LocalDateTime.now(clock);
        if (cmd.isApproved()) {
            String companionNo = COMPANION_NO_PREFIX + idService.nextIdStr();
            Companion companion = CompanionFactory.createPending(apply.getUserId(), CompanionNo.of(companionNo));
            companion = companionRepository.save(companion);
            companion.approve(now);
            companionRepository.update(companion);
            apply.approve(companion.getId(), now);
            applyRepository.update(apply);
            onlineStatusRepository.save(OnlineStatus.offline(companion.getId()));
            acceptStatusRepository.save(AcceptStatus.defaults(companion.getId()));
            statisticsRepository.save(CompanionStatistics.empty(companion.getId()));
            eventPublisher.publish(new CompanionApprovedEvent(companion.getId(), apply.getUserId()));
        } else {
            apply.reject(cmd.getRejectReason(), now);
            applyRepository.update(apply);
            eventPublisher.publish(new CompanionRejectedEvent(apply.getId(), apply.getUserId()));
        }
    }

    @Transactional(rollbackFor = Exception.class)
    public void ban(BanCompanionCommand cmd) {
        Companion companion = companionRepository.findById(cmd.getCompanionId())
                .orElseThrow(() -> new BusinessException(CompanionErrorCode.COMPANION_NOT_FOUND));
        companion.ban(cmd.getReason(), LocalDateTime.now(clock));
        companionRepository.update(companion);
        cacheGateway.evictProfile(companion.getId());
    }

    @Transactional(rollbackFor = Exception.class)
    public void restore(Long companionId) {
        Companion companion = companionRepository.findById(companionId)
                .orElseThrow(() -> new BusinessException(CompanionErrorCode.COMPANION_NOT_FOUND));
        companion.restore();
        companionRepository.update(companion);
        cacheGateway.evictProfile(companionId);
    }

    @Transactional(rollbackFor = Exception.class)
    public void quit(Long companionId) {
        Companion companion = companionRepository.findById(companionId)
                .orElseThrow(() -> new BusinessException(CompanionErrorCode.COMPANION_NOT_FOUND));
        companion.quit();
        companionRepository.update(companion);
        eventPublisher.publish(new CompanionQuitEvent(companionId, companion.getUserId()));
        cacheGateway.evictProfile(companionId);
    }

    @Transactional(rollbackFor = Exception.class)
    public Long reapply(ApplyCompanionCommand cmd) {
        Companion companion = companionRepository.findByUserId(cmd.getUserId())
                .orElseThrow(() -> new BusinessException(CompanionErrorCode.COMPANION_NOT_FOUND));
        companion.reapply();
        companionRepository.update(companion);
        return apply(cmd);
    }
}
""")

biz("application.service", "CompanionQueryApplicationService", """
package com.novaplay.module.companion.application.service;

import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.companion.application.dto.CompanionDetailDTO;
import com.novaplay.module.companion.application.dto.CompanionHomepageDTO;
import com.novaplay.module.companion.application.query.CompanionDetailQuery;
import com.novaplay.module.companion.domain.enums.CompanionErrorCode;
import com.novaplay.module.companion.domain.gateway.UserGateway;
import com.novaplay.module.companion.domain.model.Companion;
import com.novaplay.module.companion.domain.model.CompanionStatistics;
import com.novaplay.module.companion.domain.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Collections;

@Service
@RequiredArgsConstructor
public class CompanionQueryApplicationService {

    private final CompanionRepository companionRepository;
    private final CompanionStatisticsRepository statisticsRepository;
    private final OnlineStatusRepository onlineStatusRepository;
    private final AcceptStatusRepository acceptStatusRepository;
    private final UserGateway userGateway;

    public CompanionDetailDTO getDetail(CompanionDetailQuery query) {
        Companion c = companionRepository.findById(query.getCompanionId())
                .orElseThrow(() -> new BusinessException(CompanionErrorCode.COMPANION_NOT_FOUND));
        CompanionDetailDTO.CompanionDetailDTOBuilder builder = CompanionDetailDTO.builder()
                .companionId(c.getId())
                .userId(c.getUserId())
                .companionNo(c.getCompanionNo().value())
                .status(c.getStatus().name())
                .intro(c.getIntro() == null ? null : c.getIntro().value())
                .avatarUrl(c.avatarUrl() == null ? null : c.avatarUrl().value())
                .coverUrl(c.coverUrl() == null ? null : c.coverUrl().value())
                .voiceUrl(c.getVoiceUrl() == null ? null : c.getVoiceUrl().value())
                .companionLevel(c.getCompanionLevel())
                .certifiedAt(c.getCertifiedAt())
                .tagNames(Collections.emptyList());
        statisticsRepository.findByCompanionId(c.getId()).ifPresent(s -> fillStats(builder, s));
        return builder.build();
    }

    public CompanionHomepageDTO getHomepage(Long companionId) {
        Companion c = companionRepository.findById(companionId)
                .orElseThrow(() -> new BusinessException(CompanionErrorCode.COMPANION_NOT_FOUND));
        String online = onlineStatusRepository.findByCompanionId(companionId)
                .map(s -> s.getStatus().name()).orElse("OFFLINE");
        String acceptMode = acceptStatusRepository.findByCompanionId(companionId)
                .map(s -> s.getAcceptMode().name()).orElse("MANUAL");
        return CompanionHomepageDTO.builder()
                .companionId(c.getId())
                .companionNo(c.getCompanionNo().value())
                .nickname(userGateway.getNickname(c.getUserId()))
                .avatarUrl(c.avatarUrl() == null ? null : c.avatarUrl().value())
                .intro(c.getIntro() == null ? null : c.getIntro().value())
                .companionLevel(c.getCompanionLevel())
                .onlineStatus(online)
                .acceptMode(acceptMode)
                .build();
    }

    private void fillStats(CompanionDetailDTO.CompanionDetailDTOBuilder builder, CompanionStatistics s) {
        builder.avgRating(s.getAvgRating() == null ? null : s.getAvgRating().doubleValue());
        builder.orderCount(s.getOrderCount());
    }
}
""")

# ========== Controllers ==========
biz("interfaces.web", "CompanionController", """
package com.novaplay.module.companion.interfaces.web;

import com.novaplay.common.pojo.Result;
import com.novaplay.module.companion.application.command.ApplyCompanionCommand;
import com.novaplay.module.companion.application.command.UpdateProfileCommand;
import com.novaplay.module.companion.application.dto.CompanionDetailDTO;
import com.novaplay.module.companion.application.dto.CompanionHomepageDTO;
import com.novaplay.module.companion.application.query.CompanionDetailQuery;
import com.novaplay.module.companion.application.service.CompanionApplicationService;
import com.novaplay.module.companion.application.service.CompanionQueryApplicationService;
import com.novaplay.module.companion.interfaces.web.request.ApplyCompanionRequest;
import com.novaplay.module.companion.interfaces.web.request.UpdateProfileRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/companions")
@RequiredArgsConstructor
public class CompanionController {

    private final CompanionApplicationService applicationService;
    private final CompanionQueryApplicationService queryApplicationService;

    @PostMapping("/apply")
    public Result<Long> apply(@RequestBody ApplyCompanionRequest request) {
        ApplyCompanionCommand cmd = new ApplyCompanionCommand();
        cmd.setUserId(request.getUserId());
        cmd.setApplyReason(request.getApplyReason());
        return Result.success(applicationService.apply(cmd));
    }

    @PostMapping("/reapply")
    public Result<Long> reapply(@RequestBody ApplyCompanionRequest request) {
        ApplyCompanionCommand cmd = new ApplyCompanionCommand();
        cmd.setUserId(request.getUserId());
        cmd.setApplyReason(request.getApplyReason());
        return Result.success(applicationService.reapply(cmd));
    }

    @DeleteMapping("/apply")
    public Result<Void> cancelApply(@RequestParam Long userId) {
        applicationService.cancelApply(userId);
        return Result.success();
    }

    @PutMapping("/{id}/profile")
    public Result<Void> updateProfile(@PathVariable("id") Long companionId,
                                      @RequestBody UpdateProfileRequest request) {
        UpdateProfileCommand cmd = new UpdateProfileCommand();
        cmd.setCompanionId(companionId);
        cmd.setIntro(request.getIntro());
        cmd.setAvatarUrl(request.getAvatarUrl());
        cmd.setCoverUrl(request.getCoverUrl());
        cmd.setVoiceUrl(request.getVoiceUrl());
        cmd.setVoiceOssId(request.getVoiceOssId());
        applicationService.updateProfile(cmd);
        return Result.success();
    }

    @GetMapping("/{id}")
    public Result<CompanionDetailDTO> detail(@PathVariable("id") Long companionId) {
        CompanionDetailQuery query = new CompanionDetailQuery();
        query.setCompanionId(companionId);
        return Result.success(queryApplicationService.getDetail(query));
    }

    @GetMapping("/{id}/homepage")
    public Result<CompanionHomepageDTO> homepage(@PathVariable("id") Long companionId) {
        return Result.success(queryApplicationService.getHomepage(companionId));
    }

    @PostMapping("/{id}/quit")
    public Result<Void> quit(@PathVariable("id") Long companionId) {
        applicationService.quit(companionId);
        return Result.success();
    }
}
""")

biz("interfaces.admin", "CompanionAdminController", """
package com.novaplay.module.companion.interfaces.admin;

import com.novaplay.common.pojo.Result;
import com.novaplay.module.companion.application.command.AuditCompanionCommand;
import com.novaplay.module.companion.application.command.BanCompanionCommand;
import com.novaplay.module.companion.application.service.CompanionApplicationService;
import com.novaplay.module.companion.interfaces.admin.request.AuditCompanionRequest;
import com.novaplay.module.companion.interfaces.admin.request.BanCompanionRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/admin/companions")
@RequiredArgsConstructor
public class CompanionAdminController {

    private final CompanionApplicationService applicationService;

    @PostMapping("/audit")
    public Result<Void> audit(@RequestBody AuditCompanionRequest request) {
        AuditCompanionCommand cmd = new AuditCompanionCommand();
        cmd.setApplyId(request.getApplyId());
        cmd.setApproved(request.isApproved());
        cmd.setRejectReason(request.getRejectReason());
        cmd.setAuditorId(request.getAuditorId());
        applicationService.audit(cmd);
        return Result.success();
    }

    @PostMapping("/{id}/ban")
    public Result<Void> ban(@PathVariable("id") Long companionId, @RequestBody BanCompanionRequest request) {
        BanCompanionCommand cmd = new BanCompanionCommand();
        cmd.setCompanionId(companionId);
        cmd.setReason(request.getReason());
        applicationService.ban(cmd);
        return Result.success();
    }

    @PostMapping("/{id}/restore")
    public Result<Void> restore(@PathVariable("id") Long companionId) {
        applicationService.restore(companionId);
        return Result.success();
    }
}
""")

biz("interfaces.web.request", "ApplyCompanionRequest", """
package com.novaplay.module.companion.interfaces.web.request;

import lombok.Data;

@Data
public class ApplyCompanionRequest {
    private Long userId;
    private String applyReason;
}
""")

biz("interfaces.web.request", "UpdateProfileRequest", """
package com.novaplay.module.companion.interfaces.web.request;

import lombok.Data;

@Data
public class UpdateProfileRequest {
    private String intro;
    private String avatarUrl;
    private String coverUrl;
    private String voiceUrl;
    private Long voiceOssId;
}
""")

biz("interfaces.admin.request", "AuditCompanionRequest", """
package com.novaplay.module.companion.interfaces.admin.request;

import lombok.Data;

@Data
public class AuditCompanionRequest {
    private Long applyId;
    private boolean approved;
    private String rejectReason;
    private Long auditorId;
}
""")

biz("interfaces.admin.request", "BanCompanionRequest", """
package com.novaplay.module.companion.interfaces.admin.request;

import lombok.Data;

@Data
public class BanCompanionRequest {
    private String reason;
}
""")

# ========== Config ==========
biz("config", "CompanionModuleConfiguration", """
package com.novaplay.module.companion.config;

import com.novaplay.common.constant.MqConstants;
import com.novaplay.framework.mq.support.QueueFactory;
import com.novaplay.module.companion.domain.repository.*;
import com.novaplay.module.companion.domain.service.CompanionDomainService;
import com.novaplay.module.companion.domain.gateway.GameCatalogGateway;
import com.novaplay.module.companion.domain.gateway.UserGateway;
import com.novaplay.module.companion.infrastructure.mq.*;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.listener.SimpleMessageListenerContainer;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;

@Configuration
@ComponentScan(basePackages = "com.novaplay.module.companion")
public class CompanionModuleConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public Clock companionClock() {
        return Clock.systemDefaultZone();
    }

    @Bean
    public CompanionDomainService companionDomainService(
            CompanionRepository companionRepository,
            CompanionApplyRepository applyRepository,
            UserGateway userGateway,
            GameCatalogGateway gameCatalogGateway) {
        return new CompanionDomainService(companionRepository, applyRepository, userGateway, gameCatalogGateway);
    }

    @Configuration
    @ConditionalOnClass(SimpleMessageListenerContainer.class)
    @ConditionalOnBean(ConnectionFactory.class)
    @ConditionalOnProperty(prefix = "spring.rabbitmq", name = "host")
    static class CompanionMqConfiguration {

        @Bean
        public Queue companionUserBannedQueue() {
            return QueueFactory.durableWithDlx(UserBannedConsumer.QUEUE);
        }

        @Bean
        public Binding companionUserBannedBinding(Queue companionUserBannedQueue) {
            TopicExchange exchange = new TopicExchange(MqConstants.DOMAIN_EVENTS_EXCHANGE, true, false);
            return BindingBuilder.bind(companionUserBannedQueue).to(exchange).with("user.banned");
        }

        @Bean
        public SimpleMessageListenerContainer companionUserBannedListener(
                ConnectionFactory connectionFactory, UserBannedConsumer consumer) {
            SimpleMessageListenerContainer container = new SimpleMessageListenerContainer(connectionFactory);
            container.setQueueNames(UserBannedConsumer.QUEUE);
            container.setMessageListener(consumer);
            return container;
        }
    }
}
""")

biz("config", "StandaloneCompanionPersistenceConfiguration", """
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
""")

w("novaplay-module-companion-biz/src/main/resources/META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports",
    "com.novaplay.module.companion.config.CompanionModuleConfiguration\n"
    "com.novaplay.module.companion.config.StandaloneCompanionPersistenceConfiguration\n")

# ========== Remaining Repository Impls (stubs) ==========
biz("infrastructure.persistence.repository", "CompanionGameRepositoryImpl", """
package com.novaplay.module.companion.infrastructure.persistence.repository;

import com.novaplay.module.companion.domain.model.CompanionGame;
import com.novaplay.module.companion.domain.repository.CompanionGameRepository;
import com.novaplay.module.companion.infrastructure.persistence.mapper.CompanionGameMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
@ConditionalOnBean(DataSource.class)
public class CompanionGameRepositoryImpl implements CompanionGameRepository {
    private final CompanionGameMapper mapper;
    @Override public Optional<CompanionGame> findById(Long id) { return Optional.empty(); }
    @Override public List<CompanionGame> findByCompanionId(Long companionId) { return List.of(); }
    @Override public Optional<CompanionGame> findByCompanionIdAndGameId(Long c, Long g) { return Optional.empty(); }
    @Override public CompanionGame save(CompanionGame game) { return game; }
    @Override public void update(CompanionGame game) { }
}
""")

biz("infrastructure.persistence.repository", "CompanionServiceRepositoryImpl", """
package com.novaplay.module.companion.infrastructure.persistence.repository;

import com.novaplay.module.companion.domain.model.CompanionService;
import com.novaplay.module.companion.domain.repository.CompanionServiceRepository;
import com.novaplay.module.companion.infrastructure.persistence.mapper.CompanionServiceMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
@ConditionalOnBean(DataSource.class)
public class CompanionServiceRepositoryImpl implements CompanionServiceRepository {
    private final CompanionServiceMapper mapper;
    @Override public Optional<CompanionService> findById(Long id) { return Optional.empty(); }
    @Override public List<CompanionService> findByCompanionId(Long companionId) { return List.of(); }
    @Override public CompanionService save(CompanionService service) { return service; }
    @Override public void update(CompanionService service) { }
}
""")

biz("infrastructure.persistence.repository", "CompanionScheduleRepositoryImpl", """
package com.novaplay.module.companion.infrastructure.persistence.repository;

import com.novaplay.module.companion.domain.model.CompanionSchedule;
import com.novaplay.module.companion.domain.repository.CompanionScheduleRepository;
import com.novaplay.module.companion.infrastructure.persistence.mapper.CompanionScheduleMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
@ConditionalOnBean(DataSource.class)
public class CompanionScheduleRepositoryImpl implements CompanionScheduleRepository {
    private final CompanionScheduleMapper mapper;
    @Override public Optional<CompanionSchedule> findById(Long id) { return Optional.empty(); }
    @Override public List<CompanionSchedule> findByCompanionId(Long companionId) { return List.of(); }
    @Override public CompanionSchedule save(CompanionSchedule schedule) { return schedule; }
    @Override public void update(CompanionSchedule schedule) { }
}
""")

biz("infrastructure.persistence.repository", "CompanionTagRepositoryImpl", """
package com.novaplay.module.companion.infrastructure.persistence.repository;

import com.novaplay.module.companion.domain.model.CompanionTag;
import com.novaplay.module.companion.domain.model.TagRelation;
import com.novaplay.module.companion.domain.repository.CompanionTagRepository;
import com.novaplay.module.companion.infrastructure.persistence.mapper.CompanionTagMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
@ConditionalOnBean(DataSource.class)
public class CompanionTagRepositoryImpl implements CompanionTagRepository {
    private final CompanionTagMapper mapper;
    @Override public Optional<CompanionTag> findById(Long id) { return Optional.empty(); }
    @Override public List<CompanionTag> findAllEnabled() { return List.of(); }
    @Override public List<TagRelation> findRelationsByTarget(String t, Long id) { return List.of(); }
    @Override public CompanionTag save(CompanionTag tag) { return tag; }
    @Override public TagRelation saveRelation(TagRelation relation) { return relation; }
    @Override public void deleteRelation(Long relationId) { }
}
""")

# Fix CompanionStatisticsRepositoryImpl - different interface
biz("infrastructure.persistence.repository", "CompanionStatisticsRepositoryImpl", """
package com.novaplay.module.companion.infrastructure.persistence.repository;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.novaplay.module.companion.domain.model.CompanionStatistics;
import com.novaplay.module.companion.domain.repository.CompanionStatisticsRepository;
import com.novaplay.module.companion.infrastructure.persistence.dataobject.CompanionStatisticsDO;
import com.novaplay.module.companion.infrastructure.persistence.mapper.CompanionStatisticsMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.math.BigDecimal;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
@ConditionalOnBean(DataSource.class)
public class CompanionStatisticsRepositoryImpl implements CompanionStatisticsRepository {

    private final CompanionStatisticsMapper mapper;

    @Override
    public Optional<CompanionStatistics> findByCompanionId(Long companionId) {
        CompanionStatisticsDO d = mapper.selectOne(Wrappers.lambdaQuery(CompanionStatisticsDO.class)
                .eq(CompanionStatisticsDO::getCompanionId, companionId).last("LIMIT 1"));
        if (d == null) return Optional.empty();
        return Optional.of(CompanionStatistics.builder()
                .id(d.getId()).companionId(d.getCompanionId())
                .avgRating(d.getAvgRating()).reviewCount(d.getReviewCount() == null ? 0 : d.getReviewCount())
                .orderCount(d.getOrderCount() == null ? 0 : d.getOrderCount())
                .completedOrderCount(d.getCompletedOrderCount() == null ? 0 : d.getCompletedOrderCount())
                .totalIncome(d.getTotalIncome() == null ? 0L : d.getTotalIncome())
                .monthIncome(d.getMonthIncome() == null ? 0L : d.getMonthIncome())
                .creditScore(d.getCreditScore() == null ? 100 : d.getCreditScore())
                .responseRate(d.getResponseRate() == null ? new BigDecimal("100.00") : d.getResponseRate())
                .avgResponseSeconds(d.getAvgResponseSeconds() == null ? 0 : d.getAvgResponseSeconds())
                .completionRate(d.getCompletionRate() == null ? new BigDecimal("100.00") : d.getCompletionRate())
                .refundRate(d.getRefundRate() == null ? BigDecimal.ZERO : d.getRefundRate())
                .growthValue(d.getGrowthValue() == null ? 0 : d.getGrowthValue())
                .companionLevel(d.getCompanionLevel() == null ? 1 : d.getCompanionLevel())
                .lastOrderAt(d.getLastOrderAt()).statsUpdatedAt(d.getStatsUpdatedAt())
                .build());
    }

    @Override
    public CompanionStatistics save(CompanionStatistics statistics) {
        CompanionStatisticsDO d = toDO(statistics);
        mapper.insert(d);
        return findByCompanionId(statistics.getCompanionId()).orElse(statistics);
    }

    @Override
    public void update(CompanionStatistics statistics) {
        CompanionStatisticsDO d = toDO(statistics);
        d.setId(statistics.getId());
        mapper.updateById(d);
    }

    private CompanionStatisticsDO toDO(CompanionStatistics s) {
        CompanionStatisticsDO d = new CompanionStatisticsDO();
        d.setCompanionId(s.getCompanionId());
        d.setAvgRating(s.getAvgRating());
        d.setReviewCount(s.getReviewCount());
        d.setOrderCount(s.getOrderCount());
        d.setCompletedOrderCount(s.getCompletedOrderCount());
        d.setTotalIncome(s.getTotalIncome());
        d.setMonthIncome(s.getMonthIncome());
        d.setCreditScore(s.getCreditScore());
        d.setResponseRate(s.getResponseRate());
        d.setAvgResponseSeconds(s.getAvgResponseSeconds());
        d.setCompletionRate(s.getCompletionRate());
        d.setRefundRate(s.getRefundRate());
        d.setGrowthValue(s.getGrowthValue());
        d.setCompanionLevel(s.getCompanionLevel());
        d.setLastOrderAt(s.getLastOrderAt());
        d.setStatsUpdatedAt(s.getStatsUpdatedAt());
        return d;
    }
}
""")

# ========== Tests ==========
test("domain.model", "CompanionTest", """
package com.novaplay.module.companion.domain.model;

import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.companion.domain.enums.CompanionErrorCode;
import com.novaplay.module.companion.domain.enums.CompanionStatus;
import com.novaplay.module.companion.domain.model.vo.AvatarUrl;
import com.novaplay.module.companion.domain.model.vo.CompanionNo;
import com.novaplay.module.companion.domain.model.vo.CoverUrl;
import com.novaplay.module.companion.domain.model.vo.Intro;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CompanionTest {

    private Companion pending() {
        return CompanionFactory.createPending(1L, CompanionNo.of("C1001"));
    }

    @Test
    @DisplayName("factory creates PENDING companion")
    void factory_defaults() {
        Companion c = pending();
        assertThat(c.getStatus()).isEqualTo(CompanionStatus.PENDING);
        assertThat(c.getCompanionLevel()).isEqualTo(1);
    }

    @Test
    @DisplayName("approve transitions PENDING to CERTIFIED")
    void approve() {
        Companion c = pending();
        c.approve(LocalDateTime.now());
        assertThat(c.getStatus()).isEqualTo(CompanionStatus.CERTIFIED);
        assertThat(c.getCertifiedAt()).isNotNull();
    }

    @Test
    @DisplayName("ban and restore lifecycle")
    void banRestore() {
        Companion c = pending();
        c.approve(LocalDateTime.now());
        c.ban("违规", LocalDateTime.now());
        assertThat(c.getStatus()).isEqualTo(CompanionStatus.BANNED);
        c.restore();
        assertThat(c.getStatus()).isEqualTo(CompanionStatus.CERTIFIED);
    }

    @Test
    @DisplayName("avatar and cover stored in extJson")
    void extJsonMedia() {
        Companion c = pending();
        c.approve(LocalDateTime.now());
        c.updateAvatar(AvatarUrl.ofNullable("https://cdn/avatar.png"));
        c.updateCover(CoverUrl.ofNullable("https://cdn/cover.png"));
        assertThat(c.avatarUrl().value()).contains("avatar.png");
        assertThat(c.coverUrl().value()).contains("cover.png");
    }

    @Test
    @DisplayName("update intro on certified companion")
    void updateIntro() {
        Companion c = pending();
        c.approve(LocalDateTime.now());
        c.updateIntro(Intro.ofNullable("专业陪玩"));
        assertThat(c.getIntro().value()).isEqualTo("专业陪玩");
    }

    @Test
    @DisplayName("quit deactivates companion")
    void quit() {
        Companion c = pending();
        c.approve(LocalDateTime.now());
        c.quit();
        assertThat(c.getStatus()).isEqualTo(CompanionStatus.DEACTIVATED);
    }

    @Test
    @DisplayName("ban on deactivated throws")
    void invalidBan() {
        Companion c = pending();
        c.quit();
        BusinessException ex = assertThrows(BusinessException.class,
                () -> c.ban("x", LocalDateTime.now()));
        assertThat(ex.getCode()).isEqualTo(CompanionErrorCode.INVALID_COMPANION_STATUS.getCode());
    }
}
""")

test("domain.model", "CompanionApplyTest", """
package com.novaplay.module.companion.domain.model;

import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.companion.domain.enums.ApplyStatus;
import com.novaplay.module.companion.domain.enums.CompanionErrorCode;
import com.novaplay.module.companion.domain.enums.MaterialBizType;
import com.novaplay.module.companion.domain.enums.MaterialType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CompanionApplyTest {

    @Test
    @DisplayName("submit creates PENDING apply")
    void submit() {
        CompanionApply apply = CompanionApply.submit(1L, "A1001", "想加入", true);
        assertThat(apply.getStatus()).isEqualTo(ApplyStatus.PENDING);
        assertThat(apply.isRealNameVerified()).isTrue();
    }

    @Test
    @DisplayName("approve links companion")
    void approve() {
        CompanionApply apply = CompanionApply.submit(1L, "A1001", null, true);
        apply.approve(99L, LocalDateTime.now());
        assertThat(apply.getStatus()).isEqualTo(ApplyStatus.APPROVED);
        assertThat(apply.getCompanionId()).isEqualTo(99L);
    }

    @Test
    @DisplayName("reject with reason")
    void reject() {
        CompanionApply apply = CompanionApply.submit(1L, "A1001", null, true);
        apply.reject("材料不全", LocalDateTime.now());
        assertThat(apply.getStatus()).isEqualTo(ApplyStatus.REJECTED);
        assertThat(apply.getRejectReason()).isEqualTo("材料不全");
    }

    @Test
    @DisplayName("add verify material")
    void materials() {
        CompanionApply apply = CompanionApply.submit(1L, "A1001", null, true);
        apply.addMaterial(VerifyMaterial.create(MaterialBizType.APPLY, 1L,
                MaterialType.AUDIO, 1L, "https://voice.mp3"));
        assertThat(apply.materials()).hasSize(1);
    }

    @Test
    @DisplayName("cancel only from PENDING")
    void cancelNotPending() {
        CompanionApply apply = CompanionApply.submit(1L, "A1001", null, true);
        apply.approve(1L, LocalDateTime.now());
        BusinessException ex = assertThrows(BusinessException.class, apply::cancel);
        assertThat(ex.getCode()).isEqualTo(CompanionErrorCode.APPLY_NOT_PENDING.getCode());
    }
}
""")

test("domain.model", "CompanionGameTest", """
package com.novaplay.module.companion.domain.model;

import com.novaplay.module.companion.domain.enums.GameBindStatus;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

class CompanionGameTest {

    @Test
    @DisplayName("bind creates PENDING game")
    void bind() {
        CompanionGame game = CompanionGame.bind(1L, 10L, "lol", "英雄联盟");
        assertThat(game.getStatus()).isEqualTo(GameBindStatus.PENDING);
        assertThat(game.getGameName()).isEqualTo("英雄联盟");
    }

    @Test
    @DisplayName("certify activates game binding")
    void certify() {
        CompanionGame game = CompanionGame.bind(1L, 10L, "lol", "英雄联盟");
        game.certify(LocalDateTime.now(), LocalDateTime.now().plusMonths(6));
        assertThat(game.isCertified()).isTrue();
    }

    @Test
    @DisplayName("bind area rank hero position")
    void bindings() {
        CompanionGame game = CompanionGame.bind(1L, 10L, "lol", "英雄联盟");
        game.bindArea(GameArea.bind(1L, 1L, 10L, 100L, "wx", "微信区"));
        game.bindRank(GameRank.bind(1L, 1L, 10L, 200L, "王者", 100));
        game.bindHero(GameHero.bind(1L, 1L, 10L, 300L, "亚索"));
        game.bindPosition(GamePosition.bind(1L, 1L, 10L, 400L, "mid", "中路"));
        assertThat(game.areas()).hasSize(1);
        assertThat(game.ranks()).hasSize(1);
        assertThat(game.heroes()).hasSize(1);
        assertThat(game.positions()).hasSize(1);
    }

    @Test
    @DisplayName("submit skill certification")
    void skill() {
        CompanionGame game = CompanionGame.bind(1L, 10L, "lol", "英雄联盟");
        CompanionSkill skill = CompanionSkill.submit(1L, 1L, 10L, new BigDecimal("65.5"), 1000);
        game.submitSkill(skill);
        assertThat(game.getSkill()).isNotNull();
        assertThat(game.getSkill().getTotalGames()).isEqualTo(1000);
    }
}
""")

test("domain.model", "CompanionServiceTest", """
package com.novaplay.module.companion.domain.model;

import com.novaplay.module.companion.domain.enums.PricingType;
import com.novaplay.module.companion.domain.enums.ServiceStatus;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

class CompanionServiceTest {

    @Test
    @DisplayName("create service in DRAFT")
    void create() {
        CompanionService service = CompanionService.create(1L, 10L, 100L, "S001", "上分陪玩");
        assertThat(service.getStatus()).isEqualTo(ServiceStatus.DRAFT);
    }

    @Test
    @DisplayName("publish and unpublish")
    void publish() {
        CompanionService service = CompanionService.create(1L, 10L, 100L, "S001", "上分陪玩");
        service.publish(LocalDateTime.now());
        assertThat(service.getStatus()).isEqualTo(ServiceStatus.ON_SHELF);
        service.unpublish(LocalDateTime.now());
        assertThat(service.getStatus()).isEqualTo(ServiceStatus.OFF_SHELF);
    }

    @Test
    @DisplayName("add price to service")
    void price() {
        CompanionService service = CompanionService.create(1L, 10L, 100L, "S001", "上分陪玩");
        service.addPrice(ServicePrice.create(1L, 1L, PricingType.PER_GAME, 5000L, "按局"));
        assertThat(service.prices()).hasSize(1);
        assertThat(service.prices().get(0).getUnitPrice()).isEqualTo(5000L);
    }
}
""")

test("domain.model", "CompanionScheduleTest", """
package com.novaplay.module.companion.domain.model;

import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.companion.domain.enums.CompanionErrorCode;
import com.novaplay.module.companion.domain.enums.ScheduleType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CompanionScheduleTest {

    @Test
    @DisplayName("create weekly schedule")
    void create() {
        CompanionSchedule schedule = CompanionSchedule.create(1L, "工作日", ScheduleType.WEEKLY,
                LocalDate.now(), null);
        assertThat(schedule.getScheduleType()).isEqualTo(ScheduleType.WEEKLY);
    }

    @Test
    @DisplayName("add non-conflicting slots")
    void addDetail() {
        CompanionSchedule schedule = CompanionSchedule.create(1L, "工作日", ScheduleType.WEEKLY,
                LocalDate.now(), null);
        schedule.addDetail(ScheduleDetail.slot(1L, 1L, 1, LocalTime.of(9, 0), LocalTime.of(12, 0)));
        schedule.addDetail(ScheduleDetail.slot(1L, 1L, 1, LocalTime.of(14, 0), LocalTime.of(18, 0)));
        assertThat(schedule.details()).hasSize(2);
    }

    @Test
    @DisplayName("conflicting slots throw")
    void conflict() {
        CompanionSchedule schedule = CompanionSchedule.create(1L, "工作日", ScheduleType.WEEKLY,
                LocalDate.now(), null);
        schedule.addDetail(ScheduleDetail.slot(1L, 1L, 1, LocalTime.of(9, 0), LocalTime.of(12, 0)));
        BusinessException ex = assertThrows(BusinessException.class, () ->
                schedule.addDetail(ScheduleDetail.slot(1L, 1L, 1, LocalTime.of(11, 0), LocalTime.of(13, 0))));
        assertThat(ex.getCode()).isEqualTo(CompanionErrorCode.SCHEDULE_CONFLICT.getCode());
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

    @Test
    @DisplayName("defaults to OFFLINE")
    void offline() {
        OnlineStatus status = OnlineStatus.offline(1L);
        assertThat(status.getStatus()).isEqualTo(OnlineStatusType.OFFLINE);
    }

    @Test
    @DisplayName("go online and heartbeat")
    void online() {
        OnlineStatus status = OnlineStatus.offline(1L);
        LocalDateTime now = LocalDateTime.now();
        status.goOnline(now, "IOS", "127.0.0.1");
        assertThat(status.getStatus()).isEqualTo(OnlineStatusType.ONLINE);
        status.heartbeat(now.plusMinutes(1));
        assertThat(status.getLastHeartbeatAt()).isAfter(now);
    }

    @Test
    @DisplayName("go busy and offline")
    void busyOffline() {
        OnlineStatus status = OnlineStatus.offline(1L);
        LocalDateTime now = LocalDateTime.now();
        status.goOnline(now, "IOS", "127.0.0.1");
        status.goBusy("IN_SERVICE", now.plusMinutes(5));
        assertThat(status.getStatus()).isEqualTo(OnlineStatusType.BUSY);
        status.goOffline(now.plusHours(1));
        assertThat(status.getStatus()).isEqualTo(OnlineStatusType.OFFLINE);
    }
}
""")

test("application.service", "CompanionApplicationServiceTest", """
package com.novaplay.module.companion.application.service;

import com.novaplay.common.event.DomainEventPublisher;
import com.novaplay.common.id.IdService;
import com.novaplay.module.companion.application.command.ApplyCompanionCommand;
import com.novaplay.module.companion.application.command.AuditCompanionCommand;
import com.novaplay.module.companion.domain.gateway.CompanionCacheGateway;
import com.novaplay.module.companion.domain.model.CompanionApply;
import com.novaplay.module.companion.domain.repository.*;
import com.novaplay.module.companion.domain.service.CompanionDomainService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CompanionApplicationServiceTest {

    @Mock private CompanionRepository companionRepository;
    @Mock private CompanionApplyRepository applyRepository;
    @Mock private OnlineStatusRepository onlineStatusRepository;
    @Mock private AcceptStatusRepository acceptStatusRepository;
    @Mock private CompanionStatisticsRepository statisticsRepository;
    @Mock private CompanionDomainService companionDomainService;
    @Mock private CompanionCacheGateway cacheGateway;
    @Mock private DomainEventPublisher eventPublisher;
    @Mock private IdService idService;
    @Mock private Clock clock;

    @InjectMocks
    private CompanionApplicationService service;

    @Test
    @DisplayName("apply submits new application")
    void apply() {
        when(clock.instant()).thenReturn(Instant.parse("2026-08-01T00:00:00Z"));
        when(clock.getZone()).thenReturn(ZoneId.of("UTC"));
        when(idService.nextIdStr()).thenReturn("12345");
        when(applyRepository.save(any())).thenAnswer(inv -> {
            CompanionApply a = inv.getArgument(0);
            return CompanionApply.builder()
                    .id(1L).userId(a.getUserId()).applyNo(a.getApplyNo())
                    .status(a.getStatus()).realNameVerified(a.isRealNameVerified())
                    .materials(a.materials()).build();
        });
        ApplyCompanionCommand cmd = new ApplyCompanionCommand();
        cmd.setUserId(100L);
        cmd.setApplyReason("想加入");
        Long applyId = service.apply(cmd);
        assertThat(applyId).isEqualTo(1L);
        verify(companionDomainService).assertCanApply(100L);
        verify(eventPublisher).publish(any());
    }
}
""")

test("application.service", "CompanionQueryApplicationServiceTest", """
package com.novaplay.module.companion.application.service;

import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.companion.application.query.CompanionDetailQuery;
import com.novaplay.module.companion.domain.enums.CompanionStatus;
import com.novaplay.module.companion.domain.gateway.UserGateway;
import com.novaplay.module.companion.domain.model.Companion;
import com.novaplay.module.companion.domain.model.vo.CompanionNo;
import com.novaplay.module.companion.domain.repository.*;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CompanionQueryApplicationServiceTest {

    @Mock private CompanionRepository companionRepository;
    @Mock private CompanionStatisticsRepository statisticsRepository;
    @Mock private OnlineStatusRepository onlineStatusRepository;
    @Mock private AcceptStatusRepository acceptStatusRepository;
    @Mock private UserGateway userGateway;

    @InjectMocks
    private CompanionQueryApplicationService service;

    @Test
    @DisplayName("getDetail returns companion info")
    void getDetail() {
        Companion c = Companion.builder().id(1L).userId(100L)
                .companionNo(CompanionNo.of("C001")).status(CompanionStatus.CERTIFIED)
                .companionLevel(1).recommended(false).build();
        when(companionRepository.findById(1L)).thenReturn(Optional.of(c));
        CompanionDetailQuery query = new CompanionDetailQuery();
        query.setCompanionId(1L);
        assertThat(service.getDetail(query).getCompanionNo()).isEqualTo("C001");
    }

    @Test
    @DisplayName("getDetail throws when not found")
    void notFound() {
        when(companionRepository.findById(99L)).thenReturn(Optional.empty());
        CompanionDetailQuery query = new CompanionDetailQuery();
        query.setCompanionId(99L);
        assertThrows(BusinessException.class, () -> service.getDetail(query));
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
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CompanionRepositoryImplTest {

    @Mock private CompanionCompanionMapper mapper;
    @InjectMocks private CompanionRepositoryImpl repository;

    private CompanionCompanionDO fullRow() {
        CompanionCompanionDO d = new CompanionCompanionDO();
        d.setId(1L);
        d.setUserId(100L);
        d.setCompanionNo("C001");
        d.setStatus("CERTIFIED");
        d.setCompanionLevel(1);
        d.setIsRecommended(false);
        d.setExtJson("{\\"avatarUrl\\":\\"https://cdn/a.png\\"}");
        return d;
    }

    @Test
    @DisplayName("findById maps domain aggregate")
    void findById() {
        when(mapper.selectById(1L)).thenReturn(fullRow());
        Optional<Companion> found = repository.findById(1L);
        assertThat(found).isPresent();
        assertThat(found.get().getStatus()).isEqualTo(CompanionStatus.CERTIFIED);
        assertThat(found.get().avatarUrl().value()).contains("a.png");
    }

    @Test
    @DisplayName("update projects aggregate to DO")
    void update() {
        Companion c = CompanionFactory.createPending(100L, CompanionNo.of("C001"));
        c.approve(java.time.LocalDateTime.now());
        Companion built = Companion.builder().id(1L).userId(c.getUserId())
                .companionNo(c.getCompanionNo()).status(c.getStatus())
                .companionLevel(1).recommended(false).certifiedAt(c.getCertifiedAt()).build();
        repository.update(built);
        ArgumentCaptor<CompanionCompanionDO> captor = ArgumentCaptor.forClass(CompanionCompanionDO.class);
        verify(mapper).updateById(captor.capture());
        assertThat(captor.getValue().getStatus()).isEqualTo("CERTIFIED");
    }
}
""")

test("infrastructure.mq", "CompanionEventRelayTest", """
package com.novaplay.module.companion.infrastructure.mq;

import com.novaplay.common.mq.MqPublisher;
import com.novaplay.module.companion.api.event.CompanionEventTopics;
import com.novaplay.module.companion.domain.event.CompanionApprovedEvent;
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

    @Test
    @DisplayName("relays CompanionApprovedEvent to MQ")
    void relayApproved() {
        when(mqPublisherProvider.getIfAvailable()).thenReturn(mqPublisher);
        relay.on(new CompanionApprovedEvent(1L, 100L));
        verify(mqPublisher).publishDomainEvent(eq(CompanionEventTopics.CERTIFIED), org.mockito.ArgumentMatchers.any());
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

    @Test
    @DisplayName("evictProfile clears profile cache")
    void evictProfile() {
        gateway.evictProfile(1L);
        verify(cacheService).delete(CompanionCacheKeys.profile(1L));
    }

    @Test
    @DisplayName("evictGame clears game cache")
    void evictGame() {
        gateway.evictGame(1L);
        verify(cacheService).delete(CompanionCacheKeys.game(1L));
    }

    @Test
    @DisplayName("evictTagDict clears tag dictionary")
    void evictTagDict() {
        gateway.evictTagDict();
        verify(cacheService).delete(CompanionCacheKeys.TAG_DICT);
    }
}
""")

test("interfaces.web", "CompanionControllerTest", """
package com.novaplay.module.companion.interfaces.web;

import com.novaplay.module.companion.application.dto.CompanionDetailDTO;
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

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(
                new CompanionController(applicationService, queryApplicationService)).build();
    }

    @Test
    @DisplayName("GET /api/v1/companions/{id} returns detail")
    void detail() throws Exception {
        when(queryApplicationService.getDetail(any()))
                .thenReturn(CompanionDetailDTO.builder().companionId(1L).companionNo("C001").build());
        mockMvc.perform(get("/api/v1/companions/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.companionNo").value("C001"));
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

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new CompanionAdminController(applicationService)).build();
    }

    @Test
    @DisplayName("POST /api/v1/admin/companions/audit")
    void audit() throws Exception {
        mockMvc.perform(post("/api/v1/admin/companions/audit")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\\"applyId\\":1,\\"approved\\":true}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0));
    }
}
""")

print(f"Generated {len(FILES)} files in memory - writing...")

for rel, content in FILES:
    p = ROOT / rel
    p.parent.mkdir(parents=True, exist_ok=True)
    p.write_text(content, encoding="utf-8")

print(f"Wrote {len(FILES)} domain model files")
