package com.novaplay.module.wallet.domain.repository;

import com.novaplay.module.wallet.domain.model.*;
import com.novaplay.module.wallet.domain.enums.FreezeType;
import java.util.Optional;

public interface FreezeRecordRepository {
    WalletFreezeRecord save(WalletFreezeRecord record);
    void update(WalletFreezeRecord record);
    Optional<WalletFreezeRecord> findActiveByBiz(Long accountId, Long bizId, FreezeType freezeType);
}
