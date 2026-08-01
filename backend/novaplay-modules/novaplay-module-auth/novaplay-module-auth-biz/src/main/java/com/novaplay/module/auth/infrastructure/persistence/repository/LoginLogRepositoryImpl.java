package com.novaplay.module.auth.infrastructure.persistence.repository;

import com.novaplay.module.auth.domain.model.LoginLogEntry;
import com.novaplay.module.auth.domain.repository.LoginLogRepository;
import com.novaplay.module.auth.infrastructure.persistence.dataobject.AuthLoginLogDO;
import com.novaplay.module.auth.infrastructure.persistence.mapper.AuthLoginLogMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import javax.sql.DataSource;
import org.springframework.stereotype.Repository;

/**
 * Append-only login audit repository backed by auth_login_log.
 */
@Repository
@RequiredArgsConstructor
@ConditionalOnBean(DataSource.class)
public class LoginLogRepositoryImpl implements LoginLogRepository {

    private final AuthLoginLogMapper mapper;

    @Override
    public void append(LoginLogEntry entry) {
        AuthLoginLogDO d = new AuthLoginLogDO();
        d.setAccountId(entry.getAccountId());
        d.setLoginType(entry.getLoginType() == null ? null : entry.getLoginType().name());
        d.setLoginIp(entry.getLoginIp());
        d.setLoginLocation(entry.getLoginLocation());
        d.setDeviceInfo(entry.getDeviceInfo());
        d.setResult(entry.getResult());
        d.setFailReason(entry.getFailReason());
        mapper.insert(d);
    }
}
