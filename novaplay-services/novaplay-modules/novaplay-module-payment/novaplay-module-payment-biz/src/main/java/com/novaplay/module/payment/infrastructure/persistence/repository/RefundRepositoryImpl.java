package com.novaplay.module.payment.infrastructure.persistence.repository;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.novaplay.module.payment.domain.model.RefundOrder;
import com.novaplay.module.payment.domain.repository.RefundRepository;
import com.novaplay.module.payment.infrastructure.converter.PaymentPersistenceConverter;
import com.novaplay.module.payment.infrastructure.persistence.dataobject.PayRefundOrderDO;
import com.novaplay.module.payment.infrastructure.persistence.mapper.PayRefundOrderMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
@ConditionalOnBean(DataSource.class)
public class RefundRepositoryImpl implements RefundRepository {

    private final PayRefundOrderMapper refundMapper;

    @Override
    public Optional<RefundOrder> findById(Long id) {
        PayRefundOrderDO row = refundMapper.selectById(id);
        return row == null ? Optional.empty() : Optional.of(PaymentPersistenceConverter.toRefundDomain(row));
    }

    @Override
    public Optional<RefundOrder> findByRefundNo(String refundNo) {
        PayRefundOrderDO row = refundMapper.selectOne(Wrappers.lambdaQuery(PayRefundOrderDO.class)
                .eq(PayRefundOrderDO::getRefundNo, refundNo).last("LIMIT 1"));
        return row == null ? Optional.empty() : Optional.of(PaymentPersistenceConverter.toRefundDomain(row));
    }

    @Override
    public Optional<RefundOrder> findByOrderId(Long orderId) {
        PayRefundOrderDO row = refundMapper.selectOne(Wrappers.lambdaQuery(PayRefundOrderDO.class)
                .eq(PayRefundOrderDO::getOrderId, orderId)
                .orderByDesc(PayRefundOrderDO::getCreateTime)
                .last("LIMIT 1"));
        return row == null ? Optional.empty() : Optional.of(PaymentPersistenceConverter.toRefundDomain(row));
    }

    @Override
    public Optional<RefundOrder> findByIdempotentKey(String idempotentKey) {
        PayRefundOrderDO row = refundMapper.selectOne(Wrappers.lambdaQuery(PayRefundOrderDO.class)
                .eq(PayRefundOrderDO::getIdempotentKey, idempotentKey).last("LIMIT 1"));
        return row == null ? Optional.empty() : Optional.of(PaymentPersistenceConverter.toRefundDomain(row));
    }

    @Override
    public RefundOrder save(RefundOrder refund) {
        PayRefundOrderDO d = PaymentPersistenceConverter.toRefundDO(refund);
        refundMapper.insert(d);
        return findById(d.getId()).orElseThrow();
    }

    @Override
    public void update(RefundOrder refund) {
        refundMapper.updateById(PaymentPersistenceConverter.toRefundDO(refund));
    }

    @Override
    public List<RefundOrder> search(Long orderId, String status, int offset, int limit) {
        var q = Wrappers.lambdaQuery(PayRefundOrderDO.class);
        if (orderId != null) {
            q.eq(PayRefundOrderDO::getOrderId, orderId);
        }
        if (status != null) {
            q.eq(PayRefundOrderDO::getStatus, status);
        }
        return refundMapper.selectList(q.orderByDesc(PayRefundOrderDO::getCreateTime)
                        .last("LIMIT " + offset + "," + limit))
                .stream().map(PaymentPersistenceConverter::toRefundDomain).toList();
    }

    @Override
    public long count(Long orderId, String status) {
        var q = Wrappers.lambdaQuery(PayRefundOrderDO.class);
        if (orderId != null) {
            q.eq(PayRefundOrderDO::getOrderId, orderId);
        }
        if (status != null) {
            q.eq(PayRefundOrderDO::getStatus, status);
        }
        return refundMapper.selectCount(q);
    }
}
