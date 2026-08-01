package com.novaplay.module.user.infrastructure.gateway;

import cn.hutool.crypto.digest.BCrypt;
import com.novaplay.module.user.domain.gateway.SecurityPasswordHasher;
import com.novaplay.module.user.domain.model.vo.SecurityPassword;
import org.springframework.stereotype.Component;

/**
 * BCrypt adapter for pay/withdraw password hashing (003 §2906).
 */
@Component
public class BCryptSecurityPasswordHasher implements SecurityPasswordHasher {

    @Override
    public String hash(SecurityPassword password) {
        return BCrypt.hashpw(password.value());
    }

    @Override
    public boolean matches(SecurityPassword password, String hash) {
        if (hash == null) {
            return false;
        }
        return BCrypt.checkpw(password.value(), hash);
    }
}
