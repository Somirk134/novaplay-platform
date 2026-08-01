package com.novaplay.module.wallet.infrastructure.cache;

import com.novaplay.common.cache.CacheService;
import com.novaplay.module.wallet.application.support.WalletCacheKeys;
import com.novaplay.module.wallet.domain.gateway.WalletCacheGateway;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component
@Profile("!standalone")
@RequiredArgsConstructor
public class WalletCacheGatewayImpl implements WalletCacheGateway {
    private final CacheService cacheService;

    @Override public void evictBalance(Long accountId) { cacheService.delete(WalletCacheKeys.balance(accountId)); }
    @Override public void evictDetail(Long accountId) { cacheService.delete(WalletCacheKeys.detail(accountId)); }
    @Override public void evictTransaction(Long accountId) { cacheService.delete(WalletCacheKeys.transaction(accountId)); }
    @Override public void evictWithdraw(Long withdrawId) { cacheService.delete(WalletCacheKeys.withdraw(withdrawId)); }
    @Override public void evictFreeze(Long accountId) { cacheService.delete(WalletCacheKeys.freeze(accountId)); }
}
