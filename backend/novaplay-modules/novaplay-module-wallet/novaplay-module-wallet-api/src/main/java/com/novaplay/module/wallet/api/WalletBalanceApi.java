package com.novaplay.module.wallet.api;

import com.novaplay.module.wallet.api.dto.WalletBalanceDTO;
import java.util.Optional;

public interface WalletBalanceApi {
    Optional<WalletBalanceDTO> getBalance(Long ownerId, String ownerType);
    Optional<WalletBalanceDTO> getBalanceByAccountId(Long accountId);
}
