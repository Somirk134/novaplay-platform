package com.novaplay.module.order.application.assembler;

import com.novaplay.module.order.api.dto.*;
import com.novaplay.module.order.application.dto.OrderDetailDTO;
import com.novaplay.module.order.application.dto.OrderListItemDTO;
import com.novaplay.module.order.application.dto.OrderStatusLogDTO;
import com.novaplay.module.order.domain.model.Order;
import com.novaplay.module.order.domain.model.OrderItem;
import com.novaplay.module.order.domain.model.OrderStatusLog;
import com.novaplay.module.order.domain.model.vo.OrderSnapshot;
import com.novaplay.module.order.domain.repository.OrderStatisticsSummary;

import java.util.List;

public final class OrderAssembler {

    private OrderAssembler() {
    }

    public static OrderDetailDTO toDetailDTO(Order order) {
        String gameName = order.getSnapshot() != null && order.getSnapshot().getGame() != null
                ? order.getSnapshot().getGame().getGameName() : null;
        String serviceTitle = order.getSnapshot() != null && order.getSnapshot().getService() != null
                ? order.getSnapshot().getService().getServiceTitle() : null;
        return OrderDetailDTO.builder()
                .orderId(order.getId())
                .orderNo(order.getOrderNo().value())
                .userId(order.getUserId())
                .companionId(order.getCompanionId())
                .studioId(order.getStudioId())
                .gameId(order.getGameId())
                .serviceId(order.getServiceId())
                .fulfillType(order.getFulfillType() == null ? null : order.getFulfillType().name())
                .status(order.getStatus().name())
                .pricingType(order.getPricingType())
                .quantity(order.getQuantity())
                .unitPrice(order.getUnitPrice())
                .totalAmount(order.getTotalAmount())
                .discountAmount(order.getDiscountAmount())
                .payAmount(order.getPayAmount())
                .platformFee(order.getPlatformFee())
                .userRemark(order.getUserRemark())
                .rejectReason(order.getRejectReason())
                .paidAt(order.getPaidAt())
                .acceptedAt(order.getAcceptedAt())
                .serviceStartAt(order.getServiceStartAt())
                .serviceEndAt(order.getServiceEndAt())
                .completedAt(order.getCompletedAt())
                .cancelledAt(order.getCancelledAt())
                .expirePayAt(order.getExpirePayAt())
                .expireAcceptAt(order.getExpireAcceptAt())
                .createdAt(order.getCreatedAt())
                .snapshot(toSnapshotDTO(order.getSnapshot()))
                .statusLogs(order.getStatusLogs().stream().map(OrderAssembler::toStatusLogDTO).toList())
                .build();
    }

    public static OrderListItemDTO toListItemDTO(Order order) {
        String gameName = null;
        String serviceTitle = null;
        if (!order.getItems().isEmpty()) {
            OrderItem item = order.getItems().get(0);
            gameName = item.getGameName();
            serviceTitle = item.getServiceTitle();
        }
        if (gameName == null && order.getSnapshot() != null && order.getSnapshot().getGame() != null) {
            gameName = order.getSnapshot().getGame().getGameName();
        }
        if (serviceTitle == null && order.getSnapshot() != null && order.getSnapshot().getService() != null) {
            serviceTitle = order.getSnapshot().getService().getServiceTitle();
        }
        return OrderListItemDTO.builder()
                .orderId(order.getId())
                .orderNo(order.getOrderNo().value())
                .userId(order.getUserId())
                .companionId(order.getCompanionId())
                .studioId(order.getStudioId())
                .status(order.getStatus().name())
                .payAmount(order.getPayAmount())
                .gameName(gameName)
                .serviceTitle(serviceTitle)
                .createdAt(order.getCreatedAt())
                .build();
    }

    public static OrderDTO toApiDTO(Order order) {
        OrderDTO dto = new OrderDTO();
        dto.setOrderId(order.getId());
        dto.setOrderNo(order.getOrderNo().value());
        dto.setUserId(order.getUserId());
        dto.setCompanionId(order.getCompanionId());
        dto.setStudioId(order.getStudioId());
        dto.setGameId(order.getGameId());
        dto.setServiceId(order.getServiceId());
        dto.setFulfillType(order.getFulfillType() == null ? null : order.getFulfillType().name());
        dto.setStatus(order.getStatus().name());
        dto.setPricingType(order.getPricingType());
        dto.setQuantity(order.getQuantity());
        dto.setUnitPrice(order.getUnitPrice());
        dto.setTotalAmount(order.getTotalAmount());
        dto.setDiscountAmount(order.getDiscountAmount());
        dto.setPayAmount(order.getPayAmount());
        dto.setPlatformFee(order.getPlatformFee());
        dto.setPaidAt(order.getPaidAt());
        dto.setAcceptedAt(order.getAcceptedAt());
        dto.setServiceStartAt(order.getServiceStartAt());
        dto.setServiceEndAt(order.getServiceEndAt());
        dto.setCompletedAt(order.getCompletedAt());
        dto.setCancelledAt(order.getCancelledAt());
        dto.setSnapshot(toSnapshotDTO(order.getSnapshot()));
        return dto;
    }

    public static OrderBriefDTO toBriefDTO(Order order) {
        OrderListItemDTO item = toListItemDTO(order);
        OrderBriefDTO dto = new OrderBriefDTO();
        dto.setOrderId(item.getOrderId());
        dto.setOrderNo(item.getOrderNo());
        dto.setUserId(item.getUserId());
        dto.setCompanionId(item.getCompanionId());
        dto.setStudioId(item.getStudioId());
        dto.setStatus(item.getStatus());
        dto.setPayAmount(item.getPayAmount());
        dto.setGameName(item.getGameName());
        dto.setServiceTitle(item.getServiceTitle());
        dto.setCreatedAt(item.getCreatedAt());
        return dto;
    }

    public static OrderStatisticsDTO toStatisticsDTO(OrderStatisticsSummary summary) {
        OrderStatisticsDTO dto = new OrderStatisticsDTO();
        dto.setTotalCount(summary.getTotalCount());
        dto.setCompletedCount(summary.getCompletedCount());
        dto.setCancelledCount(summary.getCancelledCount());
        dto.setTotalAmount(summary.getTotalAmount());
        dto.setTotalPayAmount(summary.getTotalPayAmount());
        return dto;
    }

    public static OrderSnapshotDTO toSnapshotDTO(OrderSnapshot snapshot) {
        if (snapshot == null) {
            return null;
        }
        OrderSnapshotDTO dto = new OrderSnapshotDTO();
        if (snapshot.getUser() != null) {
            UserSnapshotDTO user = new UserSnapshotDTO();
            user.setUserId(snapshot.getUser().getUserId());
            user.setUserNo(snapshot.getUser().getUserNo());
            user.setNickname(snapshot.getUser().getNickname());
            user.setAvatarUrl(snapshot.getUser().getAvatarUrl());
            dto.setUser(user);
        }
        if (snapshot.getCompanion() != null) {
            CompanionSnapshotDTO companion = new CompanionSnapshotDTO();
            companion.setCompanionId(snapshot.getCompanion().getCompanionId());
            companion.setUserId(snapshot.getCompanion().getUserId());
            companion.setCompanionNo(snapshot.getCompanion().getCompanionNo());
            companion.setNickname(snapshot.getCompanion().getNickname());
            companion.setAvatarUrl(snapshot.getCompanion().getAvatarUrl());
            companion.setCompanionLevel(snapshot.getCompanion().getCompanionLevel());
            dto.setCompanion(companion);
        }
        if (snapshot.getStudio() != null) {
            StudioSnapshotDTO studio = new StudioSnapshotDTO();
            studio.setStudioId(snapshot.getStudio().getStudioId());
            studio.setStudioNo(snapshot.getStudio().getStudioNo());
            studio.setStudioName(snapshot.getStudio().getStudioName());
            studio.setLogoUrl(snapshot.getStudio().getLogoUrl());
            dto.setStudio(studio);
        }
        if (snapshot.getGame() != null) {
            GameSnapshotDTO game = new GameSnapshotDTO();
            game.setGameId(snapshot.getGame().getGameId());
            game.setGameCode(snapshot.getGame().getGameCode());
            game.setGameName(snapshot.getGame().getGameName());
            game.setIconUrl(snapshot.getGame().getIconUrl());
            dto.setGame(game);
        }
        if (snapshot.getService() != null) {
            ServiceSnapshotDTO service = new ServiceSnapshotDTO();
            service.setServiceId(snapshot.getService().getServiceId());
            service.setServiceNo(snapshot.getService().getServiceNo());
            service.setServiceTitle(snapshot.getService().getServiceTitle());
            dto.setService(service);
        }
        if (snapshot.getPrice() != null) {
            PriceSnapshotDTO price = new PriceSnapshotDTO();
            price.setPricingType(snapshot.getPrice().getPricingType());
            price.setQuantity(snapshot.getPrice().getQuantity());
            price.setUnitPrice(snapshot.getPrice().getUnitPrice());
            price.setTotalAmount(snapshot.getPrice().getTotalAmount());
            price.setDiscountAmount(snapshot.getPrice().getDiscountAmount());
            price.setCouponAmount(snapshot.getPrice().getCouponAmount());
            price.setRedPacketAmount(snapshot.getPrice().getRedPacketAmount());
            price.setPointDeductAmount(snapshot.getPrice().getPointDeductAmount());
            price.setPlatformFeeRate(snapshot.getPrice().getPlatformFeeRate());
            price.setPlatformFee(snapshot.getPrice().getPlatformFee());
            price.setStudioFee(snapshot.getPrice().getStudioFee());
            price.setCompanionIncome(snapshot.getPrice().getCompanionIncome());
            price.setPayAmount(snapshot.getPrice().getPayAmount());
            dto.setPrice(price);
        }
        dto.setSkillNames(snapshot.getSkillNames());
        dto.setTagNames(snapshot.getTagNames());
        return dto;
    }

    public static OrderStatusLogDTO toStatusLogDTO(OrderStatusLog log) {
        return OrderStatusLogDTO.builder()
                .id(log.getId())
                .fromStatus(log.getFromStatus() == null ? null : log.getFromStatus().name())
                .toStatus(log.getToStatus() == null ? null : log.getToStatus().name())
                .operatorType(log.getOperatorType() == null ? null : log.getOperatorType().name())
                .operatorId(log.getOperatorId())
                .changeReason(log.getChangeReason())
                .createdAt(log.getCreatedAt())
                .build();
    }
}
