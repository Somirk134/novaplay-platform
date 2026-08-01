package com.novaplay.module.user.application.command;

/**
 * Withdraw password change with old-password verification.
 */
public record ChangeWithdrawPasswordCommand(String oldPassword, String newPassword) {
}
