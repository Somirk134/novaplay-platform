package com.novaplay.module.payment.domain.repository;

import com.novaplay.module.payment.domain.model.RefundOrder;

import java.util.List;
import java.util.Optional;

public interface RefundRepository {

    Optional<RefundOrder> findById(Long id);

    Optional<RefundOrder> findByRefundNo(String refundNo);

    Optional<RefundOrder> findByOrderId(Long orderId);

    Optional<RefundOrder> findByIdempotentKey(String idempotentKey);

    RefundOrder save(RefundOrder refund);

    void update(RefundOrder refund);

    List<RefundOrder> search(Long orderId, String status, int offset, int limit);

    long count(Long orderId, String status);
}
