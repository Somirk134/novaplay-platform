package com.novaplay.module.operation.application.service;

import com.novaplay.common.event.DomainEventPublisher;
import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.operation.api.dto.*;
import com.novaplay.module.operation.api.event.OperationEventTopics;
import com.novaplay.module.operation.domain.enums.OperationErrorCode;
import com.novaplay.module.operation.domain.event.*;
import com.novaplay.module.operation.domain.gateway.OperationCacheGateway;
import com.novaplay.module.operation.domain.model.*;
import com.novaplay.module.operation.domain.repository.CampaignRepository;
import com.novaplay.module.operation.domain.service.CampaignDomainService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Service
@Profile("!standalone")
@RequiredArgsConstructor
public class CampaignApplicationService {
    private final CampaignRepository campaignRepository;
    private final CampaignDomainService campaignDomainService;
    private final OperationCacheGateway cacheGateway;
    private final OutboxApplicationService outboxService;
    private final DomainEventPublisher eventPublisher;

    @Transactional(rollbackFor = Exception.class)
    public Long create(CreateCampaignCommand command) {
        if (campaignRepository.existsByCode(command.getCampaignCode())) {
            throw new BusinessException(OperationErrorCode.DUPLICATE_CAMPAIGN_CODE);
        }
        Campaign campaign = CampaignFactory.create(command.getCampaignCode(), command.getTitle(),
                command.getDescription(), command.getCampaignType(), command.getCoverUrl(),
                command.getTimeWindow().getStartAt(), command.getTimeWindow().getEndAt());
        if (command.getRules() != null) {
            for (CampaignRuleDTO r : command.getRules()) {
                campaign.addRule(CampaignRule.builder()
                        .ruleCode(r.getRuleCode()).ruleType(r.getRuleType())
                        .ruleExprJson(r.getRuleExprJson()).sortOrder(r.getSortOrder() == null ? 0 : r.getSortOrder())
                        .status(r.getStatus()).build());
            }
        }
        if (command.getPrizes() != null) {
            for (PrizeDTO p : command.getPrizes()) {
                campaign.addPrize(Prize.builder()
                        .prizeCode(p.getPrizeCode()).prizeName(p.getPrizeName()).prizeType(p.getPrizeType())
                        .prizeValueJson(p.getPrizeValueJson()).sortOrder(p.getSortOrder() == null ? 0 : p.getSortOrder())
                        .status(p.getStatus()).build());
            }
        }
        campaign = campaignRepository.save(campaign);
        eventPublisher.publish(new CampaignCreatedEvent(campaign.getId(), campaign.getCampaignCode()));
        enqueueChanged(campaign);
        evict(campaign.getCampaignCode());
        return campaign.getId();
    }

    @Transactional(rollbackFor = Exception.class)
    public void online(OnlineCampaignCommand command) {
        Campaign campaign = campaignDomainService.require(command.getCampaignId());
        campaign.online();
        campaignRepository.update(campaign);
        eventPublisher.publish(new CampaignPublishedEvent(campaign.getId(), campaign.getCampaignCode()));
        enqueueChanged(campaign);
        evict(campaign.getCampaignCode());
    }

    @Transactional(rollbackFor = Exception.class)
    public void offline(OfflineCampaignCommand command) {
        Campaign campaign = campaignDomainService.require(command.getCampaignId());
        campaign.offline();
        campaignRepository.update(campaign);
        enqueueChanged(campaign);
        evict(campaign.getCampaignCode());
    }

    @Transactional(rollbackFor = Exception.class)
    public void recordParticipation(Long campaignId, Long userId, String source, LocalDateTime now) {
        Campaign campaign = campaignDomainService.require(campaignId);
        campaign.join(userId, source, now);
        campaignRepository.update(campaign);
        eventPublisher.publish(new CampaignStartedEvent(campaign.getId(), campaign.getCampaignCode()));
    }

    private void enqueueChanged(Campaign campaign) {
        Map<String, Object> payload = new HashMap<>();
        payload.put("campaignId", campaign.getId());
        payload.put("campaignCode", campaign.getCampaignCode());
        payload.put("status", campaign.getStatus().name());
        outboxService.enqueue("CampaignChanged", OperationEventTopics.CAMPAIGN_CHANGED, payload);
    }

    private void evict(String code) {
        cacheGateway.evictCampaign(code);
        cacheGateway.evictCampaignList("ONLINE");
    }
}
