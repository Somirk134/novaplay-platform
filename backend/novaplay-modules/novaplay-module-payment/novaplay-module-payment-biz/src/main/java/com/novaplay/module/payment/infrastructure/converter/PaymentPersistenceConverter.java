package com.novaplay.module.payment.infrastructure.converter;

import com.novaplay.module.payment.domain.enums.ChannelStatus;
import com.novaplay.module.payment.domain.enums.NotifyVerifyResult;
import com.novaplay.module.payment.domain.enums.PayChannel;
import com.novaplay.module.payment.domain.enums.PayType;
import com.novaplay.module.payment.domain.enums.PaymentStatus;
import com.novaplay.module.payment.domain.enums.RefundStatus;
import com.novaplay.module.payment.domain.enums.RefundType;
import com.novaplay.module.payment.domain.model.IdempotentRecord;
import com.novaplay.module.payment.domain.model.NotifyLog;
import com.novaplay.module.payment.domain.model.Payment;
import com.novaplay.module.payment.domain.model.PaymentChannelConfig;
import com.novaplay.module.payment.domain.model.PaymentDetail;
import com.novaplay.module.payment.domain.model.RefundOrder;
import com.novaplay.module.payment.domain.model.vo.PaymentNo;
import com.novaplay.module.payment.domain.model.vo.RefundNo;
import com.novaplay.module.payment.infrastructure.persistence.dataobject.PayChannelConfigDO;
import com.novaplay.module.payment.infrastructure.persistence.dataobject.PayIdempotentRecordDO;
import com.novaplay.module.payment.infrastructure.persistence.dataobject.PayNotifyLogDO;
import com.novaplay.module.payment.infrastructure.persistence.dataobject.PayPaymentDetailDO;
import com.novaplay.module.payment.infrastructure.persistence.dataobject.PayPaymentOrderDO;
import com.novaplay.module.payment.infrastructure.persistence.dataobject.PayRefundOrderDO;

import java.util.ArrayList;
import java.util.List;

public final class PaymentPersistenceConverter {

    private PaymentPersistenceConverter() {
    }

    public static Payment toPaymentDomain(PayPaymentOrderDO d, List<PayPaymentDetailDO> details) {
        List<PaymentDetail> detailList = details == null ? List.of() : details.stream()
                .map(PaymentPersistenceConverter::toDetailDomain).toList();
        return Payment.builder()
                .id(d.getId())
                .paymentNo(PaymentNo.of(d.getPaymentNo()))
                .orderId(d.getOrderId())
                .userId(d.getUserId())
                .totalAmount(d.getTotalAmount())
                .payAmount(d.getPayAmount())
                .discountAmount(d.getDiscountAmount())
                .balanceAmount(d.getBalanceAmount())
                .thirdAmount(d.getThirdAmount())
                .payChannel(d.getPayChannel() == null ? null : PayChannel.valueOf(d.getPayChannel()))
                .status(PaymentStatus.valueOf(d.getStatus()))
                .channelTradeNo(d.getChannelTradeNo())
                .idempotentKey(d.getIdempotentKey())
                .paidAt(d.getPaidAt())
                .expireAt(d.getExpireAt())
                .createdAt(d.getCreateTime())
                .details(new ArrayList<>(detailList))
                .build();
    }

    public static PayPaymentOrderDO toPaymentDO(Payment payment) {
        PayPaymentOrderDO d = new PayPaymentOrderDO();
        d.setId(payment.getId());
        d.setPaymentNo(payment.getPaymentNo().value());
        d.setOrderId(payment.getOrderId());
        d.setUserId(payment.getUserId());
        d.setTotalAmount(payment.getTotalAmount());
        d.setPayAmount(payment.getPayAmount());
        d.setDiscountAmount(payment.getDiscountAmount());
        d.setBalanceAmount(payment.getBalanceAmount());
        d.setThirdAmount(payment.getThirdAmount());
        d.setPayChannel(payment.getPayChannel() == null ? null : payment.getPayChannel().name());
        d.setStatus(payment.getStatus().name());
        d.setChannelTradeNo(payment.getChannelTradeNo());
        d.setIdempotentKey(payment.getIdempotentKey());
        d.setPaidAt(payment.getPaidAt());
        d.setExpireAt(payment.getExpireAt());
        return d;
    }

    public static PaymentDetail toDetailDomain(PayPaymentDetailDO d) {
        return PaymentDetail.builder()
                .id(d.getId())
                .paymentId(d.getPaymentId())
                .payType(d.getPayType() == null ? null : PayType.valueOf(d.getPayType()))
                .amount(d.getAmount())
                .refId(d.getRefId())
                .status(d.getStatus() == null ? null : PaymentStatus.valueOf(d.getStatus()))
                .build();
    }

    public static PayPaymentDetailDO toDetailDO(PaymentDetail detail, Long paymentId) {
        PayPaymentDetailDO d = new PayPaymentDetailDO();
        d.setId(detail.getId());
        d.setPaymentId(paymentId);
        d.setPayType(detail.getPayType() == null ? null : detail.getPayType().name());
        d.setAmount(detail.getAmount());
        d.setRefId(detail.getRefId());
        d.setStatus(detail.getStatus() == null ? null : detail.getStatus().name());
        return d;
    }

    public static RefundOrder toRefundDomain(PayRefundOrderDO d) {
        return RefundOrder.builder()
                .id(d.getId())
                .refundNo(RefundNo.of(d.getRefundNo()))
                .paymentId(d.getPaymentId())
                .orderId(d.getOrderId())
                .refundAmount(d.getRefundAmount())
                .refundType(d.getRefundType() == null ? null : RefundType.valueOf(d.getRefundType()))
                .refundReason(d.getRefundReason())
                .status(RefundStatus.valueOf(d.getStatus()))
                .channelRefundNo(d.getChannelRefundNo())
                .idempotentKey(d.getIdempotentKey())
                .refundedAt(d.getRefundedAt())
                .createdAt(d.getCreateTime())
                .build();
    }

    public static PayRefundOrderDO toRefundDO(RefundOrder refund) {
        PayRefundOrderDO d = new PayRefundOrderDO();
        d.setId(refund.getId());
        d.setRefundNo(refund.getRefundNo().value());
        d.setPaymentId(refund.getPaymentId());
        d.setOrderId(refund.getOrderId());
        d.setRefundAmount(refund.getRefundAmount());
        d.setRefundType(refund.getRefundType() == null ? null : refund.getRefundType().name());
        d.setRefundReason(refund.getRefundReason());
        d.setStatus(refund.getStatus().name());
        d.setChannelRefundNo(refund.getChannelRefundNo());
        d.setIdempotentKey(refund.getIdempotentKey());
        d.setRefundedAt(refund.getRefundedAt());
        return d;
    }

    public static PaymentChannelConfig toChannelDomain(PayChannelConfigDO d) {
        return PaymentChannelConfig.builder()
                .id(d.getId())
                .channel(d.getChannel() == null ? null : PayChannel.valueOf(d.getChannel()))
                .appId(d.getAppId())
                .configJson(d.getConfigJson())
                .status(d.getStatus() == null ? null : ChannelStatus.valueOf(d.getStatus()))
                .build();
    }

    public static PayChannelConfigDO toChannelDO(PaymentChannelConfig config) {
        PayChannelConfigDO d = new PayChannelConfigDO();
        d.setId(config.getId());
        d.setChannel(config.getChannel() == null ? null : config.getChannel().name());
        d.setAppId(config.getAppId());
        d.setConfigJson(config.getConfigJson());
        d.setStatus(config.getStatus() == null ? null : config.getStatus().name());
        return d;
    }

    public static NotifyLog toNotifyLogDomain(PayNotifyLogDO d) {
        return NotifyLog.builder()
                .id(d.getId())
                .paymentId(d.getPaymentId())
                .notifyBody(d.getNotifyBody())
                .verifyResult(d.getVerifyResult() == null ? null : NotifyVerifyResult.valueOf(d.getVerifyResult()))
                .createdAt(d.getCreateTime())
                .build();
    }

    public static PayNotifyLogDO toNotifyLogDO(NotifyLog log) {
        PayNotifyLogDO d = new PayNotifyLogDO();
        d.setId(log.getId());
        d.setPaymentId(log.getPaymentId());
        d.setNotifyBody(log.getNotifyBody());
        d.setVerifyResult(log.getVerifyResult() == null ? null : log.getVerifyResult().name());
        return d;
    }

    public static IdempotentRecord toIdempotentDomain(PayIdempotentRecordDO d) {
        return IdempotentRecord.builder()
                .id(d.getId())
                .idempotentKey(d.getIdempotentKey())
                .bizType(d.getBizType())
                .resultJson(d.getResultJson())
                .expireAt(d.getExpireAt())
                .build();
    }

    public static PayIdempotentRecordDO toIdempotentDO(IdempotentRecord record) {
        PayIdempotentRecordDO d = new PayIdempotentRecordDO();
        d.setId(record.getId());
        d.setIdempotentKey(record.getIdempotentKey());
        d.setBizType(record.getBizType());
        d.setResultJson(record.getResultJson());
        d.setExpireAt(record.getExpireAt());
        return d;
    }
}
