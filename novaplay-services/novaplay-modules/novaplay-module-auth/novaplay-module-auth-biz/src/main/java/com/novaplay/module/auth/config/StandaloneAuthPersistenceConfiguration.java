package com.novaplay.module.auth.config;

import com.novaplay.module.auth.domain.enums.ThirdPartyProvider;
import com.novaplay.module.auth.domain.enums.AccountStatus;
import com.novaplay.module.auth.domain.enums.CredentialType;
import com.novaplay.module.auth.domain.enums.RegisterSource;
import com.novaplay.module.auth.domain.model.Account;
import com.novaplay.module.auth.domain.model.Credential;
import com.novaplay.module.auth.domain.model.Device;
import com.novaplay.module.auth.domain.model.LoginLogEntry;
import com.novaplay.module.auth.domain.model.LoginSession;
import com.novaplay.module.auth.domain.model.ThirdPartyBind;
import com.novaplay.module.auth.domain.model.VerificationCode;
import com.novaplay.module.auth.domain.model.vo.EmailAddress;
import com.novaplay.module.auth.domain.model.vo.PhoneNumber;
import com.novaplay.module.auth.domain.repository.AccountRepository;
import com.novaplay.module.auth.domain.repository.DeviceRepository;
import com.novaplay.module.auth.domain.repository.LoginLogRepository;
import com.novaplay.module.auth.domain.repository.LoginSessionRepository;
import com.novaplay.module.auth.domain.repository.ThirdPartyBindRepository;
import com.novaplay.module.auth.domain.repository.VerifyCodeRepository;
import com.novaplay.module.auth.domain.gateway.PasswordHasher;
import com.novaplay.module.auth.domain.model.vo.RawPassword;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * In-memory persistence beans for the standalone profile (no DataSource).
 */
@Configuration
@Profile("standalone")
public class StandaloneAuthPersistenceConfiguration {

    @Bean
    public AccountRepository accountRepository(PasswordHasher passwordHasher) {
        Account seedAdmin = Account.builder()
                .id(1L)
                .email(EmailAddress.of("admin@novaplay.local"))
                .status(AccountStatus.NORMAL)
                .registerSource(RegisterSource.EMAIL)
                .registerIp("127.0.0.1")
                .credentials(List.of(Credential.builder()
                        .id(1L)
                        .accountId(1L)
                        .type(CredentialType.PASSWORD)
                        .passwordHash(passwordHasher.hash(RawPassword.of("Admin123456")))
                        .build()))
                .build();
        Map<Long, Account> accounts = new ConcurrentHashMap<>();
        accounts.put(seedAdmin.getId(), seedAdmin);
        return new AccountRepository() {
            @Override
            public Optional<Account> findById(Long accountId) {
                return Optional.ofNullable(accounts.get(accountId));
            }

            @Override
            public Optional<Account> findByPhone(PhoneNumber phone) {
                return Optional.empty();
            }

            @Override
            public Optional<Account> findByEmail(EmailAddress email) {
                return accounts.values().stream()
                        .filter(account -> email.equals(account.getEmail()))
                        .findFirst();
            }

            @Override
            public Account save(Account account) {
                if (account.getId() == null) {
                    throw new IllegalArgumentException("standalone 账号必须包含 ID");
                }
                accounts.put(account.getId(), account);
                return account;
            }

            @Override
            public void update(Account account) {
                accounts.put(account.getId(), account);
            }
        };
    }

    @Bean
    public LoginSessionRepository loginSessionRepository() {
        return new LoginSessionRepository() {
            @Override
            public void save(LoginSession session) {
            }

            @Override
            public List<LoginSession> findActiveByAccountId(Long accountId) {
                return List.of();
            }

            @Override
            public void deactivateByToken(String tokenValue) {
            }

            @Override
            public void deactivateAllByAccountId(Long accountId) {
            }
        };
    }

    @Bean
    public LoginLogRepository loginLogRepository() {
        return entry -> {
        };
    }

    @Bean
    public DeviceRepository deviceRepository() {
        return new DeviceRepository() {
            @Override
            public Optional<Device> findByAccountIdAndDeviceId(Long accountId, String deviceId) {
                return Optional.empty();
            }

            @Override
            public List<Device> listByAccountId(Long accountId) {
                return List.of();
            }

            @Override
            public void save(Device device) {
            }

            @Override
            public void update(Device device) {
            }
        };
    }

    @Bean
    public VerifyCodeRepository verifyCodeRepository() {
        return new VerifyCodeRepository() {
            @Override
            public VerificationCode save(VerificationCode code) {
                return code;
            }

            @Override
            public void update(VerificationCode code) {
            }
        };
    }

    @Bean
    public ThirdPartyBindRepository thirdPartyBindRepository() {
        return new ThirdPartyBindRepository() {
            @Override
            public Optional<ThirdPartyBind> findByProviderAndOpenId(ThirdPartyProvider provider, String openId) {
                return Optional.empty();
            }

            @Override
            public List<ThirdPartyBind> listByAccountId(Long accountId) {
                return List.of();
            }

            @Override
            public void save(ThirdPartyBind bind) {
            }
        };
    }
}
