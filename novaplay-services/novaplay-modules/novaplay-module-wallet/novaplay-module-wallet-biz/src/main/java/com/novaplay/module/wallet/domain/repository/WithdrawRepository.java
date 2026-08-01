package com.novaplay.module.wallet.domain.repository;

import com.novaplay.module.wallet.domain.model.*;
import java.util.Optional;

public interface WithdrawRepository {
    Optional<WalletWithdraw> findById(Long id);
    Optional<WalletWithdraw> findByWithdrawNo(String withdrawNo);
    WalletWithdraw save(WalletWithdraw withdraw);
    void update(WalletWithdraw withdraw);
}
