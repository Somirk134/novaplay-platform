package com.novaplay.module.wallet.infrastructure.persistence.repository;

import com.novaplay.module.wallet.domain.enums.OwnerType;
import com.novaplay.module.wallet.domain.enums.WalletStatus;
import com.novaplay.module.wallet.domain.model.Wallet;
import com.novaplay.module.wallet.infrastructure.persistence.dataobject.WalletAccountDO;
import com.novaplay.module.wallet.infrastructure.persistence.mapper.WalletAccountMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class WalletRepositoryImplTest {
    @Mock private WalletAccountMapper mapper;
    private WalletRepositoryImpl repository;

    @org.junit.jupiter.api.BeforeEach
    void setUp() { repository = new WalletRepositoryImpl(mapper); }

    @Test
    @DisplayName("save inserts wallet account")
    void save() {
        when(mapper.selectById(any())).thenReturn(new WalletAccountDO() {{ setId(1L); setOwnerId(100L); setOwnerType("USER"); setStatus("NORMAL"); setAvailableAmount(0L); setFrozenAmount(0L); setTotalRecharge(0L); setTotalIncome(0L); setTotalWithdraw(0L); }});
        Wallet wallet = Wallet.builder().ownerId(100L).ownerType(OwnerType.USER).status(WalletStatus.NORMAL).availableAmount(0L).frozenAmount(0L).build();
        Wallet saved = repository.save(wallet);
        ArgumentCaptor<WalletAccountDO> captor = ArgumentCaptor.forClass(WalletAccountDO.class);
        verify(mapper).insert(captor.capture());
        assertThat(captor.getValue().getOwnerId()).isEqualTo(100L);
        assertThat(saved.getOwnerId()).isEqualTo(100L);
    }
}
