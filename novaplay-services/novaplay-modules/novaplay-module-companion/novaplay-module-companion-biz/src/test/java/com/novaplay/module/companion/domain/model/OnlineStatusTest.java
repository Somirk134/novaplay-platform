package com.novaplay.module.companion.domain.model;

import com.novaplay.module.companion.domain.enums.OnlineStatusType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

class OnlineStatusTest {

    @Test
    @DisplayName("defaults to OFFLINE")
    void offline() {
        OnlineStatus status = OnlineStatus.offline(1L);
        assertThat(status.getStatus()).isEqualTo(OnlineStatusType.OFFLINE);
    }

    @Test
    @DisplayName("go online and heartbeat")
    void online() {
        OnlineStatus status = OnlineStatus.offline(1L);
        LocalDateTime now = LocalDateTime.now();
        status.goOnline(now, "IOS", "127.0.0.1");
        assertThat(status.getStatus()).isEqualTo(OnlineStatusType.ONLINE);
        status.heartbeat(now.plusMinutes(1));
        assertThat(status.getLastHeartbeatAt()).isAfter(now);
    }

    @Test
    @DisplayName("go busy and offline")
    void busyOffline() {
        OnlineStatus status = OnlineStatus.offline(1L);
        LocalDateTime now = LocalDateTime.now();
        status.goOnline(now, "IOS", "127.0.0.1");
        status.goBusy("IN_SERVICE", now.plusMinutes(5));
        assertThat(status.getStatus()).isEqualTo(OnlineStatusType.BUSY);
        status.goOffline(now.plusHours(1));
        assertThat(status.getStatus()).isEqualTo(OnlineStatusType.OFFLINE);
    }
}
