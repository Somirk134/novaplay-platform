package com.novaplay.module.user.application.command;

/**
 * Pay password change with old-password verification.
 */
public record ChangePayPasswordCommand(String oldPassword, String newPassword) {
}
