package com.novaplay.module.wallet.infrastructure.persistence.dataobject;

import com.baomidou.mybatisplus.annotation.TableName;
import com.novaplay.common.pojo.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("wallet_withdraw")
public class WalletWithdrawDO extends BaseEntity {
    private String withdrawNo;
    private Long accountId;
    private Long amount;
    private Long fee;
    private Long bankAccountId;
    private String status;
    private String auditStatus;
}
