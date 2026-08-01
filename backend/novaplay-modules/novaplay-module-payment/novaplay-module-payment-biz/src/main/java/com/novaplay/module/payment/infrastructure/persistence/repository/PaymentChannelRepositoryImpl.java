package com.novaplay.module.payment.infrastructure.persistence.repository;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.novaplay.module.payment.domain.enums.PayChannel;
import com.novaplay.module.payment.domain.model.PaymentChannelConfig;
import com.novaplay.module.payment.domain.repository.PaymentChannelRepository;
import com.novaplay.module.payment.infrastructure.converter.PaymentPersistenceConverter;
import com.novaplay.module.payment.infrastructure.persistence.dataobject.PayChannelConfigDO;
import com.novaplay.module.payment.infrastructure.persistence.mapper.PayChannelConfigMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
@ConditionalOnBean(DataSource.class)
public class PaymentChannelRepositoryImpl implements PaymentChannelRepository {

    private final PayChannelConfigMapper channelMapper;

    @Override
    public Optional<PaymentChannelConfig> findByChannel(PayChannel channel) {
        PayChannelConfigDO row = channelMapper.selectOne(Wrappers.lambdaQuery(PayChannelConfigDO.class)
                .eq(PayChannelConfigDO::getChannel, channel.name()).last("LIMIT 1"));
        return row == null ? Optional.empty() : Optional.of(PaymentPersistenceConverter.toChannelDomain(row));
    }

    @Override
    public List<PaymentChannelConfig> findAll() {
        return channelMapper.selectList(Wrappers.lambdaQuery(PayChannelConfigDO.class))
                .stream().map(PaymentPersistenceConverter::toChannelDomain).toList();
    }

    @Override
    public PaymentChannelConfig save(PaymentChannelConfig config) {
        PayChannelConfigDO d = PaymentPersistenceConverter.toChannelDO(config);
        channelMapper.insert(d);
        return PaymentPersistenceConverter.toChannelDomain(d);
    }

    @Override
    public void update(PaymentChannelConfig config) {
        channelMapper.updateById(PaymentPersistenceConverter.toChannelDO(config));
    }
}
