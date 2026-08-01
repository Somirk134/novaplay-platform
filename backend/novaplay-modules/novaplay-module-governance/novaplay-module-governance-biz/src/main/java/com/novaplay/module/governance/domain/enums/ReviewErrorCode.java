package com.novaplay.module.governance.domain.enums;

import com.novaplay.common.enums.ErrorCode;

public enum ReviewErrorCode implements ErrorCode {
    REVIEW_NOT_FOUND(100901, "评价不存在"),
    ORDER_NOT_FOUND(100902, "订单不存在"),
    ORDER_NOT_REVIEWABLE(100903, "订单状态不可评价"),
    DUPLICATE_REVIEW(100904, "该订单已评价"),
    INVALID_REVIEW_STATUS(100905, "评价状态不允许该操作"),
    INVALID_STATUS_TRANSITION(100906, "非法状态流转"),
    PERMISSION_DENIED(100907, "无权操作该评价"),
    USER_NOT_ACTIVE(100908, "用户状态异常"),
    COMPANION_NOT_FOUND(100909, "陪玩师不存在"),
    STUDIO_NOT_ACTIVE(100910, "工作室不可用"),
    APPEND_NOT_ALLOWED(100911, "不可追评"),
    APPEND_WINDOW_EXPIRED(100912, "追评窗口已过期"),
    DUPLICATE_REPLY(100913, "该评价已有回复"),
    DUPLICATE_LIKE(100914, "已点赞"),
    LIKE_NOT_FOUND(100915, "未点赞"),
    DUPLICATE_REPORT(100916, "已举报该评价"),
    REPORT_NOT_FOUND(100917, "举报记录不存在");

    private final int code;
    private final String message;

    ReviewErrorCode(int code, String message) {
        this.code = code;
        this.message = message;
    }

    @Override public int getCode() { return code; }
    @Override public String getMessage() { return message; }
}
