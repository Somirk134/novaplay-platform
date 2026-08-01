package com.novaplay.module.payment.application.assembler;

import com.novaplay.module.payment.api.dto.RefundDTO;
import com.novaplay.module.payment.application.dto.RefundDetailDTO;
import com.novaplay.module.payment.domain.model.RefundOrder;

public final class RefundAssembler {

    private RefundAssembler() {
    }

    public static RefundDetailDTO toDetailDTO(RefundOrder refund) {
        return RefundDetailDTO.builder()
                .refundId(refund.getId())
                .refundNo(refund.getRefundNo().value())
                .paymentId(refund.getPaymentId())
                .orderId(refund.getOrderId())
                .refundAmount(refund.getRefundAmount())
                .refundType(refund.getRefundType() == null ? null : refund.getRefundType().name())
                .refundReason(refund.getRefundReason())
                .status(refund.getStatus().name())
                .channelRefundNo(refund.getChannelRefundNo())
                .refundedAt(refund.getRefundedAt())
                .createdAt(refund.getCreatedAt())
                .build();
    }

    public static RefundDTO toApiDTO(RefundOrder refund) {
        return RefundDTO.builder()
                .id(refund.getId())
                .refundNo(refund.getRefundNo().value())
                .paymentId(refund.getPaymentId())
                .orderId(refund.getOrderId())
                .refundAmount(refund.getRefundAmount())
                .refundType(refund.getRefundType() == null ? null : refund.getRefundType().name())
                .refundReason(refund.getRefundReason())
                .status(refund.getStatus().name())
                .channelRefundNo(refund.getChannelRefundNo())
                .refundedAt(refund.getRefundedAt())
                .createdAt(refund.getCreatedAt())
                .build();
    }
}
