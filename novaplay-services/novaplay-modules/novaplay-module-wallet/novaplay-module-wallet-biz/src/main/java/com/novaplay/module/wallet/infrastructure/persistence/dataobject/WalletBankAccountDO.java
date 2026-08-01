package com.novaplay.module.wallet.infrastructure.persistence.dataobject;

import com.baomidou.mybatisplus.annotation.TableName;
import com.novaplay.common.pojo.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("wallet_bank_account")
public class WalletBankAccountDO extends BaseEntity {
    private Long accountId;
    private String accountType;
    private String accountNoEnc;
    private String accountNameEnc;
    private Boolean isDefault;
}
