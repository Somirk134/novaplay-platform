package com.novaplay.module.wallet.infrastructure.api;

import com.novaplay.module.wallet.api.WalletBalanceApi;
import com.novaplay.module.wallet.api.dto.WalletBalanceDTO;
import com.novaplay.module.wallet.application.assembler.WalletAssembler;
import com.novaplay.module.wallet.domain.enums.OwnerType;
import com.novaplay.module.wallet.domain.repository.WalletRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;
import java.util.Optional;

@Service
@Profile("!standalone")
@RequiredArgsConstructor
public class WalletBalanceApiImpl implements WalletBalanceApi {
    private final WalletRepository walletRepository;

    @Override
    public Optional<WalletBalanceDTO> getBalance(Long ownerId, String ownerType) {
        return walletRepository.findByOwner(ownerId, OwnerType.valueOf(ownerType))
                .map(WalletAssembler::toApiBalance);
    }

    @Override
    public Optional<WalletBalanceDTO> getBalanceByAccountId(Long accountId) {
        return walletRepository.findById(accountId).map(WalletAssembler::toApiBalance);
    }
}
