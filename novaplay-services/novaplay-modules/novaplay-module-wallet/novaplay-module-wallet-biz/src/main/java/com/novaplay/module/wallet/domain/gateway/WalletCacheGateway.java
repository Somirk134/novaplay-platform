package com.novaplay.module.wallet.domain.gateway;

public interface WalletCacheGateway {
    void evictBalance(Long accountId);
    void evictDetail(Long accountId);
    void evictTransaction(Long accountId);
    void evictWithdraw(Long withdrawId);
    void evictFreeze(Long accountId);
}
