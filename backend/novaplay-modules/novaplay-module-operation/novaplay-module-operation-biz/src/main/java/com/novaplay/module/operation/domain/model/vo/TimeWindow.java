package com.novaplay.module.operation.domain.model.vo;

import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.operation.domain.enums.OperationErrorCode;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import java.time.LocalDateTime;

@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class TimeWindow {
    private final LocalDateTime startAt;
    private final LocalDateTime endAt;

    public static TimeWindow of(LocalDateTime startAt, LocalDateTime endAt) {
        if (startAt == null || endAt == null || !startAt.isBefore(endAt)) {
            throw new BusinessException(OperationErrorCode.CAMPAIGN_TIME_INVALID);
        }
        return TimeWindow.builder().startAt(startAt).endAt(endAt).build();
    }

    public boolean contains(LocalDateTime now) {
        return !now.isBefore(startAt) && !now.isAfter(endAt);
    }
}
