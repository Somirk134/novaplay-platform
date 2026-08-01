package com.novaplay.module.companion.application.service;

import com.novaplay.common.event.DomainEventPublisher;
import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.companion.application.command.BindGameCommand;
import com.novaplay.module.companion.application.command.SubmitSkillCommand;
import com.novaplay.module.companion.domain.enums.CompanionErrorCode;
import com.novaplay.module.companion.domain.event.CompanionGameChangedEvent;
import com.novaplay.module.companion.domain.event.CompanionSkillChangedEvent;
import com.novaplay.module.companion.domain.gateway.CompanionCacheGateway;
import com.novaplay.module.companion.domain.model.*;
import com.novaplay.module.companion.domain.repository.CompanionGameRepository;
import com.novaplay.module.companion.domain.repository.CompanionRepository;
import com.novaplay.module.companion.domain.service.CompanionDomainService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CompanionGameApplicationService {

    private final CompanionRepository companionRepository;
    private final CompanionGameRepository gameRepository;
    private final CompanionDomainService companionDomainService;
    private final CompanionCacheGateway cacheGateway;
    private final DomainEventPublisher eventPublisher;

    @Transactional(rollbackFor = Exception.class)
    public Long bindGame(BindGameCommand cmd) {
        Companion companion = companionRepository.findById(cmd.getCompanionId())
                .orElseThrow(() -> new BusinessException(CompanionErrorCode.COMPANION_NOT_FOUND));
        var existing = gameRepository.findByCompanionIdAndGameId(cmd.getCompanionId(), cmd.getGameId());
        if (existing.isPresent()) {
            return existing.get().getId();
        }
        CompanionGame game = companionDomainService.assertGameBindable(companion, cmd.getGameId());
        applyBindings(game, cmd);
        game = gameRepository.save(game);
        eventPublisher.publish(new CompanionGameChangedEvent(game.getId(), game.getCompanionId()));
        cacheGateway.evictGame(cmd.getCompanionId());
        return game.getId();
    }

    @Transactional(rollbackFor = Exception.class)
    public void unbindGame(Long companionId, Long gameId) {
        CompanionGame game = gameRepository.findByCompanionIdAndGameId(companionId, gameId)
                .orElseThrow(() -> new BusinessException(CompanionErrorCode.GAME_BIND_NOT_FOUND));
        game.unbind();
        gameRepository.update(game);
        eventPublisher.publish(new CompanionGameChangedEvent(game.getId(), companionId));
        cacheGateway.evictGame(companionId);
    }

    @Transactional(rollbackFor = Exception.class)
    public void submitSkill(SubmitSkillCommand cmd) {
        CompanionGame game = gameRepository.findById(cmd.getCompanionGameId())
                .orElseThrow(() -> new BusinessException(CompanionErrorCode.GAME_BIND_NOT_FOUND));
        if (!game.getCompanionId().equals(cmd.getCompanionId())) {
            throw new BusinessException(CompanionErrorCode.GAME_BIND_NOT_FOUND);
        }
        CompanionSkill skill = CompanionSkill.submit(
                game.getId(), game.getCompanionId(), game.getGameId(),
                cmd.getWinRate(), cmd.getTotalGames());
        if (cmd.getMvpCount() != null) {
            skill = CompanionSkill.builder()
                    .companionGameId(skill.getCompanionGameId())
                    .companionId(skill.getCompanionId())
                    .gameId(skill.getGameId())
                    .winRate(skill.getWinRate())
                    .totalGames(skill.getTotalGames())
                    .mvpCount(cmd.getMvpCount())
                    .specialtyDesc(cmd.getSpecialtyDesc())
                    .status(skill.getStatus())
                    .build();
        }
        game.submitSkill(skill);
        gameRepository.update(game);
        eventPublisher.publish(new CompanionSkillChangedEvent(game.getId(), cmd.getCompanionId()));
        cacheGateway.evictGame(cmd.getCompanionId());
    }

    private void applyBindings(CompanionGame game, BindGameCommand cmd) {
        if (cmd.getAreas() != null) {
            for (BindGameCommand.AreaItem item : cmd.getAreas()) {
                game.bindArea(GameArea.bind(game.getId(), game.getCompanionId(), game.getGameId(),
                        item.getGameAreaId(), item.getAreaCode(), item.getAreaName()));
            }
        }
        if (cmd.getRanks() != null) {
            for (BindGameCommand.RankItem item : cmd.getRanks()) {
                game.bindRank(GameRank.bind(game.getId(), game.getCompanionId(), game.getGameId(),
                        item.getGameRankId(), item.getRankName(),
                        item.getRankScore() == null ? 0 : item.getRankScore()));
            }
        }
        if (cmd.getHeroes() != null) {
            for (BindGameCommand.HeroItem item : cmd.getHeroes()) {
                game.bindHero(GameHero.bind(game.getId(), game.getCompanionId(), game.getGameId(),
                        item.getGameHeroId(), item.getHeroName()));
            }
        }
        if (cmd.getPositions() != null) {
            for (BindGameCommand.PositionItem item : cmd.getPositions()) {
                game.bindPosition(GamePosition.bind(game.getId(), game.getCompanionId(), game.getGameId(),
                        item.getGamePositionId(), item.getPositionCode(), item.getPositionName()));
            }
        }
    }
}
