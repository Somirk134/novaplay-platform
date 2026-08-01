package com.novaplay.module.payment.api;

import com.novaplay.module.payment.api.dto.CreatePaymentRequest;
import com.novaplay.module.payment.api.dto.PaymentDTO;

import java.util.Optional;

/**
 * Published command API of the payment domain.
 */
public interface PaymentApi {

    String createPayment(CreatePaymentRequest request);

    void closePayment(Long orderId);

    Optional<PaymentDTO> getByOrderId(Long orderId);
}
