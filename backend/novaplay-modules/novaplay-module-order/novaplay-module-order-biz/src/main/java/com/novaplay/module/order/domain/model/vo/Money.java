package com.novaplay.module.order.domain.model.vo;

public record Money(long cents) {

    public static Money of(long cents) {
        return new Money(Math.max(0, cents));
    }

    public Money add(Money other) {
        return new Money(this.cents + other.cents);
    }

    public Money subtract(Money other) {
        return new Money(Math.max(0, this.cents - other.cents));
    }

    public Money multiply(int quantity) {
        return new Money(this.cents * quantity);
    }
}
