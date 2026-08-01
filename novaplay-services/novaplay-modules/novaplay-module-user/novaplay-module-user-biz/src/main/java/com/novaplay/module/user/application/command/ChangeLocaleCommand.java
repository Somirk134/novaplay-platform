package com.novaplay.module.user.application.command;

/**
 * Change display language and/or timezone; {@code null} keeps the
 * current value.
 */
public record ChangeLocaleCommand(String language, String timezone) {
}
