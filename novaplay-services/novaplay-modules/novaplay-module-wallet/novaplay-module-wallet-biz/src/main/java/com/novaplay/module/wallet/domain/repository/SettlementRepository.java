package com.novaplay.module.wallet.domain.repository;

import com.novaplay.module.wallet.domain.model.*;
import java.util.Optional;

public interface SettlementRepository {
    Optional<WalletSettlement> findByOrderId(Long orderId);
    WalletSettlement save(WalletSettlement settlement);
}
