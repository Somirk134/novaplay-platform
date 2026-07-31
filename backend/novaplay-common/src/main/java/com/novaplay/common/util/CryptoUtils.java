package com.novaplay.common.util;

import cn.hutool.crypto.SecureUtil;
import cn.hutool.crypto.digest.HMac;
import cn.hutool.crypto.digest.HmacAlgorithm;
import cn.hutool.crypto.symmetric.AES;

import java.nio.charset.StandardCharsets;

/**
 * Cryptographic utilities: hashing, HMAC and symmetric encryption.
 *
 * <p>Password hashing must use a dedicated adaptive algorithm (decided by
 * the auth module); these helpers are for integrity and data protection.
 */
public final class CryptoUtils {

    private CryptoUtils() {
    }

    public static String md5(String content) {
        return SecureUtil.md5(content);
    }

    public static String sha256(String content) {
        return SecureUtil.sha256(content);
    }

    public static String hmacSha256(String secret, String content) {
        HMac hmac = new HMac(HmacAlgorithm.HmacSHA256, secret.getBytes(StandardCharsets.UTF_8));
        return hmac.digestHex(content);
    }

    /**
     * AES encrypt to Base64. Key must be 16/24/32 bytes.
     */
    public static String aesEncrypt(String key, String plainText) {
        AES aes = SecureUtil.aes(key.getBytes(StandardCharsets.UTF_8));
        return aes.encryptBase64(plainText);
    }

    /**
     * AES decrypt from Base64.
     */
    public static String aesDecrypt(String key, String cipherText) {
        AES aes = SecureUtil.aes(key.getBytes(StandardCharsets.UTF_8));
        return aes.decryptStr(cipherText);
    }
}
