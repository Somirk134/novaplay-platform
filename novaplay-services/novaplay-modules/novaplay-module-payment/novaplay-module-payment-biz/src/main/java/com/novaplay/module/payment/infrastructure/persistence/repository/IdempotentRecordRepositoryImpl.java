package com.novaplay.module.payment.infrastructure.persistence.repository;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.novaplay.module.payment.domain.model.IdempotentRecord;
import com.novaplay.module.payment.domain.repository.IdempotentRecordRepository;
import com.novaplay.module.payment.infrastructure.converter.PaymentPersistenceConverter;
import com.novaplay.module.payment.infrastructure.persistence.dataobject.PayIdempotentRecordDO;
import com.novaplay.module.payment.infrastructure.persistence.mapper.PayIdempotentRecordMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
@ConditionalOnBean(DataSource.class)
public class IdempotentRecordRepositoryImpl implements IdempotentRecordRepository {

    private final PayIdempotentRecordMapper idempotentMapper;

    @Override
    public Optional<IdempotentRecord> findByKey(String idempotentKey) {
        PayIdempotentRecordDO row = idempotentMapper.selectOne(Wrappers.lambdaQuery(PayIdempotentRecordDO.class)
                .eq(PayIdempotentRecordDO::getIdempotentKey, idempotentKey).last("LIMIT 1"));
        return row == null ? Optional.empty() : Optional.of(PaymentPersistenceConverter.toIdempotentDomain(row));
    }

    @Override
    public IdempotentRecord save(IdempotentRecord record) {
        PayIdempotentRecordDO d = PaymentPersistenceConverter.toIdempotentDO(record);
        idempotentMapper.insert(d);
        return PaymentPersistenceConverter.toIdempotentDomain(d);
    }
}
