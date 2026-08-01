package com.novaplay.module.companion.domain.model;

import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.companion.domain.enums.CompanionErrorCode;
import com.novaplay.module.companion.domain.enums.GameBindStatus;
import com.novaplay.module.companion.domain.enums.SkillStatus;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class CompanionGame {

    private Long id;
    private Long companionId;
    private Long gameId;
    private String gameCode;
    private String gameName;
    private GameBindStatus status;
    private boolean primary;
    private LocalDateTime certifiedAt;
    private LocalDateTime expireAt;
    private int serviceCount;
    @Builder.Default
    private List<GameArea> areas = new ArrayList<>();
    @Builder.Default
    private List<GameRank> ranks = new ArrayList<>();
    @Builder.Default
    private List<GameHero> heroes = new ArrayList<>();
    @Builder.Default
    private List<GamePosition> positions = new ArrayList<>();
    private CompanionSkill skill;

    public static CompanionGame bind(Long companionId, Long gameId, String gameCode, String gameName) {
        return CompanionGame.builder()
                .companionId(companionId)
                .gameId(gameId)
                .gameCode(gameCode)
                .gameName(gameName)
                .status(GameBindStatus.PENDING)
                .primary(false)
                .serviceCount(0)
                .areas(new ArrayList<>())
                .ranks(new ArrayList<>())
                .heroes(new ArrayList<>())
                .positions(new ArrayList<>())
                .build();
    }

    public void certify(LocalDateTime at, LocalDateTime expireAt) {
        if (status != GameBindStatus.PENDING) {
            throw new BusinessException(CompanionErrorCode.INVALID_SKILL_STATUS);
        }
        this.status = GameBindStatus.CERTIFIED;
        this.certifiedAt = at;
        this.expireAt = expireAt;
    }

    public void disable() {
        this.status = GameBindStatus.DISABLED;
    }

    public void unbind() {
        this.status = GameBindStatus.DISABLED;
    }

    public void bindArea(GameArea area) {
        areas.add(area);
    }

    public void bindRank(GameRank rank) {
        ranks.add(rank);
    }

    public void bindHero(GameHero hero) {
        heroes.add(hero);
    }

    public void bindPosition(GamePosition position) {
        positions.add(position);
    }

    public void submitSkill(CompanionSkill skill) {
        this.skill = skill;
    }

    public boolean isCertified() {
        return status == GameBindStatus.CERTIFIED;
    }

    public List<GameArea> areas() { return Collections.unmodifiableList(areas); }
    public List<GameRank> ranks() { return Collections.unmodifiableList(ranks); }
    public List<GameHero> heroes() { return Collections.unmodifiableList(heroes); }
    public List<GamePosition> positions() { return Collections.unmodifiableList(positions); }
}
