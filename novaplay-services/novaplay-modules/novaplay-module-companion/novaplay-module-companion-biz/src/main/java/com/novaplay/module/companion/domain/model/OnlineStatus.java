package com.novaplay.module.companion.domain.model;

import com.novaplay.module.companion.domain.enums.OnlineStatusType;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class OnlineStatus {

    private Long id;
    private Long companionId;
    private OnlineStatusType status;
    private String busyReason;
    private LocalDateTime lastHeartbeatAt;
    private LocalDateTime lastOnlineAt;
    private LocalDateTime lastOfflineAt;
    private String deviceType;
    private String clientIp;

    public static OnlineStatus offline(Long companionId) {
        return OnlineStatus.builder()
                .companionId(companionId)
                .status(OnlineStatusType.OFFLINE)
                .build();
    }

    public void goOnline(LocalDateTime at, String deviceType, String clientIp) {
        this.status = OnlineStatusType.ONLINE;
        this.lastOnlineAt = at;
        this.lastHeartbeatAt = at;
        this.deviceType = deviceType;
        this.clientIp = clientIp;
    }

    public void goBusy(String reason, LocalDateTime at) {
        this.status = OnlineStatusType.BUSY;
        this.busyReason = reason;
        this.lastHeartbeatAt = at;
    }

    public void goOffline(LocalDateTime at) {
        this.status = OnlineStatusType.OFFLINE;
        this.lastOfflineAt = at;
        this.busyReason = null;
    }

    public void heartbeat(LocalDateTime at) {
        this.lastHeartbeatAt = at;
    }
}
