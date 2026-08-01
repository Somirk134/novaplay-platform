package com.novaplay.module.user.domain.model.vo;

/**
 * Privacy settings value object, persisted as JSON in
 * user_preference.privacy_settings (003 §5.2 user_preference).
 */
public record PrivacySettings(
        boolean homepagePublic,
        boolean profilePublic,
        boolean showOnlineStatus,
        boolean allowSearch,
        boolean allowDirectMessage,
        boolean allowFollow,
        boolean allowInvite) {

    /**
     * Default privacy posture: everything open.
     */
    public static PrivacySettings defaults() {
        return new PrivacySettings(true, true, true, true, true, true, true);
    }
}
