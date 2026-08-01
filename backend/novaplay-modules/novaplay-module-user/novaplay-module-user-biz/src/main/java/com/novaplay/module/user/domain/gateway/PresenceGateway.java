package com.novaplay.module.user.domain.gateway;

import java.time.LocalDateTime;
import java.util.Optional;

/**
 * Online-presence store port (在线状态/最后在线时间).
 *
 * <p>Presence is ephemeral by nature; no table exists in the 003 design
 * so a Redis TTL key is the store - see the Design Gap Report.
 */
public interface PresenceGateway {

    /**
     * Heartbeat: mark the user online and refresh the last-active stamp.
     */
    void markOnline(Long userId);

    boolean isOnline(Long userId);

    /**
     * Last time the user was seen online, empty when never recorded.
     */
    Optional<LocalDateTime> lastOnlineAt(Long userId);
}
