package com.novaplay.module.auth.domain.model;

import com.novaplay.module.auth.domain.model.vo.DeviceInfo;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

/**
 * Login device aggregate (auth_device), used for device binding,
 * trusted-device marking and kick-out.
 */
@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class Device {

    private Long id;
    private Long accountId;
    private String deviceId;
    private String deviceName;
    private String deviceType;
    private LocalDateTime lastActiveAt;
    private boolean trusted;

    public static Device bind(Long accountId, DeviceInfo info, LocalDateTime now) {
        return Device.builder()
                .accountId(accountId)
                .deviceId(info.deviceId())
                .deviceName(info.deviceName())
                .deviceType(info.deviceType())
                .lastActiveAt(now)
                .trusted(false)
                .build();
    }

    public void touch(LocalDateTime now) {
        this.lastActiveAt = now;
    }

    public void trust() {
        this.trusted = true;
    }

    public void distrust() {
        this.trusted = false;
    }
}
