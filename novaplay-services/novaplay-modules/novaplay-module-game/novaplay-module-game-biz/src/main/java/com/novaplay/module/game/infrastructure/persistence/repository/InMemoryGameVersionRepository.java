package com.novaplay.module.game.infrastructure.persistence.repository;

import com.novaplay.common.id.IdService;
import com.novaplay.module.game.domain.enums.VersionStatus;
import com.novaplay.module.game.domain.model.GameVersion;
import com.novaplay.module.game.domain.repository.GameVersionRepository;
import lombok.RequiredArgsConstructor;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.time.LocalDateTime;
import java.util.concurrent.ConcurrentHashMap;

/**
 * In-memory version repository (design gap: no MySQL table in frozen schema).
 */
@Component
@RequiredArgsConstructor
public class InMemoryGameVersionRepository implements GameVersionRepository {

    private final ConcurrentHashMap<Long, GameVersion> store = new ConcurrentHashMap<>();
    private final IdService idService;

    /** standalone 与无版本表环境都需要一组可查询、可切换的版本历史。 */
    @PostConstruct
    void seedVersions() {
        seed(100101L, 1L, "v1001_20250526", "五月竞技版", VersionStatus.PUBLISHED, "2025-05-26T10:32:11");
        seed(100102L, 1L, "v1001_20250602", "六月体验版", VersionStatus.DRAFT, null);
        seed(100201L, 2L, "v1002_20250520", "海岛赛季版", VersionStatus.PUBLISHED, "2025-05-20T16:48:22");
        seed(100301L, 3L, "v1003_20250518", "峡谷平衡版", VersionStatus.PUBLISHED, "2025-05-18T15:12:08");
        seed(100401L, 4L, "v1004_20250512", "经典竞技版", VersionStatus.PUBLISHED, "2025-05-12T14:22:10");
        seed(100501L, 5L, "v1005_20250601", "庄园预发布版", VersionStatus.DRAFT, null);
    }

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

    private void seed(Long id, Long gameId, String code, String name,
                      VersionStatus status, String publishedAt) {
        store.putIfAbsent(id, GameVersion.builder()
                .id(id).gameId(gameId).versionCode(code).versionName(name)
                .status(status)
                .publishedAt(publishedAt == null ? null : LocalDateTime.parse(publishedAt))
                .build());
    }
}
