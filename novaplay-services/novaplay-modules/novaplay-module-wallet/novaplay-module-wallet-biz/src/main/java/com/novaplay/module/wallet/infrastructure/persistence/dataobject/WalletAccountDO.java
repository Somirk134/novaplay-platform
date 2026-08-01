package com.novaplay.module.wallet.infrastructure.persistence.dataobject;

import com.baomidou.mybatisplus.annotation.TableName;
import com.novaplay.common.pojo.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("wallet_account")
public class WalletAccountDO extends BaseEntity {
    private Long ownerId;
    private String ownerType;
    private Long availableAmount;
    private Long frozenAmount;
    private Long totalRecharge;
    private Long totalIncome;
    private Long totalWithdraw;
    private String status;
}
