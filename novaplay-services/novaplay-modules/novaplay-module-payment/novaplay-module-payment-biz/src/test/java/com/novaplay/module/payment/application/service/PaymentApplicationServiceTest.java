package com.novaplay.module.payment.application.service;

import com.novaplay.common.event.DomainEventPublisher;
import com.novaplay.common.id.IdService;
import com.novaplay.module.payment.application.command.CreatePaymentCommand;
import com.novaplay.module.payment.domain.channel.PaymentChannelStrategy;
import com.novaplay.module.payment.domain.enums.PayChannel;
import com.novaplay.module.payment.domain.enums.PaymentStatus;
import com.novaplay.module.payment.domain.gateway.OrderGateway;
import com.novaplay.module.payment.domain.gateway.PaymentCacheGateway;
import com.novaplay.module.payment.domain.gateway.WalletGateway;
import com.novaplay.module.payment.domain.model.Payment;
import com.novaplay.module.payment.domain.repository.PaymentChannelRepository;
import com.novaplay.module.payment.domain.repository.PaymentRepository;
import com.novaplay.module.payment.domain.service.PaymentDomainService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PaymentApplicationServiceTest {

    @Mock private PaymentRepository paymentRepository;
    @Mock private PaymentChannelRepository channelRepository;
    @Mock private PaymentDomainService paymentDomainService;
    @Mock private OrderGateway orderGateway;
    @Mock private WalletGateway walletGateway;
    @Mock private PaymentCacheGateway cacheGateway;
    @Mock private PaymentChannelStrategy channelStrategy;
    @Mock private DomainEventPublisher eventPublisher;
    @Mock private IdService idService;
    private final Clock clock = Clock.fixed(Instant.parse("2026-08-01T00:00:00Z"), ZoneId.of("UTC"));

    private PaymentApplicationService service() {
        return new PaymentApplicationService(paymentRepository, channelRepository, paymentDomainService,
                orderGateway, walletGateway, cacheGateway, channelStrategy, eventPublisher, idService, clock);
    }

    @Test
    @DisplayName("createPayment creates pending payment")
    void createPayment() {
        when(idService.nextIdStr()).thenReturn("12345");
        when(paymentRepository.save(any())).thenAnswer(inv -> {
            Payment p = inv.getArgument(0);
            return Payment.builder()
                    .id(100L)
                    .paymentNo(p.getPaymentNo())
                    .orderId(p.getOrderId())
                    .userId(p.getUserId())
                    .status(PaymentStatus.PENDING)
                    .payAmount(p.getPayAmount())
                    .balanceAmount(p.getBalanceAmount())
                    .build();
        });

        CreatePaymentCommand cmd = new CreatePaymentCommand();
        cmd.setOrderId(1L);
        cmd.setUserId(100L);
        cmd.setPayAmount(1000L);
        cmd.setPayChannel(PayChannel.WECHAT);

        String paymentNo = service().createPayment(cmd);

        assertThat(paymentNo).isEqualTo("P12345");
        verify(orderGateway).assertOrderExists(1L);
        verify(paymentDomainService).assertNoActivePayment(1L);
        verify(eventPublisher).publish(any());
    }
}
