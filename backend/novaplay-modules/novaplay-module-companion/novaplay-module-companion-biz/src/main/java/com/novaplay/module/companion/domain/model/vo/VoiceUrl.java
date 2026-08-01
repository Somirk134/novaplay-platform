package com.novaplay.module.companion.domain.model.vo;

public record VoiceUrl(String value) {
    public static VoiceUrl ofNullable(String value) {
        return value == null ? null : new VoiceUrl(value);
    }
}
