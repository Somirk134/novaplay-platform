package com.novaplay.module.game.infrastructure.persistence.repository;

import com.novaplay.common.id.IdService;
import com.novaplay.module.game.domain.model.GameTag;
import com.novaplay.module.game.domain.repository.GameTagRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * In-memory tag repository (design gap: no MySQL table in frozen schema).
 */
@Component
@RequiredArgsConstructor
public class InMemoryGameTagRepository implements GameTagRepository {

    private final ConcurrentHashMap<Long, GameTag> store = new ConcurrentHashMap<>();
    private final IdService idService;

    @Override
    public Optional<GameTag> findById(Long id) {
        return Optional.ofNullable(store.get(id));
    }

    @Override
    public List<GameTag> findByGameId(Long gameId) {
        return store.values().stream()
                .filter(t -> t.getGameId().equals(gameId))
                .sorted(Comparator.comparingInt(t -> t.getSortOrder().value()))
                .toList();
    }

    @Override
    public GameTag save(GameTag tag) {
        Long id = idService.nextId();
        GameTag saved = GameTag.builder()
                .id(id)
                .gameId(tag.getGameId())
                .tagCode(tag.getTagCode())
                .tagName(tag.getTagName())
                .status(tag.getStatus())
                .sortOrder(tag.getSortOrder())
                .build();
        store.put(id, saved);
        return saved;
    }

    @Override
    public void update(GameTag tag) {
        store.put(tag.getId(), tag);
    }

    @Override
    public void deleteById(Long id) {
        store.remove(id);
    }
}
