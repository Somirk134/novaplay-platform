package com.novaplay.module.auth.domain.repository;

import com.novaplay.module.auth.domain.model.LoginSession;

import java.util.List;

/**
 * Login session repository (auth_login_session).
 */
public interface LoginSessionRepository {

    void save(LoginSession session);

    List<LoginSession> findActiveByAccountId(Long accountId);

    void deactivateByToken(String tokenValue);

    void deactivateAllByAccountId(Long accountId);
}
