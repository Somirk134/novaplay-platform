package com.novaplay.module.user.application.service;

import com.novaplay.common.cache.CacheService;
import com.novaplay.module.user.application.assembler.UserAssembler;
import com.novaplay.module.user.application.command.ChangeAvatarCommand;
import com.novaplay.module.user.application.command.ChangeLocaleCommand;
import com.novaplay.module.user.application.command.ChangeNicknameCommand;
import com.novaplay.module.user.application.command.UpdateProfileCommand;
import com.novaplay.module.user.application.dto.UserProfileDTO;
import com.novaplay.module.user.application.support.UserCacheKeys;
import com.novaplay.module.user.application.support.UserFinder;
import com.novaplay.module.user.domain.enums.Gender;
import com.novaplay.module.user.domain.gateway.PresenceGateway;
import com.novaplay.module.user.domain.model.User;
import com.novaplay.module.user.domain.model.UserProfile;
import com.novaplay.module.user.domain.model.vo.Nickname;
import com.novaplay.module.user.domain.model.vo.Region;
import com.novaplay.module.user.domain.repository.UserProfileRepository;
import com.novaplay.module.user.domain.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Own-profile use cases: query, edit, avatar/nickname/locale changes and
 * the online heartbeat (用户资料/账号设置).
 */
@Service
@RequiredArgsConstructor
public class UserProfileApplicationService {

    private final UserRepository userRepository;
    private final UserProfileRepository userProfileRepository;
    private final UserFinder userFinder;
    private final UserAssembler userAssembler;
    private final CacheService cacheService;
    private final PresenceGateway presenceGateway;

    /**
     * 查询个人资料 (cache-aside, TTL 30min).
     */
    public UserProfileDTO getMyProfile(Long userId) {
        String key = UserCacheKeys.profile(userId);
        return cacheService.get(key, UserProfileDTO.class).orElseGet(() -> {
            User user = userFinder.loadUser(userId);
            UserProfile profile = userFinder.loadProfile(userId);
            UserProfileDTO dto = userAssembler.toProfileDTO(user, profile);
            cacheService.set(key, dto, UserCacheKeys.PROFILE_TTL);
            return dto;
        });
    }

    /**
     * 修改资料（性别/生日/地区/签名）.
     */
    @Transactional(rollbackFor = Exception.class)
    public void updateProfile(Long userId, UpdateProfileCommand command) {
        User user = userFinder.loadUser(userId);
        user.assertActive();
        UserProfile profile = userFinder.loadProfile(userId);
        Region region = (command.province() != null || command.city() != null)
                ? new Region(command.province(), command.city())
                : null;
        profile.updateBasic(
                command.genderCode() != null ? Gender.ofCode(command.genderCode()) : null,
                command.birthday(),
                region,
                command.signature());
        userProfileRepository.update(profile);
        evict(userId);
    }

    /**
     * 修改头像.
     */
    @Transactional(rollbackFor = Exception.class)
    public void changeAvatar(Long userId, ChangeAvatarCommand command) {
        User user = userFinder.loadUser(userId);
        user.assertActive();
        UserProfile profile = userFinder.loadProfile(userId);
        profile.changeAvatar(command.avatarUrl(), command.avatarOssId());
        userProfileRepository.update(profile);
        evict(userId);
    }

    /**
     * 修改昵称.
     */
    @Transactional(rollbackFor = Exception.class)
    public void changeNickname(Long userId, ChangeNicknameCommand command) {
        User user = userFinder.loadUser(userId);
        user.rename(Nickname.of(command.nickname()));
        userRepository.update(user);
        evict(userId);
    }

    /**
     * 修改语言 / 时区.
     */
    @Transactional(rollbackFor = Exception.class)
    public void changeLocale(Long userId, ChangeLocaleCommand command) {
        User user = userFinder.loadUser(userId);
        user.assertActive();
        UserProfile profile = userFinder.loadProfile(userId);
        if (command.language() != null && !command.language().isBlank()) {
            profile.changeLanguage(command.language());
        }
        if (command.timezone() != null && !command.timezone().isBlank()) {
            profile.changeTimezone(command.timezone());
        }
        userProfileRepository.update(profile);
        evict(userId);
    }

    /**
     * 在线心跳：refresh the presence TTL key.
     */
    public void heartbeat(Long userId) {
        presenceGateway.markOnline(userId);
    }

    private void evict(Long userId) {
        cacheService.delete(UserCacheKeys.profile(userId));
        cacheService.delete(UserCacheKeys.homepage(userId));
    }
}
