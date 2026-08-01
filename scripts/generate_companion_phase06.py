#!/usr/bin/env python3
"""Generate NovaPlay Companion Domain Phase 06 source files."""
from __future__ import annotations

import os
from pathlib import Path

ROOT = Path(r"E:\code\NovaPlay\novaplay-services\novaplay-modules\novaplay-module-companion")
API = ROOT / "novaplay-module-companion-api" / "src" / "main" / "java" / "com" / "novaplay" / "module" / "companion"
BIZ = ROOT / "novaplay-module-companion-biz" / "src" / "main" / "java" / "com" / "novaplay" / "module" / "companion"
TEST = ROOT / "novaplay-module-companion-biz" / "src" / "test" / "java" / "com" / "novaplay" / "module" / "companion"
RES = ROOT / "novaplay-module-companion-biz" / "src" / "main" / "resources"


def write(path: Path, content: str) -> None:
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(content.lstrip("\n"), encoding="utf-8")


def pkg_api(sub: str) -> str:
    return f"com.novaplay.module.companion.{sub}"


def pkg_biz(sub: str) -> str:
    return f"com.novaplay.module.companion.{sub}"


FILES: dict[str, str] = {}

# ---------------------------------------------------------------------------
# API module
# ---------------------------------------------------------------------------
FILES[str(API / "api" / "event" / "CompanionEventTopics.java")] = '''
package com.novaplay.module.companion.api.event;

public final class CompanionEventTopics {
    private CompanionEventTopics() {}

    public static final String APPLY_SUBMITTED = "companion.apply.submitted";
    public static final String CERTIFIED = "companion.certified";
    public static final String REJECTED = "companion.rejected";
    public static final String BANNED = "companion.banned";
    public static final String RESTORED = "companion.restored";
    public static final String QUIT = "companion.quit";
    public static final String GAME_CERTIFIED = "companion.game.certified";
    public static final String SKILL_SUBMITTED = "companion.skill.submitted";
    public static final String SKILL_CERTIFIED = "companion.skill.certified";
    public static final String MATERIAL_UPLOADED = "companion.material.uploaded";
    public static final String SERVICE_PUBLISHED = "companion.service.published";
    public static final String SERVICE_UNPUBLISHED = "companion.service.unpublished";
    public static final String SERVICE_CHANGED = "companion.service.changed";
    public static final String PRICE_CHANGED = "companion.price.changed";
    public static final String GAME_CHANGED = "companion.game.changed";
    public static final String SKILL_CHANGED = "companion.skill.changed";
    public static final String ONLINE_CHANGED = "companion.online.changed";
    public static final String ACCEPT_CHANGED = "companion.accept.changed";
    public static final String SCHEDULE_CHANGED = "companion.schedule.changed";
}
'''

FILES[str(API / "api" / "dto" / "CompanionDTO.java")] = '''
package com.novaplay.module.companion.api.dto;

import lombok.Data;
import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

@Data
public class CompanionDTO implements Serializable {
    @Serial private static final long serialVersionUID = 1L;
    private Long companionId;
    private Long userId;
    private String companionNo;
    private String status;
    private String intro;
    private String avatarUrl;
    private String coverUrl;
    private Integer companionLevel;
    private LocalDateTime certifiedAt;
}
'''

FILES[str(API / "api" / "dto" / "CompanionBriefDTO.java")] = '''
package com.novaplay.module.companion.api.dto;

import lombok.Data;
import java.io.Serial;
import java.io.Serializable;

@Data
public class CompanionBriefDTO implements Serializable {
    @Serial private static final long serialVersionUID = 1L;
    private Long companionId;
    private String companionNo;
    private String nickname;
    private String avatarUrl;
    private String status;
    private Integer companionLevel;
    private Double avgRating;
    private Integer orderCount;
}
'''

FILES[str(API / "api" / "dto" / "CompanionProfileDTO.java")] = '''
package com.novaplay.module.companion.api.dto;

import lombok.Data;
import java.io.Serial;
import java.io.Serializable;
import java.util.List;

@Data
public class CompanionProfileDTO implements Serializable {
    @Serial private static final long serialVersionUID = 1L;
    private Long companionId;
    private Long userId;
    private String companionNo;
    private String status;
    private String intro;
    private String avatarUrl;
    private String coverUrl;
    private String voiceUrl;
    private Integer companionLevel;
    private List<String> tagNames;
    private Double avgRating;
    private Integer orderCount;
}
'''

FILES[str(API / "api" / "dto" / "ServiceDTO.java")] = '''
package com.novaplay.module.companion.api.dto;

import lombok.Data;
import java.io.Serial;
import java.io.Serializable;
import java.util.List;

@Data
public class ServiceDTO implements Serializable {
    @Serial private static final long serialVersionUID = 1L;
    private Long serviceId;
    private Long companionId;
    private Long gameId;
    private String serviceNo;
    private String serviceTitle;
    private String status;
    private List<ServicePriceDTO> prices;
}
'''

FILES[str(API / "api" / "dto" / "ServicePriceDTO.java")] = '''
package com.novaplay.module.companion.api.dto;

import lombok.Data;
import java.io.Serial;
import java.io.Serializable;

@Data
public class ServicePriceDTO implements Serializable {
    @Serial private static final long serialVersionUID = 1L;
    private Long priceId;
    private String pricingType;
    private String pricingLabel;
    private Long unitPrice;
    private boolean defaultPrice;
}
'''

FILES[str(API / "api" / "dto" / "ScheduleDTO.java")] = '''
package com.novaplay.module.companion.api.dto;

import lombok.Data;
import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDate;
import java.util.List;

@Data
public class ScheduleDTO implements Serializable {
    @Serial private static final long serialVersionUID = 1L;
    private Long scheduleId;
    private Long companionId;
    private String scheduleName;
    private String scheduleType;
    private LocalDate effectiveFrom;
    private LocalDate effectiveTo;
    private String status;
    private List<ScheduleSlotDTO> slots;
}
'''

FILES[str(API / "api" / "dto" / "ScheduleSlotDTO.java")] = '''
package com.novaplay.module.companion.api.dto;

import lombok.Data;
import java.io.Serial;
import java.io.Serializable;
import java.time.LocalTime;

@Data
public class ScheduleSlotDTO implements Serializable {
    @Serial private static final long serialVersionUID = 1L;
    private Integer dayOfWeek;
    private LocalTime startTime;
    private LocalTime endTime;
    private boolean available;
}
'''

FILES[str(API / "api" / "CompanionApi.java")] = '''
package com.novaplay.module.companion.api;

import com.novaplay.module.companion.api.dto.CompanionDTO;
import java.util.Optional;

public interface CompanionApi {
    Optional<CompanionDTO> getCompanion(Long companionId);
    Optional<CompanionDTO> getCompanionByUserId(Long userId);
    boolean isCertified(Long companionId);
}
'''

FILES[str(API / "api" / "CompanionQueryApi.java")] = '''
package com.novaplay.module.companion.api;

import com.novaplay.module.companion.api.dto.CompanionBriefDTO;
import java.util.List;

public interface CompanionQueryApi {
    List<CompanionBriefDTO> listCertifiedCompanions(int limit);
    CompanionBriefDTO getBrief(Long companionId);
}
'''

FILES[str(API / "api" / "CompanionProfileApi.java")] = '''
package com.novaplay.module.companion.api;

import com.novaplay.module.companion.api.dto.CompanionProfileDTO;
import java.util.Optional;

public interface CompanionProfileApi {
    Optional<CompanionProfileDTO> getProfile(Long companionId);
}
'''

FILES[str(API / "api" / "CompanionScheduleApi.java")] = '''
package com.novaplay.module.companion.api;

import com.novaplay.module.companion.api.dto.ScheduleDTO;
import java.util.List;

public interface CompanionScheduleApi {
    List<ScheduleDTO> listSchedules(Long companionId);
}
'''

FILES[str(API / "api" / "CompanionPriceApi.java")] = '''
package com.novaplay.module.companion.api;

import com.novaplay.module.companion.api.dto.ServicePriceDTO;
import java.util.List;

public interface CompanionPriceApi {
    List<ServicePriceDTO> listPrices(Long serviceId);
}
'''

# Continue in part 2 - domain layer will be added via exec from separate chunks
print("Part 1: API module files defined")
