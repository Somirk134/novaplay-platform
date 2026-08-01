package com.novaplay.module.user.domain.model.vo;

import com.novaplay.common.exception.ParameterException;

import java.util.Objects;

/**
 * Credit score value object (user_user.credit_score). Score is clamped
 * to the [MIN, MAX] range; the initial score is 100 (003 §2.1).
 */
public final class CreditScore {

    public static final int MIN = 0;
    public static final int MAX = 200;
    public static final int INITIAL = 100;

    private final int value;

    private CreditScore(int value) {
        this.value = value;
    }

    public static CreditScore of(int value) {
        if (value < MIN || value > MAX) {
            throw new ParameterException("信用分必须在 " + MIN + "-" + MAX + " 之间");
        }
        return new CreditScore(value);
    }

    public static CreditScore initial() {
        return new CreditScore(INITIAL);
    }

    public CreditScore increase(int points) {
        return new CreditScore(Math.min(MAX, value + Math.abs(points)));
    }

    public CreditScore decrease(int points) {
        return new CreditScore(Math.max(MIN, value - Math.abs(points)));
    }

    public int value() {
        return value;
    }

    @Override
    public boolean equals(Object o) {
        return this == o || (o instanceof CreditScore other && value == other.value);
    }

    @Override
    public int hashCode() {
        return Objects.hash(value);
    }

    @Override
    public String toString() {
        return String.valueOf(value);
    }
}
