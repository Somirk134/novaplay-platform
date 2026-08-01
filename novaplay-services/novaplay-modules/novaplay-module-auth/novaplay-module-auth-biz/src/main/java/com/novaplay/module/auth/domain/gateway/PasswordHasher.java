package com.novaplay.module.auth.domain.gateway;

import com.novaplay.module.auth.domain.model.vo.RawPassword;

/**
 * Password hashing port. Implemented with BCrypt in infrastructure so the
 * domain stays free of any crypto library dependency.
 */
public interface PasswordHasher {

    /**
     * Hash a raw password into a storable, self-salted hash.
     */
    String hash(RawPassword rawPassword);

    /**
     * Verify a raw password against a stored hash.
     */
    boolean matches(RawPassword rawPassword, String passwordHash);
}
