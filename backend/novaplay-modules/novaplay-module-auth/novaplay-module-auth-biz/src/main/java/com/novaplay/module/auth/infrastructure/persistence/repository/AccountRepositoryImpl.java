package com.novaplay.module.auth.infrastructure.persistence.repository;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.novaplay.module.auth.domain.enums.AccountStatus;
import com.novaplay.module.auth.domain.enums.CredentialType;
import com.novaplay.module.auth.domain.enums.RegisterSource;
import com.novaplay.module.auth.domain.model.Account;
import com.novaplay.module.auth.domain.model.Credential;
import com.novaplay.module.auth.domain.model.vo.EmailAddress;
import com.novaplay.module.auth.domain.model.vo.PhoneNumber;
import com.novaplay.module.auth.domain.repository.AccountRepository;
import com.novaplay.module.auth.infrastructure.persistence.SensitiveFieldCodec;
import com.novaplay.module.auth.infrastructure.persistence.dataobject.AuthAccountDO;
import com.novaplay.module.auth.infrastructure.persistence.dataobject.AuthCredentialDO;
import com.novaplay.module.auth.infrastructure.persistence.mapper.AuthAccountMapper;
import com.novaplay.module.auth.infrastructure.persistence.mapper.AuthCredentialMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Account aggregate repository backed by auth_account / auth_credential.
 * Owns the enc/hash handling of sensitive identifiers.
 */
@Repository
@RequiredArgsConstructor
@ConditionalOnBean(DataSource.class)
public class AccountRepositoryImpl implements AccountRepository {

    private final AuthAccountMapper accountMapper;
    private final AuthCredentialMapper credentialMapper;
    private final SensitiveFieldCodec codec;

    @Override
    public Optional<Account> findById(Long accountId) {
        return Optional.ofNullable(accountMapper.selectById(accountId)).map(this::toDomain);
    }

    @Override
    public Optional<Account> findByPhone(PhoneNumber phone) {
        AuthAccountDO found = accountMapper.selectOne(Wrappers.lambdaQuery(AuthAccountDO.class)
                .eq(AuthAccountDO::getPhoneHash, codec.hash(phone.value()))
                .last("LIMIT 1"));
        return Optional.ofNullable(found).map(this::toDomain);
    }

    @Override
    public Optional<Account> findByEmail(EmailAddress email) {
        AuthAccountDO found = accountMapper.selectOne(Wrappers.lambdaQuery(AuthAccountDO.class)
                .eq(AuthAccountDO::getEmailHash, codec.hash(email.value()))
                .last("LIMIT 1"));
        return Optional.ofNullable(found).map(this::toDomain);
    }

    @Override
    @Transactional
    public Account save(Account account) {
        AuthAccountDO accountDO = toDataObject(account);
        accountMapper.insert(accountDO);
        for (Credential credential : account.getCredentials()) {
            credentialMapper.insert(toCredentialDataObject(accountDO.getId(), credential));
        }
        return toDomain(accountMapper.selectById(accountDO.getId()));
    }

    @Override
    @Transactional
    public void update(Account account) {
        AuthAccountDO accountDO = toDataObject(account);
        accountDO.setId(account.getId());
        accountMapper.updateById(accountDO);
        for (Credential credential : account.getCredentials()) {
            AuthCredentialDO credentialDO = toCredentialDataObject(account.getId(), credential);
            if (credential.getId() == null) {
                credentialMapper.insert(credentialDO);
            } else {
                credentialDO.setId(credential.getId());
                credentialMapper.updateById(credentialDO);
            }
        }
    }

    private Account toDomain(AuthAccountDO d) {
        List<Credential> credentials = credentialMapper.selectList(
                        Wrappers.lambdaQuery(AuthCredentialDO.class)
                                .eq(AuthCredentialDO::getAccountId, d.getId()))
                .stream()
                .map(this::toCredential)
                .collect(Collectors.toCollection(ArrayList::new));
        return Account.builder()
                .id(d.getId())
                .phone(d.getPhoneEnc() == null ? null : PhoneNumber.of(codec.decrypt(d.getPhoneEnc())))
                .email(d.getEmailEnc() == null ? null : EmailAddress.of(codec.decrypt(d.getEmailEnc())))
                .status(AccountStatus.valueOf(d.getStatus()))
                .registerSource(d.getRegisterSource() == null ? null : RegisterSource.valueOf(d.getRegisterSource()))
                .registerIp(d.getRegisterIp())
                .lastLoginAt(d.getLastLoginAt())
                .lastLoginIp(d.getLastLoginIp())
                .credentials(credentials)
                .build();
    }

    private Credential toCredential(AuthCredentialDO d) {
        return Credential.builder()
                .id(d.getId())
                .accountId(d.getAccountId())
                .type(CredentialType.valueOf(d.getCredentialType()))
                .passwordHash(d.getPasswordHash())
                .salt(d.getSalt())
                .expireAt(d.getExpireAt())
                .build();
    }

    private AuthAccountDO toDataObject(Account account) {
        AuthAccountDO d = new AuthAccountDO();
        if (account.getPhone() != null) {
            d.setPhoneEnc(codec.encrypt(account.getPhone().value()));
            d.setPhoneHash(codec.hash(account.getPhone().value()));
        }
        if (account.getEmail() != null) {
            d.setEmailEnc(codec.encrypt(account.getEmail().value()));
            d.setEmailHash(codec.hash(account.getEmail().value()));
        }
        d.setStatus(account.getStatus().name());
        d.setRegisterSource(account.getRegisterSource() == null ? null : account.getRegisterSource().name());
        d.setRegisterIp(account.getRegisterIp());
        d.setLastLoginAt(account.getLastLoginAt());
        d.setLastLoginIp(account.getLastLoginIp());
        return d;
    }

    private AuthCredentialDO toCredentialDataObject(Long accountId, Credential credential) {
        AuthCredentialDO d = new AuthCredentialDO();
        d.setAccountId(accountId);
        d.setCredentialType(credential.getType().name());
        d.setPasswordHash(credential.getPasswordHash());
        d.setSalt(credential.getSalt());
        d.setExpireAt(credential.getExpireAt());
        return d;
    }
}
