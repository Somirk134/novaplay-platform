package com.novaplay.module.user.application.command;

/**
 * Pay password verification (for wallet/order domains).
 */
public record VerifyPayPasswordCommand(String password) {
}
