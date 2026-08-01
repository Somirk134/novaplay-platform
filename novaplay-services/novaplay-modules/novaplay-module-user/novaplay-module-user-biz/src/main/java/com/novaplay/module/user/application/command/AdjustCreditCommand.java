package com.novaplay.module.user.application.command;

/**
 * Adjust a user's credit score (加分/扣分); {@code points} is always
 * positive, the direction comes from {@code increase}.
 */
public record AdjustCreditCommand(Long userId, boolean increase, int points, String reason) {
}
