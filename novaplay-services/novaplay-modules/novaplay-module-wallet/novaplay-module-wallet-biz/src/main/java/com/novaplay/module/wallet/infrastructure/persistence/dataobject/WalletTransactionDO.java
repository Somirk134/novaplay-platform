package com.novaplay.module.wallet.infrastructure.persistence.dataobject;

import com.baomidou.mybatisplus.annotation.TableName;
import com.novaplay.common.pojo.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("wallet_transaction")
public class WalletTransactionDO extends BaseEntity {
    private String txNo;
    private Long accountId;
    private String txType;
    private String direction;
    private Long amount;
    private Long balanceBefore;
    private Long balanceAfter;
    private String bizType;
    private Long bizId;
    private String bizNo;
}
