package com.novaplay.module.wallet.application.service;

import com.novaplay.common.cache.CacheService;
import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.wallet.application.assembler.WalletAssembler;
import com.novaplay.module.wallet.application.dto.TransactionListItemDTO;
import com.novaplay.module.wallet.application.dto.WalletBalanceDTO;
import com.novaplay.module.wallet.application.dto.WalletDetailDTO;
import com.novaplay.module.wallet.application.query.TransactionSearchQuery;
import com.novaplay.module.wallet.application.query.WalletDetailQuery;
import com.novaplay.module.wallet.application.support.WalletCacheKeys;
import com.novaplay.module.wallet.domain.enums.OwnerType;
import com.novaplay.module.wallet.domain.enums.WalletErrorCode;
import com.novaplay.module.wallet.domain.model.Wallet;
import com.novaplay.module.wallet.domain.repository.WalletRepository;
import com.novaplay.module.wallet.domain.repository.WalletTransactionRepository;
import com.novaplay.module.wallet.domain.service.WalletDomainService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
@Profile("!standalone")
@RequiredArgsConstructor
public class WalletQueryApplicationService {
    private final WalletRepository walletRepository;
    private final WalletTransactionRepository transactionRepository;
    private final WalletDomainService walletDomainService;
    private final CacheService cacheService;

    public WalletDetailDTO getDetail(WalletDetailQuery query) {
        if (query.getAccountId() != null) {
            String key = WalletCacheKeys.detail(query.getAccountId());
            Optional<WalletDetailDTO> cached = cacheService.get(key, WalletDetailDTO.class);
            if (cached.isPresent()) return cached.get();
            Wallet wallet = walletDomainService.requireWallet(query.getAccountId());
            WalletDetailDTO dto = WalletAssembler.toDetailDTO(wallet);
            cacheService.set(key, dto, WalletCacheKeys.DETAIL_TTL);
            return dto;
        }
        OwnerType ownerType = OwnerType.valueOf(query.getOwnerType());
        Wallet wallet = walletDomainService.requireWallet(query.getOwnerId(), ownerType);
        return WalletAssembler.toDetailDTO(wallet);
    }

    public WalletBalanceDTO getBalance(Long ownerId, String ownerType) {
        OwnerType type = OwnerType.valueOf(ownerType);
        Wallet wallet = walletDomainService.requireWallet(ownerId, type);
        String key = WalletCacheKeys.balance(wallet.getId());
        Optional<WalletBalanceDTO> cached = cacheService.get(key, WalletBalanceDTO.class);
        if (cached.isPresent()) return cached.get();
        WalletBalanceDTO dto = WalletAssembler.toBalanceDTO(wallet);
        cacheService.set(key, dto, WalletCacheKeys.BALANCE_TTL);
        return dto;
    }

    public WalletBalanceDTO getBalanceByAccountId(Long accountId) {
        Wallet wallet = walletDomainService.requireWallet(accountId);
        return WalletAssembler.toBalanceDTO(wallet);
    }

    public List<TransactionListItemDTO> searchTransactions(TransactionSearchQuery query) {
        String key = WalletCacheKeys.transaction(query.getAccountId()) + ":" + query.getOffset() + ":" + query.getLimit();
        Optional<List> cached = cacheService.get(key, List.class);
        if (cached.isPresent()) return cached.get();
        List<TransactionListItemDTO> list = transactionRepository.listByAccount(query.getAccountId(), query.getOffset(), query.getLimit())
                .stream().map(WalletAssembler::toTransactionItem).toList();
        cacheService.set(key, list, WalletCacheKeys.TRANSACTION_TTL);
        return list;
    }
}
