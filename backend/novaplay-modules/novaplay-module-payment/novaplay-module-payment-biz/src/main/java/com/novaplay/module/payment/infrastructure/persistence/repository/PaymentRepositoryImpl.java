package com.novaplay.module.payment.infrastructure.persistence.repository;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.novaplay.module.payment.domain.model.Payment;
import com.novaplay.module.payment.domain.model.PaymentDetail;
import com.novaplay.module.payment.domain.repository.PaymentRepository;
import com.novaplay.module.payment.infrastructure.converter.PaymentPersistenceConverter;
import com.novaplay.module.payment.infrastructure.persistence.dataobject.PayPaymentDetailDO;
import com.novaplay.module.payment.infrastructure.persistence.dataobject.PayPaymentOrderDO;
import com.novaplay.module.payment.infrastructure.persistence.mapper.PayPaymentDetailMapper;
import com.novaplay.module.payment.infrastructure.persistence.mapper.PayPaymentOrderMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
@ConditionalOnBean(DataSource.class)
public class PaymentRepositoryImpl implements PaymentRepository {

    private final PayPaymentOrderMapper paymentMapper;
    private final PayPaymentDetailMapper detailMapper;

    @Override
    public Optional<Payment> findById(Long id) {
        PayPaymentOrderDO row = paymentMapper.selectById(id);
        if (row == null) {
            return Optional.empty();
        }
        return Optional.of(loadAggregate(row));
    }

    @Override
    public Optional<Payment> findByPaymentNo(String paymentNo) {
        PayPaymentOrderDO row = paymentMapper.selectOne(Wrappers.lambdaQuery(PayPaymentOrderDO.class)
                .eq(PayPaymentOrderDO::getPaymentNo, paymentNo).last("LIMIT 1"));
        if (row == null) {
            return Optional.empty();
        }
        return Optional.of(loadAggregate(row));
    }

    @Override
    public Optional<Payment> findByOrderId(Long orderId) {
        PayPaymentOrderDO row = paymentMapper.selectOne(Wrappers.lambdaQuery(PayPaymentOrderDO.class)
                .eq(PayPaymentOrderDO::getOrderId, orderId)
                .orderByDesc(PayPaymentOrderDO::getCreateTime)
                .last("LIMIT 1"));
        if (row == null) {
            return Optional.empty();
        }
        return Optional.of(loadAggregate(row));
    }

    @Override
    public Optional<Payment> findByIdempotentKey(String idempotentKey) {
        PayPaymentOrderDO row = paymentMapper.selectOne(Wrappers.lambdaQuery(PayPaymentOrderDO.class)
                .eq(PayPaymentOrderDO::getIdempotentKey, idempotentKey).last("LIMIT 1"));
        if (row == null) {
            return Optional.empty();
        }
        return Optional.of(loadAggregate(row));
    }

    @Override
    public Payment save(Payment payment) {
        PayPaymentOrderDO d = PaymentPersistenceConverter.toPaymentDO(payment);
        paymentMapper.insert(d);
        for (PaymentDetail detail : payment.getDetails()) {
            PayPaymentDetailDO detailDO = PaymentPersistenceConverter.toDetailDO(detail, d.getId());
            detailMapper.insert(detailDO);
        }
        return findById(d.getId()).orElseThrow();
    }

    @Override
    public void update(Payment payment) {
        PayPaymentOrderDO d = PaymentPersistenceConverter.toPaymentDO(payment);
        paymentMapper.updateById(d);
    }

    @Override
    public List<Payment> search(Long userId, String status, int offset, int limit) {
        var q = Wrappers.lambdaQuery(PayPaymentOrderDO.class);
        if (userId != null) {
            q.eq(PayPaymentOrderDO::getUserId, userId);
        }
        if (status != null) {
            q.eq(PayPaymentOrderDO::getStatus, status);
        }
        return paymentMapper.selectList(q.orderByDesc(PayPaymentOrderDO::getCreateTime)
                        .last("LIMIT " + offset + "," + limit))
                .stream().map(this::loadAggregate).toList();
    }

    @Override
    public long count(Long userId, String status) {
        var q = Wrappers.lambdaQuery(PayPaymentOrderDO.class);
        if (userId != null) {
            q.eq(PayPaymentOrderDO::getUserId, userId);
        }
        if (status != null) {
            q.eq(PayPaymentOrderDO::getStatus, status);
        }
        return paymentMapper.selectCount(q);
    }

    private Payment loadAggregate(PayPaymentOrderDO row) {
        List<PayPaymentDetailDO> details = detailMapper.selectList(Wrappers.lambdaQuery(PayPaymentDetailDO.class)
                .eq(PayPaymentDetailDO::getPaymentId, row.getId()));
        return PaymentPersistenceConverter.toPaymentDomain(row, details);
    }
}
