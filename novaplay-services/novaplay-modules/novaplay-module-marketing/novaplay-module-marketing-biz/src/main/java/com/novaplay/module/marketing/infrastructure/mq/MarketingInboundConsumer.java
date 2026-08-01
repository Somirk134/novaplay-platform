package com.novaplay.module.marketing.infrastructure.mq;

import com.novaplay.common.event.EventEnvelope;
import com.novaplay.framework.mq.consumer.AbstractEventConsumer;
import com.novaplay.module.marketing.application.service.MarketingInboundApplicationService;
import com.novaplay.module.marketing.infrastructure.support.MarketingMqConstants;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Slf4j
@Component("marketingInboundConsumer")
@Profile("!standalone")
public class MarketingInboundConsumer extends AbstractEventConsumer<MarketingInboundConsumer.Payload> {
    public static final String QUEUE = MarketingMqConstants.INBOUND_QUEUE;
    private final MarketingInboundApplicationService inboundService;

    public MarketingInboundConsumer(MarketingInboundApplicationService inboundService) {
        super(Payload.class);
        this.inboundService = inboundService;
    }

    @Override
    protected void handleEvent(EventEnvelope<Payload> envelope) {
        if (envelope.getPayload() == null) {
            log.warn("MarketingInboundConsumer empty payload eventId={}", envelope.getEventId());
            return;
        }
        Payload p = envelope.getPayload();
        Map<String, Object> map = new HashMap<>();
        map.put("userId", p.getUserId());
        map.put("orderId", p.getOrderId());
        map.put("paymentId", p.getPaymentId());
        map.put("campaignId", p.getCampaignId());
        map.put("balance", p.getBalance());
        map.put("inviteCode", p.getInviteCode());
        map.put("status", p.getStatus());
        map.put("templateId", p.getTemplateId());
        map.put("campaignCode", p.getCampaignCode());
        map.put("totalCount", p.getTotalCount());
        map.put("perUserLimit", p.getPerUserLimit());
        map.put("levelCode", p.getLevelCode());
        map.put("points", p.getPoints());
        map.put("growthDelta", p.getGrowthDelta());
        map.put("rewardPoints", p.getRewardPoints());
        map.put("giftPoints", p.getGiftPoints());
        inboundService.handleInbound(envelope.getEventType(), envelope.getEventId(), map);
    }

    @Data
    public static class Payload {
        private Long userId;
        private Long orderId;
        private Long paymentId;
        private Long campaignId;
        private Long balance;
        private String inviteCode;
        private String status;
        private Long templateId;
        private String campaignCode;
        private Integer totalCount;
        private Integer perUserLimit;
        private String levelCode;
        private Long points;
        private Integer growthDelta;
        private Long rewardPoints;
        private Long giftPoints;
    }
}
