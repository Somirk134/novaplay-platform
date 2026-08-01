package com.novaplay.module.user.application.support;

import com.novaplay.module.user.application.assembler.UserAssembler;
import com.novaplay.module.user.application.vo.UserBriefVO;
import com.novaplay.module.user.domain.gateway.PresenceGateway;
import com.novaplay.module.user.domain.repository.UserProfileRepository;
import com.novaplay.module.user.domain.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * Builds {@link UserBriefVO} snapshots for relation lists (follow, blacklist).
 */
@Component
@RequiredArgsConstructor
public class UserBriefResolver {

    private final UserRepository userRepository;
    private final UserProfileRepository userProfileRepository;
    private final PresenceGateway presenceGateway;
    private final UserAssembler userAssembler;

    public UserBriefVO resolve(Long userId, Boolean mutual) {
        return userRepository.findById(userId)
                .map(user -> userAssembler.toBriefVO(
                        user,
                        userProfileRepository.findByUserId(userId).orElse(null),
                        presenceGateway.isOnline(userId),
                        mutual))
                .orElseGet(() -> UserBriefVO.builder().userId(userId).build());
    }
}
