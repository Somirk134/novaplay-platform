package com.novaplay.module.payment.api;

import com.novaplay.module.payment.api.dto.PaymentNotifyRequest;

/**
 * Published notify API for payment channel callbacks.
 */
public interface PaymentNotifyApi {

    String handlePaymentNotify(PaymentNotifyRequest request);

    String handleRefundNotify(PaymentNotifyRequest request);
}
