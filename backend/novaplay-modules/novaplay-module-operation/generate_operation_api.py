#!/usr/bin/env python3
"""Generate novaplay-module-operation-api Java files per docs/002 §21.6."""
from __future__ import annotations

import os
from pathlib import Path

BASE = Path(__file__).parent
API = BASE / "novaplay-module-operation-api" / "src" / "main" / "java" / "com" / "novaplay" / "module" / "operation" / "api"
created: list[str] = []


def w(rel: str, content: str) -> None:
    path = API / rel
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(content.strip() + "\n", encoding="utf-8", newline="\n")
    created.append(str(path))


def dto(name: str, fields: list[tuple[str, str]]) -> None:
    lines = "\n".join(f"    private {t} {n};" for t, n in fields)
    w(f"dto/{name}.java", f"""
package com.novaplay.module.operation.api.dto;

import lombok.Data;
import java.io.Serial;
import java.io.Serializable;
{import_extra(fields)}

@Data
public class {name} implements Serializable {{
    @Serial private static final long serialVersionUID = 1L;
{lines}
}}
""")


def import_extra(fields: list[tuple[str, str]]) -> str:
    types = {t for t, _ in fields}
    imports = []
    if any("LocalDateTime" in t for t in types):
        imports.append("import java.time.LocalDateTime;")
    if any("BigDecimal" in t for t in types):
        imports.append("import java.math.BigDecimal;")
    if any("List<" in t for t in types):
        imports.append("import java.util.List;")
    if any("Map<" in t for t in types):
        imports.append("import java.util.Map;")
    return "\n".join(imports)


# ==================== SHARED DTOs ====================
dto("LinkTargetDTO", [("String", "linkType"), ("String", "linkValue")])
dto("TimeWindowDTO", [("java.time.LocalDateTime", "startAt"), ("java.time.LocalDateTime", "endAt")])
dto("DateRangeDTO", [("java.time.LocalDateTime", "from"), ("java.time.LocalDateTime", "to")])

dto("BannerDTO", [
    ("Long", "bannerId"), ("String", "slotCode"), ("String", "title"), ("String", "imageUrl"),
    ("String", "linkType"), ("String", "linkValue"), ("Integer", "sortOrder"),
    ("java.time.LocalDateTime", "startAt"), ("java.time.LocalDateTime", "endAt"), ("String", "status"),
])
dto("AnnouncementDTO", [
    ("Long", "announcementId"), ("String", "title"), ("String", "content"), ("String", "category"),
    ("String", "status"), ("Boolean", "pinned"), ("Integer", "pinOrder"),
    ("java.time.LocalDateTime", "publishedAt"), ("Long", "readCount"), ("String", "coverUrl"),
])
dto("CampaignRuleDTO", [
    ("String", "ruleCode"), ("String", "ruleType"), ("String", "ruleExprJson"),
    ("Integer", "sortOrder"), ("String", "status"),
])
dto("PrizeDTO", [
    ("String", "prizeCode"), ("String", "prizeName"), ("String", "prizeType"),
    ("String", "prizeValueJson"), ("Integer", "sortOrder"), ("String", "status"),
    ("Integer", "totalStock"), ("Integer", "remainStock"),
])
dto("CampaignDTO", [
    ("Long", "campaignId"), ("String", "campaignCode"), ("String", "title"), ("String", "description"),
    ("String", "campaignType"), ("String", "coverUrl"),
    ("java.time.LocalDateTime", "startAt"), ("java.time.LocalDateTime", "endAt"), ("String", "status"),
    ("Long", "participantCount"), ("String", "ruleSummary"),
    ("List<CampaignRuleDTO>", "rules"), ("List<PrizeDTO>", "prizes"),
])
dto("CampaignSummaryDTO", [
    ("Long", "campaignId"), ("String", "campaignCode"), ("String", "title"),
    ("String", "campaignType"), ("String", "coverUrl"), ("String", "status"),
    ("java.time.LocalDateTime", "startAt"), ("java.time.LocalDateTime", "endAt"),
])
dto("RecommendItemDTO", [
    ("Long", "itemId"), ("String", "targetType"), ("Long", "targetId"),
    ("String", "title"), ("String", "coverUrl"), ("Integer", "sortOrder"),
    ("java.time.LocalDateTime", "startAt"), ("java.time.LocalDateTime", "endAt"), ("String", "status"),
])
dto("RecommendationSlotDTO", [
    ("String", "slotCode"), ("String", "slotName"), ("String", "status"),
    ("String", "description"), ("List<RecommendItemDTO>", "items"),
])
dto("HomeModuleDTO", [
    ("String", "moduleCode"), ("String", "moduleType"), ("String", "title"),
    ("Integer", "sortOrder"), ("Boolean", "visible"), ("String", "moduleJson"),
])
dto("HomeConfigurationDTO", [
    ("Long", "configId"), ("String", "channel"), ("String", "configName"), ("String", "status"),
    ("String", "tabConfigJson"), ("String", "feedConfigJson"), ("String", "decorationJson"),
    ("java.time.LocalDateTime", "publishedAt"), ("List<HomeModuleDTO>", "modules"),
])
dto("StartupPageDTO", [
    ("Long", "startupPageId"), ("String", "platform"), ("String", "title"), ("String", "mediaUrl"),
    ("String", "mediaType"), ("Integer", "displaySeconds"), ("Integer", "skipSeconds"),
    ("String", "linkType"), ("String", "linkValue"),
    ("java.time.LocalDateTime", "startAt"), ("java.time.LocalDateTime", "endAt"),
    ("String", "status"), ("Integer", "sortOrder"),
])
dto("AppVersionDTO", [
    ("Long", "versionId"), ("String", "platform"), ("String", "versionName"), ("Integer", "versionCode"),
    ("String", "releaseChannel"), ("String", "status"), ("Boolean", "forceUpdate"),
    ("Integer", "minSupportVersionCode"), ("String", "downloadUrl"), ("Integer", "grayRatio"),
    ("String", "releaseNotes"), ("java.time.LocalDateTime", "publishedAt"),
])
dto("AppVersionCheckDTO", [
    ("Boolean", "needUpdate"), ("Boolean", "forceUpdate"), ("String", "latestVersionName"),
    ("Integer", "latestVersionCode"), ("String", "downloadUrl"), ("String", "releaseNotes"),
])
dto("SensitiveWordDTO", [
    ("Long", "wordId"), ("String", "word"), ("String", "category"), ("String", "level"), ("String", "status"),
])
dto("SensitiveMatchDTO", [
    ("Boolean", "matched"), ("List<String>", "hitWords"), ("String", "maxLevel"),
])
dto("ImportResultDTO", [
    ("Integer", "successCount"), ("Integer", "failCount"), ("List<String>", "failReasons"),
])
dto("CampaignStatisticsDTO", [
    ("Long", "campaignId"), ("Long", "participantCount"), ("Long", "rewardedCount"),
])
dto("AnnouncementReadStatsDTO", [
    ("Long", "announcementId"), ("Long", "readCount"), ("Long", "uniqueReaders"),
])
dto("BannerStatsDTO", [
    ("Long", "bannerId"), ("Long", "exposureCount"), ("Long", "clickCount"),
])

# ==================== COMMANDS ====================
dto("CreateBannerCommand", [
    ("String", "slotCode"), ("String", "title"), ("String", "imageUrl"),
    ("LinkTargetDTO", "link"), ("TimeWindowDTO", "timeWindow"), ("Integer", "sortOrder"),
])
dto("UpdateBannerCommand", [
    ("Long", "bannerId"), ("String", "title"), ("String", "imageUrl"),
    ("LinkTargetDTO", "link"), ("TimeWindowDTO", "timeWindow"), ("Integer", "sortOrder"),
])
dto("PublishBannerCommand", [("Long", "bannerId",)])
dto("UnpublishBannerCommand", [("Long", "bannerId",)])
dto("ReorderBannerCommand", [("String", "slotCode"), ("List<Long>", "orderedIds")])

dto("PublishAnnouncementCommand", [
    ("String", "title"), ("String", "content"), ("String", "category"),
    ("Boolean", "pinned"), ("String", "coverUrl"),
])
dto("WithdrawAnnouncementCommand", [("Long", "announcementId",)])
dto("PinAnnouncementCommand", [("Long", "announcementId"), ("Boolean", "pinned")])

dto("CreateCampaignCommand", [
    ("String", "campaignCode"), ("String", "title"), ("String", "description"),
    ("String", "campaignType"), ("String", "coverUrl"), ("TimeWindowDTO", "timeWindow"),
    ("List<CampaignRuleDTO>", "rules"), ("List<PrizeDTO>", "prizes"),
])
dto("OnlineCampaignCommand", [("Long", "campaignId",)])
dto("OfflineCampaignCommand", [("Long", "campaignId",)])

dto("RecommendItemUpsertDTO", [
    ("String", "targetType"), ("Long", "targetId"), ("String", "title"), ("String", "coverUrl"),
    ("Integer", "sortOrder"), ("TimeWindowDTO", "timeWindow"), ("String", "status"),
])
dto("UpsertRecommendItemsCommand", [
    ("String", "slotCode"), ("List<RecommendItemUpsertDTO>", "items"),
])

dto("PublishHomeConfigurationCommand", [
    ("String", "channel"), ("String", "configName"),
    ("String", "tabConfigJson"), ("String", "feedConfigJson"), ("String", "decorationJson"),
    ("List<HomeModuleDTO>", "modules"),
])

dto("ImportSensitiveWordsCommand", [
    ("String", "category"), ("List<String>", "words"), ("String", "level"),
])

dto("CreateAppVersionCommand", [
    ("String", "platform"), ("String", "versionName"), ("Integer", "versionCode"),
    ("String", "releaseChannel"), ("Boolean", "forceUpdate"), ("Integer", "minSupportVersionCode"),
    ("String", "downloadUrl"), ("Integer", "grayRatio"), ("String", "releaseNotes"),
])
dto("GrayReleaseVersionCommand", [("Long", "versionId",), ("Integer", "grayRatio")])
dto("FullReleaseVersionCommand", [("Long", "versionId",)])

dto("RecordAnnouncementReadCommand", [("Long", "announcementId"), ("Long", "userId")])

# ==================== QUERIES ====================
dto("ListActiveBannersQuery", [("String", "slot")])
dto("ListAnnouncementsQuery", [("String", "category"), ("Integer", "page"), ("Integer", "size")])
dto("GetAnnouncementQuery", [("Long", "announcementId"), ("Long", "userId")])
dto("GetCampaignQuery", [("String", "campaignCode")])
dto("ListOnlineCampaignsQuery", [("Integer", "page"), ("Integer", "size")])
dto("GetRecommendSlotQuery", [("String", "slotCode")])
dto("GetHomeConfigurationQuery", [("String", "channel")])
dto("GetStartupPageQuery", [("String", "platform")])
dto("CheckAppVersionQuery", [
    ("String", "platform"), ("String", "currentVersion"), ("Integer", "currentVersionCode"),
])
dto("MatchSensitiveWordsQuery", [("String", "text")])

dto("GetCampaignStatisticsQuery", [("Long", "campaignId")])
dto("GetAnnouncementReadStatisticsQuery", [("Long", "announcementId")])
dto("GetBannerExposureStatisticsQuery", [
    ("Long", "bannerId"), ("DateRangeDTO", "range"),
])

# ==================== EVENT TOPICS ====================
w("event/OperationEventTopics.java", """
package com.novaplay.module.operation.api.event;

/**
 * Operation domain outbound routing keys (frozen per docs/002 §21.5.2 / §21.6.4).
 */
public final class OperationEventTopics {

    private OperationEventTopics() {
    }

    public static final String BANNER_CHANGED = "operation.banner.changed";
    public static final String ANNOUNCEMENT_CHANGED = "operation.announcement.changed";
    public static final String CAMPAIGN_CHANGED = "operation.campaign.changed";
    public static final String RECOMMENDATION_CHANGED = "operation.recommendation.changed";
    public static final String HOME_CHANGED = "operation.home.changed";
    public static final String VERSION_CHANGED = "operation.version.changed";
}
""")

# ==================== API INTERFACES ====================
w("OperationApi.java", """
package com.novaplay.module.operation.api;

import com.novaplay.module.operation.api.dto.*;

public interface OperationApi {

    Long createBanner(CreateBannerCommand command);

    void updateBanner(UpdateBannerCommand command);

    void publishBanner(PublishBannerCommand command);

    void unpublishBanner(UnpublishBannerCommand command);

    void reorderBanners(ReorderBannerCommand command);

    Long publishAnnouncement(PublishAnnouncementCommand command);

    void withdrawAnnouncement(WithdrawAnnouncementCommand command);

    void pinAnnouncement(PinAnnouncementCommand command);

    void recordAnnouncementRead(RecordAnnouncementReadCommand command);

    Long createCampaign(CreateCampaignCommand command);

    void onlineCampaign(OnlineCampaignCommand command);

    void offlineCampaign(OfflineCampaignCommand command);

    void upsertRecommendItems(UpsertRecommendItemsCommand command);

    Long publishHomeConfiguration(PublishHomeConfigurationCommand command);

    ImportResultDTO importSensitiveWords(ImportSensitiveWordsCommand command);

    Long createAppVersion(CreateAppVersionCommand command);

    void grayReleaseVersion(GrayReleaseVersionCommand command);

    void fullReleaseVersion(FullReleaseVersionCommand command);
}
""")

w("OperationQueryApi.java", """
package com.novaplay.module.operation.api;

import com.novaplay.common.pojo.PageResult;
import com.novaplay.module.operation.api.dto.*;
import java.util.List;

public interface OperationQueryApi {

    List<BannerDTO> listActiveBanners(ListActiveBannersQuery query);

    PageResult<AnnouncementDTO> listAnnouncements(ListAnnouncementsQuery query);

    AnnouncementDTO getAnnouncement(GetAnnouncementQuery query);

    CampaignDTO getCampaign(GetCampaignQuery query);

    PageResult<CampaignSummaryDTO> listOnlineCampaigns(ListOnlineCampaignsQuery query);

    RecommendationSlotDTO getRecommendSlot(GetRecommendSlotQuery query);

    HomeConfigurationDTO getHomeConfiguration(GetHomeConfigurationQuery query);

    StartupPageDTO getStartupPage(GetStartupPageQuery query);

    AppVersionCheckDTO checkAppVersion(CheckAppVersionQuery query);

    SensitiveMatchDTO matchSensitiveWords(MatchSensitiveWordsQuery query);
}
""")

w("OperationStatisticsApi.java", """
package com.novaplay.module.operation.api;

import com.novaplay.module.operation.api.dto.*;

public interface OperationStatisticsApi {

    CampaignStatisticsDTO getCampaignStatistics(GetCampaignStatisticsQuery query);

    AnnouncementReadStatsDTO getAnnouncementReadStatistics(GetAnnouncementReadStatisticsQuery query);

    BannerStatsDTO getBannerExposureStatistics(GetBannerExposureStatisticsQuery query);
}
""")

print(f"Generated {len(created)} API files:")
for p in sorted(created):
    print(f"  {p}")
