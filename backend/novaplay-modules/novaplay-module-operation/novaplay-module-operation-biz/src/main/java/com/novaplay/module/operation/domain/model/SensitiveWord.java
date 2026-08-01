package com.novaplay.module.operation.domain.model;

import com.novaplay.module.operation.domain.enums.SensitiveWordStatus;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class SensitiveWord {
    private Long id;
    private String word;
    private String wordNormalized;
    private String category;
    private String level;
    private SensitiveWordStatus status;
    private String source;
    private String extJson;
    private boolean deleted;

    public static SensitiveWord create(String word, String category, String level) {
        String normalized = word == null ? "" : word.trim().toLowerCase();
        return SensitiveWord.builder()
                .word(word).wordNormalized(normalized)
                .category(category == null ? "OTHER" : category)
                .level(level == null ? "WARN" : level)
                .status(SensitiveWordStatus.ENABLED).source("MANUAL").deleted(false)
                .build();
    }

    public void disable() { status = SensitiveWordStatus.DISABLED; }
    public void enable() { status = SensitiveWordStatus.ENABLED; }
    public boolean isEnabled() { return status == SensitiveWordStatus.ENABLED; }
}
