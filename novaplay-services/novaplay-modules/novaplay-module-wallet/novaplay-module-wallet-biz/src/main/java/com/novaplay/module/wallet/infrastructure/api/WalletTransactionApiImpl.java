package com.novaplay.module.wallet.infrastructure.api;

import com.novaplay.module.wallet.api.WalletTransactionApi;
import com.novaplay.module.wallet.api.dto.WalletTransactionDTO;
import com.novaplay.module.wallet.application.assembler.WalletAssembler;
import com.novaplay.module.wallet.domain.repository.WalletTransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@Profile("!standalone")
@RequiredArgsConstructor
public class WalletTransactionApiImpl implements WalletTransactionApi {
    private final WalletTransactionRepository transactionRepository;

    @Override
    public List<WalletTransactionDTO> listByAccount(Long accountId, int offset, int limit) {
        return transactionRepository.listByAccount(accountId, offset, limit)
                .stream().map(WalletAssembler::toApiTransaction).toList();
    }

    @Override
    public long countByAccount(Long accountId) {
        return transactionRepository.countByAccount(accountId);
    }
}
