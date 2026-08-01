package com.novaplay.module.auth.infrastructure.persistence.repository;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.novaplay.module.auth.domain.enums.ClientType;
import com.novaplay.module.auth.domain.model.LoginSession;
import com.novaplay.module.auth.domain.repository.LoginSessionRepository;
import com.novaplay.module.auth.infrastructure.persistence.dataobject.AuthLoginSessionDO;
import com.novaplay.module.auth.infrastructure.persistence.mapper.AuthLoginSessionMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import javax.sql.DataSource;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Login session repository backed by auth_login_session.
 */
@Repository
@RequiredArgsConstructor
@ConditionalOnBean(DataSource.class)
public class LoginSessionRepositoryImpl implements LoginSessionRepository {

    private final AuthLoginSessionMapper mapper;

    @Override
    public void save(LoginSession session) {
        AuthLoginSessionDO d = new AuthLoginSessionDO();
        d.setAccountId(session.getAccountId());
        d.setTokenValue(session.getTokenValue());
        d.setDeviceId(session.getDeviceId());
        d.setClientType(session.getClientType() == null ? null : session.getClientType().name());
        d.setLoginIp(session.getLoginIp());
        d.setExpireAt(session.getExpireAt());
        d.setActive(session.isActive());
        mapper.insert(d);
    }

    @Override
    public List<LoginSession> findActiveByAccountId(Long accountId) {
        return mapper.selectList(Wrappers.lambdaQuery(AuthLoginSessionDO.class)
                        .eq(AuthLoginSessionDO::getAccountId, accountId)
                        .eq(AuthLoginSessionDO::getActive, Boolean.TRUE))
                .stream()
                .map(this::toDomain)
                .toList();
    }

    @Override
    public void deactivateByToken(String tokenValue) {
        mapper.update(null, Wrappers.lambdaUpdate(AuthLoginSessionDO.class)
                .set(AuthLoginSessionDO::getActive, Boolean.FALSE)
                .eq(AuthLoginSessionDO::getTokenValue, tokenValue));
    }

    @Override
    public void deactivateAllByAccountId(Long accountId) {
        mapper.update(null, Wrappers.lambdaUpdate(AuthLoginSessionDO.class)
                .set(AuthLoginSessionDO::getActive, Boolean.FALSE)
                .eq(AuthLoginSessionDO::getAccountId, accountId)
                .eq(AuthLoginSessionDO::getActive, Boolean.TRUE));
    }

    private LoginSession toDomain(AuthLoginSessionDO d) {
        return LoginSession.builder()
                .id(d.getId())
                .accountId(d.getAccountId())
                .tokenValue(d.getTokenValue())
                .deviceId(d.getDeviceId())
                .clientType(d.getClientType() == null ? null : ClientType.valueOf(d.getClientType()))
                .loginIp(d.getLoginIp())
                .expireAt(d.getExpireAt())
                .active(Boolean.TRUE.equals(d.getActive()))
                .build();
    }
}
