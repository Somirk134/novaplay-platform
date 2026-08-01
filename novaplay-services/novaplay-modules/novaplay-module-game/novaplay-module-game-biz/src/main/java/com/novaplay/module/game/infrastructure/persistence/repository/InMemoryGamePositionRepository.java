package com.novaplay.module.game.infrastructure.persistence.repository;

import com.novaplay.common.id.IdService;
import com.novaplay.module.game.domain.model.GamePosition;
import com.novaplay.module.game.domain.repository.GamePositionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * In-memory position repository (design gap: no MySQL table in frozen schema).
 */
@Component
@RequiredArgsConstructor
public class InMemoryGamePositionRepository implements GamePositionRepository {

    private final ConcurrentHashMap<Long, GamePosition> store = new ConcurrentHashMap<>();
    private final IdService idService;

    @Override
    public Optional<GamePosition> findById(Long id) {
        return Optional.ofNullable(store.get(id));
    }

    @Override
    public List<GamePosition> findByGameId(Long gameId) {
        return store.values().stream()
                .filter(p -> p.getGameId().equals(gameId))
                .sorted(Comparator.comparingInt(p -> p.getSortOrder().value()))
                .toList();
    }

    @Override
    public GamePosition save(GamePosition position) {
        Long id = idService.nextId();
        GamePosition saved = GamePosition.builder()
                .id(id)
                .gameId(position.getGameId())
                .positionCode(position.getPositionCode())
                .positionName(position.getPositionName())
                .status(position.getStatus())
                .sortOrder(position.getSortOrder())
                .build();
        store.put(id, saved);
        return saved;
    }

    @Override
    public void update(GamePosition position) {
        store.put(position.getId(), position);
    }

    @Override
    public void deleteById(Long id) {
        store.remove(id);
    }
}
