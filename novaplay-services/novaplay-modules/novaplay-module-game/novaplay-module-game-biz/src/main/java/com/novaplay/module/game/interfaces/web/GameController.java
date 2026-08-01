package com.novaplay.module.game.interfaces.web;

import com.novaplay.common.pojo.Result;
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
import com.novaplay.module.game.application.service.GameQueryApplicationService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/games")
@RequiredArgsConstructor
public class GameController {

    private final GameQueryApplicationService queryApplicationService;

    @GetMapping
    public Result<List<GameBriefDTO>> listGames(GameListQuery query) {
        return Result.success(queryApplicationService.listGames(query));
    }

    @GetMapping("/{id}")
    public Result<GameDetailDTO> getGame(@PathVariable("id") Long gameId) {
        return Result.success(queryApplicationService.getGameDetail(gameId));
    }

    @GetMapping("/{id}/areas")
    public Result<List<AreaDTO>> listAreas(@PathVariable("id") Long gameId) {
        return Result.success(queryApplicationService.listAreas(gameId));
    }

    @GetMapping("/{id}/ranks")
    public Result<List<RankDTO>> listRanks(@PathVariable("id") Long gameId) {
        return Result.success(queryApplicationService.listRanks(gameId));
    }

    @GetMapping("/{id}/heroes")
    public Result<List<HeroDTO>> listHeroes(@PathVariable("id") Long gameId) {
        return Result.success(queryApplicationService.listHeroes(gameId));
    }

    @GetMapping("/{id}/positions")
    public Result<List<PositionDTO>> listPositions(@PathVariable("id") Long gameId) {
        return Result.success(queryApplicationService.listPositions(gameId));
    }

    @GetMapping("/{id}/tags")
    public Result<List<TagDTO>> listTags(@PathVariable("id") Long gameId) {
        return Result.success(queryApplicationService.listTags(gameId));
    }

    @GetMapping("/{id}/versions")
    public Result<List<VersionDTO>> listVersions(@PathVariable("id") Long gameId) {
        return Result.success(queryApplicationService.listVersions(gameId));
    }

    @GetMapping("/{id}/config")
    public Result<ConfigurationDTO> getConfig(@PathVariable("id") Long gameId) {
        return Result.success(queryApplicationService.getConfiguration(gameId));
    }
}
