package com.novaplay.module.order.application.service;

import com.novaplay.common.event.DomainEventPublisher;
import com.novaplay.common.exception.BusinessException;
import com.novaplay.common.id.IdService;
import com.novaplay.module.companion.api.dto.ServicePriceDTO;
import com.novaplay.module.order.application.command.*;
import com.novaplay.module.order.domain.enums.FulfillType;
import com.novaplay.module.order.domain.enums.OperatorType;
import com.novaplay.module.order.domain.enums.OrderErrorCode;
import com.novaplay.module.order.domain.event.*;
import com.novaplay.module.order.domain.gateway.*;
import com.novaplay.module.order.domain.model.Order;
import com.novaplay.module.order.domain.model.OrderStatusLog;
import com.novaplay.module.order.domain.model.OrderFactory;
import com.novaplay.module.order.domain.model.vo.OrderNo;
import com.novaplay.module.order.domain.model.vo.OrderSnapshot;
import com.novaplay.module.order.domain.repository.OrderRepository;
import com.novaplay.module.order.domain.service.OrderDomainService;
import com.novaplay.module.order.domain.service.OrderPricingService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
@Service
@RequiredArgsConstructor
public class OrderApplicationService {

    private static final String ORDER_NO_PREFIX = "O";

    private final OrderRepository orderRepository;
    private final OrderDomainService orderDomainService;
    private final UserGateway userGateway;
    private final CompanionGateway companionGateway;
    private final StudioGateway studioGateway;
    private final GameGateway gameGateway;
    private final PaymentGateway paymentGateway;
    private final WalletGateway walletGateway;
    private final ReviewGateway reviewGateway;
    private final StatisticsGateway statisticsGateway;
    private final OrderCacheGateway cacheGateway;
    private final DomainEventPublisher eventPublisher;
    private final IdService idService;
    private final Clock clock;

    @Transactional(rollbackFor = Exception.class)
    public Long create(CreateOrderCommand cmd) {
        FulfillType fulfillType = cmd.getFulfillType() == null ? FulfillType.DIRECT : cmd.getFulfillType();
        int quantity = cmd.getQuantity() == null || cmd.getQuantity() <= 0 ? 1 : cmd.getQuantity();
        long discountAmount = cmd.getDiscountAmount() == null ? 0L : cmd.getDiscountAmount();
        long pointDeductAmount = cmd.getPointDeductAmount() == null ? 0L : cmd.getPointDeductAmount();

        orderDomainService.assertCanCreate(cmd.getUserId(), cmd.getCompanionId(),
                cmd.getStudioId(), cmd.getGameId(), cmd.getServiceId());

        ServicePriceDTO price = companionGateway.findPrice(cmd.getServiceId(), cmd.getPricingType())
                .orElseThrow(() -> new BusinessException(OrderErrorCode.PRICE_NOT_FOUND));
        long unitPrice = price.getUnitPrice();

        OrderPricingService.PricingResult pricing = OrderPricingService.calculate(
                quantity, unitPrice, discountAmount, pointDeductAmount);
        OrderSnapshot snapshot = buildSnapshot(cmd, unitPrice, pricing);
        LocalDateTime now = LocalDateTime.now(clock);
        String orderNo = ORDER_NO_PREFIX + idService.nextIdStr();

        Order order = OrderFactory.createPending(OrderNo.of(orderNo), cmd.getUserId(), cmd.getCompanionId(),
                cmd.getStudioId(), cmd.getGameId(), cmd.getServiceId(), fulfillType, cmd.getDemandId(),
                cmd.getPricingType(), quantity, unitPrice, discountAmount, cmd.getCouponId(),
                pointDeductAmount, cmd.getUserRemark(), snapshot, now);

        order = orderRepository.save(order);
        Long savedOrderId = order.getId();
        List<OrderStatusLog> logs = order.drainStatusLogs();
        orderRepository.saveStatusLogs(logs.stream()
                .map(log -> OrderStatusLog.builder()
                        .orderId(savedOrderId)
                        .fromStatus(log.getFromStatus())
                        .toStatus(log.getToStatus())
                        .operatorType(log.getOperatorType())
                        .operatorId(log.getOperatorId())
                        .changeReason(log.getChangeReason())
                        .createdAt(log.getCreatedAt())
                        .build())
                .toList());

        paymentGateway.createPayment(order.getId(), orderNo, cmd.getUserId(), order.getPayAmount());
        statisticsGateway.recordOrderCreated(cmd.getUserId(), cmd.getCompanionId(), cmd.getStudioId());
        evictAll(order);
        eventPublisher.publish(new OrderCreatedEvent(order.getId(), orderNo, cmd.getUserId(), cmd.getCompanionId()));
        return order.getId();
    }

    @Transactional(rollbackFor = Exception.class)
    public void cancel(CancelOrderCommand cmd) {
        Order order = requireOrder(cmd.getOrderId());
        orderDomainService.assertUserCanOperate(order.getUserId(), cmd.getOperatorUserId());
        order.cancel(OperatorType.USER, cmd.getOperatorUserId(), cmd.getReason());
        persistAndPublishCancel(order, cmd.getOperatorUserId(), cmd.getReason());
    }

    @Transactional(rollbackFor = Exception.class)
    public void accept(AcceptOrderCommand cmd) {
        Order order = requireOrder(cmd.getOrderId());
        orderDomainService.assertCompanionCanOperate(order.getCompanionId(), cmd.getCompanionId());
        LocalDateTime now = LocalDateTime.now(clock);
        order.accept(now, OperatorType.COMPANION, cmd.getCompanionId());
        persist(order);
        evictAll(order);
        eventPublisher.publish(new OrderAcceptedEvent(order.getId(), order.getCompanionId()));
    }

    @Transactional(rollbackFor = Exception.class)
    public void reject(RejectOrderCommand cmd) {
        Order order = requireOrder(cmd.getOrderId());
        orderDomainService.assertCompanionCanOperate(order.getCompanionId(), cmd.getCompanionId());
        order.reject(cmd.getReason(), OperatorType.COMPANION, cmd.getCompanionId());
        paymentGateway.applyRefund(order.getId(), order.getPayAmount(), cmd.getReason());
        persist(order);
        evictAll(order);
        eventPublisher.publish(new OrderRefundAppliedEvent(order.getId(), order.getUserId(), cmd.getReason()));
    }

    @Transactional(rollbackFor = Exception.class)
    public void startService(StartServiceCommand cmd) {
        Order order = requireOrder(cmd.getOrderId());
        orderDomainService.assertCompanionCanOperate(order.getCompanionId(), cmd.getCompanionId());
        LocalDateTime now = LocalDateTime.now(clock);
        order.startService(now, OperatorType.COMPANION, cmd.getCompanionId());
        persist(order);
        evictAll(order);
        eventPublisher.publish(new OrderStartedEvent(order.getId(), order.getCompanionId()));
    }

    @Transactional(rollbackFor = Exception.class)
    public void finishService(FinishServiceCommand cmd) {
        Order order = requireOrder(cmd.getOrderId());
        orderDomainService.assertCompanionCanOperate(order.getCompanionId(), cmd.getCompanionId());
        LocalDateTime now = LocalDateTime.now(clock);
        order.finishService(now, OperatorType.COMPANION, cmd.getCompanionId());
        persist(order);
        evictAll(order);
        eventPublisher.publish(new OrderFinishedEvent(order.getId(), order.getCompanionId()));
    }

    @Transactional(rollbackFor = Exception.class)
    public void confirm(ConfirmOrderCommand cmd) {
        Order order = requireOrder(cmd.getOrderId());
        orderDomainService.assertUserCanOperate(order.getUserId(), cmd.getUserId());
        LocalDateTime now = LocalDateTime.now(clock);
        order.confirmComplete(now, OperatorType.USER, cmd.getUserId());
        persist(order);
        evictAll(order);
        reviewGateway.notifyPendingReview(order.getId(), order.getUserId(), order.getCompanionId());
    }

    @Transactional(rollbackFor = Exception.class)
    public void complete(CompleteOrderCommand cmd) {
        Order order = requireOrder(cmd.getOrderId());
        orderDomainService.assertUserCanOperate(order.getUserId(), cmd.getUserId());
        LocalDateTime now = LocalDateTime.now(clock);
        order.reviewComplete(now, OperatorType.USER, cmd.getUserId());
        long companionIncome = resolveCompanionIncome(order);
        walletGateway.settleIncome(order.getId(), order.getCompanionId(), order.getStudioId(),
                companionIncome, 0L);
        statisticsGateway.recordOrderCompleted(order.getUserId(), order.getCompanionId(),
                order.getStudioId(), order.getPayAmount());
        persist(order);
        evictAll(order);
        eventPublisher.publish(new OrderCompletedEvent(order.getId(), order.getCompanionId(),
                order.getStudioId(), companionIncome));
    }

    @Transactional(rollbackFor = Exception.class)
    public void applyRefund(ApplyRefundCommand cmd) {
        Order order = requireOrder(cmd.getOrderId());
        orderDomainService.assertUserCanOperate(order.getUserId(), cmd.getOperatorUserId());
        order.applyRefund(OperatorType.USER, cmd.getOperatorUserId(), cmd.getReason());
        paymentGateway.applyRefund(order.getId(), order.getPayAmount(), cmd.getReason());
        persist(order);
        evictAll(order);
        eventPublisher.publish(new OrderRefundAppliedEvent(order.getId(), order.getUserId(), cmd.getReason()));
    }

    @Transactional(rollbackFor = Exception.class)
    public void onPaymentSuccess(Long orderId) {
        Order order = requireOrder(orderId);
        LocalDateTime now = LocalDateTime.now(clock);
        order.paySuccess(now, OperatorType.SYSTEM, null);
        persist(order);
        walletGateway.freezeEscrow(orderId, order.getUserId(), order.getPayAmount());
        evictAll(order);
        eventPublisher.publish(new OrderPaidEvent(order.getId(), order.getOrderNo().value(),
                order.getUserId(), order.getCompanionId(), order.getPayAmount()));
    }

    @Transactional(rollbackFor = Exception.class)
    public void onRefundSuccess(Long orderId, Long refundAmount) {
        Order order = requireOrder(orderId);
        order.refundSuccess(OperatorType.SYSTEM, null);
        persist(order);
        walletGateway.releaseEscrow(orderId);
        evictAll(order);
        eventPublisher.publish(new OrderRefundSuccessEvent(orderId, order.getUserId(), refundAmount));
    }

    @Transactional(rollbackFor = Exception.class)
    public void close(CloseOrderCommand cmd) {
        Order order = requireOrder(cmd.getOrderId());
        order.close(OperatorType.SYSTEM, null, cmd.getReason());
        persist(order);
        evictAll(order);
        eventPublisher.publish(new OrderClosedEvent(order.getId()));
    }

    @Transactional(rollbackFor = Exception.class)
    public void onCompanionQuit(Long companionId) {
        // Mark abnormal active orders for companion - simplified: no-op for MVP batch
    }

    @Transactional(rollbackFor = Exception.class)
    public void onUserBanned(Long userId) {
        // Cancel pending payment orders for banned user - simplified stub
    }

    @Transactional(rollbackFor = Exception.class)
    public void onStudioDisabled(Long studioId) {
        // Handle studio disabled - simplified stub
    }

    private void persistAndPublishCancel(Order order, Long userId, String reason) {
        paymentGateway.cancelPayment(order.getId());
        persist(order);
        evictAll(order);
        eventPublisher.publish(new OrderCancelledEvent(order.getId(), userId, reason));
    }

    private void persist(Order order) {
        orderRepository.update(order);
        orderRepository.saveStatusLogs(order.drainStatusLogs());
    }

    private Order requireOrder(Long orderId) {
        return orderRepository.findById(orderId)
                .orElseThrow(() -> new BusinessException(OrderErrorCode.ORDER_NOT_FOUND));
    }

    private void evictAll(Order order) {
        cacheGateway.evictDetail(order.getId());
        cacheGateway.evictList(order.getUserId(), order.getCompanionId(), order.getStudioId());
        cacheGateway.evictUser(order.getUserId());
        cacheGateway.evictCompanion(order.getCompanionId());
        if (order.getStudioId() != null) {
            cacheGateway.evictStudio(order.getStudioId());
        }
        cacheGateway.evictStatistics(order.getUserId(), order.getCompanionId(), order.getStudioId());
    }

    private long resolveCompanionIncome(Order order) {
        if (order.getSnapshot() != null && order.getSnapshot().getPrice() != null
                && order.getSnapshot().getPrice().getCompanionIncome() != null) {
            return order.getSnapshot().getPrice().getCompanionIncome();
        }
        return Math.max(0L, order.getPayAmount() - order.getPlatformFee());
    }

    private OrderSnapshot buildSnapshot(CreateOrderCommand cmd, long unitPrice,
                                        OrderPricingService.PricingResult pricing) {
        OrderSnapshot.UserPart user = OrderSnapshot.UserPart.builder()
                .userId(cmd.getUserId())
                .userNo(userGateway.getUserNo(cmd.getUserId()))
                .nickname(userGateway.getNickname(cmd.getUserId()))
                .avatarUrl(userGateway.getAvatarUrl(cmd.getUserId()))
                .build();
        OrderSnapshot.CompanionPart companion = OrderSnapshot.CompanionPart.builder()
                .companionId(cmd.getCompanionId())
                .userId(companionGateway.getUserId(cmd.getCompanionId()))
                .companionNo(companionGateway.getCompanionNo(cmd.getCompanionId()))
                .nickname(companionGateway.getNickname(cmd.getCompanionId()))
                .avatarUrl(companionGateway.getAvatarUrl(cmd.getCompanionId()))
                .companionLevel(companionGateway.getCompanionLevel(cmd.getCompanionId()))
                .build();
        OrderSnapshot.StudioPart studio = null;
        if (cmd.getStudioId() != null) {
            studio = OrderSnapshot.StudioPart.builder()
                    .studioId(cmd.getStudioId())
                    .studioNo(studioGateway.getStudioNo(cmd.getStudioId()))
                    .studioName(studioGateway.getStudioName(cmd.getStudioId()))
                    .logoUrl(studioGateway.getLogoUrl(cmd.getStudioId()))
                    .build();
        }
        OrderSnapshot.GamePart game = OrderSnapshot.GamePart.builder()
                .gameId(cmd.getGameId())
                .gameCode(gameGateway.getGameCode(cmd.getGameId()))
                .gameName(gameGateway.getGameName(cmd.getGameId()))
                .iconUrl(gameGateway.getIconUrl(cmd.getGameId()))
                .build();
        OrderSnapshot.ServicePart service = OrderSnapshot.ServicePart.builder()
                .serviceId(cmd.getServiceId())
                .serviceNo(String.valueOf(cmd.getServiceId()))
                .serviceTitle(companionGateway.getServiceTitle(cmd.getServiceId()))
                .build();
        OrderSnapshot.PricePart price = OrderSnapshot.PricePart.builder()
                .pricingType(cmd.getPricingType())
                .quantity(cmd.getQuantity())
                .unitPrice(unitPrice)
                .totalAmount(pricing.totalAmount())
                .discountAmount(cmd.getDiscountAmount())
                .pointDeductAmount(cmd.getPointDeductAmount())
                .platformFeeRate(OrderPricingService.DEFAULT_PLATFORM_FEE_RATE)
                .platformFee(pricing.platformFee())
                .studioFee(pricing.studioFee())
                .companionIncome(pricing.companionIncome())
                .payAmount(pricing.payAmount())
                .build();
        return OrderSnapshot.builder()
                .user(user)
                .companion(companion)
                .studio(studio)
                .game(game)
                .service(service)
                .price(price)
                .build();
    }
}
