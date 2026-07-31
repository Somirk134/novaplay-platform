package com.novaplay.module.auth.domain.model;

import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.auth.domain.enums.AuthErrorCode;
import com.novaplay.module.auth.domain.enums.CredentialType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Credential entity: expiry detection and hash rotation.
 */
class CredentialTest {

    private static final LocalDateTime NOW = LocalDateTime.of(2026, 7, 31, 12, 0);

    @Test
    @DisplayName("isExpired is false when no expiry is set")
    void neverExpires() {
        Credential credential = Credential.builder()
                .type(CredentialType.PASSWORD).passwordHash("h").build();
        assertThat(credential.isExpired(NOW)).isFalse();
        assertDoesNotThrow(() -> credential.assertUsable(NOW));
    }

    @Test
    @DisplayName("assertUsable throws CREDENTIAL_EXPIRED once past the expiry instant")
    void expired() {
        Credential credential = Credential.builder()
                .type(CredentialType.PASSWORD).passwordHash("h")
                .expireAt(NOW.minusSeconds(1)).build();
        assertThat(credential.isExpired(NOW)).isTrue();
        BusinessException ex = assertThrows(BusinessException.class, () -> credential.assertUsable(NOW));
        assertThat(ex.getCode()).isEqualTo(AuthErrorCode.CREDENTIAL_EXPIRED.getCode());
    }

    @Test
    @DisplayName("rotateHash replaces the hash and clears the expiry")
    void rotateHash() {
        Credential credential = Credential.builder()
                .type(CredentialType.PASSWORD).passwordHash("old")
                .expireAt(NOW.minusDays(1)).build();
        credential.rotateHash("new");
        assertThat(credential.getPasswordHash()).isEqualTo("new");
        assertThat(credential.getExpireAt()).isNull();
        assertThat(credential.isExpired(NOW)).isFalse();
    }
}
