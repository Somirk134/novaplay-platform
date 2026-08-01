package com.novaplay.module.wallet.infrastructure.persistence.dataobject;

import com.baomidou.mybatisplus.annotation.TableName;
import com.novaplay.common.pojo.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("wallet_settlement")
public class WalletSettlementDO extends BaseEntity {
    private Long orderId;
    private Long companionId;
    private Long orderAmount;
    private Long platformFee;
    private Long studioFee;
    private Long companionIncome;
}
