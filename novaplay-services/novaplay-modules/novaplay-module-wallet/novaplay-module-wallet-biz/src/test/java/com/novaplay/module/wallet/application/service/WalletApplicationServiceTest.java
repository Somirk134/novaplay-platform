package com.novaplay.module.wallet.application.service;

import com.novaplay.common.event.DomainEventPublisher;
import com.novaplay.common.id.IdService;
import com.novaplay.module.wallet.application.command.CreateWalletCommand;
import com.novaplay.module.wallet.domain.enums.OwnerType;
import com.novaplay.module.wallet.domain.enums.WalletStatus;
import com.novaplay.module.wallet.domain.gateway.WalletCacheGateway;
import com.novaplay.module.wallet.domain.model.Wallet;
import com.novaplay.module.wallet.domain.repository.*;
import com.novaplay.module.wallet.domain.service.WalletDomainService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class WalletApplicationServiceTest {
    @Mock private WalletRepository walletRepository;
    @Mock private WalletTransactionRepository transactionRepository;
    @Mock private FreezeRecordRepository freezeRecordRepository;
    @Mock private EscrowRepository escrowRepository;
    @Mock private RechargeRepository rechargeRepository;
    @Mock private SettlementRepository settlementRepository;
    @Mock private WalletDomainService walletDomainService;
    @Mock private WalletCacheGateway cacheGateway;
    @Mock private DomainEventPublisher eventPublisher;
    @Mock private IdService idService;
    private final Clock clock = Clock.fixed(Instant.parse("2026-08-01T00:00:00Z"), ZoneId.of("UTC"));

    private WalletApplicationService service() {
        return new WalletApplicationService(walletRepository, transactionRepository, freezeRecordRepository,
                escrowRepository, rechargeRepository, settlementRepository, walletDomainService, cacheGateway,
                eventPublisher, idService, clock);
    }

    @Test
    @DisplayName("createWallet creates wallet and publishes event")
    void createWallet() {
        when(walletRepository.save(any())).thenAnswer(inv -> {
            Wallet w = inv.getArgument(0);
            return Wallet.builder().id(1L).ownerId(w.getOwnerId()).ownerType(w.getOwnerType())
                    .status(WalletStatus.NORMAL).availableAmount(0L).frozenAmount(0L).build();
        });
        CreateWalletCommand cmd = new CreateWalletCommand();
        cmd.setOwnerId(100L);
        cmd.setOwnerType(OwnerType.USER.name());
        Long accountId = service().createWallet(cmd);
        assertThat(accountId).isEqualTo(1L);
        verify(eventPublisher).publish(any());
    }
}
