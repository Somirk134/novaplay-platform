package com.novaplay.module.companion.domain.model;

import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.companion.domain.enums.CompanionErrorCode;
import com.novaplay.module.companion.domain.enums.SkillStatus;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class CompanionSkill {

    private Long id;
    private Long companionGameId;
    private Long companionId;
    private Long gameId;
    private BigDecimal winRate;
    private Integer totalGames;
    private Integer mvpCount;
    private String specialtyDesc;
    private SkillStatus status;
    private Long auditTaskId;
    private String rejectReason;
    private LocalDateTime approvedAt;
    private LocalDateTime expireAt;

    public static CompanionSkill submit(Long companionGameId, Long companionId, Long gameId,
                                        BigDecimal winRate, Integer totalGames) {
        return CompanionSkill.builder()
                .companionGameId(companionGameId)
                .companionId(companionId)
                .gameId(gameId)
                .winRate(winRate)
                .totalGames(totalGames)
                .status(SkillStatus.PENDING)
                .build();
    }

    public void approve(LocalDateTime at, LocalDateTime expireAt) {
        if (status != SkillStatus.PENDING) {
            throw new BusinessException(CompanionErrorCode.INVALID_SKILL_STATUS);
        }
        this.status = SkillStatus.APPROVED;
        this.approvedAt = at;
        this.expireAt = expireAt;
    }

    public void reject(String reason) {
        if (status != SkillStatus.PENDING) {
            throw new BusinessException(CompanionErrorCode.INVALID_SKILL_STATUS);
        }
        this.status = SkillStatus.REJECTED;
        this.rejectReason = reason;
    }
}
