package com.novaplay.module.auth.infrastructure.gateway;

import com.novaplay.module.auth.domain.model.vo.RawPassword;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * BCrypt adapter of the PasswordHasher port: hashes are salted/one-way and
 * verification tolerates absent hashes without throwing.
 */
class BCryptPasswordHasherTest {

    private final BCryptPasswordHasher hasher = new BCryptPasswordHasher();

    @Test
    @DisplayName("hash produces a non-blank digest that differs from the raw password")
    void hash_producesDigest() {
        RawPassword raw = RawPassword.of("Passw0rd");
        String digest = hasher.hash(raw);
        assertThat(digest).isNotBlank();
        assertThat(digest).isNotEqualTo("Passw0rd");
    }

    @Test
    @DisplayName("matches returns true for the correct password and false for a wrong one")
    void matches_roundTrip() {
        String digest = hasher.hash(RawPassword.of("Passw0rd"));
        assertThat(hasher.matches(RawPassword.of("Passw0rd"), digest)).isTrue();
        assertThat(hasher.matches(RawPassword.of("Wr0ngPass"), digest)).isFalse();
    }

    @Test
    @DisplayName("matches returns false when the stored hash is null or blank")
    void matches_missingHash() {
        RawPassword raw = RawPassword.of("Passw0rd");
        assertThat(hasher.matches(raw, null)).isFalse();
        assertThat(hasher.matches(raw, "  ")).isFalse();
    }
}
