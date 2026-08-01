package com.novaplay.module.wallet.application.support;

import com.novaplay.common.constant.CacheKeyConstants;
import java.time.Duration;

public final class WalletCacheKeys {
    private WalletCacheKeys() {}
    private static final String PREFIX = CacheKeyConstants.GLOBAL_PREFIX + "wallet:";
    public static final Duration BALANCE_TTL = Duration.ofMinutes(10);
    public static final Duration DETAIL_TTL = Duration.ofMinutes(15);
    public static final Duration TRANSACTION_TTL = Duration.ofMinutes(10);
    public static final Duration WITHDRAW_TTL = Duration.ofMinutes(15);
    public static final Duration FREEZE_TTL = Duration.ofMinutes(10);

    public static String balance(Long accountId) { return PREFIX + "balance:" + accountId; }
    public static String detail(Long accountId) { return PREFIX + "detail:" + accountId; }
    public static String transaction(Long accountId) { return PREFIX + "transaction:" + accountId; }
    public static String withdraw(Long withdrawId) { return PREFIX + "withdraw:" + withdrawId; }
    public static String freeze(Long accountId) { return PREFIX + "freeze:" + accountId; }
}
