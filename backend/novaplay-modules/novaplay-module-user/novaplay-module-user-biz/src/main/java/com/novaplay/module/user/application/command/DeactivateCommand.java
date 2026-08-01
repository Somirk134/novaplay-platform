package com.novaplay.module.user.application.command;

/**
 * Start the account deactivation flow (注销账号).
 */
public record DeactivateCommand(String reason) {
}
