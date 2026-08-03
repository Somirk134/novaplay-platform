package com.novaplay.module.game.config;

import com.novaplay.module.game.domain.enums.GameCategoryStatus;
import com.novaplay.module.game.domain.enums.GameStatus;
import com.novaplay.module.game.domain.model.Game;
import com.novaplay.module.game.domain.model.GameCategory;
import com.novaplay.module.game.domain.model.GameCategoryRel;
import com.novaplay.module.game.domain.model.vo.CategoryCode;
import com.novaplay.module.game.domain.model.vo.CoverUrl;
import com.novaplay.module.game.domain.model.vo.GameCode;
import com.novaplay.module.game.domain.model.vo.GameName;
import com.novaplay.module.game.domain.model.vo.IconUrl;
import com.novaplay.module.game.domain.model.vo.SortOrder;
import com.novaplay.module.game.domain.repository.GameCategoryRelRepository;
import com.novaplay.module.game.domain.repository.GameCategoryRepository;
import com.novaplay.module.game.domain.repository.GameRepository;
import com.novaplay.module.game.domain.repository.GameSearchCriteria;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/** standalone 环境使用可变内存数据，支持管理端真实查询与状态流转。 */
@Configuration
@Profile("standalone")
public class StandaloneGamePersistenceConfiguration {

    @Bean
    public GameRepository gameRepository() {
        Map<Long, Game> store = new ConcurrentHashMap<>();
        AtomicLong sequence = new AtomicLong(100L);
        seedGames(store);
        return new GameRepository() {
            @Override
            public Optional<Game> findById(Long id) {
                return Optional.ofNullable(store.get(id));
            }

            @Override
            public Optional<Game> findByCode(String gameCode) {
                return store.values().stream()
                        .filter(game -> game.getGameCode().value().equals(gameCode))
                        .findFirst();
            }

            @Override
            public boolean existsByCode(String gameCode) {
                return findByCode(gameCode).isPresent();
            }

            @Override
            public List<Game> findByStatus(GameStatus status) {
                return store.values().stream()
                        .filter(game -> game.getStatus() == status)
                        .sorted(gameComparator())
                        .toList();
            }

            @Override
            public List<Game> search(GameSearchCriteria criteria, int offset, int limit) {
                return filteredGames(store, criteria).stream()
                        .skip(Math.max(offset, 0))
                        .limit(Math.max(limit, 1))
                        .toList();
            }

            @Override
            public long count(GameSearchCriteria criteria) {
                return filteredGames(store, criteria).size();
            }

            @Override
            public Game save(Game game) {
                Game saved = game.getId() == null ? copyGame(game, sequence.incrementAndGet()) : game;
                store.put(saved.getId(), saved);
                return saved;
            }

            @Override
            public void update(Game game) {
                store.put(game.getId(), game);
            }
        };
    }

    @Bean
    public GameCategoryRepository gameCategoryRepository() {
        Map<Long, GameCategory> store = new ConcurrentHashMap<>();
        store.put(1001L, category(1001L, "mobile", "手游", 1));
        store.put(1002L, category(1002L, "moba", "MOBA", 2));
        store.put(1003L, category(1003L, "fps", "射击", 3));
        store.put(1004L, category(1004L, "competitive", "竞技", 4));
        store.put(1005L, category(1005L, "party", "派对", 5));
        AtomicLong sequence = new AtomicLong(1100L);
        return new GameCategoryRepository() {
            @Override
            public Optional<GameCategory> findById(Long id) {
                return Optional.ofNullable(store.get(id));
            }

            @Override
            public Optional<GameCategory> findByCode(String categoryCode) {
                return store.values().stream()
                        .filter(category -> category.getCategoryCode().value().equals(categoryCode))
                        .findFirst();
            }

            @Override
            public boolean existsByCode(String categoryCode) {
                return findByCode(categoryCode).isPresent();
            }

            @Override
            public List<GameCategory> findAll() {
                return store.values().stream()
                        .sorted(Comparator.comparingInt(category -> category.getSortOrder().value()))
                        .toList();
            }

            @Override
            public GameCategory save(GameCategory category) {
                GameCategory saved = category.getId() == null
                        ? copyCategory(category, sequence.incrementAndGet()) : category;
                store.put(saved.getId(), saved);
                return saved;
            }

            @Override
            public void update(GameCategory category) {
                store.put(category.getId(), category);
            }
        };
    }

    @Bean
    public GameCategoryRelRepository gameCategoryRelRepository() {
        Map<Long, GameCategoryRel> store = new ConcurrentHashMap<>();
        AtomicLong sequence = new AtomicLong(2000L);
        seedRelation(store, 1L, 1001L, sequence);
        seedRelation(store, 1L, 1002L, sequence);
        seedRelation(store, 2L, 1001L, sequence);
        seedRelation(store, 2L, 1003L, sequence);
        seedRelation(store, 3L, 1002L, sequence);
        seedRelation(store, 3L, 1004L, sequence);
        seedRelation(store, 4L, 1003L, sequence);
        seedRelation(store, 5L, 1001L, sequence);
        seedRelation(store, 5L, 1005L, sequence);
        return new GameCategoryRelRepository() {
            @Override
            public List<GameCategoryRel> findByGameId(Long gameId) {
                return store.values().stream().filter(rel -> rel.getGameId().equals(gameId)).toList();
            }

            @Override
            public List<GameCategoryRel> findByCategoryId(Long categoryId) {
                return store.values().stream().filter(rel -> rel.getCategoryId().equals(categoryId)).toList();
            }

            @Override
            public boolean exists(Long gameId, Long categoryId) {
                return store.values().stream().anyMatch(rel ->
                        rel.getGameId().equals(gameId) && rel.getCategoryId().equals(categoryId));
            }

            @Override
            public GameCategoryRel save(GameCategoryRel rel) {
                GameCategoryRel saved = rel.getId() == null
                        ? GameCategoryRel.builder().id(sequence.incrementAndGet())
                        .gameId(rel.getGameId()).categoryId(rel.getCategoryId()).build()
                        : rel;
                store.put(saved.getId(), saved);
                return saved;
            }

            @Override
            public void deleteByGameIdAndCategoryId(Long gameId, Long categoryId) {
                store.entrySet().removeIf(entry -> entry.getValue().getGameId().equals(gameId)
                        && entry.getValue().getCategoryId().equals(categoryId));
            }

            @Override
            public void deleteByGameId(Long gameId) {
                store.entrySet().removeIf(entry -> entry.getValue().getGameId().equals(gameId));
            }
        };
    }

    private static void seedGames(Map<Long, Game> store) {
        store.put(1L, game(1L, "game_1001", "王者荣耀", "5V5团队公平竞技手游", true, true,
                28742, 2890L, 1, GameStatus.ENABLED, 100101L));
        store.put(2L, game(2L, "game_1002", "和平精英", "百人竞技战术手游", true, false,
                15236, 2450L, 2, GameStatus.ENABLED, 100201L));
        store.put(3L, game(3L, "game_1003", "英雄联盟", "经典MOBA团队竞技", false, false,
                12105, 3200L, 3, GameStatus.DISABLED, 100301L));
        store.put(4L, game(4L, "game_1004", "穿越火线", "经典FPS射击竞技", false, false,
                6882, 2000L, 4, GameStatus.OFFLINE, 100401L));
        store.put(5L, game(5L, "game_1005", "第五人格", "非对称对抗竞技", false, true,
                3421, 1800L, 5, GameStatus.DRAFT, null));
    }

    private static Game game(Long id, String code, String name, String description,
                             boolean hot, boolean newGame, int companionCount, long avgPrice,
                             int sortOrder, GameStatus status, Long currentVersionId) {
        return Game.builder()
                .id(id).gameCode(GameCode.of(code)).gameName(GameName.of(name))
                .iconUrl(IconUrl.ofNullable("/game-assets/" + code + "-icon.jpg"))
                .coverUrl(CoverUrl.ofNullable("/game-assets/" + code + "-cover.jpg"))
                .description(description).hot(hot).newGame(newGame)
                .companionCount(companionCount).avgPrice(avgPrice)
                .sortOrder(SortOrder.of(sortOrder)).status(status)
                .currentVersionId(currentVersionId).build();
    }

    private static Game copyGame(Game game, Long id) {
        return Game.builder()
                .id(id).gameCode(game.getGameCode()).gameName(game.getGameName())
                .iconUrl(game.getIconUrl()).coverUrl(game.getCoverUrl())
                .description(game.getDescription()).hot(game.isHot()).newGame(game.isNewGame())
                .companionCount(game.getCompanionCount()).avgPrice(game.getAvgPrice())
                .sortOrder(game.getSortOrder()).status(game.getStatus())
                .currentVersionId(game.getCurrentVersionId())
                .configurationId(game.getConfigurationId()).build();
    }

    private static List<Game> filteredGames(Map<Long, Game> store, GameSearchCriteria criteria) {
        return store.values().stream()
                .filter(game -> criteria.gameId() == null || game.getId().equals(criteria.gameId()))
                .filter(game -> criteria.gameCode() == null || game.getGameCode().value().contains(criteria.gameCode()))
                .filter(game -> criteria.gameName() == null || game.getGameName().value().contains(criteria.gameName()))
                .filter(game -> criteria.status() == null || game.getStatus() == criteria.status())
                .filter(game -> criteria.hot() == null || game.isHot() == criteria.hot())
                .filter(game -> criteria.newGame() == null || game.isNewGame() == criteria.newGame())
                .sorted(gameComparator())
                .toList();
    }

    private static Comparator<Game> gameComparator() {
        return Comparator.comparingInt((Game game) -> game.getSortOrder().value())
                .thenComparing(Game::getId);
    }

    private static GameCategory category(Long id, String code, String name, int order) {
        return GameCategory.builder().id(id).categoryCode(CategoryCode.of(code))
                .categoryName(name).sortOrder(SortOrder.of(order))
                .status(GameCategoryStatus.ENABLED).build();
    }

    private static GameCategory copyCategory(GameCategory category, Long id) {
        return GameCategory.builder().id(id).categoryCode(category.getCategoryCode())
                .categoryName(category.getCategoryName()).iconUrl(category.getIconUrl())
                .sortOrder(category.getSortOrder()).status(category.getStatus()).build();
    }

    private static void seedRelation(Map<Long, GameCategoryRel> store, Long gameId,
                                     Long categoryId, AtomicLong sequence) {
        Long id = sequence.incrementAndGet();
        store.put(id, GameCategoryRel.builder().id(id).gameId(gameId).categoryId(categoryId).build());
    }
}
