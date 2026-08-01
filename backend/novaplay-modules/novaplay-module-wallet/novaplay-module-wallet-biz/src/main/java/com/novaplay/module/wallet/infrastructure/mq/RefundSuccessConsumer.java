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
@Component("refundSuccessConsumer")
@Profile("!standalone")
public class RefundSuccessConsumer extends AbstractEventConsumer<RefundSuccessConsumer.Payload> {
    public static final String QUEUE = "wallet.payment.refund.success.queue";
    public static final String ROUTING_KEY = PaymentEventTopics.REFUND_SUCCESS;

    private final WalletApplicationService applicationService;

    public RefundSuccessConsumer(WalletApplicationService applicationService) {
        super(Payload.class);
        this.applicationService = applicationService;
    }

    @Override
    protected void handleEvent(EventEnvelope<Payload> envelope) {
        Payload payload = envelope.getPayload();

        if (payload == null || payload.getOrderId() == null) return;
        ReleaseEscrowCommand cmd = new ReleaseEscrowCommand();
        cmd.setOrderId(payload.getOrderId());
        applicationService.releaseEscrow(cmd);

    }

    @Data
    public static class Payload {
        private Long orderId;
        private Long refundAmount;
    }
}
