package com.novaplay.module.marketing.domain.model;

import com.novaplay.module.marketing.domain.enums.CheckInRewardStatus;
import com.novaplay.module.marketing.domain.enums.RewardType;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDate;

@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class CheckInRecord {
    private Long id;
    private Long userId;
    private LocalDate checkinDate;
    private int continuousDays;
    private RewardType rewardType;
    private String rewardValue;
    private CheckInRewardStatus rewardStatus;

    public static CheckInRecord checkIn(Long userId, LocalDate checkinDate, int continuousDays) {
        return CheckInRecord.builder()
                .userId(userId)
                .checkinDate(checkinDate)
                .continuousDays(continuousDays <= 0 ? 1 : continuousDays)
                .rewardStatus(CheckInRewardStatus.PENDING)
                .build();
    }

    public void assignReward(RewardType rewardType, String rewardValue) {
        this.rewardType = rewardType;
        this.rewardValue = rewardValue;
    }

    public void markRewardGranted() {
        rewardStatus = CheckInRewardStatus.GRANTED;
    }

    public void markRewardFailed() {
        rewardStatus = CheckInRewardStatus.FAILED;
    }

    public boolean isRewardGranted() {
        return rewardStatus == CheckInRewardStatus.GRANTED;
    }
}
