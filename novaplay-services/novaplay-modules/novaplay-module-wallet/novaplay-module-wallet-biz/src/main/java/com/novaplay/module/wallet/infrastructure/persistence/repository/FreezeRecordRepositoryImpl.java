package com.novaplay.module.wallet.infrastructure.persistence.repository;

import com.novaplay.module.wallet.domain.model.WalletFreezeRecord;
import com.novaplay.module.wallet.domain.repository.FreezeRecordRepository;
import com.novaplay.module.wallet.infrastructure.converter.WalletPersistenceConverter;
import com.novaplay.module.wallet.infrastructure.persistence.dataobject.WalletFreezeRecordDO;
import com.novaplay.module.wallet.infrastructure.persistence.mapper.WalletFreezeRecordMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.stereotype.Repository;
import javax.sql.DataSource;
import com.novaplay.module.wallet.domain.enums.FreezeStatus;
import com.novaplay.module.wallet.domain.enums.FreezeType;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
@ConditionalOnBean(DataSource.class)
public class FreezeRecordRepositoryImpl implements FreezeRecordRepository {
    private final WalletFreezeRecordMapper mapper;
    @Override 
    public WalletFreezeRecord save(WalletFreezeRecord record) { var d = WalletPersistenceConverter.toFreezeDO(record); mapper.insert(d); return WalletPersistenceConverter.toFreezeDomain(mapper.selectById(d.getId())); }
    public void update(WalletFreezeRecord record) { mapper.updateById(WalletPersistenceConverter.toFreezeDO(record)); }
    public Optional<WalletFreezeRecord> findActiveByBiz(Long accountId, Long bizId, FreezeType freezeType) {
        var row = mapper.selectOne(Wrappers.lambdaQuery(WalletFreezeRecordDO.class).eq(WalletFreezeRecordDO::getAccountId, accountId).eq(WalletFreezeRecordDO::getBizId, bizId).eq(WalletFreezeRecordDO::getFreezeType, freezeType.name()).eq(WalletFreezeRecordDO::getStatus, FreezeStatus.FROZEN.name()).last("LIMIT 1"));
        return row == null ? Optional.empty() : Optional.of(WalletPersistenceConverter.toFreezeDomain(row));
    }

}
