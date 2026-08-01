package com.novaplay.module.payment.domain.repository;

import com.novaplay.module.payment.domain.model.Payment;

import java.util.List;
import java.util.Optional;

public interface PaymentRepository {

    Optional<Payment> findById(Long id);

    Optional<Payment> findByPaymentNo(String paymentNo);

    Optional<Payment> findByOrderId(Long orderId);

    Optional<Payment> findByIdempotentKey(String idempotentKey);

    Payment save(Payment payment);

    void update(Payment payment);

    List<Payment> search(Long userId, String status, int offset, int limit);

    long count(Long userId, String status);
}
