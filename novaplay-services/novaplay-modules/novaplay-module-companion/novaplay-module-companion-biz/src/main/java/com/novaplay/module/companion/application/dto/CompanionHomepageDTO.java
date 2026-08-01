package com.novaplay.module.companion.application.dto;

import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class CompanionHomepageDTO {
    private Long companionId;
    private String companionNo;
    private String nickname;
    private String avatarUrl;
    private String coverUrl;
    private String intro;
    private String voiceUrl;
    private Integer companionLevel;
    private String onlineStatus;
    private String acceptMode;
    private String acceptStatus;
    private List<String> tagNames;
    private List<HomepageGameDTO> games;
    private List<HomepageServiceDTO> services;
    private HomepageStatisticsDTO statistics;

    @Data
    @Builder
    public static class HomepageGameDTO {
        private Long gameId;
        private String gameName;
        private boolean primary;
        private List<String> areas;
        private List<String> ranks;
        private List<String> heroes;
        private List<String> positions;
        private String skillStatus;
    }

    @Data
    @Builder
    public static class HomepageServiceDTO {
        private Long serviceId;
        private String title;
        private String status;
        private List<HomepagePriceDTO> prices;
    }

    @Data
    @Builder
    public static class HomepagePriceDTO {
        private String pricingType;
        private String label;
        private Long unitPrice;
        private boolean defaultPrice;
    }

    @Data
    @Builder
    public static class HomepageStatisticsDTO {
        private Double avgRating;
        private Integer reviewCount;
        private Integer orderCount;
        private Double completionRate;
        private Integer favoriteCount;
        private Integer followCount;
        private Integer viewCount;
    }
}
