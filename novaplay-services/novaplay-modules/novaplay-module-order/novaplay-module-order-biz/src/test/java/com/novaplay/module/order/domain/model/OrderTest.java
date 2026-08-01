package com.novaplay.module.order.domain.model;

import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.order.domain.enums.OperatorType;
import com.novaplay.module.order.domain.enums.OrderErrorCode;
import com.novaplay.module.order.domain.enums.OrderStatus;
import com.novaplay.module.order.domain.model.vo.OrderNo;
import com.novaplay.module.order.domain.model.vo.OrderSnapshot;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

class OrderTest {

  private Order pendingPayment() {
    LocalDateTime now = LocalDateTime.now();
    OrderSnapshot snapshot = OrderSnapshot.builder()
        .game(OrderSnapshot.GamePart.builder().gameId(1L).gameName("王者荣耀").build())
        .build();
    return OrderFactory.createPending(OrderNo.of("O1001"), 1L, 2L, null, 1L, 10L,
        com.novaplay.module.order.domain.enums.FulfillType.DIRECT, null,
        "PER_GAME", 1, 1000L, 0L, null, 0L, "备注", snapshot, now);
  }

  @Test
  @DisplayName("factory creates PENDING_PAYMENT order")
  void factory_defaults() {
    Order order = pendingPayment();
    assertThat(order.getStatus()).isEqualTo(OrderStatus.PENDING_PAYMENT);
    assertThat(order.getPayAmount()).isEqualTo(1000L);
    assertThat(order.getExpirePayAt()).isNotNull();
  }

  @Test
  @DisplayName("paySuccess transitions to PENDING_ACCEPT")
  void paySuccess() {
    Order order = pendingPayment();
    LocalDateTime now = LocalDateTime.now();
    order.paySuccess(now, OperatorType.SYSTEM, null);
    assertThat(order.getStatus()).isEqualTo(OrderStatus.PENDING_ACCEPT);
    assertThat(order.getPaidAt()).isEqualTo(now);
    assertThat(order.getExpireAcceptAt()).isEqualTo(now.plus(OrderFactory.ACCEPT_EXPIRE));
  }

  @Test
  @DisplayName("accept and service lifecycle")
  void serviceLifecycle() {
    Order order = pendingPayment();
    LocalDateTime now = LocalDateTime.now();
    order.paySuccess(now, OperatorType.SYSTEM, null);
    order.accept(now, OperatorType.COMPANION, 2L);
    assertThat(order.getStatus()).isEqualTo(OrderStatus.ACCEPTED);
    order.startService(now, OperatorType.COMPANION, 2L);
    assertThat(order.getStatus()).isEqualTo(OrderStatus.IN_SERVICE);
    order.finishService(now, OperatorType.COMPANION, 2L);
    assertThat(order.getStatus()).isEqualTo(OrderStatus.PENDING_CONFIRM);
    order.confirmComplete(now, OperatorType.USER, 1L);
    assertThat(order.getStatus()).isEqualTo(OrderStatus.PENDING_REVIEW);
    order.reviewComplete(now, OperatorType.USER, 1L);
    assertThat(order.getStatus()).isEqualTo(OrderStatus.COMPLETED);
  }

  @Test
  @DisplayName("cancel from PENDING_PAYMENT")
  void cancel() {
    Order order = pendingPayment();
    order.cancel(OperatorType.USER, 1L, "不想买了");
    assertThat(order.getStatus()).isEqualTo(OrderStatus.CANCELLED);
    assertThat(order.getCancelledAt()).isNotNull();
  }

  @Test
  @DisplayName("invalid cancel throws")
  void invalidCancel() {
    Order order = pendingPayment();
    LocalDateTime now = LocalDateTime.now();
    order.paySuccess(now, OperatorType.SYSTEM, null);
    order.accept(now, OperatorType.COMPANION, 2L);
    order.startService(now, OperatorType.COMPANION, 2L);
    order.finishService(now, OperatorType.COMPANION, 2L);
    BusinessException ex = assertThrows(BusinessException.class,
        () -> order.cancel(OperatorType.USER, 1L, "取消"));
    assertThat(ex.getCode()).isEqualTo(OrderErrorCode.INVALID_ORDER_STATUS.getCode());
  }
}
