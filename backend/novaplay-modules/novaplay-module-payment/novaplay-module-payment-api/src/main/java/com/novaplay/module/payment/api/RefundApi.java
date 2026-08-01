package com.novaplay.module.payment.api;

import com.novaplay.module.payment.api.dto.ApplyRefundRequest;
import com.novaplay.module.payment.api.dto.RefundDTO;

import java.util.Optional;

/**
 * Published refund API of the payment domain.
 */
public interface RefundApi {

    String applyRefund(ApplyRefundRequest request);

    Optional<RefundDTO> getByOrderId(Long orderId);
}
