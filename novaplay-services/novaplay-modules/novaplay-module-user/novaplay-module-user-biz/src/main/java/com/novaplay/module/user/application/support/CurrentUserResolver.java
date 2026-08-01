package com.novaplay.module.user.application.support;

import com.novaplay.common.exception.BusinessException;
import com.novaplay.framework.security.core.LoginHelper;
import com.novaplay.module.user.domain.enums.UserErrorCode;
import com.novaplay.module.user.domain.model.User;
import com.novaplay.module.user.domain.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * Resolves the current login principal (the identity domain's account
 * id stored in the Sa-Token session) to the user domain's user id, so
 * controllers stay free of lookup logic.
 */
@Component
@RequiredArgsConstructor
public class CurrentUserResolver {

    private final UserRepository userRepository;

    /**
     * Current user id; fails with {@code NOT_LOGIN} when anonymous and
     * {@code USER_NOT_FOUND} when the user aggregate is missing.
     */
    public Long requireUserId() {
        Long accountId = LoginHelper.getUserId();
        if (accountId == null) {
            throw new BusinessException(UserErrorCode.NOT_LOGIN);
        }
        return userRepository.findByAccountId(accountId)
                .map(User::getId)
                .orElseThrow(() -> new BusinessException(UserErrorCode.USER_NOT_FOUND));
    }

    /**
     * Current user id or {@code null} for anonymous visitors (public
     * homepage browsing).
     */
    public Long currentUserIdOrNull() {
        Long accountId = LoginHelper.getUserId();
        if (accountId == null) {
            return null;
        }
        return userRepository.findByAccountId(accountId).map(User::getId).orElse(null);
    }
}
