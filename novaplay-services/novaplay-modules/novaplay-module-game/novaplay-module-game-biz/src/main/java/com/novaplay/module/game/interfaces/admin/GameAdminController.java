package com.novaplay.module.game.interfaces.admin;

import com.novaplay.common.pojo.Result;
import com.novaplay.module.game.application.command.AssignCategoryCommand;
import com.novaplay.module.game.application.command.CreateAreaCommand;
import com.novaplay.module.game.application.command.CreateCategoryCommand;
import com.novaplay.module.game.application.command.CreateGameCommand;
import com.novaplay.module.game.application.command.CreateHeroCommand;
import com.novaplay.module.game.application.command.CreatePositionCommand;
import com.novaplay.module.game.application.command.CreateRankCommand;
import com.novaplay.module.game.application.command.CreateTagCommand;
import com.novaplay.module.game.application.command.CreateVersionCommand;
import com.novaplay.module.game.application.command.SwitchVersionCommand;
import com.novaplay.module.game.application.command.UpdateConfigurationCommand;
import com.novaplay.module.game.application.command.UpdateCoverCommand;
import com.novaplay.module.game.application.command.UpdateGameDisplayCommand;
import com.novaplay.module.game.application.command.UpdateGameStatusCommand;
import com.novaplay.module.game.application.command.UpdateIconCommand;
import com.novaplay.module.game.application.command.UpdateSortOrderCommand;
import com.novaplay.module.game.application.dto.AreaDTO;
import com.novaplay.module.game.application.dto.CategoryDTO;
import com.novaplay.module.game.application.dto.ConfigurationDTO;
import com.novaplay.module.game.application.dto.GameDetailDTO;
import com.novaplay.module.game.application.dto.GameAdminSearchResultDTO;
import com.novaplay.module.game.application.dto.HeroDTO;
import com.novaplay.module.game.application.dto.PositionDTO;
import com.novaplay.module.game.application.dto.RankDTO;
import com.novaplay.module.game.application.dto.TagDTO;
import com.novaplay.module.game.application.dto.VersionDTO;
import com.novaplay.module.game.application.service.GameAdminApplicationService;
import com.novaplay.module.game.application.service.GameAdminQueryApplicationService;
import com.novaplay.module.game.application.service.GameAreaApplicationService;
import com.novaplay.module.game.application.service.GameConfigurationApplicationService;
import com.novaplay.module.game.application.service.GameHeroApplicationService;
import com.novaplay.module.game.application.service.GamePositionApplicationService;
import com.novaplay.module.game.application.service.GameRankApplicationService;
import com.novaplay.module.game.application.service.GameTagApplicationService;
import com.novaplay.module.game.application.service.GameVersionApplicationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/admin/games")
@RequiredArgsConstructor
public class GameAdminController {

    private final GameAdminApplicationService adminApplicationService;
    private final GameAdminQueryApplicationService adminQueryApplicationService;
    private final GameAreaApplicationService areaApplicationService;
    private final GameRankApplicationService rankApplicationService;
    private final GameHeroApplicationService heroApplicationService;
    private final GamePositionApplicationService positionApplicationService;
    private final GameTagApplicationService tagApplicationService;
    private final GameVersionApplicationService versionApplicationService;
    private final GameConfigurationApplicationService configurationApplicationService;

    @GetMapping
    public Result<GameAdminSearchResultDTO> searchGames(
            @RequestParam(required = false) Long gameId,
            @RequestParam(required = false) String gameCode,
            @RequestParam(required = false) String gameName,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) Boolean hot,
            @RequestParam(required = false) Boolean newGame,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return Result.success(adminQueryApplicationService.search(
                gameId, gameCode, gameName, status, hot, newGame, page, size));
    }

    @GetMapping("/{id}")
    public Result<GameDetailDTO> getGame(@PathVariable("id") Long gameId) {
        return Result.success(adminQueryApplicationService.getDetail(gameId));
    }

    @GetMapping("/{id}/versions")
    public Result<List<VersionDTO>> listVersions(@PathVariable("id") Long gameId) {
        return Result.success(adminQueryApplicationService.listVersions(gameId));
    }

    @PostMapping
    public Result<GameDetailDTO> createGame(@Valid @RequestBody CreateGameCommand command) {
        return Result.success(adminApplicationService.createGame(command));
    }

    @PutMapping("/{id}/enable")
    public Result<Void> enableGame(@PathVariable("id") Long gameId) {
        adminApplicationService.enableGame(gameId);
        return Result.success();
    }

    @PutMapping("/{id}/disable")
    public Result<Void> disableGame(@PathVariable("id") Long gameId) {
        adminApplicationService.disableGame(gameId);
        return Result.success();
    }

    @PutMapping("/{id}/publish")
    public Result<Void> publishGame(@PathVariable("id") Long gameId) {
        adminApplicationService.publishGame(gameId);
        return Result.success();
    }

    @PutMapping("/{id}/offline")
    public Result<Void> offlineGame(@PathVariable("id") Long gameId) {
        adminApplicationService.offlineGame(gameId);
        return Result.success();
    }

    @PutMapping("/{id}/display")
    public Result<Void> updateDisplay(@PathVariable("id") Long gameId,
                                      @Valid @RequestBody UpdateGameDisplayCommand command) {
        adminApplicationService.updateDisplay(gameId, command);
        return Result.success();
    }

    @PutMapping("/{id}/sort-order")
    public Result<Void> updateSortOrder(@PathVariable("id") Long gameId,
                                        @Valid @RequestBody UpdateSortOrderCommand command) {
        adminApplicationService.updateSortOrder(gameId, command);
        return Result.success();
    }

    @PutMapping("/{id}/status")
    public Result<Void> updateStatus(@PathVariable("id") Long gameId,
                                     @Valid @RequestBody UpdateGameStatusCommand command) {
        adminApplicationService.updateStatus(gameId, command);
        return Result.success();
    }

    @PutMapping("/{id}/icon")
    public Result<Void> updateIcon(@PathVariable("id") Long gameId,
                                   @Valid @RequestBody UpdateIconCommand command) {
        adminApplicationService.updateIcon(gameId, command);
        return Result.success();
    }

    @PutMapping("/{id}/cover")
    public Result<Void> updateCover(@PathVariable("id") Long gameId,
                                    @Valid @RequestBody UpdateCoverCommand command) {
        adminApplicationService.updateCover(gameId, command);
        return Result.success();
    }

    @PutMapping("/{id}/version/switch")
    public Result<Void> switchVersion(@PathVariable("id") Long gameId,
                                      @Valid @RequestBody SwitchVersionCommand command) {
        adminApplicationService.switchVersion(gameId, command);
        return Result.success();
    }

    @PostMapping("/categories")
    public Result<CategoryDTO> createCategory(@Valid @RequestBody CreateCategoryCommand command) {
        return Result.success(adminApplicationService.createCategory(command));
    }

    @GetMapping("/categories")
    public Result<List<CategoryDTO>> listCategories() {
        return Result.success(adminApplicationService.listCategories());
    }

    @PostMapping("/{id}/categories")
    public Result<Void> assignCategory(@PathVariable("id") Long gameId,
                                       @Valid @RequestBody AssignCategoryCommand command) {
        adminApplicationService.assignCategory(gameId, command);
        return Result.success();
    }

    @PostMapping("/{id}/areas")
    public Result<AreaDTO> createArea(@PathVariable("id") Long gameId,
                                        @Valid @RequestBody CreateAreaCommand command) {
        return Result.success(areaApplicationService.createArea(gameId, command));
    }

    @PostMapping("/{id}/ranks")
    public Result<RankDTO> createRank(@PathVariable("id") Long gameId,
                                      @Valid @RequestBody CreateRankCommand command) {
        return Result.success(rankApplicationService.createRank(gameId, command));
    }

    @PostMapping("/{id}/heroes")
    public Result<HeroDTO> createHero(@PathVariable("id") Long gameId,
                                      @Valid @RequestBody CreateHeroCommand command) {
        return Result.success(heroApplicationService.createHero(gameId, command));
    }

    @PostMapping("/{id}/positions")
    public Result<PositionDTO> createPosition(@PathVariable("id") Long gameId,
                                              @Valid @RequestBody CreatePositionCommand command) {
        return Result.success(positionApplicationService.createPosition(gameId, command));
    }

    @PostMapping("/{id}/tags")
    public Result<TagDTO> createTag(@PathVariable("id") Long gameId,
                                    @Valid @RequestBody CreateTagCommand command) {
        return Result.success(tagApplicationService.createTag(gameId, command));
    }

    @PostMapping("/{id}/versions")
    public Result<VersionDTO> createVersion(@PathVariable("id") Long gameId,
                                            @Valid @RequestBody CreateVersionCommand command) {
        return Result.success(versionApplicationService.createVersion(gameId, command));
    }

    @PutMapping("/{id}/versions/{versionId}/publish")
    public Result<VersionDTO> publishVersion(@PathVariable("id") Long gameId,
                                           @PathVariable Long versionId) {
        return Result.success(versionApplicationService.publishVersion(gameId, versionId));
    }

    @PutMapping("/{id}/config")
    public Result<ConfigurationDTO> upsertConfig(@PathVariable("id") Long gameId,
                                                   @Valid @RequestBody UpdateConfigurationCommand command) {
        return Result.success(configurationApplicationService.upsertConfiguration(gameId, command));
    }
}
