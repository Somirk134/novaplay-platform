package com.novaplay.module.game.domain.model.vo;

import com.novaplay.common.exception.ParameterException;

import java.util.Objects;

/**
 * Game display name value object (game_game.game_name).
 */
public final class GameName {

    private static final int MIN_LENGTH = 1;
    private static final int MAX_LENGTH = 64;

    private final String value;

    private GameName(String value) {
        this.value = value;
    }

    public static GameName of(String value) {
        if (value == null || value.isBlank()) {
            throw new ParameterException("游戏名称不能为空");
        }
        String trimmed = value.trim();
        if (trimmed.length() < MIN_LENGTH || trimmed.length() > MAX_LENGTH) {
            throw new ParameterException("游戏名称长度必须在 " + MIN_LENGTH + "-" + MAX_LENGTH + " 个字符之间");
        }
        return new GameName(trimmed);
    }

    public String value() {
        return value;
    }

    @Override
    public boolean equals(Object o) {
        return this == o || (o instanceof GameName other && value.equals(other.value));
    }

    @Override
    public int hashCode() {
        return Objects.hash(value);
    }

    @Override
    public String toString() {
        return value;
    }
}
