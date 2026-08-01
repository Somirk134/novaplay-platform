package com.novaplay.module.game.infrastructure.persistence.repository;

import com.novaplay.common.id.IdService;
import com.novaplay.module.game.domain.model.GameConfiguration;
import com.novaplay.module.game.domain.repository.GameConfigurationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * In-memory configuration repository (design gap: no MySQL table in frozen schema).
 */
@Component
@RequiredArgsConstructor
public class InMemoryGameConfigurationRepository implements GameConfigurationRepository {

    private final ConcurrentHashMap<Long, GameConfiguration> store = new ConcurrentHashMap<>();
    private final IdService idService;

    @Override
    public Optional<GameConfiguration> findById(Long id) {
        return Optional.ofNullable(store.get(id));
    }

    @Override
    public Optional<GameConfiguration> findByGameId(Long gameId) {
        return store.values().stream()
                .filter(c -> c.getGameId().equals(gameId))
                .findFirst();
    }

    @Override
    public List<GameConfiguration> findAllByGameId(Long gameId) {
        return store.values().stream()
                .filter(c -> c.getGameId().equals(gameId))
                .toList();
    }

    @Override
    public GameConfiguration save(GameConfiguration configuration) {
        Long id = idService.nextId();
        GameConfiguration saved = GameConfiguration.builder()
                .id(id)
                .gameId(configuration.getGameId())
                .configKey(configuration.getConfigKey())
                .configValue(configuration.getConfigValue())
                .maintenanceStatus(configuration.getMaintenanceStatus())
                .build();
        store.put(id, saved);
        return saved;
    }

    @Override
    public void update(GameConfiguration configuration) {
        store.put(configuration.getId(), configuration);
    }

    @Override
    public void deleteById(Long id) {
        store.remove(id);
    }
}
