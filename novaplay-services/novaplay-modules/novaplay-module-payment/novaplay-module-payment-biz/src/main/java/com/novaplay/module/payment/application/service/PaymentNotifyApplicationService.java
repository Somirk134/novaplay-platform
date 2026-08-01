package com.novaplay.module.payment.application.service;

import com.novaplay.common.event.DomainEventPublisher;
import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.payment.application.command.HandlePaymentNotifyCommand;
import com.novaplay.module.payment.domain.enums.NotifyVerifyResult;
import com.novaplay.module.payment.domain.enums.PayChannel;
import com.novaplay.module.payment.domain.enums.PaymentErrorCode;
import com.novaplay.module.payment.domain.event.PaymentNotifyReceivedEvent;
import com.novaplay.module.payment.domain.event.PaymentSuccessEvent;
import com.novaplay.module.payment.domain.event.RefundSuccessEvent;
import com.novaplay.module.payment.domain.gateway.PaymentCacheGateway;
import com.novaplay.module.payment.domain.model.NotifyLog;
import com.novaplay.module.payment.domain.model.Payment;
import com.novaplay.module.payment.domain.model.RefundOrder;
import com.novaplay.module.payment.domain.repository.NotifyLogRepository;
import com.novaplay.module.payment.domain.repository.PaymentRepository;
import com.novaplay.module.payment.domain.repository.RefundRepository;
import com.novaplay.module.payment.infrastructure.support.SignatureVerifier;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDateTime;

@Service
@Profile("!standalone")
@RequiredArgsConstructor
public class PaymentNotifyApplicationService {

    private final PaymentRepository paymentRepository;
    private final RefundRepository refundRepository;
    private final NotifyLogRepository notifyLogRepository;
    private final SignatureVerifier signatureVerifier;
    private final PaymentCacheGateway cacheGateway;
    private final DomainEventPublisher eventPublisher;
    private final Clock clock;

    @Transactional(rollbackFor = Exception.class)
    public String handlePaymentNotify(HandlePaymentNotifyCommand cmd) {
        PayChannel channel = PayChannel.valueOf(cmd.getChannel());
        boolean verified = signatureVerifier.verify(channel, cmd.getNotifyBody(), cmd.getSignature());
        NotifyVerifyResult verifyResult = verified ? NotifyVerifyResult.SUCCESS : NotifyVerifyResult.FAILED;

        Payment payment = paymentRepository.findByPaymentNo(cmd.getPaymentNo())
                .orElseThrow(() -> new BusinessException(PaymentErrorCode.PAYMENT_NOT_FOUND));

        if (payment.getStatus().name().equals("SUCCESS")) {
            saveNotifyLog(payment.getId(), cmd.getNotifyBody(), NotifyVerifyResult.DUPLICATE);
            return "DUPLICATE";
        }

        if (!verified) {
            saveNotifyLog(payment.getId(), cmd.getNotifyBody(), verifyResult);
            throw new BusinessException(PaymentErrorCode.SIGNATURE_VERIFY_FAILED);
        }

        if (cmd.isRefundNotify()) {
            return handleRefundNotify(payment, cmd);
        }

        LocalDateTime now = LocalDateTime.now(clock);
        payment.paySuccess(cmd.getChannelTradeNo(), now);
        paymentRepository.update(payment);
        evictAll(payment);
        saveNotifyLog(payment.getId(), cmd.getNotifyBody(), verifyResult);
        eventPublisher.publish(new PaymentNotifyReceivedEvent(payment.getId(),
                payment.getPaymentNo().value(), cmd.getChannel(), verifyResult.name()));
        eventPublisher.publish(new PaymentSuccessEvent(payment.getId(), payment.getPaymentNo().value(),
                payment.getOrderId(), payment.getUserId(), payment.getPayAmount()));
        return "SUCCESS";
    }

    private String handleRefundNotify(Payment payment, HandlePaymentNotifyCommand cmd) {
        RefundOrder refund = refundRepository.findByOrderId(payment.getOrderId())
                .orElseThrow(() -> new BusinessException(PaymentErrorCode.REFUND_NOT_FOUND));
        LocalDateTime now = LocalDateTime.now(clock);
        refund.refundSuccess(cmd.getChannelTradeNo(), now);
        refundRepository.update(refund);
        saveNotifyLog(payment.getId(), cmd.getNotifyBody(), NotifyVerifyResult.SUCCESS);
        cacheGateway.evictRefund(refund.getId());
        cacheGateway.evictByOrder(payment.getOrderId());
        eventPublisher.publish(new RefundSuccessEvent(refund.getId(), refund.getRefundNo().value(),
                payment.getOrderId(), refund.getRefundAmount()));
        return "SUCCESS";
    }

    private void saveNotifyLog(Long paymentId, String body, NotifyVerifyResult result) {
        notifyLogRepository.save(NotifyLog.record(paymentId, body, result));
        cacheGateway.evictNotify(paymentId);
    }

    private void evictAll(Payment payment) {
        cacheGateway.evictPayment(payment.getId());
        cacheGateway.evictByOrder(payment.getOrderId());
    }
}
