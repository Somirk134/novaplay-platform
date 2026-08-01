package com.novaplay.module.auth.domain.model;

import com.novaplay.module.auth.domain.enums.ThirdPartyProvider;
import com.novaplay.module.auth.domain.model.vo.ThirdPartyUser;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

/**
 * Third-party account binding (auth_third_party_bind).
 * Reserved: OAuth SDKs are not connected in this phase.
 */
@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class ThirdPartyBind {

    private Long id;
    private Long accountId;
    private ThirdPartyProvider provider;
    private String openId;
    private String unionId;
    private String nickname;
    private String avatarUrl;

    public static ThirdPartyBind bind(Long accountId, ThirdPartyUser user) {
        return ThirdPartyBind.builder()
                .accountId(accountId)
                .provider(user.provider())
                .openId(user.openId())
                .unionId(user.unionId())
                .nickname(user.nickname())
                .avatarUrl(user.avatarUrl())
                .build();
    }
}
