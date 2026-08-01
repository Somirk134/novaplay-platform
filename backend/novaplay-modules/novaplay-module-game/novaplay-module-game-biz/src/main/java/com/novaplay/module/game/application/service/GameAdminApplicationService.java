package com.novaplay.module.game.application.service;

import com.novaplay.common.event.DomainEventPublisher;
import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.game.application.assembler.GameAssembler;
import com.novaplay.module.game.application.command.AssignCategoryCommand;
import com.novaplay.module.game.application.command.CreateCategoryCommand;
import com.novaplay.module.game.application.command.CreateGameCommand;
import com.novaplay.module.game.application.command.SwitchVersionCommand;
import com.novaplay.module.game.application.command.UpdateCoverCommand;
import com.novaplay.module.game.application.command.UpdateGameDisplayCommand;
import com.novaplay.module.game.application.command.UpdateGameStatusCommand;
import com.novaplay.module.game.application.command.UpdateIconCommand;
import com.novaplay.module.game.application.command.UpdateSortOrderCommand;
import com.novaplay.module.game.application.dto.CategoryDTO;
import com.novaplay.module.game.application.dto.GameDetailDTO;
import com.novaplay.module.game.domain.enums.GameErrorCode;
import com.novaplay.module.game.domain.enums.GameStatus;
import com.novaplay.module.game.domain.event.GameCreatedEvent;
import com.novaplay.module.game.domain.event.GameDisabledEvent;
import com.novaplay.module.game.domain.event.GameEnabledEvent;
import com.novaplay.module.game.domain.event.GameUpdatedEvent;
import com.novaplay.module.game.domain.gateway.GameCacheGateway;
import com.novaplay.module.game.domain.model.Game;
import com.novaplay.module.game.domain.model.GameCategory;
import com.novaplay.module.game.domain.model.GameCategoryFactory;
import com.novaplay.module.game.domain.model.GameFactory;
import com.novaplay.module.game.domain.model.vo.CategoryCode;
import com.novaplay.module.game.domain.model.vo.CoverUrl;
import com.novaplay.module.game.domain.model.vo.GameCode;
import com.novaplay.module.game.domain.model.vo.GameName;
import com.novaplay.module.game.domain.model.vo.IconUrl;
import com.novaplay.module.game.domain.model.vo.SortOrder;
import com.novaplay.module.game.domain.repository.GameCategoryRepository;
import com.novaplay.module.game.domain.repository.GameRepository;
import com.novaplay.module.game.domain.service.GameCatalogDomainService;
import com.novaplay.module.game.domain.service.GameVersionDomainService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class GameAdminApplicationService {

    private final GameRepository gameRepository;
    private final GameCategoryRepository categoryRepository;
    private final GameCatalogDomainService catalogDomainService;
    private final GameVersionDomainService versionDomainService;
    private final GameCacheGateway cacheGateway;
    private final DomainEventPublisher eventPublisher;
    private final GameAssembler assembler;

    @Transactional(rollbackFor = Exception.class)
    public GameDetailDTO createGame(CreateGameCommand command) {
        GameCode code = GameCode.of(command.gameCode());
        if (gameRepository.existsByCode(code.value())) {
            throw new BusinessException(GameErrorCode.GAME_CODE_DUPLICATE);
        }
        Game game = gameRepository.save(GameFactory.create(code, GameName.of(command.gameName())));
        eventPublisher.publish(new GameCreatedEvent(
                game.getId(), game.getGameCode().value(), game.getGameName().value()));
        cacheGateway.evictGameList();
        return assembler.toDetailDTO(game, List.of());
    }

    @Transactional(rollbackFor = Exception.class)
    public void enableGame(Long gameId) {
        Game game = catalogDomainService.requireGame(gameId);
        game.enable();
        gameRepository.update(game);
        eventPublisher.publish(new GameEnabledEvent(gameId));
        cacheGateway.evictGame(gameId);
    }

    @Transactional(rollbackFor = Exception.class)
    public void disableGame(Long gameId) {
        Game game = catalogDomainService.requireGame(gameId);
        game.disable();
        gameRepository.update(game);
        eventPublisher.publish(new GameDisabledEvent(gameId));
        cacheGateway.evictGame(gameId);
    }

    @Transactional(rollbackFor = Exception.class)
    public void publishGame(Long gameId) {
        Game game = catalogDomainService.requireGame(gameId);
        game.publish();
        gameRepository.update(game);
        eventPublisher.publish(new GameEnabledEvent(gameId));
        cacheGateway.evictGame(gameId);
    }

    @Transactional(rollbackFor = Exception.class)
    public void offlineGame(Long gameId) {
        Game game = catalogDomainService.requireGame(gameId);
        game.offline();
        gameRepository.update(game);
        eventPublisher.publish(new GameUpdatedEvent(gameId));
        cacheGateway.evictGame(gameId);
    }

    @Transactional(rollbackFor = Exception.class)
    public void updateDisplay(Long gameId, UpdateGameDisplayCommand command) {
        Game game = catalogDomainService.requireGame(gameId);
        game.updateDisplayInfo(
                GameName.of(command.gameName()),
                command.description(),
                command.hot(),
                command.newGame());
        gameRepository.update(game);
        eventPublisher.publish(new GameUpdatedEvent(gameId));
        cacheGateway.evictGame(gameId);
    }

    @Transactional(rollbackFor = Exception.class)
    public void updateSortOrder(Long gameId, UpdateSortOrderCommand command) {
        Game game = catalogDomainService.requireGame(gameId);
        game.updateSortOrder(SortOrder.of(command.sortOrder()));
        gameRepository.update(game);
        eventPublisher.publish(new GameUpdatedEvent(gameId));
        cacheGateway.evictGame(gameId);
    }

    @Transactional(rollbackFor = Exception.class)
    public void updateStatus(Long gameId, UpdateGameStatusCommand command) {
        Game game = catalogDomainService.requireGame(gameId);
        game.updateStatus(GameStatus.valueOf(command.status()));
        gameRepository.update(game);
        eventPublisher.publish(new GameUpdatedEvent(gameId));
        cacheGateway.evictGame(gameId);
    }

    @Transactional(rollbackFor = Exception.class)
    public void updateIcon(Long gameId, UpdateIconCommand command) {
        Game game = catalogDomainService.requireGame(gameId);
        game.updateIcon(IconUrl.ofNullable(command.iconUrl()));
        gameRepository.update(game);
        eventPublisher.publish(new GameUpdatedEvent(gameId));
        cacheGateway.evictGame(gameId);
    }

    @Transactional(rollbackFor = Exception.class)
    public void updateCover(Long gameId, UpdateCoverCommand command) {
        Game game = catalogDomainService.requireGame(gameId);
        game.updateCover(CoverUrl.ofNullable(command.coverUrl()));
        gameRepository.update(game);
        eventPublisher.publish(new GameUpdatedEvent(gameId));
        cacheGateway.evictGame(gameId);
    }

    @Transactional(rollbackFor = Exception.class)
    public void switchVersion(Long gameId, SwitchVersionCommand command) {
        versionDomainService.switchGameVersion(gameId, command.versionId());
        eventPublisher.publish(new GameUpdatedEvent(gameId));
        cacheGateway.evictGame(gameId);
    }

    @Transactional(rollbackFor = Exception.class)
    public CategoryDTO createCategory(CreateCategoryCommand command) {
        CategoryCode code = CategoryCode.of(command.categoryCode());
        if (categoryRepository.existsByCode(code.value())) {
            throw new BusinessException(GameErrorCode.CATEGORY_CODE_DUPLICATE);
        }
        GameCategory category = categoryRepository.save(GameCategoryFactory.create(
                code, command.categoryName(),
                IconUrl.ofNullable(command.iconUrl()),
                SortOrder.of(command.sortOrder())));
        cacheGateway.evictCategoryList();
        return assembler.toCategoryDTO(category);
    }

    @Transactional(rollbackFor = Exception.class)
    public void assignCategory(Long gameId, AssignCategoryCommand command) {
        catalogDomainService.assignCategory(gameId, command.categoryId());
        cacheGateway.evictGame(gameId);
    }

    @Transactional(rollbackFor = Exception.class)
    public void unassignCategory(Long gameId, Long categoryId) {
        catalogDomainService.unassignCategory(gameId, categoryId);
        cacheGateway.evictGame(gameId);
    }

    public List<CategoryDTO> listCategories() {
        return categoryRepository.findAll().stream().map(assembler::toCategoryDTO).toList();
    }
}
