package com.novaplay.module.auth.infrastructure.gateway;

import cn.dev33.satoken.SaManager;
import cn.dev33.satoken.stp.SaLoginModel;
import cn.dev33.satoken.stp.StpUtil;
import com.novaplay.common.context.UserContext;
import com.novaplay.framework.security.core.LoginHelper;
import com.novaplay.module.auth.domain.enums.ClientType;
import com.novaplay.module.auth.domain.gateway.SessionGateway;
import com.novaplay.module.auth.domain.model.vo.DeviceInfo;
import com.novaplay.module.auth.domain.model.vo.IssuedToken;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

/**
 * Sa-Token adapter of the {@link SessionGateway} port. Client type maps
 * to the Sa-Token device dimension so WEB / APP / ADMIN sessions stay
 * independent; remember-me maps to the lasting-cookie flag.
 */
@Component
public class SaTokenSessionGateway implements SessionGateway {

    @Override
    public IssuedToken login(Long accountId, ClientType clientType, DeviceInfo deviceInfo, boolean rememberMe) {
        SaLoginModel model = new SaLoginModel()
                .setDevice(clientType.name())
                .setIsLastingCookie(rememberMe);
        StpUtil.login(accountId, model);

        UserContext context = new UserContext();
        context.setUserId(accountId);
        context.setUserType(clientType.name());
        StpUtil.getSession().set(LoginHelper.SESSION_USER_KEY, context);

        return new IssuedToken(StpUtil.getTokenValue(), StpUtil.getTokenTimeout());
    }

    @Override
    public void logout() {
        if (StpUtil.isLogin()) {
            StpUtil.logout();
        }
    }

    @Override
    public void kickoutByAccountId(Long accountId) {
        StpUtil.kickout(accountId);
    }

    @Override
    public void kickoutByToken(String tokenValue) {
        StpUtil.kickoutByTokenValue(tokenValue);
    }

    @Override
    public Optional<Long> currentAccountId() {
        return StpUtil.isLogin() ? Optional.of(StpUtil.getLoginIdAsLong()) : Optional.empty();
    }

    @Override
    public Optional<String> currentToken() {
        return Optional.ofNullable(StpUtil.getTokenValue());
    }

    @Override
    public long tokenRemainSeconds() {
        return StpUtil.getTokenTimeout();
    }

    @Override
    public void renew() {
        StpUtil.renewTimeout(SaManager.getConfig().getTimeout());
    }

    @Override
    public boolean isLogin() {
        return StpUtil.isLogin();
    }

    @Override
    public List<String> tokensOf(Long accountId) {
        return StpUtil.getTokenValueListByLoginId(accountId);
    }
}
