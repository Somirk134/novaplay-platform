package com.novaplay.module.auth.infrastructure.gateway;

import cn.hutool.crypto.digest.BCrypt;
import com.novaplay.module.auth.domain.gateway.PasswordHasher;
import com.novaplay.module.auth.domain.model.vo.RawPassword;
import org.springframework.stereotype.Component;

/**
 * BCrypt adapter of the {@link PasswordHasher} port. BCrypt embeds its
 * own random salt inside the hash; the auth_credential.salt column is
 * therefore left unused.
 */
@Component
public class BCryptPasswordHasher implements PasswordHasher {

    @Override
    public String hash(RawPassword rawPassword) {
        return BCrypt.hashpw(rawPassword.value());
    }

    @Override
    public boolean matches(RawPassword rawPassword, String passwordHash) {
        if (passwordHash == null || passwordHash.isBlank()) {
            return false;
        }
        return BCrypt.checkpw(rawPassword.value(), passwordHash);
    }
}
