package com.novaplay.module.order.domain.model;

import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.order.domain.enums.FulfillType;
import com.novaplay.module.order.domain.enums.OperatorType;
import com.novaplay.module.order.domain.enums.OrderErrorCode;
import com.novaplay.module.order.domain.enums.OrderStatus;
import com.novaplay.module.order.domain.model.vo.OrderNo;
import com.novaplay.module.order.domain.model.vo.OrderSnapshot;
import com.novaplay.module.order.domain.service.OrderStateMachine;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class Order {

    private Long id;
    private OrderNo orderNo;
    private Long userId;
    private Long companionId;
    private Long studioId;
    private Long gameId;
    private Long serviceId;
    private FulfillType fulfillType;
    private Long demandId;
    private OrderStatus status;
    private String pricingType;
    private Integer quantity;
    private Long unitPrice;
    private Long totalAmount;
    private Long discountAmount;
    private Long couponId;
    private Long pointDeductAmount;
    private Long payAmount;
    private BigDecimal platformFeeRate;
    private Long platformFee;
    private String userRemark;
    private String rejectReason;
    private LocalDateTime paidAt;
    private LocalDateTime acceptedAt;
    private LocalDateTime serviceStartAt;
    private LocalDateTime serviceEndAt;
    private LocalDateTime confirmedAt;
    private LocalDateTime completedAt;
    private LocalDateTime cancelledAt;
    private LocalDateTime expirePayAt;
    private LocalDateTime expireAcceptAt;
    private boolean abnormal;
    private OrderSnapshot snapshot;
    @Builder.Default
    private List<OrderItem> items = new ArrayList<>();
    @Builder.Default
    private List<OrderStatusLog> statusLogs = new ArrayList<>();
    private LocalDateTime createdAt;

    public List<OrderStatusLog> drainStatusLogs() {
        List<OrderStatusLog> logs = new ArrayList<>(statusLogs);
        statusLogs.clear();
        return logs;
    }

    public void moveToPendingPayment(OperatorType operatorType, Long operatorId) {
        transition(OrderStatus.PENDING_PAYMENT, operatorType, operatorId, "进入待支付");
    }

    public void cancel(OperatorType operatorType, Long operatorId, String reason) {
        if (status != OrderStatus.PENDING_PAYMENT && status != OrderStatus.PENDING_ACCEPT
                && status != OrderStatus.ACCEPTED) {
            throw new BusinessException(OrderErrorCode.INVALID_ORDER_STATUS);
        }
        transition(OrderStatus.CANCELLED, operatorType, operatorId, reason);
        cancelledAt = LocalDateTime.now();
    }

    public void paySuccess(LocalDateTime at, OperatorType operatorType, Long operatorId) {
        if (status != OrderStatus.PENDING_PAYMENT) {
            throw new BusinessException(OrderErrorCode.INVALID_ORDER_STATUS);
        }
        transition(OrderStatus.PAID, operatorType, operatorId, "支付成功");
        paidAt = at;
        expireAcceptAt = at.plus(OrderFactory.ACCEPT_EXPIRE);
        transition(OrderStatus.PENDING_ACCEPT, operatorType, operatorId, "等待接单");
    }

    public void payFailed(OperatorType operatorType, Long operatorId, String reason) {
        if (status != OrderStatus.PENDING_PAYMENT) {
            throw new BusinessException(OrderErrorCode.INVALID_ORDER_STATUS);
        }
        transition(OrderStatus.CANCELLED, operatorType, operatorId, reason == null ? "支付失败" : reason);
        cancelledAt = LocalDateTime.now();
    }

    public void waitAccept(OperatorType operatorType, Long operatorId) {
        if (status != OrderStatus.PAID) {
            throw new BusinessException(OrderErrorCode.INVALID_ORDER_STATUS);
        }
        transition(OrderStatus.PENDING_ACCEPT, operatorType, operatorId, "等待接单");
    }

    public void accept(LocalDateTime at, OperatorType operatorType, Long operatorId) {
        if (status != OrderStatus.PENDING_ACCEPT) {
            throw new BusinessException(OrderErrorCode.INVALID_ORDER_STATUS);
        }
        transition(OrderStatus.ACCEPTED, operatorType, operatorId, "已接单");
        acceptedAt = at;
    }

    public void reject(String reason, OperatorType operatorType, Long operatorId) {
        if (status != OrderStatus.PENDING_ACCEPT) {
            throw new BusinessException(OrderErrorCode.INVALID_ORDER_STATUS);
        }
        rejectReason = reason;
        transition(OrderStatus.REJECTED, operatorType, operatorId, reason);
        transition(OrderStatus.REFUNDING, OperatorType.SYSTEM, null, "拒单退款");
    }

    public void startService(LocalDateTime at, OperatorType operatorType, Long operatorId) {
        if (status != OrderStatus.ACCEPTED) {
            throw new BusinessException(OrderErrorCode.INVALID_ORDER_STATUS);
        }
        transition(OrderStatus.IN_SERVICE, operatorType, operatorId, "服务开始");
        serviceStartAt = at;
    }

    public void finishService(LocalDateTime at, OperatorType operatorType, Long operatorId) {
        if (status != OrderStatus.IN_SERVICE) {
            throw new BusinessException(OrderErrorCode.INVALID_ORDER_STATUS);
        }
        transition(OrderStatus.PENDING_CONFIRM, operatorType, operatorId, "服务结束");
        serviceEndAt = at;
    }

    public void confirmComplete(LocalDateTime at, OperatorType operatorType, Long operatorId) {
        if (status != OrderStatus.PENDING_CONFIRM) {
            throw new BusinessException(OrderErrorCode.INVALID_ORDER_STATUS);
        }
        transition(OrderStatus.PENDING_REVIEW, operatorType, operatorId, "待评价");
        confirmedAt = at;
    }

    public void reviewComplete(LocalDateTime at, OperatorType operatorType, Long operatorId) {
        if (status != OrderStatus.PENDING_REVIEW) {
            throw new BusinessException(OrderErrorCode.INVALID_ORDER_STATUS);
        }
        transition(OrderStatus.COMPLETED, operatorType, operatorId, "评价完成");
        completedAt = at;
    }

    public void applyRefund(OperatorType operatorType, Long operatorId, String reason) {
        if (status != OrderStatus.PAID && status != OrderStatus.PENDING_ACCEPT
                && status != OrderStatus.ACCEPTED && status != OrderStatus.IN_SERVICE
                && status != OrderStatus.PENDING_CONFIRM && status != OrderStatus.COMPLETED
                && status != OrderStatus.CANCELLED && status != OrderStatus.REJECTED
                && status != OrderStatus.DISPUTING) {
            throw new BusinessException(OrderErrorCode.INVALID_ORDER_STATUS);
        }
        transition(OrderStatus.REFUNDING, operatorType, operatorId, reason);
    }

    public void refundSuccess(OperatorType operatorType, Long operatorId) {
        if (status != OrderStatus.REFUNDING) {
            throw new BusinessException(OrderErrorCode.INVALID_ORDER_STATUS);
        }
        transition(OrderStatus.REFUNDED, operatorType, operatorId, "退款成功");
    }

    public void refundFailed(OperatorType operatorType, Long operatorId, String reason) {
        if (status != OrderStatus.REFUNDING) {
            throw new BusinessException(OrderErrorCode.INVALID_ORDER_STATUS);
        }
        recordLog(status, status, operatorType, operatorId, reason == null ? "退款失败" : reason);
    }

    public void close(OperatorType operatorType, Long operatorId, String reason) {
        if (status != OrderStatus.REFUNDED && status != OrderStatus.EXPIRED && status != OrderStatus.COMPLETED) {
            throw new BusinessException(OrderErrorCode.INVALID_ORDER_STATUS);
        }
        transition(OrderStatus.CLOSED, operatorType, operatorId, reason);
    }

    public void expire(OperatorType operatorType, Long operatorId, String reason) {
        if (status != OrderStatus.PENDING_PAYMENT && status != OrderStatus.PENDING_ACCEPT) {
            throw new BusinessException(OrderErrorCode.INVALID_ORDER_STATUS);
        }
        transition(OrderStatus.EXPIRED, operatorType, operatorId, reason);
    }

    public void timeoutClose(OperatorType operatorType, Long operatorId) {
        if (status != OrderStatus.EXPIRED) {
            throw new BusinessException(OrderErrorCode.INVALID_ORDER_STATUS);
        }
        transition(OrderStatus.CLOSED, operatorType, operatorId, "超时关闭");
    }

    public void complete(OperatorType operatorType, Long operatorId) {
        reviewComplete(LocalDateTime.now(), operatorType, operatorId);
    }

    public boolean isPaid() {
        return paidAt != null;
    }

    public boolean isTerminal() {
        return status == OrderStatus.COMPLETED || status == OrderStatus.CLOSED
                || status == OrderStatus.CANCELLED || status == OrderStatus.REFUNDED;
    }

    public List<OrderItem> getItems() {
        return Collections.unmodifiableList(items);
    }

    private void transition(OrderStatus to, OperatorType operatorType, Long operatorId, String reason) {
        OrderStateMachine.assertTransition(status, to);
        recordLog(status, to, operatorType, operatorId, reason);
        status = to;
    }

    private void recordLog(OrderStatus from, OrderStatus to, OperatorType operatorType,
                           Long operatorId, String reason) {
        statusLogs.add(OrderStatusLog.of(id, from, to, operatorType, operatorId, reason));
    }
}
