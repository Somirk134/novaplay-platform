package com.novaplay.module.payment.domain.model;

import com.novaplay.module.payment.domain.enums.PayChannel;
import com.novaplay.module.payment.domain.enums.PayScene;
import com.novaplay.module.payment.domain.enums.PayType;
import com.novaplay.module.payment.domain.enums.PaymentStatus;
import com.novaplay.module.payment.domain.enums.RefundStatus;
import com.novaplay.module.payment.domain.enums.RefundType;
import com.novaplay.module.payment.domain.model.vo.PaymentNo;
import com.novaplay.module.payment.domain.model.vo.RefundNo;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public final class PaymentFactory {

    public static final Duration PAY_EXPIRE = Duration.ofMinutes(15);

    private PaymentFactory() {
    }

    public static Payment createPending(PaymentNo paymentNo, Long orderId, Long userId,
                                        long totalAmount, long payAmount, long discountAmount,
                                        long balanceAmount, long thirdAmount, PayChannel channel,
                                        PayScene scene, String idempotentKey, LocalDateTime now) {
        List<PaymentDetail> details = buildDetails(balanceAmount, thirdAmount, channel);
        return Payment.builder()
                .paymentNo(paymentNo)
                .orderId(orderId)
                .userId(userId)
                .totalAmount(totalAmount)
                .payAmount(payAmount)
                .discountAmount(discountAmount)
                .balanceAmount(balanceAmount)
                .thirdAmount(thirdAmount)
                .payChannel(channel)
                .payScene(scene)
                .status(PaymentStatus.PENDING)
                .idempotentKey(idempotentKey)
                .expireAt(now.plus(PAY_EXPIRE))
                .createdAt(now)
                .details(details)
                .build();
    }

    public static RefundOrder createRefund(RefundNo refundNo, Long paymentId, Long orderId,
                                           long refundAmount, RefundType refundType,
                                           String reason, String idempotentKey, LocalDateTime now) {
        return RefundOrder.builder()
                .refundNo(refundNo)
                .paymentId(paymentId)
                .orderId(orderId)
                .refundAmount(refundAmount)
                .refundType(refundType)
                .refundReason(reason)
                .status(RefundStatus.PENDING)
                .idempotentKey(idempotentKey)
                .createdAt(now)
                .build();
    }

    private static List<PaymentDetail> buildDetails(long balanceAmount, long thirdAmount, PayChannel channel) {
        List<PaymentDetail> details = new ArrayList<>();
        if (balanceAmount > 0) {
            details.add(PaymentDetail.builder()
                    .payType(PayType.BALANCE)
                    .amount(balanceAmount)
                    .status(PaymentStatus.PENDING)
                    .build());
        }
        if (thirdAmount > 0) {
            PayType type = channel == PayChannel.ALIPAY ? PayType.ALIPAY : PayType.WECHAT;
            details.add(PaymentDetail.builder()
                    .payType(type)
                    .amount(thirdAmount)
                    .status(PaymentStatus.PENDING)
                    .build());
        }
        return details;
    }
}
