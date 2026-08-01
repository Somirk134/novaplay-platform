package com.novaplay.module.user.infrastructure.persistence.repository;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.novaplay.module.user.domain.enums.Gender;
import com.novaplay.module.user.domain.model.UserProfile;
import com.novaplay.module.user.domain.model.vo.Region;
import com.novaplay.module.user.domain.repository.UserProfileRepository;
import com.novaplay.module.user.infrastructure.persistence.dataobject.UserProfileDO;
import com.novaplay.module.user.infrastructure.persistence.mapper.UserProfileMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import javax.sql.DataSource;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * User profile repository backed by user_profile.
 */
@Repository
@RequiredArgsConstructor
@ConditionalOnBean(DataSource.class)
public class UserProfileRepositoryImpl implements UserProfileRepository {

    private final UserProfileMapper userProfileMapper;

    @Override
    public Optional<UserProfile> findByUserId(Long userId) {
        UserProfileDO found = userProfileMapper.selectOne(
                Wrappers.lambdaQuery(UserProfileDO.class)
                        .eq(UserProfileDO::getUserId, userId)
                        .last("LIMIT 1"));
        return Optional.ofNullable(found).map(this::toDomain);
    }

    @Override
    public UserProfile save(UserProfile profile) {
        UserProfileDO profileDO = toDataObject(profile);
        userProfileMapper.insert(profileDO);
        return toDomain(userProfileMapper.selectById(profileDO.getId()));
    }

    @Override
    public void update(UserProfile profile) {
        UserProfileDO profileDO = toDataObject(profile);
        profileDO.setId(profile.getId());
        userProfileMapper.updateById(profileDO);
    }

    private UserProfile toDomain(UserProfileDO d) {
        return UserProfile.builder()
                .id(d.getId())
                .userId(d.getUserId())
                .avatarUrl(d.getAvatarUrl())
                .avatarOssId(d.getAvatarOssId())
                .gender(Gender.ofCode(d.getGender()))
                .birthday(d.getBirthday())
                .signature(d.getSignature())
                .region(new Region(d.getProvince(), d.getCity()))
                .language(d.getLanguage())
                .timezone(d.getTimezone())
                .build();
    }

    private UserProfileDO toDataObject(UserProfile profile) {
        UserProfileDO d = new UserProfileDO();
        d.setUserId(profile.getUserId());
        d.setAvatarUrl(profile.getAvatarUrl());
        d.setAvatarOssId(profile.getAvatarOssId());
        d.setGender(profile.getGender() == null ? null : profile.getGender().getCode());
        d.setBirthday(profile.getBirthday());
        d.setSignature(profile.getSignature());
        if (profile.getRegion() != null) {
            d.setProvince(profile.getRegion().province());
            d.setCity(profile.getRegion().city());
        }
        d.setLanguage(profile.getLanguage());
        d.setTimezone(profile.getTimezone());
        return d;
    }
}
