package com.novaplay.module.wallet.infrastructure.mq;

import com.novaplay.common.event.EventEnvelope;
import com.novaplay.framework.mq.consumer.AbstractEventConsumer;
import com.novaplay.module.order.api.event.OrderEventTopics;
import com.novaplay.module.wallet.application.service.WalletApplicationService;
import com.novaplay.module.wallet.application.command.*;
import com.novaplay.module.wallet.domain.repository.SettlementRepository;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Slf4j
@Component("orderCompletedConsumer")
@Profile("!standalone")
public class OrderCompletedConsumer extends AbstractEventConsumer<OrderCompletedConsumer.Payload> {
    public static final String QUEUE = "wallet.order.completed.queue";
    public static final String ROUTING_KEY = OrderEventTopics.COMPLETED;

    private final WalletApplicationService applicationService;
    private final SettlementRepository settlementRepository;

    public OrderCompletedConsumer(WalletApplicationService applicationService, SettlementRepository settlementRepository) {
        super(Payload.class);
        this.applicationService = applicationService;
        this.settlementRepository = settlementRepository;
    }

    @Override
    protected void handleEvent(EventEnvelope<Payload> envelope) {
        Payload payload = envelope.getPayload();

        if (payload == null || payload.getOrderId() == null) return;
        if (settlementRepository.findByOrderId(payload.getOrderId()).isPresent()) return;
        SettleIncomeCommand cmd = new SettleIncomeCommand();
        cmd.setOrderId(payload.getOrderId());
        cmd.setCompanionId(payload.getCompanionId());
        cmd.setStudioId(payload.getStudioId());
        cmd.setCompanionIncome(payload.getIncome());
        cmd.setOrderAmount(payload.getIncome());
        cmd.setPlatformFee(0L);
        cmd.setStudioFee(0L);
        cmd.setIdempotentKey("wallet:settle:" + payload.getOrderId());
        applicationService.settleIncome(cmd);

    }

    @Data
    public static class Payload {
        private Long orderId;
        private Long companionId;
        private Long studioId;
        private Long income;
    }
}
