package com.novaplay.module.payment.domain.model;

import com.novaplay.module.payment.domain.enums.NotifyVerifyResult;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

/**
 * Payment/refund callback notify log aggregate.
 */
@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class NotifyLog {

    private Long id;
    private Long paymentId;
    private String notifyBody;
    private NotifyVerifyResult verifyResult;
    private LocalDateTime createdAt;

    public static NotifyLog record(Long paymentId, String body, NotifyVerifyResult result) {
        return NotifyLog.builder()
                .paymentId(paymentId)
                .notifyBody(body)
                .verifyResult(result)
                .createdAt(LocalDateTime.now())
                .build();
    }
}
