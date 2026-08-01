package com.novaplay.module.payment.application.service;

import com.novaplay.common.event.DomainEventPublisher;
import com.novaplay.common.exception.BusinessException;
import com.novaplay.common.id.IdService;
import com.novaplay.module.payment.application.command.ApplyRefundCommand;
import com.novaplay.module.payment.application.assembler.RefundAssembler;
import com.novaplay.module.payment.application.dto.RefundDetailDTO;
import com.novaplay.module.payment.application.query.RefundDetailQuery;
import com.novaplay.module.payment.domain.channel.PaymentChannelStrategy;
import com.novaplay.module.payment.domain.channel.dto.ChannelPayRequest;
import com.novaplay.module.payment.domain.channel.dto.ChannelPayResponse;
import com.novaplay.module.payment.domain.enums.PaymentErrorCode;
import com.novaplay.module.payment.domain.enums.RefundType;
import com.novaplay.module.payment.domain.event.RefundCreatedEvent;
import com.novaplay.module.payment.domain.event.RefundFailedEvent;
import com.novaplay.module.payment.domain.event.RefundSuccessEvent;
import com.novaplay.module.payment.domain.gateway.PaymentCacheGateway;
import com.novaplay.module.payment.domain.model.Payment;
import com.novaplay.module.payment.domain.model.PaymentChannelConfig;
import com.novaplay.module.payment.domain.model.PaymentFactory;
import com.novaplay.module.payment.domain.model.RefundOrder;
import com.novaplay.module.payment.domain.model.vo.RefundNo;
import com.novaplay.module.payment.domain.repository.PaymentChannelRepository;
import com.novaplay.module.payment.domain.repository.PaymentRepository;
import com.novaplay.module.payment.domain.repository.RefundRepository;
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
public class RefundApplicationService {

    private static final String REFUND_NO_PREFIX = "R";

    private final PaymentRepository paymentRepository;
    private final RefundRepository refundRepository;
    private final PaymentChannelRepository channelRepository;
    private final PaymentDomainService paymentDomainService;
    private final PaymentChannelStrategy channelStrategy;
    private final PaymentCacheGateway cacheGateway;
    private final DomainEventPublisher eventPublisher;
    private final IdService idService;
    private final Clock clock;

    @Transactional(rollbackFor = Exception.class)
    public String applyRefund(ApplyRefundCommand cmd) {
        Payment payment = paymentDomainService.requirePaymentByOrderId(cmd.getOrderId());
        if (!payment.canRefund()) {
            throw new BusinessException(PaymentErrorCode.INVALID_PAYMENT_STATUS);
        }

        refundRepository.findByOrderId(cmd.getOrderId()).ifPresent(existing -> {
            if (existing.getStatus().name().equals("PENDING") || existing.getStatus().name().equals("SUCCESS")) {
                throw new BusinessException(PaymentErrorCode.DUPLICATE_REFUND);
            }
        });

        long refundAmount = cmd.getRefundAmount() == null ? payment.getPayAmount() : cmd.getRefundAmount();
        RefundType refundType = cmd.getRefundType() == null ? RefundType.FULL : cmd.getRefundType();
        String idempotentKey = cmd.getIdempotentKey() == null
                ? "pay:refund:" + cmd.getOrderId() : cmd.getIdempotentKey();
        LocalDateTime now = LocalDateTime.now(clock);
        String refundNo = REFUND_NO_PREFIX + idService.nextIdStr();

        RefundOrder refund = PaymentFactory.createRefund(RefundNo.of(refundNo), payment.getId(),
                payment.getOrderId(), refundAmount, refundType, cmd.getRefundReason(),
                idempotentKey, now);
        refund = refundRepository.save(refund);
        eventPublisher.publish(new RefundCreatedEvent(refund.getId(), refundNo, payment.getId(),
                payment.getOrderId(), refundAmount));

        PaymentChannelConfig config = channelRepository.findByChannel(payment.getPayChannel())
                .orElseThrow(() -> new BusinessException(PaymentErrorCode.CHANNEL_NOT_FOUND));

        ChannelPayRequest request = ChannelPayRequest.builder()
                .paymentNo(payment.getPaymentNo().value())
                .refundNo(refundNo)
                .orderId(payment.getOrderId())
                .amount(refundAmount)
                .channel(payment.getPayChannel())
                .appId(config.getAppId())
                .configJson(config.getConfigJson())
                .build();

        ChannelPayResponse response = channelStrategy.refund(payment.getPayChannel(), request);
        if (response.isSuccess()) {
            refund.refundSuccess(response.getChannelRefundNo(), now);
            refundRepository.update(refund);
            cacheGateway.evictRefund(refund.getId());
            cacheGateway.evictByOrder(payment.getOrderId());
            eventPublisher.publish(new RefundSuccessEvent(refund.getId(), refundNo,
                    payment.getOrderId(), refundAmount));
        } else {
            refund.refundFailed();
            refundRepository.update(refund);
            eventPublisher.publish(new RefundFailedEvent(refund.getId(), refundNo, payment.getOrderId()));
        }

        return refundNo;
    }

    public RefundDetailDTO getDetail(RefundDetailQuery query) {
        RefundOrder refund = paymentDomainService.requireRefund(query.getRefundId());
        return RefundAssembler.toDetailDTO(refund);
    }
}
