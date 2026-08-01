package com.novaplay.module.game.domain.service;

import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.game.domain.enums.GameErrorCode;
import com.novaplay.module.game.domain.enums.VersionStatus;
import com.novaplay.module.game.domain.model.Game;
import com.novaplay.module.game.domain.model.GameVersion;
import com.novaplay.module.game.domain.repository.GameRepository;
import com.novaplay.module.game.domain.repository.GameVersionRepository;

/**
 * Version lifecycle: publish and switch active version on the game aggregate.
 */
public class GameVersionDomainService {

    private final GameRepository gameRepository;
    private final GameVersionRepository versionRepository;

    public GameVersionDomainService(GameRepository gameRepository,
                                    GameVersionRepository versionRepository) {
        this.gameRepository = gameRepository;
        this.versionRepository = versionRepository;
    }

    public GameVersion requireVersion(Long versionId) {
        return versionRepository.findById(versionId)
                .orElseThrow(() -> new BusinessException(GameErrorCode.VERSION_NOT_FOUND));
    }

    public GameVersion publishVersion(Long versionId) {
        GameVersion version = requireVersion(versionId);
        version.publish();
        versionRepository.update(version);
        return version;
    }

    public void switchGameVersion(Long gameId, Long versionId) {
        Game game = gameRepository.findById(gameId)
                .orElseThrow(() -> new BusinessException(GameErrorCode.GAME_NOT_FOUND));
        GameVersion version = requireVersion(versionId);
        if (version.getStatus() != VersionStatus.PUBLISHED) {
            throw new BusinessException(GameErrorCode.VERSION_NOT_PUBLISHED);
        }
        if (!version.getGameId().equals(gameId)) {
            throw new BusinessException(GameErrorCode.VERSION_NOT_FOUND);
        }
        game.switchVersion(versionId);
        gameRepository.update(game);
    }
}
