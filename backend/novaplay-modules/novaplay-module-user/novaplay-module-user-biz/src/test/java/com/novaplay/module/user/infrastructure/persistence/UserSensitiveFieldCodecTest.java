package com.novaplay.module.user.infrastructure.persistence;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * AES round-trip for the *_enc columns and deterministic SHA-256 for
 * the id_card_hash uniqueness column (003 §5.2).
 */
class UserSensitiveFieldCodecTest {

    private final UserSensitiveFieldCodec codec = new UserSensitiveFieldCodec("novaplay-dev-key");

    @Test
    @DisplayName("encrypt then decrypt returns the original plaintext")
    void encryptDecrypt_roundTrip() {
        String cipher = codec.encrypt("11010519491231002X");
        assertThat(cipher).isNotEqualTo("11010519491231002X");
        assertThat(codec.decrypt(cipher)).isEqualTo("11010519491231002X");
    }

    @Test
    @DisplayName("hash is deterministic so the uniqueness check works")
    void hash_deterministic() {
        assertThat(codec.hash("11010519491231002X"))
                .isEqualTo(codec.hash("11010519491231002X"))
                .hasSize(64);
        assertThat(codec.hash("11010519491231002X"))
                .isNotEqualTo(codec.hash("110105194912310021"));
    }

    @Test
    @DisplayName("null input passes through every operation as null")
    void nullSafe() {
        assertThat(codec.encrypt(null)).isNull();
        assertThat(codec.decrypt(null)).isNull();
        assertThat(codec.hash(null)).isNull();
    }
}
