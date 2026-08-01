package com.novaplay.module.auth.domain.event;

import com.novaplay.common.event.AbstractDomainEvent;
import com.novaplay.module.auth.domain.enums.RegisterSource;
import lombok.Getter;

/**
 * Reserved: published when account registration ships with the user
 * domain phase (002 §6.8 注册成功 → 用户域).
 */
@Getter
public class AccountRegisteredEvent extends AbstractDomainEvent {

    private final Long accountId;
    private final RegisterSource registerSource;
    private final String registerIp;

    public AccountRegisteredEvent(Long accountId, RegisterSource registerSource, String registerIp) {
        this.accountId = accountId;
        this.registerSource = registerSource;
        this.registerIp = registerIp;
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
