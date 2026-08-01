package com.novaplay.module.user.infrastructure.persistence;

import com.novaplay.common.util.CryptoUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * Encrypts / hashes sensitive real-name columns per 003 §5.2: the
 * *_enc column stores the AES ciphertext for recovery, while the
 * id_card_hash column stores a deterministic SHA-256 digest for the
 * one-card-one-user uniqueness check.
 */
@Component
public class UserSensitiveFieldCodec {

    private final String cryptoKey;

    /** Default dev key is exactly 16 bytes as required by AES-128. */
    public UserSensitiveFieldCodec(@Value("${novaplay.user.crypto-key:novaplay-dev-key}") String cryptoKey) {
        this.cryptoKey = cryptoKey;
    }

    public String encrypt(String plain) {
        return plain == null ? null : CryptoUtils.aesEncrypt(cryptoKey, plain);
    }

    public String decrypt(String cipher) {
        return cipher == null ? null : CryptoUtils.aesDecrypt(cryptoKey, cipher);
    }

    public String hash(String plain) {
        return plain == null ? null : CryptoUtils.sha256(plain);
    }
}
