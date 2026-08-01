package com.novaplay.module.game.infrastructure.persistence.repository;

import com.novaplay.common.id.IdService;
import com.novaplay.module.game.domain.model.GameHero;
import com.novaplay.module.game.domain.repository.GameHeroRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * In-memory hero repository (design gap: no MySQL table in frozen schema).
 */
@Component
@RequiredArgsConstructor
public class InMemoryGameHeroRepository implements GameHeroRepository {

    private final ConcurrentHashMap<Long, GameHero> store = new ConcurrentHashMap<>();
    private final IdService idService;

    @Override
    public Optional<GameHero> findById(Long id) {
        return Optional.ofNullable(store.get(id));
    }

    @Override
    public List<GameHero> findByGameId(Long gameId) {
        return store.values().stream()
                .filter(h -> h.getGameId().equals(gameId))
                .sorted(Comparator.comparingInt(h -> h.getSortOrder().value()))
                .toList();
    }

    @Override
    public GameHero save(GameHero hero) {
        Long id = idService.nextId();
        GameHero saved = GameHero.builder()
                .id(id)
                .gameId(hero.getGameId())
                .heroCode(hero.getHeroCode())
                .heroName(hero.getHeroName())
                .iconUrl(hero.getIconUrl())
                .status(hero.getStatus())
                .sortOrder(hero.getSortOrder())
                .build();
        store.put(id, saved);
        return saved;
    }

    @Override
    public void update(GameHero hero) {
        store.put(hero.getId(), hero);
    }

    @Override
    public void deleteById(Long id) {
        store.remove(id);
    }
}
