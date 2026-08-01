package com.novaplay.module.payment.domain.model;

import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.payment.domain.enums.PayChannel;
import com.novaplay.module.payment.domain.enums.PaymentErrorCode;
import com.novaplay.module.payment.domain.enums.PaymentStatus;
import com.novaplay.module.payment.domain.model.vo.PaymentNo;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PaymentTest {

    private Payment pendingPayment() {
        LocalDateTime now = LocalDateTime.now();
        return PaymentFactory.createPending(PaymentNo.of("P1001"), 1L, 100L,
                1000L, 1000L, 0L, 0L, 1000L, PayChannel.WECHAT,
                com.novaplay.module.payment.domain.enums.PayScene.APP,
                "key-1", now);
    }

    @Test
    @DisplayName("factory creates PENDING payment")
    void factory_defaults() {
        Payment payment = pendingPayment();
        assertThat(payment.getStatus()).isEqualTo(PaymentStatus.PENDING);
        assertThat(payment.getPayAmount()).isEqualTo(1000L);
        assertThat(payment.getExpireAt()).isNotNull();
    }

    @Test
    @DisplayName("paySuccess transitions to SUCCESS")
    void paySuccess() {
        Payment payment = pendingPayment();
        LocalDateTime now = LocalDateTime.now();
        payment.paySuccess("WX123", now);
        assertThat(payment.getStatus()).isEqualTo(PaymentStatus.SUCCESS);
        assertThat(payment.getChannelTradeNo()).isEqualTo("WX123");
        assertThat(payment.getPaidAt()).isEqualTo(now);
    }

    @Test
    @DisplayName("close from PENDING")
    void close() {
        Payment payment = pendingPayment();
        payment.close();
        assertThat(payment.getStatus()).isEqualTo(PaymentStatus.CLOSED);
    }

    @Test
    @DisplayName("invalid paySuccess throws")
    void invalidPaySuccess() {
        Payment payment = pendingPayment();
        payment.paySuccess("WX123", LocalDateTime.now());
        BusinessException ex = assertThrows(BusinessException.class,
                () -> payment.paySuccess("WX456", LocalDateTime.now()));
        assertThat(ex.getCode()).isEqualTo(PaymentErrorCode.INVALID_PAYMENT_STATUS.getCode());
    }

    @Test
    @DisplayName("canRefund only when SUCCESS")
    void canRefund() {
        Payment payment = pendingPayment();
        assertThat(payment.canRefund()).isFalse();
        payment.paySuccess("WX123", LocalDateTime.now());
        assertThat(payment.canRefund()).isTrue();
    }
}
