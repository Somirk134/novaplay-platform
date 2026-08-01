package com.novaplay.module.user.infrastructure.api;

import com.novaplay.module.user.api.UserApi;
import com.novaplay.module.user.api.dto.UserDTO;
import com.novaplay.module.user.application.assembler.UserAssembler;
import com.novaplay.module.user.domain.enums.UserStatus;
import com.novaplay.module.user.domain.repository.UserProfileRepository;
import com.novaplay.module.user.domain.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Optional;

/**
 * In-process implementation of the user domain published API.
 */
@Service
@RequiredArgsConstructor
public class UserApiImpl implements UserApi {

    private final UserRepository userRepository;
    private final UserProfileRepository userProfileRepository;
    private final UserAssembler userAssembler;

    @Override
    public Optional<UserDTO> getUser(Long userId) {
        return userRepository.findById(userId)
                .map(user -> userAssembler.toUserDTO(
                        user, userProfileRepository.findByUserId(userId).orElse(null)));
    }

    @Override
    public Optional<UserDTO> getUserByAccountId(Long accountId) {
        return userRepository.findByAccountId(accountId)
                .map(user -> userAssembler.toUserDTO(
                        user, userProfileRepository.findByUserId(user.getId()).orElse(null)));
    }

    @Override
    public boolean isActive(Long userId) {
        return userRepository.findById(userId)
                .map(user -> user.getStatus() == UserStatus.NORMAL)
                .orElse(false);
    }
}
