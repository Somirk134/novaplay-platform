package com.novaplay.module.wallet.infrastructure.persistence.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.novaplay.module.wallet.infrastructure.persistence.dataobject.WalletWithdrawDO;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface WalletWithdrawMapper extends BaseMapper<WalletWithdrawDO> {
}
