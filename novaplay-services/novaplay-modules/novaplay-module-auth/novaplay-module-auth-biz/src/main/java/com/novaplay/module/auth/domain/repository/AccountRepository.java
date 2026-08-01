package com.novaplay.module.auth.domain.repository;

import com.novaplay.module.auth.domain.model.Account;
import com.novaplay.module.auth.domain.model.vo.EmailAddress;
import com.novaplay.module.auth.domain.model.vo.PhoneNumber;

import java.util.Optional;

/**
 * Account aggregate repository. Lookups by phone/email are resolved via
 * the deterministic hash columns; the implementation owns enc/hash.
 */
public interface AccountRepository {

    Optional<Account> findById(Long accountId);

    Optional<Account> findByPhone(PhoneNumber phone);

    Optional<Account> findByEmail(EmailAddress email);

    /**
     * Persist a new aggregate (account + credentials) and return it with
     * generated IDs.
     */
    Account save(Account account);

    /**
     * Flush aggregate state changes (status, login stamp, credentials).
     */
    void update(Account account);
}
