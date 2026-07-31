package com.novaplay.module.auth.domain.model.vo;

import com.novaplay.module.auth.domain.enums.ThirdPartyProvider;

/**
 * Third-party user profile fetched from an identity provider.
 * Reserved abstraction: no real OAuth SDK is connected in this phase.
 */
public record ThirdPartyUser(
        ThirdPartyProvider provider,
        String openId,
        String unionId,
        String nickname,
        String avatarUrl) {
}
