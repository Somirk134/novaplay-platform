package com.novaplay.module.game.infrastructure.persistence.repository;

import com.novaplay.common.id.IdService;
import com.novaplay.module.game.domain.model.GameArea;
import com.novaplay.module.game.domain.repository.GameAreaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * In-memory area repository (design gap: no MySQL table in frozen schema).
 */
@Component
@RequiredArgsConstructor
public class InMemoryGameAreaRepository implements GameAreaRepository {

    private final ConcurrentHashMap<Long, GameArea> store = new ConcurrentHashMap<>();
    private final IdService idService;

    @Override
    public Optional<GameArea> findById(Long id) {
        return Optional.ofNullable(store.get(id));
    }

    @Override
    public List<GameArea> findByGameId(Long gameId) {
        return store.values().stream()
                .filter(a -> a.getGameId().equals(gameId))
                .sorted(Comparator.comparingInt(a -> a.getSortOrder().value()))
                .toList();
    }

    @Override
    public GameArea save(GameArea area) {
        Long id = idService.nextId();
        GameArea saved = GameArea.builder()
                .id(id)
                .gameId(area.getGameId())
                .areaCode(area.getAreaCode())
                .areaName(area.getAreaName())
                .status(area.getStatus())
                .sortOrder(area.getSortOrder())
                .build();
        store.put(id, saved);
        return saved;
    }

    @Override
    public void update(GameArea area) {
        store.put(area.getId(), area);
    }

    @Override
    public void deleteById(Long id) {
        store.remove(id);
    }
}
