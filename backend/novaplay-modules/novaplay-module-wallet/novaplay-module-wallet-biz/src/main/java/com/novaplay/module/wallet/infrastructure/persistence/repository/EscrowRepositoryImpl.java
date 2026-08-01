package com.novaplay.module.wallet.infrastructure.persistence.repository;

import com.novaplay.module.wallet.domain.model.WalletEscrow;
import com.novaplay.module.wallet.domain.repository.EscrowRepository;
import com.novaplay.module.wallet.infrastructure.converter.WalletPersistenceConverter;
import com.novaplay.module.wallet.infrastructure.persistence.dataobject.WalletEscrowDO;
import com.novaplay.module.wallet.infrastructure.persistence.mapper.WalletEscrowMapper;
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
public class EscrowRepositoryImpl implements EscrowRepository {
    private final WalletEscrowMapper mapper;
    @Override 
    public Optional<WalletEscrow> findByOrderId(Long orderId) { var row = mapper.selectOne(Wrappers.lambdaQuery(WalletEscrowDO.class).eq(WalletEscrowDO::getOrderId, orderId).last("LIMIT 1")); return row == null ? Optional.empty() : Optional.of(WalletPersistenceConverter.toEscrowDomain(row)); }
    public WalletEscrow save(WalletEscrow escrow) { var d = WalletPersistenceConverter.toEscrowDO(escrow); mapper.insert(d); return WalletPersistenceConverter.toEscrowDomain(mapper.selectById(d.getId())); }
    public void update(WalletEscrow escrow) { mapper.updateById(WalletPersistenceConverter.toEscrowDO(escrow)); }

}
