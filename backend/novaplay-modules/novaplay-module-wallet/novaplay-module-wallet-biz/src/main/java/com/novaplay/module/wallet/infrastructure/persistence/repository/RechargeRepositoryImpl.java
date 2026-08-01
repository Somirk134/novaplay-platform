package com.novaplay.module.wallet.infrastructure.persistence.repository;

import com.novaplay.module.wallet.domain.model.WalletRecharge;
import com.novaplay.module.wallet.domain.repository.RechargeRepository;
import com.novaplay.module.wallet.infrastructure.converter.WalletPersistenceConverter;
import com.novaplay.module.wallet.infrastructure.persistence.dataobject.WalletRechargeDO;
import com.novaplay.module.wallet.infrastructure.persistence.mapper.WalletRechargeMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.stereotype.Repository;
import javax.sql.DataSource;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
@ConditionalOnBean(DataSource.class)
public class RechargeRepositoryImpl implements RechargeRepository {
    private final WalletRechargeMapper mapper;
    @Override 
    public Optional<WalletRecharge> findByRechargeNo(String rechargeNo) { var row = mapper.selectOne(Wrappers.lambdaQuery(WalletRechargeDO.class).eq(WalletRechargeDO::getRechargeNo, rechargeNo).last("LIMIT 1")); return row == null ? Optional.empty() : Optional.of(WalletPersistenceConverter.toRechargeDomain(row)); }
    public WalletRecharge save(WalletRecharge recharge) { var d = WalletPersistenceConverter.toRechargeDO(recharge); mapper.insert(d); return WalletPersistenceConverter.toRechargeDomain(mapper.selectById(d.getId())); }
    public void update(WalletRecharge recharge) { mapper.updateById(WalletPersistenceConverter.toRechargeDO(recharge)); }

}
