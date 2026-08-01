package com.novaplay.module.wallet.domain.repository;

import com.novaplay.module.wallet.domain.model.*;
import java.util.Optional;

public interface EscrowRepository {
    Optional<WalletEscrow> findByOrderId(Long orderId);
    WalletEscrow save(WalletEscrow escrow);
    void update(WalletEscrow escrow);
}
