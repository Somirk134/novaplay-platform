package com.novaplay.module.game.domain.model;

import com.novaplay.module.game.domain.enums.VersionStatus;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

/**
 * Game version entity.
 *
 * <p>Design gap: no MySQL table in frozen schema; persisted in-memory only.
 */
@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class GameVersion {

    private Long id;
    private Long gameId;
    private String versionCode;
    private String versionName;
    private VersionStatus status;
    private LocalDateTime publishedAt;

    public void publish() {
        this.status = VersionStatus.PUBLISHED;
        this.publishedAt = LocalDateTime.now();
    }
}
