package com.novaplay.module.auth.domain.event;

import com.novaplay.common.event.AbstractDomainEvent;
import com.novaplay.module.auth.domain.enums.ClientType;
import com.novaplay.module.auth.domain.enums.LoginMethod;
import lombok.Getter;

/**
 * Published after a successful login; consumed by risk domain for login
 * risk detection (002 §6.8).
 */
@Getter
public class LoginSucceededEvent extends AbstractDomainEvent {

    private final Long accountId;
    private final LoginMethod loginMethod;
    private final ClientType clientType;
    private final String loginIp;
    private final String deviceId;

    public LoginSucceededEvent(Long accountId, LoginMethod loginMethod, ClientType clientType,
                               String loginIp, String deviceId) {
        this.accountId = accountId;
        this.loginMethod = loginMethod;
        this.clientType = clientType;
        this.loginIp = loginIp;
        this.deviceId = deviceId;
    }

    @Override
    public String getAggregateId() {
        return String.valueOf(accountId);
    }

    @Override
    public String getAggregateType() {
        return "AuthAccount";
    }
}
