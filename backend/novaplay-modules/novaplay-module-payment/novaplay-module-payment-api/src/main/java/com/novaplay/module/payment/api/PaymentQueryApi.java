package com.novaplay.module.payment.api;

import com.novaplay.module.payment.api.dto.PaymentDTO;
import com.novaplay.module.payment.api.dto.RefundDTO;

import java.util.Optional;

/**
 * Published query API of the payment domain.
 */
public interface PaymentQueryApi {

    Optional<PaymentDTO> getPayment(Long paymentId);

    Optional<PaymentDTO> getPaymentByNo(String paymentNo);

    Optional<RefundDTO> getRefund(Long refundId);

    Optional<RefundDTO> getRefundByNo(String refundNo);
}
