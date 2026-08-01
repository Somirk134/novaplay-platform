package com.novaplay.module.wallet.infrastructure.persistence.dataobject;

import com.baomidou.mybatisplus.annotation.TableName;
import com.novaplay.common.pojo.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("wallet_escrow")
public class WalletEscrowDO extends BaseEntity {
    private Long orderId;
    private Long userId;
    private Long escrowAmount;
    private String status;
    private LocalDateTime settledAt;
}
