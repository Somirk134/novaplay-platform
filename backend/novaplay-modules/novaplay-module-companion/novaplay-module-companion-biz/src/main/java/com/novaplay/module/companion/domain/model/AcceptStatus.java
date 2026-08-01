package com.novaplay.module.companion.domain.model;

import com.novaplay.module.companion.domain.enums.AcceptMode;
import com.novaplay.module.companion.domain.enums.AcceptStatusType;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class AcceptStatus {

    private Long id;
    private Long companionId;
    private AcceptMode acceptMode;
    private AcceptStatusType acceptStatus;
    private int maxConcurrentOrders;
    private String autoAcceptGameIds;
    private String autoAcceptTimeRange;
    private LocalDateTime restUntil;
    private LocalDateTime lastAcceptAt;
    private int todayAcceptCount;

    public static AcceptStatus defaults(Long companionId) {
        return AcceptStatus.builder()
                .companionId(companionId)
                .acceptMode(AcceptMode.MANUAL)
                .acceptStatus(AcceptStatusType.OPEN)
                .maxConcurrentOrders(1)
                .todayAcceptCount(0)
                .build();
    }

    public void setMode(AcceptMode mode) {
        this.acceptMode = mode;
        if (mode == AcceptMode.REST) {
            this.acceptStatus = AcceptStatusType.PAUSED;
        }
    }

    public void open() {
        this.acceptStatus = AcceptStatusType.OPEN;
    }

    public void pause() {
        this.acceptStatus = AcceptStatusType.PAUSED;
    }

    public void close() {
        this.acceptStatus = AcceptStatusType.CLOSED;
    }
}
