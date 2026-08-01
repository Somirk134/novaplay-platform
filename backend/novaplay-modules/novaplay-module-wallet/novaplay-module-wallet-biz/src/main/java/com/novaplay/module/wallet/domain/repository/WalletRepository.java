package com.novaplay.module.wallet.domain.repository;

import com.novaplay.module.wallet.domain.model.*;
import com.novaplay.module.wallet.domain.enums.OwnerType;
import java.util.Optional;

public interface WalletRepository {
    Optional<Wallet> findById(Long id);
    Optional<Wallet> findByOwner(Long ownerId, OwnerType ownerType);
    Wallet save(Wallet wallet);
    void update(Wallet wallet);
}
