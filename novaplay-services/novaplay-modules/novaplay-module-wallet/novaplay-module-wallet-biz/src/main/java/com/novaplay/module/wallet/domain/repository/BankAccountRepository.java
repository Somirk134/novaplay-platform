package com.novaplay.module.wallet.domain.repository;

import com.novaplay.module.wallet.domain.model.*;
import java.util.List;
import java.util.Optional;

public interface BankAccountRepository {
    Optional<WalletBankAccount> findById(Long id);
    List<WalletBankAccount> listByAccountId(Long accountId);
}
