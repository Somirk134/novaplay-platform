package com.novaplay.module.user.domain.gateway;

import com.novaplay.module.user.domain.model.vo.SecurityPassword;

/**
 * BCrypt hashing port for pay/withdraw passwords (003 §2906).
 */
public interface SecurityPasswordHasher {

    String hash(SecurityPassword password);

    boolean matches(SecurityPassword password, String hash);
}
