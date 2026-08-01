package com.novaplay.module.payment.application.service;

import com.novaplay.common.event.DomainEventPublisher;
import com.novaplay.common.exception.BusinessException;
import com.novaplay.common.id.IdService;
import com.novaplay.module.payment.application.command.ClosePaymentCommand;
import com.novaplay.module.payment.application.command.CreatePaymentCommand;
import com.novaplay.module.payment.application.command.InitiatePayCommand;
import com.novaplay.module.payment.application.dto.ChannelPayResultDTO;
import com.novaplay.module.payment.domain.channel.PaymentChannelStrategy;
import com.novaplay.module.payment.domain.channel.dto.ChannelPayRequest;
import com.novaplay.module.payment.domain.channel.dto.ChannelPayResponse;
import com.novaplay.module.payment.domain.enums.PayChannel;
import com.novaplay.module.payment.domain.enums.PayScene;
import com.novaplay.module.payment.domain.enums.PaymentErrorCode;
import com.novaplay.module.payment.domain.event.PaymentClosedEvent;
import com.novaplay.module.payment.domain.event.PaymentCreatedEvent;
import com.novaplay.module.payment.domain.gateway.OrderGateway;
import com.novaplay.module.payment.domain.gateway.PaymentCacheGateway;
import com.novaplay.module.payment.domain.gateway.WalletGateway;
import com.novaplay.module.payment.domain.model.Payment;
import com.novaplay.module.payment.domain.model.PaymentChannelConfig;
import com.novaplay.module.payment.domain.model.PaymentFactory;
import com.novaplay.module.payment.domain.model.vo.PaymentNo;
import com.novaplay.module.payment.domain.repository.PaymentChannelRepository;
import com.novaplay.module.payment.domain.repository.PaymentRepository;
import com.novaplay.module.payment.domain.service.PaymentDomainService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDateTime;

@Service
@Profile("!standalone")
@RequiredArgsConstructor
public class PaymentApplicationService {

    private static final String PAYMENT_NO_PREFIX = "P";

    private final PaymentRepository paymentRepository;
    private final PaymentChannelRepository channelRepository;
    private final PaymentDomainService paymentDomainService;
    private final OrderGateway orderGateway;
    private final WalletGateway walletGateway;
    private final PaymentCacheGateway cacheGateway;
    private final PaymentChannelStrategy channelStrategy;
    private final DomainEventPublisher eventPublisher;
    private final IdService idService;
    private final Clock clock;

    @Transactional(rollbackFor = Exception.class)
    public String createPayment(CreatePaymentCommand cmd) {
        orderGateway.assertOrderExists(cmd.getOrderId());
        paymentDomainService.assertNoActivePayment(cmd.getOrderId());

        long totalAmount = cmd.getTotalAmount() == null ? cmd.getPayAmount() : cmd.getTotalAmount();
        long payAmount = cmd.getPayAmount() == null ? 0L : cmd.getPayAmount();
        long discountAmount = cmd.getDiscountAmount() == null ? 0L : cmd.getDiscountAmount();
        long balanceAmount = cmd.getBalanceAmount() == null ? 0L : cmd.getBalanceAmount();
        long thirdAmount = cmd.getThirdAmount() == null ? Math.max(0L, payAmount - balanceAmount) : cmd.getThirdAmount();
        PayChannel channel = cmd.getPayChannel() == null ? PayChannel.WECHAT : cmd.getPayChannel();
        PayScene scene = cmd.getPayScene() == null ? PayScene.APP : cmd.getPayScene();
        String idempotentKey = cmd.getIdempotentKey() == null
                ? "pay:create:" + cmd.getOrderId() : cmd.getIdempotentKey();

        if (payAmount <= 0) {
            throw new BusinessException(PaymentErrorCode.AMOUNT_INVALID);
        }

        LocalDateTime now = LocalDateTime.now(clock);
        String paymentNo = PAYMENT_NO_PREFIX + idService.nextIdStr();
        Payment payment = PaymentFactory.createPending(PaymentNo.of(paymentNo), cmd.getOrderId(),
                cmd.getUserId(), totalAmount, payAmount, discountAmount, balanceAmount, thirdAmount,
                channel, scene, idempotentKey, now);

        if (balanceAmount > 0) {
            walletGateway.freezeBalance(cmd.getUserId(), cmd.getOrderId(), balanceAmount);
        }

        payment = paymentRepository.save(payment);
        evictAll(payment);
        eventPublisher.publish(new PaymentCreatedEvent(payment.getId(), paymentNo, cmd.getOrderId(),
                cmd.getUserId(), payAmount));
        return paymentNo;
    }

    @Transactional(rollbackFor = Exception.class)
    public ChannelPayResultDTO initiatePay(InitiatePayCommand cmd) {
        Payment payment = paymentDomainService.requirePayment(cmd.getPaymentId());
        payment.initiatePay();

        PaymentChannelConfig config = channelRepository.findByChannel(payment.getPayChannel())
                .orElseThrow(() -> new BusinessException(PaymentErrorCode.CHANNEL_NOT_FOUND));
        if (!config.isEnabled()) {
            throw new BusinessException(PaymentErrorCode.CHANNEL_DISABLED);
        }

        ChannelPayRequest request = ChannelPayRequest.builder()
                .paymentNo(payment.getPaymentNo().value())
                .orderId(payment.getOrderId())
                .userId(payment.getUserId())
                .amount(payment.getThirdAmount() > 0 ? payment.getThirdAmount() : payment.getPayAmount())
                .channel(payment.getPayChannel())
                .scene(cmd.getPayScene() == null ? payment.getPayScene() : cmd.getPayScene())
                .appId(config.getAppId())
                .configJson(config.getConfigJson())
                .build();

        ChannelPayResponse response = channelStrategy.pay(payment.getPayChannel(), request);
        return ChannelPayResultDTO.builder()
                .paymentNo(payment.getPaymentNo().value())
                .payChannel(payment.getPayChannel().name())
                .payInfo(response.getPayInfo())
                .channelTradeNo(response.getChannelTradeNo())
                .success(response.isSuccess())
                .errorMessage(response.getErrorMessage())
                .build();
    }

    @Transactional(rollbackFor = Exception.class)
    public void closePayment(ClosePaymentCommand cmd) {
        Payment payment = paymentDomainService.requirePaymentByOrderId(cmd.getOrderId());
        payment.close();
        if (payment.getBalanceAmount() > 0) {
            walletGateway.unfreezeBalance(payment.getUserId(), payment.getOrderId(), payment.getBalanceAmount());
        }
        paymentRepository.update(payment);
        evictAll(payment);
        eventPublisher.publish(new PaymentClosedEvent(payment.getId(), payment.getPaymentNo().value(),
                payment.getOrderId()));
    }

    private void evictAll(Payment payment) {
        cacheGateway.evictPayment(payment.getId());
        cacheGateway.evictByOrder(payment.getOrderId());
        if (payment.getIdempotentKey() != null) {
            cacheGateway.evictIdempotent(payment.getIdempotentKey());
        }
    }
}
