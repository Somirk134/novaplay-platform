package com.novaplay.module.wallet.infrastructure.persistence.repository;

import com.novaplay.module.wallet.domain.model.WalletSettlement;
import com.novaplay.module.wallet.domain.repository.SettlementRepository;
import com.novaplay.module.wallet.infrastructure.converter.WalletPersistenceConverter;
import com.novaplay.module.wallet.infrastructure.persistence.dataobject.WalletSettlementDO;
import com.novaplay.module.wallet.infrastructure.persistence.mapper.WalletSettlementMapper;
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
public class SettlementRepositoryImpl implements SettlementRepository {
    private final WalletSettlementMapper mapper;
    @Override 
    public Optional<WalletSettlement> findByOrderId(Long orderId) { var row = mapper.selectOne(Wrappers.lambdaQuery(WalletSettlementDO.class).eq(WalletSettlementDO::getOrderId, orderId).last("LIMIT 1")); return row == null ? Optional.empty() : Optional.of(WalletPersistenceConverter.toSettlementDomain(row)); }
    public WalletSettlement save(WalletSettlement settlement) { var d = WalletPersistenceConverter.toSettlementDO(settlement); mapper.insert(d); return WalletPersistenceConverter.toSettlementDomain(mapper.selectById(d.getId())); }

}
