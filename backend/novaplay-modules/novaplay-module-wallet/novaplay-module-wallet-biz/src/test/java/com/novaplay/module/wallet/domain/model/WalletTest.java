package com.novaplay.module.wallet.domain.model;

import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.wallet.domain.enums.OwnerType;
import com.novaplay.module.wallet.domain.enums.TxType;
import com.novaplay.module.wallet.domain.enums.WalletErrorCode;
import com.novaplay.module.wallet.domain.enums.WalletStatus;
import com.novaplay.module.wallet.domain.model.vo.TxNo;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import java.time.LocalDateTime;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

class WalletTest {
    private Wallet wallet() {
        return WalletFactory.create(1L, OwnerType.USER, LocalDateTime.now());
    }

    @Test
    @DisplayName("credit increases available balance")
    void credit() {
        Wallet wallet = wallet();
        WalletTransaction tx = wallet.credit(TxNo.of("T1"), TxType.RECHARGE, 1000L, "RECHARGE", 1L, "RC1", LocalDateTime.now());
        assertThat(wallet.getAvailableAmount()).isEqualTo(1000L);
        assertThat(wallet.getTotalRecharge()).isEqualTo(1000L);
        assertThat(tx.getBalanceAfter()).isEqualTo(1000L);
    }

    @Test
    @DisplayName("debit decreases available balance")
    void debit() {
        Wallet wallet = wallet();
        wallet.credit(TxNo.of("T1"), TxType.RECHARGE, 1000L, "RECHARGE", 1L, "RC1", LocalDateTime.now());
        wallet.debit(TxNo.of("T2"), TxType.WITHDRAW, 300L, "WITHDRAW", 2L, "W1", LocalDateTime.now());
        assertThat(wallet.getAvailableAmount()).isEqualTo(700L);
        assertThat(wallet.getTotalWithdraw()).isEqualTo(300L);
    }

    @Test
    @DisplayName("freeze moves amount to frozen")
    void freeze() {
        Wallet wallet = wallet();
        wallet.credit(TxNo.of("T1"), TxType.RECHARGE, 1000L, "RECHARGE", 1L, "RC1", LocalDateTime.now());
        wallet.freeze(400L);
        assertThat(wallet.getAvailableAmount()).isEqualTo(600L);
        assertThat(wallet.getFrozenAmount()).isEqualTo(400L);
    }

    @Test
    @DisplayName("insufficient balance throws")
    void insufficientBalance() {
        Wallet wallet = wallet();
        BusinessException ex = assertThrows(BusinessException.class,
                () -> wallet.debit(TxNo.of("T1"), TxType.PAY, 100L, "PAY", 1L, null, LocalDateTime.now()));
        assertThat(ex.getCode()).isEqualTo(WalletErrorCode.INSUFFICIENT_BALANCE.getCode());
    }

    @Test
    @DisplayName("enable restores NORMAL status after freeze")
    void enable() {
        Wallet wallet = wallet();
        wallet.freezeAccount();
        assertThat(wallet.getStatus()).isEqualTo(WalletStatus.FROZEN);
        wallet.enable();
        assertThat(wallet.getStatus()).isEqualTo(WalletStatus.NORMAL);
    }
}
