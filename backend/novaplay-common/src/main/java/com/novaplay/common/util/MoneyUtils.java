package com.novaplay.common.util;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Money utilities. Persist amounts as fen (Long); expose yuan (BigDecimal)
 * at API boundaries. Never use double for money.
 */
public final class MoneyUtils {

    private static final BigDecimal HUNDRED = BigDecimal.valueOf(100);

    private MoneyUtils() {
    }

    /**
     * Yuan (BigDecimal) to fen (Long), rounding half up to cent precision.
     */
    public static Long yuanToFen(BigDecimal yuan) {
        if (yuan == null) {
            return null;
        }
        return yuan.multiply(HUNDRED).setScale(0, RoundingMode.HALF_UP).longValueExact();
    }

    /**
     * Fen (Long) to yuan (BigDecimal) with 2 decimal places.
     */
    public static BigDecimal fenToYuan(Long fen) {
        if (fen == null) {
            return null;
        }
        return BigDecimal.valueOf(fen).divide(HUNDRED, 2, RoundingMode.UNNECESSARY);
    }

    /**
     * Format fen as a plain yuan string, e.g. 12345 -> "123.45".
     */
    public static String formatFen(Long fen) {
        BigDecimal yuan = fenToYuan(fen);
        return yuan == null ? null : yuan.toPlainString();
    }
}
