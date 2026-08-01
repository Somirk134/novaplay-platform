package com.novaplay.module.game.domain.enums;

import com.novaplay.common.enums.ErrorCode;

/**
 * Game domain error codes (10 03 xx segment).
 */
public enum GameErrorCode implements ErrorCode {

    GAME_NOT_FOUND(100301, "游戏不存在"),
    GAME_CODE_DUPLICATE(100302, "游戏编码已存在"),
    INVALID_GAME_STATUS(100303, "游戏状态不允许该操作"),
    CATEGORY_NOT_FOUND(100304, "游戏分类不存在"),
    CATEGORY_CODE_DUPLICATE(100305, "分类编码已存在"),
    AREA_NOT_FOUND(100306, "游戏区服不存在"),
    RANK_NOT_FOUND(100307, "段位不存在"),
    HERO_NOT_FOUND(100308, "英雄不存在"),
    POSITION_NOT_FOUND(100309, "位置不存在"),
    TAG_NOT_FOUND(100310, "标签不存在"),
    VERSION_NOT_FOUND(100311, "版本不存在"),
    CONFIGURATION_NOT_FOUND(100312, "配置不存在"),
    VERSION_NOT_PUBLISHED(100313, "版本未发布"),
    CATEGORY_REL_EXISTS(100314, "游戏已关联该分类");

    private final int code;
    private final String message;

    GameErrorCode(int code, String message) {
        this.code = code;
        this.message = message;
    }

    @Override
    public int getCode() {
        return code;
    }

    @Override
    public String getMessage() {
        return message;
    }
}
