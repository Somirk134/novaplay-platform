package com.novaplay.module.wallet.api.event;

public final class WalletEventTopics {
    private WalletEventTopics() {}
    public static final String CREATED = "wallet.created";
    public static final String BALANCE_CHANGED = "wallet.balance.changed";
    public static final String FROZEN = "wallet.frozen";
    public static final String UNFROZEN = "wallet.unfrozen";
    public static final String WITHDRAW_APPLIED = "wallet.withdraw.applied";
    public static final String WITHDRAW_SUCCESS = "wallet.withdraw.success";
    public static final String WITHDRAW_FAILED = "wallet.withdraw.failed";
    public static final String TRANSACTION_CREATED = "wallet.transaction.created";
}
