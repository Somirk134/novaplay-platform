package com.novaplay.module.user.application.command;

/**
 * Replace the whole privacy settings block (隐私设置).
 */
public record UpdatePrivacyCommand(
        boolean homepagePublic,
        boolean profilePublic,
        boolean showOnlineStatus,
        boolean allowSearch,
        boolean allowDirectMessage,
        boolean allowFollow,
        boolean allowInvite) {
}
