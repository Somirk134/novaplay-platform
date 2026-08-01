package com.novaplay.module.wallet.api;

import com.novaplay.module.wallet.api.dto.WalletTransactionDTO;
import java.util.List;

public interface WalletTransactionApi {
    List<WalletTransactionDTO> listByAccount(Long accountId, int offset, int limit);
    long countByAccount(Long accountId);
}
