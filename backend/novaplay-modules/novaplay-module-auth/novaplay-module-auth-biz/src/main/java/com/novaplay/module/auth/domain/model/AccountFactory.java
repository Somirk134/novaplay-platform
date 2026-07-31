package com.novaplay.module.auth.domain.model;

import com.novaplay.module.auth.domain.enums.AccountStatus;
import com.novaplay.module.auth.domain.enums.CredentialType;
import com.novaplay.module.auth.domain.enums.RegisterSource;
import com.novaplay.module.auth.domain.model.vo.EmailAddress;
import com.novaplay.module.auth.domain.model.vo.PhoneNumber;

/**
 * Factory building well-formed Account aggregates.
 *
 * <p>Registration endpoints are reserved for the user-domain phase; the
 * factory is exercised by tests and future registration use cases.
 */
public final class AccountFactory {

    private AccountFactory() {
    }

    public static Account registerByPhone(PhoneNumber phone, String passwordHash, String registerIp) {
        Account account = Account.builder()
                .phone(phone)
                .status(AccountStatus.NORMAL)
                .registerSource(RegisterSource.PHONE)
                .registerIp(registerIp)
                .build();
        account.attachCredential(newPasswordCredential(passwordHash));
        return account;
    }

    public static Account registerByEmail(EmailAddress email, String passwordHash, String registerIp) {
        Account account = Account.builder()
                .email(email)
                .status(AccountStatus.NORMAL)
                .registerSource(RegisterSource.EMAIL)
                .registerIp(registerIp)
                .build();
        account.attachCredential(newPasswordCredential(passwordHash));
        return account;
    }

    private static Credential newPasswordCredential(String passwordHash) {
        return Credential.builder()
                .type(CredentialType.PASSWORD)
                .passwordHash(passwordHash)
                .build();
    }
}
