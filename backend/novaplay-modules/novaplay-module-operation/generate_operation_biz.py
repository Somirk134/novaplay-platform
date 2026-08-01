#!/usr/bin/env python3
"""Generate novaplay-module-operation-biz implementation files."""
from __future__ import annotations

from pathlib import Path
import textwrap

BASE_DIR = Path(__file__).parent / "novaplay-module-operation-biz"
MAIN = BASE_DIR / "src" / "main" / "java" / "com" / "novaplay" / "module" / "operation"
TEST = BASE_DIR / "src" / "test" / "java" / "com" / "novaplay" / "module" / "operation"
POM = BASE_DIR / "pom.xml"

main_files: dict[str, str] = {}
test_files: dict[str, str] = {}

P = '@Profile("!standalone")'
PS = '@Profile("standalone")'


def J(s: str) -> str:
    return s.replace("{P}", P).replace("{PS}", PS)


def add_main(rel: str, content: str) -> None:
    main_files[rel] = textwrap.dedent(content).strip() + "\n"


def add_test(rel: str, content: str) -> None:
    test_files[rel] = textwrap.dedent(content).strip() + "\n"


def domain_event(name: str, fields: list[tuple[str, str]], agg_type: str, agg_field: str) -> None:
    ctor = ", ".join(f"{t} {n}" for t, n in fields)
    fl = "\n".join(f"    private final {t} {n};" for t, n in fields)
    asg = "\n".join(f"        this.{n} = {n};" for _, n in fields)
    add_main(f"domain/event/{name}.java", f"""
package com.novaplay.module.operation.domain.event;

import com.novaplay.common.event.AbstractDomainEvent;
import lombok.Getter;

@Getter
public class {name} extends AbstractDomainEvent {{
{fl}

    public {name}({ctor}) {{
{asg}
    }}

    @Override public String getAggregateId() {{ return String.valueOf({agg_field}); }}
    @Override public String getAggregateType() {{ return "{agg_type}"; }}
}}
""")


# ==================== ENUMS ====================
add_main("domain/enums/OutboxStatus.java", """
package com.novaplay.module.operation.domain.enums;

public enum OutboxStatus {
    PENDING, SENT, FAILED
}
""")

add_main("domain/enums/BannerStatus.java", """
package com.novaplay.module.operation.domain.enums;

public enum BannerStatus {
    ONLINE, OFFLINE;

    public static BannerStatus from(String value) {
        return value == null ? OFFLINE : BannerStatus.valueOf(value);
    }
}
""")

add_main("domain/enums/AnnouncementStatus.java", """
package com.novaplay.module.operation.domain.enums;

public enum AnnouncementStatus {
    DRAFT, PUBLISHED, WITHDRAWN;

    public static AnnouncementStatus from(String value) {
        return value == null ? DRAFT : AnnouncementStatus.valueOf(value);
    }
}
""")

add_main("domain/enums/CampaignStatus.java", """
package com.novaplay.module.operation.domain.enums;

public enum CampaignStatus {
    DRAFT, ONLINE, OFFLINE, CANCELLED;

    public static CampaignStatus from(String value) {
        return value == null ? DRAFT : CampaignStatus.valueOf(value);
    }
}
""")

add_main("domain/enums/CampaignType.java", """
package com.novaplay.module.operation.domain.enums;

public enum CampaignType {
    CUSTOM, ORDER, PAYMENT, SIGN_IN;

    public static CampaignType from(String value) {
        return value == null ? CUSTOM : CampaignType.valueOf(value);
    }
}
""")

add_main("domain/enums/RecommendSlotStatus.java", """
package com.novaplay.module.operation.domain.enums;

public enum RecommendSlotStatus {
    ENABLED, DISABLED
}
""")

add_main("domain/enums/HomeConfigStatus.java", """
package com.novaplay.module.operation.domain.enums;

public enum HomeConfigStatus {
    DRAFT, PUBLISHED
}
""")

add_main("domain/enums/SensitiveWordStatus.java", """
package com.novaplay.module.operation.domain.enums;

public enum SensitiveWordStatus {
    ENABLED, DISABLED
}
""")

add_main("domain/enums/AppVersionStatus.java", """
package com.novaplay.module.operation.domain.enums;

public enum AppVersionStatus {
    DRAFT, GRAY, RELEASED, DEPRECATED
}
""")

add_main("domain/enums/OperationErrorCode.java", """
package com.novaplay.module.operation.domain.enums;

import com.novaplay.common.enums.ErrorCode;

public enum OperationErrorCode implements ErrorCode {
    BANNER_NOT_FOUND(101301, "Banner不存在"),
    INVALID_BANNER_STATUS(101302, "Banner状态不允许该操作"),
    ANNOUNCEMENT_NOT_FOUND(101303, "公告不存在"),
    INVALID_ANNOUNCEMENT_STATUS(101304, "公告状态不允许该操作"),
    PIN_LIMIT_EXCEEDED(101305, "置顶公告数量超限"),
    CAMPAIGN_NOT_FOUND(101306, "活动不存在"),
    DUPLICATE_CAMPAIGN_CODE(101307, "活动编码已存在"),
    INVALID_CAMPAIGN_STATUS(101308, "活动状态不允许该操作"),
    CAMPAIGN_TIME_INVALID(101309, "活动时间不合法"),
    RECOMMEND_SLOT_NOT_FOUND(101310, "推荐位不存在"),
    DUPLICATE_RECOMMEND_ITEM(101311, "推荐内容已存在"),
    HOME_CONFIG_NOT_FOUND(101312, "首页配置不存在"),
    STARTUP_PAGE_NOT_FOUND(101313, "启动页不存在"),
    APP_VERSION_NOT_FOUND(101314, "App版本不存在"),
    DUPLICATE_APP_VERSION(101315, "App版本已存在"),
    SENSITIVE_WORD_NOT_FOUND(101316, "敏感词不存在"),
    DUPLICATE_SENSITIVE_WORD(101317, "敏感词已存在"),
    PERMISSION_DENIED(101318, "无权操作"),
    INVALID_LINK_TARGET(101319, "跳转目标不合法"),
    PRIZE_NOT_FOUND(101320, "奖品不存在"),
    PRIZE_STOCK_INSUFFICIENT(101321, "奖品库存不足");

    private final int code;
    private final String message;

    OperationErrorCode(int code, String message) {
        this.code = code;
        this.message = message;
    }

    @Override public int getCode() { return code; }
    @Override public String getMessage() { return message; }
}
""")

# ==================== VALUE OBJECTS ====================
add_main("domain/model/vo/LinkTarget.java", """
package com.novaplay.module.operation.domain.model.vo;

import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.operation.domain.enums.OperationErrorCode;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class LinkTarget {
    private final String linkType;
    private final String linkValue;

    public static LinkTarget of(String linkType, String linkValue) {
        String type = linkType == null || linkType.isBlank() ? "NONE" : linkType;
        if (!"NONE".equals(type) && (linkValue == null || linkValue.isBlank())) {
            throw new BusinessException(OperationErrorCode.INVALID_LINK_TARGET);
        }
        return LinkTarget.builder().linkType(type).linkValue(linkValue).build();
    }
}
""")

add_main("domain/model/vo/TimeWindow.java", """
package com.novaplay.module.operation.domain.model.vo;

import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.operation.domain.enums.OperationErrorCode;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import java.time.LocalDateTime;

@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class TimeWindow {
    private final LocalDateTime startAt;
    private final LocalDateTime endAt;

    public static TimeWindow of(LocalDateTime startAt, LocalDateTime endAt) {
        if (startAt == null || endAt == null || !startAt.isBefore(endAt)) {
            throw new BusinessException(OperationErrorCode.CAMPAIGN_TIME_INVALID);
        }
        return TimeWindow.builder().startAt(startAt).endAt(endAt).build();
    }

    public boolean contains(LocalDateTime now) {
        return !now.isBefore(startAt) && !now.isAfter(endAt);
    }
}
""")

add_main("domain/model/vo/SortOrder.java", """
package com.novaplay.module.operation.domain.model.vo;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class SortOrder {
    private final int value;

    public static SortOrder of(Integer value) {
        return SortOrder.builder().value(value == null ? 0 : value).build();
    }
}
""")

add_main("domain/model/vo/TargetRef.java", """
package com.novaplay.module.operation.domain.model.vo;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class TargetRef {
    private final String targetType;
    private final Long targetId;
}
""")

# ==================== BANNER AGGREGATE ====================
add_main("domain/model/Banner.java", """
package com.novaplay.module.operation.domain.model;

import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.operation.domain.enums.BannerStatus;
import com.novaplay.module.operation.domain.enums.OperationErrorCode;
import com.novaplay.module.operation.domain.model.vo.LinkTarget;
import com.novaplay.module.operation.domain.model.vo.SortOrder;
import com.novaplay.module.operation.domain.model.vo.TimeWindow;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import java.time.LocalDateTime;

@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class Banner {
    private Long id;
    private String slotCode;
    private String title;
    private String imageUrl;
    private LinkTarget linkTarget;
    private SortOrder sortOrder;
    private TimeWindow timeWindow;
    private BannerStatus status;
    private String extJson;
    private boolean deleted;

    public static Banner create(String slotCode, String title, String imageUrl,
                                LinkTarget linkTarget, TimeWindow timeWindow, SortOrder sortOrder) {
        return Banner.builder()
                .slotCode(slotCode)
                .title(title)
                .imageUrl(imageUrl)
                .linkTarget(linkTarget)
                .timeWindow(timeWindow)
                .sortOrder(sortOrder)
                .status(BannerStatus.OFFLINE)
                .deleted(false)
                .build();
    }

    public void update(String title, String imageUrl, LinkTarget linkTarget,
                       TimeWindow timeWindow, SortOrder sortOrder) {
        if (title != null) this.title = title;
        if (imageUrl != null) this.imageUrl = imageUrl;
        if (linkTarget != null) this.linkTarget = linkTarget;
        if (timeWindow != null) this.timeWindow = timeWindow;
        if (sortOrder != null) this.sortOrder = sortOrder;
    }

    public void publish() {
        if (status == BannerStatus.ONLINE) {
            throw new BusinessException(OperationErrorCode.INVALID_BANNER_STATUS);
        }
        status = BannerStatus.ONLINE;
    }

    public void unpublish() {
        if (status == BannerStatus.OFFLINE) {
            throw new BusinessException(OperationErrorCode.INVALID_BANNER_STATUS);
        }
        status = BannerStatus.OFFLINE;
    }

    public void markDeleted() {
        deleted = true;
        status = BannerStatus.OFFLINE;
    }

    public boolean isActive(LocalDateTime now) {
        return status == BannerStatus.ONLINE && timeWindow != null && timeWindow.contains(now);
    }
}
""")

add_main("domain/model/BannerFactory.java", """
package com.novaplay.module.operation.domain.model;

import com.novaplay.module.operation.domain.model.vo.LinkTarget;
import com.novaplay.module.operation.domain.model.vo.SortOrder;
import com.novaplay.module.operation.domain.model.vo.TimeWindow;
import java.time.LocalDateTime;

public final class BannerFactory {
    private BannerFactory() {}

    public static Banner create(String slotCode, String title, String imageUrl,
                                String linkType, String linkValue,
                                LocalDateTime startAt, LocalDateTime endAt, Integer sortOrder) {
        return Banner.create(slotCode, title, imageUrl,
                LinkTarget.of(linkType, linkValue),
                TimeWindow.of(startAt, endAt),
                SortOrder.of(sortOrder));
    }
}
""")

add_main("domain/service/BannerSpecification.java", """
package com.novaplay.module.operation.domain.service;

import com.novaplay.module.operation.domain.enums.BannerStatus;
import com.novaplay.module.operation.domain.model.Banner;
import java.time.LocalDateTime;

public final class BannerSpecification {
    private BannerSpecification() {}

    public static boolean isActive(Banner banner, LocalDateTime now) {
        return banner != null && !banner.isDeleted()
                && banner.getStatus() == BannerStatus.ONLINE
                && banner.getTimeWindow() != null
                && banner.getTimeWindow().contains(now);
    }
}
""")

# ==================== ANNOUNCEMENT ====================
add_main("domain/model/Announcement.java", """
package com.novaplay.module.operation.domain.model;

import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.operation.domain.enums.AnnouncementStatus;
import com.novaplay.module.operation.domain.enums.OperationErrorCode;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import java.time.LocalDateTime;

@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class Announcement {
    private Long id;
    private String title;
    private String content;
    private String category;
    private AnnouncementStatus status;
    private boolean pinned;
    private int pinOrder;
    private LocalDateTime publishedAt;
    private LocalDateTime withdrawnAt;
    private long readCount;
    private String coverUrl;
    private String extJson;
    private boolean deleted;

    public static Announcement draft(String title, String content, String category, String coverUrl) {
        return Announcement.builder()
                .title(title).content(content).category(category == null ? "SYSTEM" : category)
                .status(AnnouncementStatus.DRAFT).pinned(false).pinOrder(0).readCount(0L)
                .coverUrl(coverUrl).deleted(false).build();
    }

    public void publish(LocalDateTime now) {
        if (status == AnnouncementStatus.PUBLISHED) {
            throw new BusinessException(OperationErrorCode.INVALID_ANNOUNCEMENT_STATUS);
        }
        status = AnnouncementStatus.PUBLISHED;
        publishedAt = now;
        withdrawnAt = null;
    }

    public void withdraw(LocalDateTime now) {
        if (status != AnnouncementStatus.PUBLISHED) {
            throw new BusinessException(OperationErrorCode.INVALID_ANNOUNCEMENT_STATUS);
        }
        status = AnnouncementStatus.WITHDRAWN;
        withdrawnAt = now;
        pinned = false;
    }

    public void pin(boolean pinned, int pinOrder) {
        this.pinned = pinned;
        this.pinOrder = pinned ? pinOrder : 0;
    }

    public void recordRead() {
        readCount++;
    }

    public void markDeleted() {
        deleted = true;
    }
}
""")

add_main("domain/model/AnnouncementFactory.java", """
package com.novaplay.module.operation.domain.model;

public final class AnnouncementFactory {
    private AnnouncementFactory() {}

    public static Announcement createDraft(String title, String content, String category, String coverUrl) {
        return Announcement.draft(title, content, category, coverUrl);
    }
}
""")

add_main("domain/service/AnnouncementSpecification.java", """
package com.novaplay.module.operation.domain.service;

import com.novaplay.module.operation.domain.enums.AnnouncementStatus;
import com.novaplay.module.operation.domain.model.Announcement;

public final class AnnouncementSpecification {
    private AnnouncementSpecification() {}

    public static boolean isVisible(Announcement announcement) {
        return announcement != null && !announcement.isDeleted()
                && announcement.getStatus() == AnnouncementStatus.PUBLISHED;
    }
}
""")

# ==================== CAMPAIGN + ENTITIES ====================
add_main("domain/model/CampaignRule.java", """
package com.novaplay.module.operation.domain.model;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class CampaignRule {
    private Long id;
    private Long campaignId;
    private String ruleCode;
    private String ruleType;
    private String ruleExprJson;
    private int sortOrder;
    private String status;
}
""")

add_main("domain/model/CampaignParticipant.java", """
package com.novaplay.module.operation.domain.model;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import java.time.LocalDateTime;

@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class CampaignParticipant {
    private Long id;
    private Long campaignId;
    private Long userId;
    private String joinSource;
    private LocalDateTime joinAt;
    private String status;
    private String rewardRef;
}
""")

add_main("domain/model/Prize.java", """
package com.novaplay.module.operation.domain.model;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class Prize {
    private Long id;
    private Long campaignId;
    private String prizeCode;
    private String prizeName;
    private String prizeType;
    private String prizeValueJson;
    private int sortOrder;
    private String status;
    private PrizeStock stock;
}
""")

add_main("domain/model/PrizeStock.java", """
package com.novaplay.module.operation.domain.model;

import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.operation.domain.enums.OperationErrorCode;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class PrizeStock {
    private Long id;
    private Long prizeId;
    private int totalStock;
    private int remainStock;
    private int lockedStock;

    public void deduct(int quantity) {
        if (remainStock < quantity) {
            throw new BusinessException(OperationErrorCode.PRIZE_STOCK_INSUFFICIENT);
        }
        remainStock -= quantity;
    }
}
""")

add_main("domain/model/Campaign.java", """
package com.novaplay.module.operation.domain.model;

import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.operation.domain.enums.CampaignStatus;
import com.novaplay.module.operation.domain.enums.CampaignType;
import com.novaplay.module.operation.domain.enums.OperationErrorCode;
import com.novaplay.module.operation.domain.model.vo.TimeWindow;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import java.util.ArrayList;
import java.util.List;

@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class Campaign {
    @Builder.Default private List<CampaignRule> rules = new ArrayList<>();
    @Builder.Default private List<Prize> prizes = new ArrayList<>();
    @Builder.Default private List<CampaignParticipant> participants = new ArrayList<>();
    private Long id;
    private String campaignCode;
    private String title;
    private String description;
    private CampaignType campaignType;
    private String coverUrl;
    private TimeWindow timeWindow;
    private CampaignStatus status;
    private long participantCount;
    private String ruleSummary;
    private String extJson;
    private boolean deleted;

    public static Campaign create(String campaignCode, String title, String description,
                                  CampaignType campaignType, String coverUrl, TimeWindow timeWindow) {
        return Campaign.builder()
                .campaignCode(campaignCode).title(title).description(description)
                .campaignType(campaignType).coverUrl(coverUrl).timeWindow(timeWindow)
                .status(CampaignStatus.DRAFT).participantCount(0L).deleted(false)
                .rules(new ArrayList<>()).prizes(new ArrayList<>()).participants(new ArrayList<>())
                .build();
    }

    public void online() {
        if (status == CampaignStatus.CANCELLED) {
            throw new BusinessException(OperationErrorCode.INVALID_CAMPAIGN_STATUS);
        }
        status = CampaignStatus.ONLINE;
    }

    public void offline() {
        if (status != CampaignStatus.ONLINE) {
            throw new BusinessException(OperationErrorCode.INVALID_CAMPAIGN_STATUS);
        }
        status = CampaignStatus.OFFLINE;
    }

    public void cancel() {
        status = CampaignStatus.CANCELLED;
    }

    public void addRule(CampaignRule rule) { rules.add(rule); }
    public void addPrize(Prize prize) { prizes.add(prize); }

    public CampaignParticipant join(Long userId, String joinSource, java.time.LocalDateTime now) {
        boolean exists = participants.stream().anyMatch(p -> p.getUserId().equals(userId));
        if (exists) return participants.stream().filter(p -> p.getUserId().equals(userId)).findFirst().orElseThrow();
        CampaignParticipant participant = CampaignParticipant.builder()
                .campaignId(id).userId(userId).joinSource(joinSource).joinAt(now)
                .status("JOINED").build();
        participants.add(participant);
        participantCount++;
        return participant;
    }
}
""")

add_main("domain/model/CampaignFactory.java", """
package com.novaplay.module.operation.domain.model;

import com.novaplay.module.operation.domain.enums.CampaignType;
import com.novaplay.module.operation.domain.model.vo.TimeWindow;
import java.time.LocalDateTime;

public final class CampaignFactory {
    private CampaignFactory() {}

    public static Campaign create(String campaignCode, String title, String description,
                                  String campaignType, String coverUrl,
                                  LocalDateTime startAt, LocalDateTime endAt) {
        return Campaign.create(campaignCode, title, description,
                CampaignType.from(campaignType), coverUrl, TimeWindow.of(startAt, endAt));
    }
}
""")

add_main("domain/service/CampaignSpecification.java", """
package com.novaplay.module.operation.domain.service;

import com.novaplay.module.operation.domain.enums.CampaignStatus;
import com.novaplay.module.operation.domain.model.Campaign;
import java.time.LocalDateTime;

public final class CampaignSpecification {
    private CampaignSpecification() {}

    public static boolean isOnline(Campaign campaign, LocalDateTime now) {
        return campaign != null && !campaign.isDeleted()
                && campaign.getStatus() == CampaignStatus.ONLINE
                && campaign.getTimeWindow() != null
                && campaign.getTimeWindow().contains(now);
    }
}
""")

# ==================== RECOMMENDATION SLOT ====================
add_main("domain/model/RecommendItem.java", """
package com.novaplay.module.operation.domain.model;

import com.novaplay.module.operation.domain.model.vo.TargetRef;
import com.novaplay.module.operation.domain.model.vo.TimeWindow;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class RecommendItem {
    private Long id;
    private Long slotId;
    private TargetRef targetRef;
    private String title;
    private String coverUrl;
    private int sortOrder;
    private TimeWindow timeWindow;
    private String status;
    private String extJson;
}
""")

add_main("domain/model/RecommendationSlot.java", """
package com.novaplay.module.operation.domain.model;

import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.operation.domain.enums.OperationErrorCode;
import com.novaplay.module.operation.domain.enums.RecommendSlotStatus;
import com.novaplay.module.operation.domain.model.vo.TargetRef;
import com.novaplay.module.operation.domain.model.vo.TimeWindow;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import java.util.ArrayList;
import java.util.List;

@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class RecommendationSlot {
    @Builder.Default private List<RecommendItem> items = new ArrayList<>();
    private Long id;
    private String slotCode;
    private String slotName;
    private RecommendSlotStatus status;
    private String description;
    private String extJson;
    private boolean deleted;

    public static RecommendationSlot create(String slotCode, String slotName) {
        return RecommendationSlot.builder()
                .slotCode(slotCode).slotName(slotName)
                .status(RecommendSlotStatus.ENABLED).items(new ArrayList<>()).deleted(false)
                .build();
    }

    public void replaceItems(List<RecommendItem> newItems) {
        items.clear();
        items.addAll(newItems);
    }

    public RecommendItem upsertItem(TargetRef targetRef, String title, String coverUrl,
                                    int sortOrder, TimeWindow timeWindow, String status) {
        boolean dup = items.stream().anyMatch(i ->
                i.getTargetRef().getTargetType().equals(targetRef.getTargetType())
                        && i.getTargetRef().getTargetId().equals(targetRef.getTargetId()));
        if (dup) throw new BusinessException(OperationErrorCode.DUPLICATE_RECOMMEND_ITEM);
        RecommendItem item = RecommendItem.builder()
                .slotId(id).targetRef(targetRef).title(title).coverUrl(coverUrl)
                .sortOrder(sortOrder).timeWindow(timeWindow).status(status == null ? "ONLINE" : status)
                .build();
        items.add(item);
        return item;
    }
}
""")

add_main("domain/model/RecommendationSlotFactory.java", """
package com.novaplay.module.operation.domain.model;

public final class RecommendationSlotFactory {
    private RecommendationSlotFactory() {}

    public static RecommendationSlot create(String slotCode, String slotName) {
        return RecommendationSlot.create(slotCode, slotName);
    }
}
""")

add_main("domain/service/RecommendationSlotSpecification.java", """
package com.novaplay.module.operation.domain.service;

import com.novaplay.module.operation.domain.enums.RecommendSlotStatus;
import com.novaplay.module.operation.domain.model.RecommendItem;
import com.novaplay.module.operation.domain.model.RecommendationSlot;
import java.time.LocalDateTime;

public final class RecommendationSlotSpecification {
    private RecommendationSlotSpecification() {}

    public static boolean isItemActive(RecommendItem item, LocalDateTime now) {
        if (item == null || !"ONLINE".equals(item.getStatus())) return false;
        if (item.getTimeWindow() == null) return true;
        return item.getTimeWindow().contains(now);
    }

    public static boolean isEnabled(RecommendationSlot slot) {
        return slot != null && !slot.isDeleted() && slot.getStatus() == RecommendSlotStatus.ENABLED;
    }
}
""")

# ==================== HOME CONFIGURATION ====================
add_main("domain/model/HomeModule.java", """
package com.novaplay.module.operation.domain.model;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class HomeModule {
    private Long id;
    private Long configId;
    private String moduleCode;
    private String moduleType;
    private String title;
    private int sortOrder;
    private boolean visible;
    private String moduleJson;
}
""")

add_main("domain/model/HomeConfiguration.java", """
package com.novaplay.module.operation.domain.model;

import com.novaplay.module.operation.domain.enums.HomeConfigStatus;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class HomeConfiguration {
    @Builder.Default private List<HomeModule> modules = new ArrayList<>();
    private Long id;
    private String channel;
    private String configName;
    private HomeConfigStatus status;
    private String tabConfigJson;
    private String feedConfigJson;
    private String decorationJson;
    private LocalDateTime publishedAt;
    private String extJson;
    private boolean deleted;

    public static HomeConfiguration draft(String channel, String configName) {
        return HomeConfiguration.builder()
                .channel(channel).configName(configName).status(HomeConfigStatus.DRAFT)
                .modules(new ArrayList<>()).deleted(false).build();
    }

    public void publish(LocalDateTime now) {
        status = HomeConfigStatus.PUBLISHED;
        publishedAt = now;
    }

    public void setModules(List<HomeModule> modules) {
        this.modules.clear();
        this.modules.addAll(modules);
    }
}
""")

add_main("domain/model/HomeConfigurationFactory.java", """
package com.novaplay.module.operation.domain.model;

public final class HomeConfigurationFactory {
    private HomeConfigurationFactory() {}

    public static HomeConfiguration createDraft(String channel, String configName) {
        return HomeConfiguration.draft(channel, configName);
    }
}
""")

add_main("domain/service/HomeConfigurationSpecification.java", """
package com.novaplay.module.operation.domain.service;

import com.novaplay.module.operation.domain.enums.HomeConfigStatus;
import com.novaplay.module.operation.domain.model.HomeConfiguration;

public final class HomeConfigurationSpecification {
    private HomeConfigurationSpecification() {}

    public static boolean isPublished(HomeConfiguration config) {
        return config != null && !config.isDeleted()
                && config.getStatus() == HomeConfigStatus.PUBLISHED;
    }
}
""")

# ==================== STARTUP PAGE ====================
add_main("domain/model/StartupPage.java", """
package com.novaplay.module.operation.domain.model;

import com.novaplay.module.operation.domain.model.vo.LinkTarget;
import com.novaplay.module.operation.domain.model.vo.TimeWindow;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import java.time.LocalDateTime;

@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class StartupPage {
    private Long id;
    private String platform;
    private String title;
    private String mediaUrl;
    private String mediaType;
    private int displaySeconds;
    private int skipSeconds;
    private LinkTarget linkTarget;
    private TimeWindow timeWindow;
    private String status;
    private int sortOrder;
    private String extJson;
    private boolean deleted;

    public boolean isActive(LocalDateTime now) {
        return "ONLINE".equals(status) && timeWindow != null && timeWindow.contains(now);
    }
}
""")

add_main("domain/model/StartupPageFactory.java", """
package com.novaplay.module.operation.domain.model;

import com.novaplay.module.operation.domain.model.vo.LinkTarget;
import com.novaplay.module.operation.domain.model.vo.TimeWindow;
import java.time.LocalDateTime;

public final class StartupPageFactory {
    private StartupPageFactory() {}

    public static StartupPage create(String platform, String title, String mediaUrl, String mediaType,
                                     int displaySeconds, int skipSeconds,
                                     String linkType, String linkValue,
                                     LocalDateTime startAt, LocalDateTime endAt, int sortOrder) {
        return StartupPage.builder()
                .platform(platform).title(title).mediaUrl(mediaUrl).mediaType(mediaType)
                .displaySeconds(displaySeconds).skipSeconds(skipSeconds)
                .linkTarget(LinkTarget.of(linkType, linkValue))
                .timeWindow(TimeWindow.of(startAt, endAt))
                .status("OFFLINE").sortOrder(sortOrder).deleted(false).build();
    }
}
""")

add_main("domain/service/StartupPageSpecification.java", """
package com.novaplay.module.operation.domain.service;

import com.novaplay.module.operation.domain.model.StartupPage;
import java.time.LocalDateTime;

public final class StartupPageSpecification {
    private StartupPageSpecification() {}

    public static boolean isActive(StartupPage page, LocalDateTime now) {
        return page != null && !page.isDeleted() && page.isActive(now);
    }
}
""")

# ==================== SENSITIVE WORD ====================
add_main("domain/model/SensitiveWord.java", """
package com.novaplay.module.operation.domain.model;

import com.novaplay.module.operation.domain.enums.SensitiveWordStatus;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class SensitiveWord {
    private Long id;
    private String word;
    private String wordNormalized;
    private String category;
    private String level;
    private SensitiveWordStatus status;
    private String source;
    private String extJson;
    private boolean deleted;

    public static SensitiveWord create(String word, String category, String level) {
        String normalized = word == null ? "" : word.trim().toLowerCase();
        return SensitiveWord.builder()
                .word(word).wordNormalized(normalized)
                .category(category == null ? "OTHER" : category)
                .level(level == null ? "WARN" : level)
                .status(SensitiveWordStatus.ENABLED).source("MANUAL").deleted(false)
                .build();
    }

    public void disable() { status = SensitiveWordStatus.DISABLED; }
    public void enable() { status = SensitiveWordStatus.ENABLED; }
    public boolean isEnabled() { return status == SensitiveWordStatus.ENABLED; }
}
""")

add_main("domain/model/SensitiveWordFactory.java", """
package com.novaplay.module.operation.domain.model;

public final class SensitiveWordFactory {
    private SensitiveWordFactory() {}

    public static SensitiveWord create(String word, String category, String level) {
        return SensitiveWord.create(word, category, level);
    }
}
""")

add_main("domain/service/SensitiveWordSpecification.java", """
package com.novaplay.module.operation.domain.service;

import com.novaplay.module.operation.domain.model.SensitiveWord;

public final class SensitiveWordSpecification {
    private SensitiveWordSpecification() {}

    public static boolean isEnabled(SensitiveWord word) {
        return word != null && !word.isDeleted() && word.isEnabled();
    }
}
""")

# ==================== APP VERSION ====================
add_main("domain/model/AppVersion.java", """
package com.novaplay.module.operation.domain.model;

import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.operation.domain.enums.AppVersionStatus;
import com.novaplay.module.operation.domain.enums.OperationErrorCode;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import java.time.LocalDateTime;

@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class AppVersion {
    private Long id;
    private String platform;
    private String versionName;
    private int versionCode;
    private String releaseChannel;
    private AppVersionStatus status;
    private boolean forceUpdate;
    private Integer minSupportVersionCode;
    private String downloadUrl;
    private int grayRatio;
    private String releaseNotes;
    private LocalDateTime publishedAt;
    private String extJson;
    private boolean deleted;

    public static AppVersion create(String platform, String versionName, int versionCode,
                                    String releaseChannel, boolean forceUpdate,
                                    Integer minSupportVersionCode, String downloadUrl,
                                    int grayRatio, String releaseNotes) {
        return AppVersion.builder()
                .platform(platform).versionName(versionName).versionCode(versionCode)
                .releaseChannel(releaseChannel == null ? "FULL" : releaseChannel)
                .status(AppVersionStatus.DRAFT).forceUpdate(forceUpdate)
                .minSupportVersionCode(minSupportVersionCode).downloadUrl(downloadUrl)
                .grayRatio(grayRatio).releaseNotes(releaseNotes).deleted(false)
                .build();
    }

    public void grayRelease(int grayRatio, LocalDateTime now) {
        if (status == AppVersionStatus.DEPRECATED) {
            throw new BusinessException(OperationErrorCode.INVALID_CAMPAIGN_STATUS);
        }
        status = AppVersionStatus.GRAY;
        this.grayRatio = grayRatio;
        publishedAt = now;
    }

    public void fullRelease(LocalDateTime now) {
        status = AppVersionStatus.RELEASED;
        releaseChannel = "FULL";
        grayRatio = 100;
        publishedAt = now;
    }

    public boolean needsUpdate(int currentVersionCode) {
        return currentVersionCode < versionCode;
    }
}
""")

add_main("domain/model/AppVersionFactory.java", """
package com.novaplay.module.operation.domain.model;

public final class AppVersionFactory {
    private AppVersionFactory() {}

    public static AppVersion create(String platform, String versionName, int versionCode,
                                    String releaseChannel, boolean forceUpdate,
                                    Integer minSupportVersionCode, String downloadUrl,
                                    int grayRatio, String releaseNotes) {
        return AppVersion.create(platform, versionName, versionCode, releaseChannel,
                forceUpdate, minSupportVersionCode, downloadUrl, grayRatio, releaseNotes);
    }
}
""")

add_main("domain/service/AppVersionSpecification.java", """
package com.novaplay.module.operation.domain.service;

import com.novaplay.module.operation.domain.enums.AppVersionStatus;
import com.novaplay.module.operation.domain.model.AppVersion;

public final class AppVersionSpecification {
    private AppVersionSpecification() {}

    public static boolean isEffective(AppVersion version) {
        return version != null && !version.isDeleted()
                && (version.getStatus() == AppVersionStatus.GRAY
                || version.getStatus() == AppVersionStatus.RELEASED);
    }
}
""")

# ==================== OUTBOX MODEL ====================
add_main("domain/model/OperationOutboxEvent.java", """
package com.novaplay.module.operation.domain.model;

import com.novaplay.module.operation.domain.enums.OutboxStatus;
import lombok.Builder;
import lombok.Getter;
import java.time.LocalDateTime;

@Getter
@Builder
public class OperationOutboxEvent {
    private Long id;
    private String eventId;
    private String eventType;
    private String routingKey;
    private String payloadJson;
    private OutboxStatus status;
    private int retryCount;
    private LocalDateTime nextRetryAt;
    private LocalDateTime sentAt;
    private String errorMessage;

    public void markSent(LocalDateTime now) {
        status = OutboxStatus.SENT;
        sentAt = now;
        errorMessage = null;
    }

    public void markFailed(String message, LocalDateTime nextRetry) {
        status = OutboxStatus.FAILED;
        retryCount++;
        errorMessage = message;
        nextRetryAt = nextRetry;
    }

    public void resetPending(LocalDateTime nextRetry) {
        status = OutboxStatus.PENDING;
        nextRetryAt = nextRetry;
    }
}
""")

# ==================== DOMAIN EVENTS ====================
domain_event("BannerCreatedEvent", [("Long", "bannerId"), ("String", "slotCode")], "Banner", "bannerId")
domain_event("BannerUpdatedEvent", [("Long", "bannerId"), ("String", "slotCode")], "Banner", "bannerId")
domain_event("BannerEnabledEvent", [("Long", "bannerId"), ("String", "slotCode")], "Banner", "bannerId")
domain_event("BannerDisabledEvent", [("Long", "bannerId"), ("String", "slotCode")], "Banner", "bannerId")
domain_event("BannerDeletedEvent", [("Long", "bannerId"), ("String", "slotCode")], "Banner", "bannerId")

domain_event("AnnouncementPublishedEvent", [("Long", "announcementId"), ("String", "category")], "Announcement", "announcementId")
domain_event("AnnouncementUpdatedEvent", [("Long", "announcementId")], "Announcement", "announcementId")
domain_event("AnnouncementDeletedEvent", [("Long", "announcementId")], "Announcement", "announcementId")
domain_event("AnnouncementWithdrawnEvent", [("Long", "announcementId")], "Announcement", "announcementId")
domain_event("AnnouncementReadEvent", [("Long", "announcementId"), ("Long", "userId")], "Announcement", "announcementId")

domain_event("CampaignCreatedEvent", [("Long", "campaignId"), ("String", "campaignCode")], "Campaign", "campaignId")
domain_event("CampaignPublishedEvent", [("Long", "campaignId"), ("String", "campaignCode")], "Campaign", "campaignId")
domain_event("CampaignStartedEvent", [("Long", "campaignId"), ("String", "campaignCode")], "Campaign", "campaignId")
domain_event("CampaignFinishedEvent", [("Long", "campaignId"), ("String", "campaignCode")], "Campaign", "campaignId")
domain_event("CampaignCancelledEvent", [("Long", "campaignId"), ("String", "campaignCode")], "Campaign", "campaignId")
domain_event("CampaignPrizeIssuedEvent", [("Long", "campaignId"), ("String", "prizeCode"), ("Long", "userId")], "Campaign", "campaignId")

domain_event("RecommendationSlotChangedEvent", [("String", "slotCode")], "RecommendationSlot", "slotCode")
domain_event("HomeConfigurationPublishedEvent", [("String", "channel"), ("Long", "configId")], "HomeConfiguration", "configId")
domain_event("StartupPageChangedEvent", [("String", "platform"), ("Long", "startupPageId")], "StartupPage", "startupPageId")
domain_event("AppVersionChangedEvent", [("String", "platform"), ("Long", "versionId")], "AppVersion", "versionId")
domain_event("SensitiveWordDictionaryChangedEvent", [("int", "changedCount")], "SensitiveWord", "changedCount")

exec(open(Path(__file__).with_name("_generate_operation_biz_rest.py"), encoding="utf-8").read())
