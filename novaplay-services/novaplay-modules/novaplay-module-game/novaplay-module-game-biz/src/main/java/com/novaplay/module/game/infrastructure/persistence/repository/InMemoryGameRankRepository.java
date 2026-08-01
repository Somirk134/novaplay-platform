package com.novaplay.module.game.infrastructure.persistence.repository;

import com.novaplay.common.id.IdService;
import com.novaplay.module.game.domain.model.GameRank;
import com.novaplay.module.game.domain.repository.GameRankRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * In-memory rank repository (design gap: no MySQL table in frozen schema).
 */
@Component
@RequiredArgsConstructor
public class InMemoryGameRankRepository implements GameRankRepository {

    private final ConcurrentHashMap<Long, GameRank> store = new ConcurrentHashMap<>();
    private final IdService idService;

    @Override
    public Optional<GameRank> findById(Long id) {
        return Optional.ofNullable(store.get(id));
    }

    @Override
    public List<GameRank> findByGameId(Long gameId) {
        return store.values().stream()
                .filter(r -> r.getGameId().equals(gameId))
                .sorted(Comparator.comparingInt(r -> r.getSortOrder().value()))
                .toList();
    }

    @Override
    public GameRank save(GameRank rank) {
        Long id = idService.nextId();
        GameRank saved = GameRank.builder()
                .id(id)
                .gameId(rank.getGameId())
                .rankCode(rank.getRankCode())
                .rankName(rank.getRankName())
                .status(rank.getStatus())
                .sortOrder(rank.getSortOrder())
                .build();
        store.put(id, saved);
        return saved;
    }

    @Override
    public void update(GameRank rank) {
        store.put(rank.getId(), rank);
    }

    @Override
    public void deleteById(Long id) {
        store.remove(id);
    }
}
