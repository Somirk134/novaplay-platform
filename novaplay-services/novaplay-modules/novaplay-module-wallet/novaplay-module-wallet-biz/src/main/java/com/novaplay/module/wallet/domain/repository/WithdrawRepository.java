package com.novaplay.module.wallet.domain.repository;

import com.novaplay.module.wallet.domain.model.*;
import java.util.List;
import java.util.Optional;

public interface WithdrawRepository {
    Optional<WalletWithdraw> findById(Long id);
    Optional<WalletWithdraw> findByWithdrawNo(String withdrawNo);
    List<WalletWithdraw> search(WithdrawSearchCriteria criteria, int offset, int limit);
    long count(WithdrawSearchCriteria criteria);
    WalletWithdraw save(WalletWithdraw withdraw);
    void update(WalletWithdraw withdraw);
}
