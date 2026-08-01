package com.novaplay.module.game.application.service;

import com.novaplay.common.cache.CacheService;
import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.game.application.assembler.GameAssembler;
import com.novaplay.module.game.application.dto.AreaDTO;
import com.novaplay.module.game.application.dto.ConfigurationDTO;
import com.novaplay.module.game.application.dto.GameBriefDTO;
import com.novaplay.module.game.application.dto.GameDetailDTO;
import com.novaplay.module.game.application.dto.HeroDTO;
import com.novaplay.module.game.application.dto.PositionDTO;
import com.novaplay.module.game.application.dto.RankDTO;
import com.novaplay.module.game.application.dto.TagDTO;
import com.novaplay.module.game.application.dto.VersionDTO;
import com.novaplay.module.game.application.query.GameListQuery;
import com.novaplay.module.game.application.support.GameCacheKeys;
import com.novaplay.module.game.domain.enums.GameErrorCode;
import com.novaplay.module.game.domain.enums.GameStatus;
import com.novaplay.module.game.domain.model.Game;
import com.novaplay.module.game.domain.repository.GameAreaRepository;
import com.novaplay.module.game.domain.repository.GameConfigurationRepository;
import com.novaplay.module.game.domain.repository.GameHeroRepository;
import com.novaplay.module.game.domain.repository.GamePositionRepository;
import com.novaplay.module.game.domain.repository.GameRankRepository;
import com.novaplay.module.game.domain.repository.GameCategoryRelRepository;
import com.novaplay.module.game.domain.repository.GameRepository;
import com.novaplay.module.game.domain.repository.GameTagRepository;
import com.novaplay.module.game.domain.repository.GameVersionRepository;
import com.novaplay.module.game.domain.service.GameCatalogDomainService;
import com.novaplay.module.game.domain.specification.EnabledGameSpecification;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class GameQueryApplicationService {

    private final GameRepository gameRepository;
    private final GameCategoryRelRepository categoryRelRepository;
    private final GameCatalogDomainService catalogDomainService;
    private final GameAreaRepository areaRepository;
    private final GameRankRepository rankRepository;
    private final GameHeroRepository heroRepository;
    private final GamePositionRepository positionRepository;
    private final GameTagRepository tagRepository;
    private final GameVersionRepository versionRepository;
    private final GameConfigurationRepository configurationRepository;
    private final GameAssembler assembler;
    private final CacheService cacheService;

    public List<GameBriefDTO> listGames(GameListQuery query) {
        List<Game> games;
        if (query.getCategoryId() != null) {
            List<Long> gameIds = categoryRelRepository.findByCategoryId(query.getCategoryId()).stream()
                    .map(rel -> rel.getGameId())
                    .toList();
            games = catalogDomainService.listEnabledGames().stream()
                    .filter(g -> gameIds.contains(g.getId()))
                    .toList();
        } else if (query.getStatus() != null) {
            games = gameRepository.findByStatus(GameStatus.valueOf(query.getStatus()));
        } else {
            games = catalogDomainService.listEnabledGames();
        }
        return games.stream().map(assembler::toBriefDTO).toList();
    }

    public GameDetailDTO getGameDetail(Long gameId) {
        String cacheKey = GameCacheKeys.gameDetail(gameId);
        Optional<GameDetailDTO> cached = cacheService.get(cacheKey, GameDetailDTO.class);
        if (cached.isPresent()) {
            return cached.get();
        }
        Game game = catalogDomainService.requireGame(gameId);
        if (!EnabledGameSpecification.isSatisfiedBy(game)) {
            throw new BusinessException(GameErrorCode.GAME_NOT_FOUND);
        }
        List<Long> categoryIds = catalogDomainService.categoryIdsOfGame(gameId);
        GameDetailDTO dto = assembler.toDetailDTO(game, categoryIds);
        cacheService.set(cacheKey, dto, GameCacheKeys.GAME_DETAIL_TTL);
        return dto;
    }

    public List<AreaDTO> listAreas(Long gameId) {
        catalogDomainService.requireGame(gameId);
        return areaRepository.findByGameId(gameId).stream().map(assembler::toAreaDTO).toList();
    }

    public List<RankDTO> listRanks(Long gameId) {
        catalogDomainService.requireGame(gameId);
        return rankRepository.findByGameId(gameId).stream().map(assembler::toRankDTO).toList();
    }

    public List<HeroDTO> listHeroes(Long gameId) {
        catalogDomainService.requireGame(gameId);
        return heroRepository.findByGameId(gameId).stream().map(assembler::toHeroDTO).toList();
    }

    public List<PositionDTO> listPositions(Long gameId) {
        catalogDomainService.requireGame(gameId);
        return positionRepository.findByGameId(gameId).stream().map(assembler::toPositionDTO).toList();
    }

    public List<TagDTO> listTags(Long gameId) {
        catalogDomainService.requireGame(gameId);
        return tagRepository.findByGameId(gameId).stream().map(assembler::toTagDTO).toList();
    }

    public List<VersionDTO> listVersions(Long gameId) {
        catalogDomainService.requireGame(gameId);
        return versionRepository.findByGameId(gameId).stream().map(assembler::toVersionDTO).toList();
    }

    public ConfigurationDTO getConfiguration(Long gameId) {
        catalogDomainService.requireGame(gameId);
        return configurationRepository.findByGameId(gameId)
                .map(assembler::toConfigurationDTO)
                .orElse(null);
    }
}
