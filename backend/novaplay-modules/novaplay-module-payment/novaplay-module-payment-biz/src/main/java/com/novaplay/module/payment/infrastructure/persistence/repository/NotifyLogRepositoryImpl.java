package com.novaplay.module.payment.infrastructure.persistence.repository;

import com.novaplay.module.payment.domain.model.NotifyLog;
import com.novaplay.module.payment.domain.repository.NotifyLogRepository;
import com.novaplay.module.payment.infrastructure.converter.PaymentPersistenceConverter;
import com.novaplay.module.payment.infrastructure.persistence.dataobject.PayNotifyLogDO;
import com.novaplay.module.payment.infrastructure.persistence.mapper.PayNotifyLogMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;

@Repository
@RequiredArgsConstructor
@ConditionalOnBean(DataSource.class)
public class NotifyLogRepositoryImpl implements NotifyLogRepository {

    private final PayNotifyLogMapper notifyLogMapper;

    @Override
    public NotifyLog save(NotifyLog log) {
        PayNotifyLogDO d = PaymentPersistenceConverter.toNotifyLogDO(log);
        notifyLogMapper.insert(d);
        return PaymentPersistenceConverter.toNotifyLogDomain(d);
    }
}
