package com.novaplay.module.companion.domain.enums;

import com.novaplay.common.enums.ErrorCode;

public enum CompanionErrorCode implements ErrorCode {
    COMPANION_NOT_FOUND(100401, "陪玩师不存在"),
    COMPANION_ALREADY_EXISTS(100402, "用户已是陪玩师"),
    INVALID_COMPANION_STATUS(100403, "陪玩师状态不允许该操作"),
    APPLY_NOT_FOUND(100404, "申请不存在"),
    APPLY_NOT_PENDING(100405, "申请不在待审核状态"),
    APPLY_ALREADY_EXISTS(100406, "已有进行中的申请"),
    GAME_BIND_NOT_FOUND(100407, "游戏绑定不存在"),
    GAME_NOT_ENABLED(100408, "游戏未启用"),
    SERVICE_NOT_FOUND(100409, "服务不存在"),
    INVALID_SERVICE_STATUS(100410, "服务状态不允许该操作"),
    SCHEDULE_NOT_FOUND(100411, "排班不存在"),
    SCHEDULE_CONFLICT(100412, "排班时段冲突"),
    ONLINE_STATUS_NOT_FOUND(100413, "在线状态不存在"),
    ACCEPT_STATUS_NOT_FOUND(100414, "接单状态不存在"),
    TAG_NOT_FOUND(100415, "标签不存在"),
    USER_NOT_REAL_NAMED(100416, "用户未完成实名认证"),
    USER_NOT_ACTIVE(100417, "用户状态异常"),
    PRICE_NOT_FOUND(100418, "价格不存在"),
    SKILL_NOT_FOUND(100419, "技能认证不存在"),
    INVALID_SKILL_STATUS(100420, "技能认证状态不允许该操作");

    private final int code;
    private final String message;

    CompanionErrorCode(int code, String message) {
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
