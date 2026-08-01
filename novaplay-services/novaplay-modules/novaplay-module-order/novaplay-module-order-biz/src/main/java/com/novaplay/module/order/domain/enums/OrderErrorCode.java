package com.novaplay.module.order.domain.enums;

import com.novaplay.common.enums.ErrorCode;

public enum OrderErrorCode implements ErrorCode {
    ORDER_NOT_FOUND(100601, "订单不存在"),
    INVALID_ORDER_STATUS(100602, "订单状态不允许该操作"),
    INVALID_STATUS_TRANSITION(100603, "非法状态流转"),
    COMPANION_NOT_CERTIFIED(100604, "陪玩师未认证"),
    COMPANION_NOT_FOUND(100605, "陪玩师不存在"),
    STUDIO_NOT_ACTIVE(100606, "工作室不可用"),
    GAME_NOT_ENABLED(100607, "游戏未启用"),
    USER_NOT_ACTIVE(100608, "用户状态异常"),
    SERVICE_NOT_FOUND(100609, "服务不存在"),
    PRICE_NOT_FOUND(100610, "价格配置不存在"),
    DUPLICATE_ORDER(100611, "重复下单"),
    PERMISSION_DENIED(100612, "无权操作该订单"),
    PAYMENT_FAILED(100613, "支付失败"),
    REFUND_FAILED(100614, "退款失败");

    private final int code;
    private final String message;

    OrderErrorCode(int code, String message) {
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
