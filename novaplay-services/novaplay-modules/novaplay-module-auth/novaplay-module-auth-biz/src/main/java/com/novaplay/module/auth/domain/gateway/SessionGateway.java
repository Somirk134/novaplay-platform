package com.novaplay.module.auth.domain.gateway;

import com.novaplay.module.auth.domain.enums.ClientType;
import com.novaplay.module.auth.domain.model.vo.DeviceInfo;
import com.novaplay.module.auth.domain.model.vo.IssuedToken;

import java.util.List;
import java.util.Optional;

/**
 * Session lifecycle port wrapping the token framework (Sa-Token).
 *
 * <p>Keeping the application layer off the static {@code StpUtil} API makes
 * every use case unit-testable with plain mocks.
 */
public interface SessionGateway {

    /**
     * Create a login session and issue a token.
     *
     * @param accountId  authenticated account id
     * @param clientType login client (multi-client concurrent login supported)
     * @param deviceInfo device descriptor, may be empty
     * @param rememberMe long-lived session flag
     */
    IssuedToken login(Long accountId, ClientType clientType, DeviceInfo deviceInfo, boolean rememberMe);

    /**
     * Logout the current session (token from the current request context).
     */
    void logout();

    /**
     * Kick out every active session of the account.
     */
    void kickoutByAccountId(Long accountId);

    /**
     * Kick out one session by its token value.
     */
    void kickoutByToken(String tokenValue);

    /**
     * Account id bound to the current request, if logged in.
     */
    Optional<Long> currentAccountId();

    /**
     * Token value carried by the current request, if any.
     */
    Optional<String> currentToken();

    /**
     * Remaining seconds of the current token, -1 for never-expire,
     * -2 when absent.
     */
    long tokenRemainSeconds();

    /**
     * Sliding renewal of the current token to its full timeout.
     */
    void renew();

    /**
     * Whether the current request holds a valid session.
     */
    boolean isLogin();

    /**
     * Active token values of the account (online session listing).
     */
    List<String> tokensOf(Long accountId);
}
