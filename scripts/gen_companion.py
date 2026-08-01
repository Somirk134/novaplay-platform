#!/usr/bin/env python3
"""Generate all Companion Phase 06 Java source files."""
from __future__ import annotations

import textwrap
from pathlib import Path

ROOT = Path(r"E:\code\NovaPlay\novaplay-services\novaplay-modules\novaplay-module-companion")


def w(rel: str, content: str) -> None:
    p = ROOT / rel
    p.parent.mkdir(parents=True, exist_ok=True)
    p.write_text(textwrap.dedent(content).lstrip("\n"), encoding="utf-8")


def biz(pkg: str, name: str, content: str) -> None:
    w(f"novaplay-module-companion-biz/src/main/java/com/novaplay/module/companion/{pkg.replace('.', '/')}/{name}.java", content)


def api(pkg: str, name: str, content: str) -> None:
    w(f"novaplay-module-companion-api/src/main/java/com/novaplay/module/companion/{pkg.replace('.', '/')}/{name}.java", content)


def test(pkg: str, name: str, content: str) -> None:
    w(f"novaplay-module-companion-biz/src/test/java/com/novaplay/module/companion/{pkg.replace('.', '/')}/{name}.java", content)


# ========== API interfaces ==========
api("api", "CompanionApi", """
package com.novaplay.module.companion.api;

import com.novaplay.module.companion.api.dto.CompanionDTO;
import java.util.Optional;

public interface CompanionApi {
    Optional<CompanionDTO> getCompanion(Long companionId);
    Optional<CompanionDTO> getCompanionByUserId(Long userId);
    boolean isCertified(Long companionId);
}
""")

api("api", "CompanionQueryApi", """
package com.novaplay.module.companion.api;

import com.novaplay.module.companion.api.dto.CompanionBriefDTO;
import java.util.List;

public interface CompanionQueryApi {
    List<CompanionBriefDTO> listCertifiedCompanions(int limit);
    CompanionBriefDTO getBrief(Long companionId);
}
""")

api("api", "CompanionProfileApi", """
package com.novaplay.module.companion.api;

import com.novaplay.module.companion.api.dto.CompanionProfileDTO;
import java.util.Optional;

public interface CompanionProfileApi {
    Optional<CompanionProfileDTO> getProfile(Long companionId);
}
""")

api("api", "CompanionScheduleApi", """
package com.novaplay.module.companion.api;

import com.novaplay.module.companion.api.dto.ScheduleDTO;
import java.util.List;

public interface CompanionScheduleApi {
    List<ScheduleDTO> listSchedules(Long companionId);
}
""")

api("api", "CompanionPriceApi", """
package com.novaplay.module.companion.api;

import com.novaplay.module.companion.api.dto.ServicePriceDTO;
import java.util.List;

public interface CompanionPriceApi {
    List<ServicePriceDTO> listPrices(Long serviceId);
}
""")

# ========== Enums ==========
biz("domain.enums", "CompanionStatus", """
package com.novaplay.module.companion.domain.enums;

public enum CompanionStatus {
    PENDING, CERTIFIED, BANNED, DEACTIVATED
}
""")

biz("domain.enums", "ApplyStatus", """
package com.novaplay.module.companion.domain.enums;

public enum ApplyStatus {
    PENDING, APPROVED, REJECTED, CANCELLED
}
""")

biz("domain.enums", "GameBindStatus", """
package com.novaplay.module.companion.domain.enums;

public enum GameBindStatus {
    PENDING, CERTIFIED, DISABLED, EXPIRED
}
""")

biz("domain.enums", "ServiceStatus", """
package com.novaplay.module.companion.domain.enums;

public enum ServiceStatus {
    DRAFT, AUDITING, ON_SHELF, OFF_SHELF, REJECTED
}
""")

biz("domain.enums", "ScheduleStatus", """
package com.novaplay.module.companion.domain.enums;

public enum ScheduleStatus {
    ENABLED, DISABLED
}
""")

biz("domain.enums", "ScheduleType", """
package com.novaplay.module.companion.domain.enums;

public enum ScheduleType {
    WEEKLY, CUSTOM
}
""")

biz("domain.enums", "OnlineStatusType", """
package com.novaplay.module.companion.domain.enums;

public enum OnlineStatusType {
    ONLINE, BUSY, OFFLINE
}
""")

biz("domain.enums", "AcceptMode", """
package com.novaplay.module.companion.domain.enums;

public enum AcceptMode {
    MANUAL, AUTO, REST
}
""")

biz("domain.enums", "AcceptStatusType", """
package com.novaplay.module.companion.domain.enums;

public enum AcceptStatusType {
    OPEN, PAUSED, CLOSED
}
""")

biz("domain.enums", "PricingType", """
package com.novaplay.module.companion.domain.enums;

public enum PricingType {
    PER_GAME, PER_HOUR, PACKAGE, PERIOD
}
""")

biz("domain.enums", "TagType", """
package com.novaplay.module.companion.domain.enums;

public enum TagType {
    SYSTEM, CUSTOM
}
""")

biz("domain.enums", "TagTargetType", """
package com.novaplay.module.companion.domain.enums;

public enum TagTargetType {
    COMPANION, SERVICE
}
""")

biz("domain.enums", "MaterialBizType", """
package com.novaplay.module.companion.domain.enums;

public enum MaterialBizType {
    APPLY, SKILL
}
""")

biz("domain.enums", "MaterialType", """
package com.novaplay.module.companion.domain.enums;

public enum MaterialType {
    SCREENSHOT, VIDEO, AUDIO, ID_CARD, OTHER
}
""")

biz("domain.enums", "MaterialAuditStatus", """
package com.novaplay.module.companion.domain.enums;

public enum MaterialAuditStatus {
    PENDING, APPROVED, REJECTED
}
""")

biz("domain.enums", "SkillStatus", """
package com.novaplay.module.companion.domain.enums;

public enum SkillStatus {
    PENDING, APPROVED, REJECTED, EXPIRED
}
""")

biz("domain.enums", "TagStatus", """
package com.novaplay.module.companion.domain.enums;

public enum TagStatus {
    ENABLED, DISABLED
}
""")

biz("domain.enums", "PriceStatus", """
package com.novaplay.module.companion.domain.enums;

public enum PriceStatus {
    ENABLED, DISABLED
}
""")

biz("domain.enums", "CompanionErrorCode", """
package com.novaplay.module.companion.domain.enums;

import com.novaplay.common.enums.ErrorCode;

public enum CompanionErrorCode implements ErrorCode {
    COMPANION_NOT_FOUND(100401, "陪玩师不存在"),
    COMPANION_ALREADY_EXISTS(100402, "用户已是陪玩师"),
    INVALID_COMPANION_STATUS(100403, "陪玩师状态不允许该操作"),
    APPLY_NOT_FOUND(100404, "申请不存在"),
    APPLY_NOT_PENDING(100405, "申请不在待审核状态"),
    APPLY_ALREADY_EXISTS(100406, "已有进行中的申请"),
    GAME_BIND_NOT_FOUND(100407, "游戏绑定不存在"),
    GAME_NOT_ENABLED(100408, "游戏未启用"),
    SERVICE_NOT_FOUND(100409, "服务不存在"),
    INVALID_SERVICE_STATUS(100410, "服务状态不允许该操作"),
    SCHEDULE_NOT_FOUND(100411, "排班不存在"),
    SCHEDULE_CONFLICT(100412, "排班时段冲突"),
    ONLINE_STATUS_NOT_FOUND(100413, "在线状态不存在"),
    ACCEPT_STATUS_NOT_FOUND(100414, "接单状态不存在"),
    TAG_NOT_FOUND(100415, "标签不存在"),
    USER_NOT_REAL_NAMED(100416, "用户未完成实名认证"),
    USER_NOT_ACTIVE(100417, "用户状态异常"),
    PRICE_NOT_FOUND(100418, "价格不存在"),
    SKILL_NOT_FOUND(100419, "技能认证不存在"),
    INVALID_SKILL_STATUS(100420, "技能认证状态不允许该操作");

    private final int code;
    private final String message;

    CompanionErrorCode(int code, String message) {
        this.code = code;
        this.message = message;
    }

    @Override
    public int getCode() {
        return code;
    }

    @Override
    public String getMessage() {
        return message;
    }
}
""")

print("Phase 1 done: API + enums")
