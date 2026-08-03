package com.novaplay.module.game.application.assembler;

import com.novaplay.module.game.application.dto.AreaDTO;
import com.novaplay.module.game.application.dto.CategoryDTO;
import com.novaplay.module.game.application.dto.ConfigurationDTO;
import com.novaplay.module.game.application.dto.GameBriefDTO;
import com.novaplay.module.game.application.dto.GameDetailDTO;
import com.novaplay.module.game.application.dto.HeroDTO;
import com.novaplay.module.game.application.dto.PositionDTO;
import com.novaplay.module.game.application.dto.RankDTO;
import com.novaplay.module.game.application.dto.TagDTO;
import com.novaplay.module.game.application.dto.VersionDTO;
import com.novaplay.module.game.domain.model.Game;
import com.novaplay.module.game.domain.model.GameArea;
import com.novaplay.module.game.domain.model.GameCategory;
import com.novaplay.module.game.domain.model.GameConfiguration;
import com.novaplay.module.game.domain.model.GameHero;
import com.novaplay.module.game.domain.model.GamePosition;
import com.novaplay.module.game.domain.model.GameRank;
import com.novaplay.module.game.domain.model.GameTag;
import com.novaplay.module.game.domain.model.GameVersion;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class GameAssembler {

    public GameBriefDTO toBriefDTO(Game game) {
        return GameBriefDTO.builder()
                .gameId(game.getId())
                .gameCode(game.getGameCode().value())
                .gameName(game.getGameName().value())
                .iconUrl(game.getIconUrl() != null ? game.getIconUrl().value() : null)
                .coverUrl(game.getCoverUrl() != null ? game.getCoverUrl().value() : null)
                .companionCount(game.getCompanionCount())
                .avgPrice(game.getAvgPrice())
                .hot(game.isHot())
                .newGame(game.isNewGame())
                .sortOrder(game.getSortOrder().value())
                .status(game.getStatus().name())
                .currentVersionId(game.getCurrentVersionId())
                .build();
    }

    public GameDetailDTO toDetailDTO(Game game, List<Long> categoryIds) {
        return GameDetailDTO.builder()
                .gameId(game.getId())
                .gameCode(game.getGameCode().value())
                .gameName(game.getGameName().value())
                .iconUrl(game.getIconUrl() != null ? game.getIconUrl().value() : null)
                .coverUrl(game.getCoverUrl() != null ? game.getCoverUrl().value() : null)
                .description(game.getDescription())
                .hot(game.isHot())
                .newGame(game.isNewGame())
                .companionCount(game.getCompanionCount())
                .avgPrice(game.getAvgPrice())
                .sortOrder(game.getSortOrder().value())
                .status(game.getStatus().name())
                .currentVersionId(game.getCurrentVersionId())
                .categoryIds(categoryIds)
                .build();
    }

    public CategoryDTO toCategoryDTO(GameCategory category) {
        return CategoryDTO.builder()
                .categoryId(category.getId())
                .categoryCode(category.getCategoryCode().value())
                .categoryName(category.getCategoryName())
                .iconUrl(category.getIconUrl() != null ? category.getIconUrl().value() : null)
                .sortOrder(category.getSortOrder().value())
                .status(category.getStatus().name())
                .build();
    }

    public AreaDTO toAreaDTO(GameArea area) {
        return AreaDTO.builder()
                .areaId(area.getId())
                .gameId(area.getGameId())
                .areaCode(area.getAreaCode())
                .areaName(area.getAreaName())
                .sortOrder(area.getSortOrder().value())
                .status(area.getStatus().name())
                .build();
    }

    public RankDTO toRankDTO(GameRank rank) {
        return RankDTO.builder()
                .rankId(rank.getId())
                .gameId(rank.getGameId())
                .rankCode(rank.getRankCode())
                .rankName(rank.getRankName())
                .sortOrder(rank.getSortOrder().value())
                .status(rank.getStatus().name())
                .build();
    }

    public HeroDTO toHeroDTO(GameHero hero) {
        return HeroDTO.builder()
                .heroId(hero.getId())
                .gameId(hero.getGameId())
                .heroCode(hero.getHeroCode())
                .heroName(hero.getHeroName())
                .iconUrl(hero.getIconUrl() != null ? hero.getIconUrl().value() : null)
                .sortOrder(hero.getSortOrder().value())
                .status(hero.getStatus().name())
                .build();
    }

    public PositionDTO toPositionDTO(GamePosition position) {
        return PositionDTO.builder()
                .positionId(position.getId())
                .gameId(position.getGameId())
                .positionCode(position.getPositionCode())
                .positionName(position.getPositionName())
                .sortOrder(position.getSortOrder().value())
                .status(position.getStatus().name())
                .build();
    }

    public TagDTO toTagDTO(GameTag tag) {
        return TagDTO.builder()
                .tagId(tag.getId())
                .gameId(tag.getGameId())
                .tagCode(tag.getTagCode())
                .tagName(tag.getTagName())
                .sortOrder(tag.getSortOrder().value())
                .status(tag.getStatus().name())
                .build();
    }

    public VersionDTO toVersionDTO(GameVersion version) {
        return VersionDTO.builder()
                .versionId(version.getId())
                .gameId(version.getGameId())
                .versionCode(version.getVersionCode())
                .versionName(version.getVersionName())
                .status(version.getStatus().name())
                .publishedAt(version.getPublishedAt())
                .build();
    }

    public ConfigurationDTO toConfigurationDTO(GameConfiguration config) {
        return ConfigurationDTO.builder()
                .configurationId(config.getId())
                .gameId(config.getGameId())
                .configKey(config.getConfigKey())
                .configValue(config.getConfigValue())
                .maintenanceStatus(config.getMaintenanceStatus().name())
                .build();
    }

    public com.novaplay.module.game.api.dto.GameDTO toApiGameDTO(Game game, List<Long> categoryIds) {
        com.novaplay.module.game.api.dto.GameDTO dto = new com.novaplay.module.game.api.dto.GameDTO();
        dto.setGameId(game.getId());
        dto.setGameCode(game.getGameCode().value());
        dto.setGameName(game.getGameName().value());
        dto.setIconUrl(game.getIconUrl() != null ? game.getIconUrl().value() : null);
        dto.setCoverUrl(game.getCoverUrl() != null ? game.getCoverUrl().value() : null);
        dto.setDescription(game.getDescription());
        dto.setHot(game.isHot());
        dto.setNewGame(game.isNewGame());
        dto.setCompanionCount(game.getCompanionCount());
        dto.setAvgPrice(game.getAvgPrice());
        dto.setSortOrder(game.getSortOrder().value());
        dto.setStatus(game.getStatus().name());
        dto.setCategoryIds(categoryIds);
        return dto;
    }

    public com.novaplay.module.game.api.dto.GameBriefDTO toApiBriefDTO(Game game) {
        com.novaplay.module.game.api.dto.GameBriefDTO dto = new com.novaplay.module.game.api.dto.GameBriefDTO();
        dto.setGameId(game.getId());
        dto.setGameCode(game.getGameCode().value());
        dto.setGameName(game.getGameName().value());
        dto.setIconUrl(game.getIconUrl() != null ? game.getIconUrl().value() : null);
        dto.setHot(game.isHot());
        dto.setNewGame(game.isNewGame());
        dto.setSortOrder(game.getSortOrder().value());
        dto.setStatus(game.getStatus().name());
        return dto;
    }

    public com.novaplay.module.game.api.dto.RankDTO toApiRankDTO(GameRank rank) {
        com.novaplay.module.game.api.dto.RankDTO dto = new com.novaplay.module.game.api.dto.RankDTO();
        dto.setRankId(rank.getId());
        dto.setGameId(rank.getGameId());
        dto.setRankCode(rank.getRankCode());
        dto.setRankName(rank.getRankName());
        dto.setSortOrder(rank.getSortOrder().value());
        dto.setStatus(rank.getStatus().name());
        return dto;
    }

    public com.novaplay.module.game.api.dto.HeroDTO toApiHeroDTO(GameHero hero) {
        com.novaplay.module.game.api.dto.HeroDTO dto = new com.novaplay.module.game.api.dto.HeroDTO();
        dto.setHeroId(hero.getId());
        dto.setGameId(hero.getGameId());
        dto.setHeroCode(hero.getHeroCode());
        dto.setHeroName(hero.getHeroName());
        dto.setIconUrl(hero.getIconUrl() != null ? hero.getIconUrl().value() : null);
        dto.setSortOrder(hero.getSortOrder().value());
        dto.setStatus(hero.getStatus().name());
        return dto;
    }
}
