package com.novaplay.module.user.application.service;

import com.novaplay.common.event.DomainEventPublisher;
import com.novaplay.common.id.IdService;
import com.novaplay.module.user.domain.event.UserRegisteredEvent;
import com.novaplay.module.user.domain.model.User;
import com.novaplay.module.user.domain.model.UserFactory;
import com.novaplay.module.user.domain.model.UserPreference;
import com.novaplay.module.user.domain.model.UserProfile;
import com.novaplay.module.user.domain.model.UserSecuritySetting;
import com.novaplay.module.user.domain.model.vo.Nickname;
import com.novaplay.module.user.domain.repository.UserPreferenceRepository;
import com.novaplay.module.user.domain.repository.UserProfileRepository;
import com.novaplay.module.user.domain.repository.UserRepository;
import com.novaplay.module.user.domain.repository.UserSecuritySettingRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Provisions the user aggregate for a freshly registered identity
 * account (driven by the AccountRegistered event, 003 §14 注册流程).
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UserRegistrationApplicationService {

    private static final String USER_NO_PREFIX = "U";
    private static final int INVITE_CODE_MAX_LEN = 16;

    private final UserRepository userRepository;
    private final UserProfileRepository userProfileRepository;
    private final UserPreferenceRepository userPreferenceRepository;
    private final UserSecuritySettingRepository securitySettingRepository;
    private final IdService idService;
    private final DomainEventPublisher eventPublisher;

    /**
     * Idempotent: re-delivered registration events are absorbed by the
     * account_id lookup.
     *
     * @return the (existing or new) user aggregate
     */
    @Transactional(rollbackFor = Exception.class)
    public User registerFromAccount(Long accountId, String nicknameSeed, Long inviterUserId) {
        return userRepository.findByAccountId(accountId).orElseGet(() -> {
            String userNo = USER_NO_PREFIX + idService.nextIdStr();
            Nickname nickname = Nickname.of(defaultNickname(nicknameSeed, userNo));
            User user = userRepository.save(
                    UserFactory.register(accountId, userNo, nickname, inviterUserId, generateInviteCode()));
            userProfileRepository.save(UserProfile.defaultsFor(user.getId()));
            userPreferenceRepository.save(UserPreference.defaultsFor(user.getId()));
            securitySettingRepository.save(UserSecuritySetting.defaultsFor(user.getId()));
            eventPublisher.publish(new UserRegisteredEvent(
                    user.getId(), accountId, userNo, nickname.value()));
            log.info("User provisioned: userId={}, accountId={}", user.getId(), accountId);
            return user;
        });
    }

    private String defaultNickname(String seed, String userNo) {
        if (seed == null || seed.isBlank()) {
            return "用户" + userNo.substring(Math.max(0, userNo.length() - 8));
        }
        return seed;
    }

    /** Unique invite code for user_user.invite_code (003 §5.2.1). */
    private String generateInviteCode() {
        String raw = idService.nextIdStr();
        if (raw.length() <= INVITE_CODE_MAX_LEN) {
            return raw;
        }
        return raw.substring(raw.length() - INVITE_CODE_MAX_LEN);
    }
}
