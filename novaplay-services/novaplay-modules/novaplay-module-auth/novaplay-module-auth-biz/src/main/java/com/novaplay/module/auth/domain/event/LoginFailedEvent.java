package com.novaplay.module.auth.domain.event;

import com.novaplay.common.event.AbstractDomainEvent;
import com.novaplay.module.auth.domain.enums.LoginMethod;
import lombok.Getter;

/**
 * Published after a failed login attempt. The identifier is already
 * masked by the publisher; never carry raw phone/email here.
 */
@Getter
public class LoginFailedEvent extends AbstractDomainEvent {

    /** Nullable: unknown account attempts carry {@code null}. */
    private final Long accountId;
    private final String maskedIdentifier;
    private final LoginMethod loginMethod;
    private final String loginIp;
    private final String failReason;

    public LoginFailedEvent(Long accountId, String maskedIdentifier, LoginMethod loginMethod,
                            String loginIp, String failReason) {
        this.accountId = accountId;
        this.maskedIdentifier = maskedIdentifier;
        this.loginMethod = loginMethod;
        this.loginIp = loginIp;
        this.failReason = failReason;
    }

    @Override
    public String getAggregateId() {
        return accountId == null ? maskedIdentifier : String.valueOf(accountId);
    }

    @Override
    public String getAggregateType() {
        return "AuthAccount";
    }
}
