package com.novaplay.module.user.infrastructure.persistence.repository;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.novaplay.common.util.JsonUtils;
import com.novaplay.module.user.domain.model.UserPreference;
import com.novaplay.module.user.domain.model.vo.PrivacySettings;
import com.novaplay.module.user.domain.repository.UserPreferenceRepository;
import com.novaplay.module.user.infrastructure.persistence.dataobject.UserPreferenceDO;
import com.novaplay.module.user.infrastructure.persistence.mapper.UserPreferenceMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import javax.sql.DataSource;
import org.springframework.stereotype.Repository;
import org.springframework.util.StringUtils;

import java.util.Optional;

/**
 * User preference repository backed by user_preference; the privacy
 * settings value object is persisted as the privacy_settings JSON.
 */
@Repository
@RequiredArgsConstructor
@ConditionalOnBean(DataSource.class)
public class UserPreferenceRepositoryImpl implements UserPreferenceRepository {

    private final UserPreferenceMapper preferenceMapper;

    @Override
    public Optional<UserPreference> findByUserId(Long userId) {
        UserPreferenceDO found = preferenceMapper.selectOne(
                Wrappers.lambdaQuery(UserPreferenceDO.class)
                        .eq(UserPreferenceDO::getUserId, userId)
                        .last("LIMIT 1"));
        return Optional.ofNullable(found).map(this::toDomain);
    }

    @Override
    public UserPreference save(UserPreference preference) {
        UserPreferenceDO preferenceDO = toDataObject(preference);
        preferenceMapper.insert(preferenceDO);
        return toDomain(preferenceMapper.selectById(preferenceDO.getId()));
    }

    @Override
    public void update(UserPreference preference) {
        UserPreferenceDO preferenceDO = toDataObject(preference);
        preferenceDO.setId(preference.getId());
        preferenceMapper.updateById(preferenceDO);
    }

    private UserPreference toDomain(UserPreferenceDO d) {
        return UserPreference.builder()
                .id(d.getId())
                .userId(d.getUserId())
                .notifyOrder(!Boolean.FALSE.equals(d.getNotifyOrder()))
                .notifyActivity(!Boolean.FALSE.equals(d.getNotifyActivity()))
                .notifySocial(!Boolean.FALSE.equals(d.getNotifySocial()))
                .dndStartTime(d.getDndStartTime())
                .dndEndTime(d.getDndEndTime())
                .privacy(parsePrivacy(d.getPrivacySettings()))
                .build();
    }

    private PrivacySettings parsePrivacy(String json) {
        if (!StringUtils.hasText(json)) {
            return PrivacySettings.defaults();
        }
        return JsonUtils.fromJson(json, PrivacySettings.class);
    }

    private UserPreferenceDO toDataObject(UserPreference preference) {
        UserPreferenceDO d = new UserPreferenceDO();
        d.setUserId(preference.getUserId());
        d.setNotifyOrder(preference.isNotifyOrder());
        d.setNotifyActivity(preference.isNotifyActivity());
        d.setNotifySocial(preference.isNotifySocial());
        d.setDndStartTime(preference.getDndStartTime());
        d.setDndEndTime(preference.getDndEndTime());
        d.setPrivacySettings(JsonUtils.toJson(
                preference.getPrivacy() == null ? PrivacySettings.defaults() : preference.getPrivacy()));
        return d;
    }
}
