package com.novaplay.module.marketing.domain.model;

import com.novaplay.module.marketing.domain.enums.PointChangeType;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class PointRecord {
    private Long id;
    private Long accountId;
    private Long userId;
    private PointChangeType changeType;
    private long points;
    private long balanceAfter;
    private String bizType;
    private String bizId;
    private LocalDateTime expireAt;
    private String idempotentKey;

    public static PointRecord record(Long accountId, Long userId, PointChangeType changeType,
                                     long points, long balanceAfter, String bizType, String bizId,
                                     String idempotentKey) {
        return PointRecord.builder()
                .accountId(accountId)
                .userId(userId)
                .changeType(changeType)
                .points(points)
                .balanceAfter(balanceAfter)
                .bizType(bizType)
                .bizId(bizId)
                .idempotentKey(idempotentKey)
                .build();
    }
}
