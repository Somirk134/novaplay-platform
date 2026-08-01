package com.novaplay.module.auth.infrastructure.persistence;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Sensitive column codec (003 §5.1.1): the *_enc value is a reversible AES
 * ciphertext while the *_hash value is a deterministic SHA-256 digest used
 * for equality lookups. A valid 16-byte AES key is supplied explicitly.
 */
class SensitiveFieldCodecTest {

    private final SensitiveFieldCodec codec = new SensitiveFieldCodec("1234567890123456");

    @Test
    @DisplayName("encrypt then decrypt returns the original plaintext")
    void encryptDecrypt_roundTrip() {
        String plain = "13800138000";
        String cipher = codec.encrypt(plain);
        assertThat(cipher).isNotBlank().isNotEqualTo(plain);
        assertThat(codec.decrypt(cipher)).isEqualTo(plain);
    }

    @Test
    @DisplayName("hash is deterministic for the same input")
    void hash_isDeterministic() {
        String first = codec.hash("13800138000");
        String second = codec.hash("13800138000");
        assertThat(first).isNotBlank().isEqualTo(second);
        assertThat(codec.hash("13800138001")).isNotEqualTo(first);
    }

    @Test
    @DisplayName("null inputs pass through untouched")
    void nullInputs_passThrough() {
        assertThat(codec.encrypt(null)).isNull();
        assertThat(codec.decrypt(null)).isNull();
        assertThat(codec.hash(null)).isNull();
    }
}
