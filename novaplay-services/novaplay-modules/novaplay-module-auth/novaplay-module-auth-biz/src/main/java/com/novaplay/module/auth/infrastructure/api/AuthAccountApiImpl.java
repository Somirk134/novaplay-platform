package com.novaplay.module.auth.infrastructure.api;

import com.novaplay.module.auth.api.AuthAccountApi;
import com.novaplay.module.auth.api.dto.AuthAccountDTO;
import com.novaplay.module.auth.domain.enums.AccountStatus;
import com.novaplay.module.auth.domain.gateway.SessionGateway;
import com.novaplay.module.auth.domain.model.Account;
import com.novaplay.module.auth.domain.repository.AccountRepository;
import com.novaplay.module.auth.domain.repository.LoginSessionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Optional;

/**
 * In-process implementation of the identity domain published API.
 */
@Service
@RequiredArgsConstructor
public class AuthAccountApiImpl implements AuthAccountApi {

    private final AccountRepository accountRepository;
    private final SessionGateway sessionGateway;
    private final LoginSessionRepository loginSessionRepository;

    @Override
    public Optional<AuthAccountDTO> getAccount(Long accountId) {
        return accountRepository.findById(accountId).map(this::toDto);
    }

    @Override
    public boolean isLoginAllowed(Long accountId) {
        return accountRepository.findById(accountId)
                .map(account -> account.getStatus() == AccountStatus.NORMAL)
                .orElse(false);
    }

    @Override
    public void kickout(Long accountId) {
        sessionGateway.kickoutByAccountId(accountId);
        loginSessionRepository.deactivateAllByAccountId(accountId);
    }

    private AuthAccountDTO toDto(Account account) {
        AuthAccountDTO dto = new AuthAccountDTO();
        dto.setAccountId(account.getId());
        dto.setMaskedPhone(account.getPhone() == null ? null : account.getPhone().masked());
        dto.setMaskedEmail(account.getEmail() == null ? null : account.getEmail().masked());
        dto.setStatus(account.getStatus().name());
        dto.setRegisterSource(account.getRegisterSource() == null ? null : account.getRegisterSource().name());
        dto.setLastLoginAt(account.getLastLoginAt());
        return dto;
    }
}
