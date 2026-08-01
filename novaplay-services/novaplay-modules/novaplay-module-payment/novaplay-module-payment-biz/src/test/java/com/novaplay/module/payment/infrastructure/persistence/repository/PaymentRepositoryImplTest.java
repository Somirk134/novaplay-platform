package com.novaplay.module.payment.infrastructure.persistence.repository;

import com.novaplay.module.payment.domain.enums.PayChannel;
import com.novaplay.module.payment.domain.enums.PaymentStatus;
import com.novaplay.module.payment.domain.model.Payment;
import com.novaplay.module.payment.domain.model.PaymentFactory;
import com.novaplay.module.payment.domain.model.vo.PaymentNo;
import com.novaplay.module.payment.infrastructure.persistence.dataobject.PayPaymentOrderDO;
import com.novaplay.module.payment.infrastructure.persistence.mapper.PayPaymentDetailMapper;
import com.novaplay.module.payment.infrastructure.persistence.mapper.PayPaymentOrderMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PaymentRepositoryImplTest {

    @Mock private PayPaymentOrderMapper paymentMapper;
    @Mock private PayPaymentDetailMapper detailMapper;
    @InjectMocks private PaymentRepositoryImpl repository;

    private PayPaymentOrderDO fullRow() {
        PayPaymentOrderDO d = new PayPaymentOrderDO();
        d.setId(1L);
        d.setPaymentNo("P001");
        d.setOrderId(10L);
        d.setUserId(100L);
        d.setTotalAmount(1000L);
        d.setPayAmount(1000L);
        d.setDiscountAmount(0L);
        d.setBalanceAmount(0L);
        d.setThirdAmount(1000L);
        d.setPayChannel(PayChannel.WECHAT.name());
        d.setStatus(PaymentStatus.PENDING.name());
        return d;
    }

    @Test
    @DisplayName("findById maps domain aggregate")
    void findById() {
        when(paymentMapper.selectById(1L)).thenReturn(fullRow());
        when(detailMapper.selectList(any())).thenReturn(List.of());
        Optional<Payment> found = repository.findById(1L);
        assertThat(found).isPresent();
        assertThat(found.get().getStatus()).isEqualTo(PaymentStatus.PENDING);
        assertThat(found.get().getPaymentNo().value()).isEqualTo("P001");
    }

    @Test
    @DisplayName("update projects aggregate to DO")
    void update() {
        Payment payment = PaymentFactory.createPending(PaymentNo.of("P001"), 10L, 100L,
                1000L, 1000L, 0L, 0L, 1000L, PayChannel.WECHAT,
                com.novaplay.module.payment.domain.enums.PayScene.APP,
                "key-1", LocalDateTime.now());
        Payment built = Payment.builder().id(1L).paymentNo(payment.getPaymentNo())
                .orderId(payment.getOrderId()).userId(payment.getUserId())
                .totalAmount(payment.getTotalAmount()).payAmount(payment.getPayAmount())
                .discountAmount(payment.getDiscountAmount()).balanceAmount(payment.getBalanceAmount())
                .thirdAmount(payment.getThirdAmount()).payChannel(payment.getPayChannel())
                .payScene(payment.getPayScene()).status(payment.getStatus())
                .idempotentKey(payment.getIdempotentKey()).expireAt(payment.getExpireAt())
                .createdAt(payment.getCreatedAt()).details(payment.getDetails()).build();
        repository.update(built);
        ArgumentCaptor<PayPaymentOrderDO> captor = ArgumentCaptor.forClass(PayPaymentOrderDO.class);
        verify(paymentMapper).updateById(captor.capture());
        assertThat(captor.getValue().getStatus()).isEqualTo(PaymentStatus.PENDING.name());
    }
}
