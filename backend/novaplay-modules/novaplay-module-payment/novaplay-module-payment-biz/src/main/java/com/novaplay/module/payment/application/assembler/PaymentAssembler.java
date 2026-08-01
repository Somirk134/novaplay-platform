package com.novaplay.module.payment.application.assembler;

import com.novaplay.module.payment.api.dto.PaymentDTO;
import com.novaplay.module.payment.api.dto.RefundDTO;
import com.novaplay.module.payment.application.dto.PaymentDetailDTO;
import com.novaplay.module.payment.application.dto.PaymentListItemDTO;
import com.novaplay.module.payment.application.dto.RefundDetailDTO;
import com.novaplay.module.payment.domain.model.Payment;
import com.novaplay.module.payment.domain.model.PaymentDetail;
import com.novaplay.module.payment.domain.model.RefundOrder;

public final class PaymentAssembler {

    private PaymentAssembler() {
    }

    public static PaymentDetailDTO toDetailDTO(Payment payment) {
        return PaymentDetailDTO.builder()
                .paymentId(payment.getId())
                .paymentNo(payment.getPaymentNo().value())
                .orderId(payment.getOrderId())
                .userId(payment.getUserId())
                .totalAmount(payment.getTotalAmount())
                .payAmount(payment.getPayAmount())
                .discountAmount(payment.getDiscountAmount())
                .balanceAmount(payment.getBalanceAmount())
                .thirdAmount(payment.getThirdAmount())
                .payChannel(payment.getPayChannel() == null ? null : payment.getPayChannel().name())
                .payScene(payment.getPayScene() == null ? null : payment.getPayScene().name())
                .status(payment.getStatus().name())
                .channelTradeNo(payment.getChannelTradeNo())
                .paidAt(payment.getPaidAt())
                .expireAt(payment.getExpireAt())
                .createdAt(payment.getCreatedAt())
                .details(payment.getDetails().stream().map(PaymentAssembler::toDetailLineDTO).toList())
                .build();
    }

    public static PaymentDetailDTO.PaymentDetailLineDTO toDetailLineDTO(PaymentDetail detail) {
        return PaymentDetailDTO.PaymentDetailLineDTO.builder()
                .id(detail.getId())
                .payType(detail.getPayType() == null ? null : detail.getPayType().name())
                .amount(detail.getAmount())
                .refId(detail.getRefId())
                .status(detail.getStatus() == null ? null : detail.getStatus().name())
                .build();
    }

    public static PaymentListItemDTO toListItemDTO(Payment payment) {
        return PaymentListItemDTO.builder()
                .paymentId(payment.getId())
                .paymentNo(payment.getPaymentNo().value())
                .orderId(payment.getOrderId())
                .userId(payment.getUserId())
                .payAmount(payment.getPayAmount())
                .payChannel(payment.getPayChannel() == null ? null : payment.getPayChannel().name())
                .status(payment.getStatus().name())
                .paidAt(payment.getPaidAt())
                .createdAt(payment.getCreatedAt())
                .build();
    }

    public static PaymentDTO toApiDTO(Payment payment) {
        return PaymentDTO.builder()
                .id(payment.getId())
                .paymentNo(payment.getPaymentNo().value())
                .orderId(payment.getOrderId())
                .userId(payment.getUserId())
                .totalAmount(payment.getTotalAmount())
                .payAmount(payment.getPayAmount())
                .discountAmount(payment.getDiscountAmount())
                .balanceAmount(payment.getBalanceAmount())
                .thirdAmount(payment.getThirdAmount())
                .payChannel(payment.getPayChannel() == null ? null : payment.getPayChannel().name())
                .status(payment.getStatus().name())
                .channelTradeNo(payment.getChannelTradeNo())
                .paidAt(payment.getPaidAt())
                .expireAt(payment.getExpireAt())
                .createdAt(payment.getCreatedAt())
                .build();
    }
}
