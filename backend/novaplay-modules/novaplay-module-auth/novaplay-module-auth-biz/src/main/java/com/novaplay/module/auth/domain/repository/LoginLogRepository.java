package com.novaplay.module.auth.domain.repository;

import com.novaplay.module.auth.domain.model.LoginLogEntry;

/**
 * Append-only login audit log repository (auth_login_log).
 */
public interface LoginLogRepository {

    void append(LoginLogEntry entry);
}
