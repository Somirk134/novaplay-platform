package com.novaplay.module.wallet.infrastructure.mq;

import com.novaplay.common.event.EventEnvelope;
import com.novaplay.framework.mq.consumer.AbstractEventConsumer;
import com.novaplay.module.payment.api.event.PaymentEventTopics;
import com.novaplay.module.wallet.application.service.WalletApplicationService;
import com.novaplay.module.wallet.application.command.*;
import com.novaplay.module.wallet.domain.repository.SettlementRepository;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Slf4j
@Component("paymentSuccessConsumer")
@Profile("!standalone")
public class PaymentSuccessConsumer extends AbstractEventConsumer<PaymentSuccessConsumer.Payload> {
    public static final String QUEUE = "wallet.payment.success.queue";
    public static final String ROUTING_KEY = PaymentEventTopics.SUCCESS;

    private final WalletApplicationService applicationService;

    public PaymentSuccessConsumer(WalletApplicationService applicationService) {
        super(Payload.class);
        this.applicationService = applicationService;
    }

    @Override
    protected void handleEvent(EventEnvelope<Payload> envelope) {
        Payload payload = envelope.getPayload();

        if (payload == null || payload.getOrderId() == null) return;
        if (payload.getRechargeNo() != null) {
            applicationService.completeRecharge(payload.getRechargeNo(), payload.getPayAmount());
            return;
        }
        FreezeEscrowCommand cmd = new FreezeEscrowCommand();
        cmd.setOrderId(payload.getOrderId());
        cmd.setUserId(payload.getUserId());
        cmd.setAmount(payload.getPayAmount());
        cmd.setIdempotentKey("wallet:escrow:" + payload.getOrderId());
        applicationService.freezeEscrow(cmd);

    }

    @Data
    public static class Payload {
        private Long orderId;
        private Long userId;
        private Long payAmount;
        private String rechargeNo;
    }
}
