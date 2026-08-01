package com.novaplay.module.wallet.domain.model;

import lombok.*;
import java.time.LocalDateTime;
import com.novaplay.module.wallet.domain.enums.BankAccountType;

@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class WalletBankAccount {
    private Long id;
    private Long accountId;
    private BankAccountType accountType;
    private String accountNoEnc;
    private String accountNameEnc;
    private boolean isDefault;
    private LocalDateTime createdAt;

}
