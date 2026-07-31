package com.novaplay.module.auth.application.command;

/**
 * Self-service password change input (logged-in account).
 */
public record ChangePasswordCommand(
        Long accountId,
        String oldPassword,
        String newPassword) {
}
