package com.novaplay.module.auth.domain.model;

import com.novaplay.module.auth.domain.enums.ClientType;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

/**
 * Login session aggregate (auth_login_session), persistence complement
 * of the Sa-Token session held in Redis.
 */
@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class LoginSession {

    private Long id;
    private Long accountId;
    private String tokenValue;
    private String deviceId;
    private ClientType clientType;
    private String loginIp;
    private LocalDateTime expireAt;
    private boolean active;

    public static LoginSession open(Long accountId, String tokenValue, String deviceId,
                                    ClientType clientType, String loginIp, LocalDateTime expireAt) {
        return LoginSession.builder()
                .accountId(accountId)
                .tokenValue(tokenValue)
                .deviceId(deviceId)
                .clientType(clientType)
                .loginIp(loginIp)
                .expireAt(expireAt)
                .active(true)
                .build();
    }

    public void close() {
        this.active = false;
    }
}
