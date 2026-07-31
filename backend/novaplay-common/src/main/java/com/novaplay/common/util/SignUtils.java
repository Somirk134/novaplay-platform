package com.novaplay.common.util;

import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

/**
 * API signature utilities for open-platform style request signing.
 *
 * <p>Canonical form: parameters sorted by key ascending, joined as
 * {@code k1=v1&k2=v2}, then signed with HMAC-SHA256.
 */
public final class SignUtils {

    private SignUtils() {
    }

    /**
     * Build the canonical string from request parameters (null values skipped).
     */
    public static String canonicalize(Map<String, String> params) {
        return new TreeMap<>(params).entrySet().stream()
                .filter(entry -> entry.getValue() != null)
                .map(entry -> entry.getKey() + "=" + entry.getValue())
                .collect(Collectors.joining("&"));
    }

    /**
     * Sign sorted parameters with HMAC-SHA256.
     */
    public static String sign(Map<String, String> params, String secret) {
        return CryptoUtils.hmacSha256(secret, canonicalize(params));
    }

    /**
     * Constant-time signature verification.
     */
    public static boolean verify(Map<String, String> params, String secret, String signature) {
        if (signature == null) {
            return false;
        }
        String expected = sign(params, secret);
        return java.security.MessageDigest.isEqual(
                expected.getBytes(java.nio.charset.StandardCharsets.UTF_8),
                signature.getBytes(java.nio.charset.StandardCharsets.UTF_8));
    }
}
