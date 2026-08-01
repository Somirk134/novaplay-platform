package com.novaplay.module.wallet.domain.repository;

import com.novaplay.module.wallet.domain.model.*;
import java.util.Optional;

public interface RechargeRepository {
    Optional<WalletRecharge> findByRechargeNo(String rechargeNo);
    WalletRecharge save(WalletRecharge recharge);
    void update(WalletRecharge recharge);
}
