package com.novaplay.module.wallet.infrastructure.persistence.dataobject;

import com.baomidou.mybatisplus.annotation.TableName;
import com.novaplay.common.pojo.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("wallet_recharge")
public class WalletRechargeDO extends BaseEntity {
    private String rechargeNo;
    private Long accountId;
    private Long amount;
    private String payChannel;
    private String status;
}
