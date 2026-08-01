package com.novaplay.module.operation.domain.model;

import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.operation.domain.enums.CampaignStatus;
import com.novaplay.module.operation.domain.enums.CampaignType;
import com.novaplay.module.operation.domain.enums.OperationErrorCode;
import com.novaplay.module.operation.domain.model.vo.TimeWindow;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import java.util.ArrayList;
import java.util.List;

@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class Campaign {
    @Builder.Default private List<CampaignRule> rules = new ArrayList<>();
    @Builder.Default private List<Prize> prizes = new ArrayList<>();
    @Builder.Default private List<CampaignParticipant> participants = new ArrayList<>();
    private Long id;
    private String campaignCode;
    private String title;
    private String description;
    private CampaignType campaignType;
    private String coverUrl;
    private TimeWindow timeWindow;
    private CampaignStatus status;
    private long participantCount;
    private String ruleSummary;
    private String extJson;
    private boolean deleted;

    public static Campaign create(String campaignCode, String title, String description,
                                  CampaignType campaignType, String coverUrl, TimeWindow timeWindow) {
        return Campaign.builder()
                .campaignCode(campaignCode).title(title).description(description)
                .campaignType(campaignType).coverUrl(coverUrl).timeWindow(timeWindow)
                .status(CampaignStatus.DRAFT).participantCount(0L).deleted(false)
                .rules(new ArrayList<>()).prizes(new ArrayList<>()).participants(new ArrayList<>())
                .build();
    }

    public void online() {
        if (status == CampaignStatus.CANCELLED) {
            throw new BusinessException(OperationErrorCode.INVALID_CAMPAIGN_STATUS);
        }
        status = CampaignStatus.ONLINE;
    }

    public void offline() {
        if (status != CampaignStatus.ONLINE) {
            throw new BusinessException(OperationErrorCode.INVALID_CAMPAIGN_STATUS);
        }
        status = CampaignStatus.OFFLINE;
    }

    public void cancel() {
        status = CampaignStatus.CANCELLED;
    }

    public void addRule(CampaignRule rule) { rules.add(rule); }
    public void addPrize(Prize prize) { prizes.add(prize); }

    public CampaignParticipant join(Long userId, String joinSource, java.time.LocalDateTime now) {
        boolean exists = participants.stream().anyMatch(p -> p.getUserId().equals(userId));
        if (exists) return participants.stream().filter(p -> p.getUserId().equals(userId)).findFirst().orElseThrow();
        CampaignParticipant participant = CampaignParticipant.builder()
                .campaignId(id).userId(userId).joinSource(joinSource).joinAt(now)
                .status("JOINED").build();
        participants.add(participant);
        participantCount++;
        return participant;
    }
}
