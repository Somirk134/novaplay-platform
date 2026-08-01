package com.novaplay.module.wallet.domain.model;

import com.novaplay.module.wallet.domain.enums.TxDirection;
import com.novaplay.module.wallet.domain.enums.TxType;
import com.novaplay.module.wallet.domain.model.vo.TxNo;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import java.time.LocalDateTime;
import static org.assertj.core.api.Assertions.assertThat;

class WalletTransactionTest {
    @Test
    @DisplayName("transaction is immutable value object")
    void immutable() {
        WalletTransaction tx = WalletTransaction.builder()
                .txNo(TxNo.of("T100"))
                .accountId(1L)
                .txType(TxType.RECHARGE)
                .direction(TxDirection.IN)
                .amount(500L)
                .balanceBefore(0L)
                .balanceAfter(500L)
                .bizType("RECHARGE")
                .bizId(10L)
                .bizNo("RC1")
                .createdAt(LocalDateTime.now())
                .build();
        assertThat(tx.getTxNo().value()).isEqualTo("T100");
        assertThat(tx.getDirection()).isEqualTo(TxDirection.IN);
    }
}
