package com.novaplay.module.payment.domain.enums;

import com.novaplay.common.enums.ErrorCode;

public enum PaymentErrorCode implements ErrorCode {
    PAYMENT_NOT_FOUND(100701, "支付单不存在"),
    REFUND_NOT_FOUND(100702, "退款单不存在"),
    INVALID_PAYMENT_STATUS(100703, "支付状态不允许该操作"),
    INVALID_REFUND_STATUS(100704, "退款状态不允许该操作"),
    INVALID_STATUS_TRANSITION(100705, "非法状态流转"),
    DUPLICATE_PAYMENT(100706, "重复支付"),
    DUPLICATE_REFUND(100707, "重复退款"),
    CHANNEL_NOT_FOUND(100708, "支付渠道不存在"),
    CHANNEL_DISABLED(100709, "支付渠道已禁用"),
    SIGNATURE_VERIFY_FAILED(100710, "签名校验失败"),
    IDEMPOTENT_CONFLICT(100711, "幂等冲突"),
    ORDER_NOT_FOUND(100712, "关联订单不存在"),
    AMOUNT_INVALID(100713, "金额不合法"),
    NOTIFY_PROCESS_FAILED(100714, "回调处理失败");

    private final int code;
    private final String message;

    PaymentErrorCode(int code, String message) {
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
