package com.novaplay.module.user.application.service;

import com.novaplay.common.cache.CacheService;
import com.novaplay.module.user.application.assembler.UserAssembler;
import com.novaplay.module.user.application.command.UpdateNotificationCommand;
import com.novaplay.module.user.application.command.UpdatePrivacyCommand;
import com.novaplay.module.user.application.dto.PreferenceDTO;
import com.novaplay.module.user.application.support.UserCacheKeys;
import com.novaplay.module.user.domain.model.UserPreference;
import com.novaplay.module.user.domain.repository.UserPreferenceRepository;
import com.novaplay.module.user.application.support.UserFinder;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Notification/privacy preference use cases (通知设置 / 隐私设置).
 * Privacy changes evict the cached homepage since its visibility rules
 * depend on these switches.
 */
@Service
@RequiredArgsConstructor
public class PreferenceApplicationService {

    private final UserPreferenceRepository userPreferenceRepository;
    private final UserFinder userFinder;
    private final UserAssembler userAssembler;
    private final CacheService cacheService;

    /**
     * 查询通知与隐私设置.
     */
    public PreferenceDTO getPreference(Long userId) {
        return userAssembler.toPreferenceDTO(userFinder.loadOrInitPreference(userId));
    }

    /**
     * 通知设置：站内信/短信/邮件/Push 相关开关与免打扰时段.
     */
    @Transactional
    public PreferenceDTO updateNotification(Long userId, UpdateNotificationCommand command) {
        UserPreference preference = userFinder.loadOrInitPreference(userId);
        preference.updateNotification(
                command.notifyOrder(),
                command.notifyActivity(),
                command.notifySocial(),
                command.dndStartTime(),
                command.dndEndTime());
        userPreferenceRepository.update(preference);
        return userAssembler.toPreferenceDTO(preference);
    }

    /**
     * 隐私设置：主页公开/资料公开/在线状态/搜索/私信/关注/邀请.
     */
    @Transactional
    public PreferenceDTO updatePrivacy(Long userId, UpdatePrivacyCommand command) {
        UserPreference preference = userFinder.loadOrInitPreference(userId);
        preference.updatePrivacy(userAssembler.toPrivacy(command));
        userPreferenceRepository.update(preference);
        cacheService.delete(UserCacheKeys.homepage(userId));
        return userAssembler.toPreferenceDTO(preference);
    }
}
