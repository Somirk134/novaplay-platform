package com.novaplay.module.wallet.domain.model;

import com.novaplay.module.wallet.domain.enums.WithdrawAuditStatus;
import com.novaplay.module.wallet.domain.enums.WithdrawStatus;
import com.novaplay.module.wallet.domain.model.vo.WithdrawNo;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import java.time.LocalDateTime;
import static org.assertj.core.api.Assertions.assertThat;

class WalletWithdrawTest {
    @Test
    @DisplayName("approve and success flow")
    void successFlow() {
        WalletWithdraw withdraw = WalletFactory.createWithdraw(WithdrawNo.of("W1"), 1L, 1000L, 0L, 2L, LocalDateTime.now());
        withdraw.approve();
        withdraw.markProcessing();
        withdraw.success();
        assertThat(withdraw.getStatus()).isEqualTo(WithdrawStatus.SUCCESS);
        assertThat(withdraw.getAuditStatus()).isEqualTo(WithdrawAuditStatus.APPROVED);
    }

    @Test
    @DisplayName("reject cancels withdraw")
    void reject() {
        WalletWithdraw withdraw = WalletFactory.createWithdraw(WithdrawNo.of("W1"), 1L, 1000L, 0L, 2L, LocalDateTime.now());
        withdraw.reject();
        assertThat(withdraw.getStatus()).isEqualTo(WithdrawStatus.CANCELLED);
        assertThat(withdraw.getAuditStatus()).isEqualTo(WithdrawAuditStatus.REJECTED);
    }
}
