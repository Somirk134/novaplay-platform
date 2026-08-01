package com.novaplay.module.wallet.domain.repository;

import com.novaplay.module.wallet.domain.model.*;
import java.util.List;
import java.util.Optional;

public interface WalletTransactionRepository {
    Optional<WalletTransaction> findByTxNo(String txNo);
    WalletTransaction save(WalletTransaction tx);
    List<WalletTransaction> listByAccount(Long accountId, int offset, int limit);
    long countByAccount(Long accountId);
}
