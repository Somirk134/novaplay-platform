package com.novaplay.module.user.infrastructure.persistence.repository;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.novaplay.module.user.domain.model.UserSecuritySetting;
import com.novaplay.module.user.domain.repository.UserSecuritySettingRepository;
import com.novaplay.module.user.infrastructure.persistence.dataobject.UserSecuritySettingDO;
import com.novaplay.module.user.infrastructure.persistence.mapper.UserSecuritySettingMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.util.Optional;

/**
 * Security settings repository backed by user_security_setting.
 */
@Repository
@RequiredArgsConstructor
@ConditionalOnBean(DataSource.class)
public class UserSecuritySettingRepositoryImpl implements UserSecuritySettingRepository {

    private final UserSecuritySettingMapper securitySettingMapper;

    @Override
    public Optional<UserSecuritySetting> findByUserId(Long userId) {
        UserSecuritySettingDO found = securitySettingMapper.selectOne(
                Wrappers.lambdaQuery(UserSecuritySettingDO.class)
                        .eq(UserSecuritySettingDO::getUserId, userId)
                        .last("LIMIT 1"));
        return Optional.ofNullable(found).map(this::toDomain);
    }

    @Override
    public UserSecuritySetting save(UserSecuritySetting setting) {
        UserSecuritySettingDO dataObject = toDataObject(setting);
        securitySettingMapper.insert(dataObject);
        return toDomain(securitySettingMapper.selectById(dataObject.getId()));
    }

    @Override
    public void update(UserSecuritySetting setting) {
        UserSecuritySettingDO dataObject = toDataObject(setting);
        dataObject.setId(setting.getId());
        securitySettingMapper.updateById(dataObject);
    }

    private UserSecuritySetting toDomain(UserSecuritySettingDO d) {
        return UserSecuritySetting.builder()
                .id(d.getId())
                .userId(d.getUserId())
                .payPasswordHash(d.getPayPasswordHash())
                .withdrawPasswordHash(d.getWithdrawPasswordHash())
                .payPasswordSet(Boolean.TRUE.equals(d.getPayPasswordSet()))
                .withdrawPasswordSet(Boolean.TRUE.equals(d.getWithdrawPasswordSet()))
                .build();
    }

    private UserSecuritySettingDO toDataObject(UserSecuritySetting setting) {
        UserSecuritySettingDO d = new UserSecuritySettingDO();
        d.setUserId(setting.getUserId());
        d.setPayPasswordHash(setting.getPayPasswordHash());
        d.setWithdrawPasswordHash(setting.getWithdrawPasswordHash());
        d.setPayPasswordSet(setting.isPayPasswordSet());
        d.setWithdrawPasswordSet(setting.isWithdrawPasswordSet());
        return d;
    }
}
