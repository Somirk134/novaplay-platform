package com.novaplay.module.game.application.service;

import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.game.application.assembler.GameAssembler;
import com.novaplay.module.game.application.dto.GameAdminSearchResultDTO;
import com.novaplay.module.game.application.dto.GameDetailDTO;
import com.novaplay.module.game.application.dto.VersionDTO;
import com.novaplay.module.game.domain.enums.GameErrorCode;
import com.novaplay.module.game.domain.enums.GameStatus;
import com.novaplay.module.game.domain.model.Game;
import com.novaplay.module.game.domain.repository.GameCategoryRelRepository;
import com.novaplay.module.game.domain.repository.GameRepository;
import com.novaplay.module.game.domain.repository.GameSearchCriteria;
import com.novaplay.module.game.domain.repository.GameVersionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

/** 管理端查询不限制游戏状态，避免复用用户端仅展示可用游戏的规则。 */
@Service
@RequiredArgsConstructor
public class GameAdminQueryApplicationService {

    private final GameRepository gameRepository;
    private final GameCategoryRelRepository categoryRelRepository;
    private final GameVersionRepository versionRepository;
    private final GameAssembler assembler;

    public GameAdminSearchResultDTO search(Long gameId, String gameCode, String gameName,
                                           String status, Boolean hot, Boolean newGame,
                                           int page, int size) {
        int safePage = Math.max(page, 0);
        int safeSize = Math.min(Math.max(size, 1), 100);
        GameSearchCriteria criteria = new GameSearchCriteria(
                gameId,
                normalize(gameCode),
                normalize(gameName),
                status == null || status.isBlank() ? null : GameStatus.valueOf(status),
                hot,
                newGame);
        List<Game> games = gameRepository.search(criteria, safePage * safeSize, safeSize);
        return GameAdminSearchResultDTO.builder()
                .total(gameRepository.count(criteria))
                .items(games.stream().map(assembler::toBriefDTO).toList())
                .build();
    }

    public GameDetailDTO getDetail(Long gameId) {
        Game game = gameRepository.findById(gameId)
                .orElseThrow(() -> new BusinessException(GameErrorCode.GAME_NOT_FOUND));
        List<Long> categoryIds = categoryRelRepository.findByGameId(gameId).stream()
                .map(rel -> rel.getCategoryId())
                .toList();
        return assembler.toDetailDTO(game, categoryIds);
    }

    public List<VersionDTO> listVersions(Long gameId) {
        getDetail(gameId);
        return versionRepository.findByGameId(gameId).stream()
                .map(assembler::toVersionDTO)
                .toList();
    }

    private String normalize(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
