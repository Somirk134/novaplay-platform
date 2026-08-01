package com.novaplay.module.wallet.domain.enums;

import com.novaplay.common.enums.ErrorCode;

public enum WalletErrorCode implements ErrorCode {
    WALLET_NOT_FOUND(100801, "钱包不存在"),
    TRANSACTION_NOT_FOUND(100802, "流水不存在"),
    WITHDRAW_NOT_FOUND(100803, "提现单不存在"),
    ESCROW_NOT_FOUND(100804, "托管记录不存在"),
    RECHARGE_NOT_FOUND(100805, "充值单不存在"),
    INVALID_WALLET_STATUS(100806, "钱包状态不允许该操作"),
    INVALID_WITHDRAW_STATUS(100807, "提现状态不允许该操作"),
    INVALID_STATUS_TRANSITION(100808, "非法状态流转"),
    INSUFFICIENT_BALANCE(100809, "余额不足"),
    INSUFFICIENT_FROZEN(100810, "冻结金额不足"),
    DUPLICATE_WALLET(100811, "钱包已存在"),
    DUPLICATE_ESCROW(100812, "托管记录已存在"),
    DUPLICATE_TRANSACTION(100813, "重复流水"),
    AMOUNT_INVALID(100814, "金额不合法"),
    BANK_ACCOUNT_NOT_FOUND(100815, "提现账户不存在"),
    ORDER_NOT_FOUND(100816, "关联订单不存在");

    private final int code;
    private final String message;

    WalletErrorCode(int code, String message) {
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
