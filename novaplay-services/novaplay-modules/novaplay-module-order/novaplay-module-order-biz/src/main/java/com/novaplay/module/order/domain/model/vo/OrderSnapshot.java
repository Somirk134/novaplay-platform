package com.novaplay.module.order.domain.model.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderSnapshot {

    private UserPart user;
    private CompanionPart companion;
    private StudioPart studio;
    private GamePart game;
    private ServicePart service;
    private PricePart price;
    private List<String> skillNames;
    private List<String> tagNames;

    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class UserPart {
        private Long userId;
        private String userNo;
        private String nickname;
        private String avatarUrl;
    }

    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CompanionPart {
        private Long companionId;
        private Long userId;
        private String companionNo;
        private String nickname;
        private String avatarUrl;
        private Integer companionLevel;
    }

    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class StudioPart {
        private Long studioId;
        private String studioNo;
        private String studioName;
        private String logoUrl;
    }

    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class GamePart {
        private Long gameId;
        private String gameCode;
        private String gameName;
        private String iconUrl;
    }

    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ServicePart {
        private Long serviceId;
        private String serviceNo;
        private String serviceTitle;
    }

    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PricePart {
        private String pricingType;
        private Integer quantity;
        private Long unitPrice;
        private Long totalAmount;
        private Long discountAmount;
        private Long couponAmount;
        private Long redPacketAmount;
        private Long pointDeductAmount;
        private BigDecimal platformFeeRate;
        private Long platformFee;
        private Long studioFee;
        private Long companionIncome;
        private Long payAmount;
    }
}
