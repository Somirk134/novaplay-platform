package com.novaplay.module.auth.domain.model.vo;

/**
 * Client device descriptor captured at login time.
 */
public record DeviceInfo(String deviceId, String deviceName, String deviceType) {

    public boolean isPresent() {
        return deviceId != null && !deviceId.isBlank();
    }
}
