package com.novaplay.module.companion.domain.service;

import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.companion.domain.enums.CompanionErrorCode;
import com.novaplay.module.companion.domain.gateway.GameCatalogGateway;
import com.novaplay.module.companion.domain.gateway.UserGateway;
import com.novaplay.module.companion.domain.model.Companion;
import com.novaplay.module.companion.domain.model.CompanionApply;
import com.novaplay.module.companion.domain.model.CompanionGame;
import com.novaplay.module.companion.domain.repository.CompanionApplyRepository;
import com.novaplay.module.companion.domain.repository.CompanionRepository;

public class CompanionDomainService {

    private final CompanionRepository companionRepository;
    private final CompanionApplyRepository applyRepository;
    private final UserGateway userGateway;
    private final GameCatalogGateway gameCatalogGateway;

    public CompanionDomainService(CompanionRepository companionRepository,
                                  CompanionApplyRepository applyRepository,
                                  UserGateway userGateway,
                                  GameCatalogGateway gameCatalogGateway) {
        this.companionRepository = companionRepository;
        this.applyRepository = applyRepository;
        this.userGateway = userGateway;
        this.gameCatalogGateway = gameCatalogGateway;
    }

    public void assertCanApply(Long userId) {
        if (!userGateway.isActive(userId)) {
            throw new BusinessException(CompanionErrorCode.USER_NOT_ACTIVE);
        }
        if (!userGateway.isRealNameVerified(userId)) {
            throw new BusinessException(CompanionErrorCode.USER_NOT_REAL_NAMED);
        }
        if (companionRepository.existsByUserId(userId)) {
            throw new BusinessException(CompanionErrorCode.COMPANION_ALREADY_EXISTS);
        }
        applyRepository.findPendingByUserId(userId).ifPresent(a -> {
            throw new BusinessException(CompanionErrorCode.APPLY_ALREADY_EXISTS);
        });
    }

    public CompanionGame assertGameBindable(Companion companion, Long gameId) {
        if (!companion.isCertified()) {
            throw new BusinessException(CompanionErrorCode.INVALID_COMPANION_STATUS);
        }
        if (!gameCatalogGateway.isGameEnabled(gameId)) {
            throw new BusinessException(CompanionErrorCode.GAME_NOT_ENABLED);
        }
        return CompanionGame.bind(companion.getId(), gameId,
                gameCatalogGateway.getGameCode(gameId), gameCatalogGateway.getGameName(gameId));
    }
}
