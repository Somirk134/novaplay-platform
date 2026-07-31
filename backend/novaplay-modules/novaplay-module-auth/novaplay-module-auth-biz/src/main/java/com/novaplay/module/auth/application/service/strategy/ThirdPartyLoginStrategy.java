package com.novaplay.module.auth.application.service.strategy;

import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.auth.application.command.LoginCommand;
import com.novaplay.module.auth.domain.enums.AuthErrorCode;
import com.novaplay.module.auth.domain.enums.LoginMethod;
import com.novaplay.module.auth.domain.gateway.ThirdPartyLoginGateway;
import com.novaplay.module.auth.domain.model.Account;
import com.novaplay.module.auth.domain.model.ThirdPartyBind;
import com.novaplay.module.auth.domain.model.vo.ThirdPartyUser;
import com.novaplay.module.auth.domain.repository.AccountRepository;
import com.novaplay.module.auth.domain.repository.ThirdPartyBindRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Third-party login (WeChat / QQ / GitHub / Google / OpenID / OAuth2).
 *
 * <p>Reserved abstraction: the flow is complete (provider -> profile ->
 * binding -> account) but no gateway adapter is connected in this phase,
 * so it fails with LOGIN_METHOD_NOT_SUPPORTED until an adapter appears.
 */
@Component
@RequiredArgsConstructor
public class ThirdPartyLoginStrategy implements LoginStrategy {

    private final List<ThirdPartyLoginGateway> gateways;
    private final ThirdPartyBindRepository thirdPartyBindRepository;
    private final AccountRepository accountRepository;

    @Override
    public LoginMethod method() {
        return LoginMethod.THIRD_PARTY;
    }

    @Override
    public Account authenticate(LoginCommand command) {
        if (command.provider() == null) {
            throw new BusinessException(AuthErrorCode.LOGIN_METHOD_NOT_SUPPORTED);
        }
        ThirdPartyLoginGateway gateway = gateways.stream()
                .filter(g -> g.supports(command.provider()))
                .findFirst()
                .orElseThrow(() -> new BusinessException(AuthErrorCode.LOGIN_METHOD_NOT_SUPPORTED));
        ThirdPartyUser user = gateway.fetchUser(command.provider(), command.authorizationCode());
        ThirdPartyBind bind = thirdPartyBindRepository
                .findByProviderAndOpenId(user.provider(), user.openId())
                .orElseThrow(() -> new BusinessException(AuthErrorCode.THIRD_PARTY_NOT_BOUND));
        Account account = accountRepository.findById(bind.getAccountId())
                .orElseThrow(() -> new BusinessException(AuthErrorCode.ACCOUNT_NOT_FOUND));
        account.assertLoginAllowed();
        return account;
    }
}
