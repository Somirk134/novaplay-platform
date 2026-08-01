package com.novaplay.module.auth.infrastructure.persistence;

import com.novaplay.common.util.CryptoUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * Encrypts / hashes sensitive columns (phone, email) per 003 §5.1.1:
 * the *_enc column stores the AES ciphertext for recovery, while the
 * *_hash column stores a deterministic SHA-256 digest for lookups.
 */
@Component
public class SensitiveFieldCodec {

    private final String cryptoKey;

    public SensitiveFieldCodec(@Value("${novaplay.auth.crypto-key:novaplay-dev-key0}") String cryptoKey) {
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
