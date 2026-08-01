package com.novaplay.module.auth.domain.event;

import com.novaplay.common.event.AbstractDomainEvent;
import com.novaplay.module.auth.domain.enums.CredentialType;
import lombok.Getter;

/**
 * Published after a password change/reset; consumers may force re-login
 * on other devices or notify the user.
 */
@Getter
public class PasswordChangedEvent extends AbstractDomainEvent {

    /** CHANGE = self-service change, RESET = forgot-password reset. */
    public enum ChangeKind { CHANGE, RESET }

    private final Long accountId;
    private final CredentialType credentialType;
    private final ChangeKind changeKind;

    public PasswordChangedEvent(Long accountId, CredentialType credentialType, ChangeKind changeKind) {
        this.accountId = accountId;
        this.credentialType = credentialType;
        this.changeKind = changeKind;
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
