package com.novaplay.module.wallet.infrastructure.persistence.repository;

import com.novaplay.module.wallet.domain.model.WalletTransaction;
import com.novaplay.module.wallet.domain.repository.WalletTransactionRepository;
import com.novaplay.module.wallet.infrastructure.converter.WalletPersistenceConverter;
import com.novaplay.module.wallet.infrastructure.persistence.dataobject.WalletTransactionDO;
import com.novaplay.module.wallet.infrastructure.persistence.mapper.WalletTransactionMapper;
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
public class WalletTransactionRepositoryImpl implements WalletTransactionRepository {
    private final WalletTransactionMapper mapper;

    @Override
    public Optional<WalletTransaction> findByTxNo(String txNo) {
        WalletTransactionDO row = mapper.selectOne(Wrappers.lambdaQuery(WalletTransactionDO.class)
                .eq(WalletTransactionDO::getTxNo, txNo).last("LIMIT 1"));
        return row == null ? Optional.empty() : Optional.of(WalletPersistenceConverter.toTransactionDomain(row));
    }

    @Override
    public WalletTransaction save(WalletTransaction tx) {
        WalletTransactionDO d = WalletPersistenceConverter.toTransactionDO(tx);
        mapper.insert(d);
        return WalletPersistenceConverter.toTransactionDomain(mapper.selectById(d.getId()));
    }

    @Override
    public List<WalletTransaction> listByAccount(Long accountId, int offset, int limit) {
        return mapper.selectList(Wrappers.lambdaQuery(WalletTransactionDO.class)
                .eq(WalletTransactionDO::getAccountId, accountId)
                .orderByDesc(WalletTransactionDO::getCreateTime)
                .last("LIMIT " + offset + "," + limit))
                .stream().map(WalletPersistenceConverter::toTransactionDomain).toList();
    }

    @Override
    public long countByAccount(Long accountId) {
        return mapper.selectCount(Wrappers.lambdaQuery(WalletTransactionDO.class)
                .eq(WalletTransactionDO::getAccountId, accountId));
    }

}
