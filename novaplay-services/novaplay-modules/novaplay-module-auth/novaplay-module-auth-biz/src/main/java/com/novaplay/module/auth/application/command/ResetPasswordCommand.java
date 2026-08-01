package com.novaplay.module.auth.application.command;

import com.novaplay.module.auth.domain.enums.ReceiverType;

/**
 * Forgot-password reset input, authorized by a verify code sent to the
 * account's phone or email.
 */
public record ResetPasswordCommand(
        String receiver,
        ReceiverType receiverType,
        String verifyCode,
        String newPassword) {
}
