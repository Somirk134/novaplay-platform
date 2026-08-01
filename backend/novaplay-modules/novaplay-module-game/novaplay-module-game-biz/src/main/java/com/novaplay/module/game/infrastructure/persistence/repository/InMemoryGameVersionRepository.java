package com.novaplay.module.game.infrastructure.persistence.repository;

import com.novaplay.common.id.IdService;
import com.novaplay.module.game.domain.model.GameVersion;
import com.novaplay.module.game.domain.repository.GameVersionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * In-memory version repository (design gap: no MySQL table in frozen schema).
 */
@Component
@RequiredArgsConstructor
public class InMemoryGameVersionRepository implements GameVersionRepository {

    private final ConcurrentHashMap<Long, GameVersion> store = new ConcurrentHashMap<>();
    private final IdService idService;

    @Override
    public Optional<GameVersion> findById(Long id) {
        return Optional.ofNullable(store.get(id));
    }

    @Override
    public List<GameVersion> findByGameId(Long gameId) {
        return store.values().stream()
                .filter(v -> v.getGameId().equals(gameId))
                .sorted(Comparator.comparing(GameVersion::getVersionCode))
                .toList();
    }

    @Override
    public GameVersion save(GameVersion version) {
        Long id = idService.nextId();
        GameVersion saved = GameVersion.builder()
                .id(id)
                .gameId(version.getGameId())
                .versionCode(version.getVersionCode())
                .versionName(version.getVersionName())
                .status(version.getStatus())
                .publishedAt(version.getPublishedAt())
                .build();
        store.put(id, saved);
        return saved;
    }

    @Override
    public void update(GameVersion version) {
        store.put(version.getId(), version);
    }

    @Override
    public void deleteById(Long id) {
        store.remove(id);
    }
}
