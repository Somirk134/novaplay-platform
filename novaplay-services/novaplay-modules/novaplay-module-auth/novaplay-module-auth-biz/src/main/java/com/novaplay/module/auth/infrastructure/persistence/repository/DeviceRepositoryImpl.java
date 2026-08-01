package com.novaplay.module.auth.infrastructure.persistence.repository;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.novaplay.module.auth.domain.model.Device;
import com.novaplay.module.auth.domain.repository.DeviceRepository;
import com.novaplay.module.auth.infrastructure.persistence.dataobject.AuthDeviceDO;
import com.novaplay.module.auth.infrastructure.persistence.mapper.AuthDeviceMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import javax.sql.DataSource;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Login device repository backed by auth_device.
 */
@Repository
@RequiredArgsConstructor
@ConditionalOnBean(DataSource.class)
public class DeviceRepositoryImpl implements DeviceRepository {

    private final AuthDeviceMapper mapper;

    @Override
    public Optional<Device> findByAccountIdAndDeviceId(Long accountId, String deviceId) {
        AuthDeviceDO found = mapper.selectOne(Wrappers.lambdaQuery(AuthDeviceDO.class)
                .eq(AuthDeviceDO::getAccountId, accountId)
                .eq(AuthDeviceDO::getDeviceId, deviceId)
                .last("LIMIT 1"));
        return Optional.ofNullable(found).map(this::toDomain);
    }

    @Override
    public List<Device> listByAccountId(Long accountId) {
        return mapper.selectList(Wrappers.lambdaQuery(AuthDeviceDO.class)
                        .eq(AuthDeviceDO::getAccountId, accountId))
                .stream()
                .map(this::toDomain)
                .toList();
    }

    @Override
    public void save(Device device) {
        mapper.insert(toDataObject(device));
    }

    @Override
    public void update(Device device) {
        AuthDeviceDO d = toDataObject(device);
        d.setId(device.getId());
        mapper.updateById(d);
    }

    private Device toDomain(AuthDeviceDO d) {
        return Device.builder()
                .id(d.getId())
                .accountId(d.getAccountId())
                .deviceId(d.getDeviceId())
                .deviceName(d.getDeviceName())
                .deviceType(d.getDeviceType())
                .lastActiveAt(d.getLastActiveAt())
                .trusted(Boolean.TRUE.equals(d.getTrusted()))
                .build();
    }

    private AuthDeviceDO toDataObject(Device device) {
        AuthDeviceDO d = new AuthDeviceDO();
        d.setAccountId(device.getAccountId());
        d.setDeviceId(device.getDeviceId());
        d.setDeviceName(device.getDeviceName());
        d.setDeviceType(device.getDeviceType());
        d.setLastActiveAt(device.getLastActiveAt());
        d.setTrusted(device.isTrusted());
        return d;
    }
}
