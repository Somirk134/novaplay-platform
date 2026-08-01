package com.novaplay.module.auth.domain.repository;

import com.novaplay.module.auth.domain.model.Device;

import java.util.List;
import java.util.Optional;

/**
 * Login device repository (auth_device).
 */
public interface DeviceRepository {

    Optional<Device> findByAccountIdAndDeviceId(Long accountId, String deviceId);

    List<Device> listByAccountId(Long accountId);

    void save(Device device);

    void update(Device device);
}
