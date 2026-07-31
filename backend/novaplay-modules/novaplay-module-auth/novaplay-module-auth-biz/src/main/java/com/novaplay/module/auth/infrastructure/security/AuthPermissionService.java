package com.novaplay.module.auth.infrastructure.security;

import com.novaplay.common.security.PermissionService;
import com.novaplay.module.auth.domain.gateway.AuthorizationGateway;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;

/**
 * Feeds roles / permissions into the Sa-Token permission model
 * (StpInterface) by delegating to the {@link AuthorizationGateway} port.
 * RBAC data itself lives in the system domain (sys_role / sys_menu).
 */
@Component
@RequiredArgsConstructor
public class AuthPermissionService implements PermissionService {

    private final AuthorizationGateway authorizationGateway;

    @Override
    public List<String> getPermissionList(Object loginId, String loginType) {
        Long accountId = parseAccountId(loginId);
        return accountId == null ? Collections.emptyList() : authorizationGateway.findPermissions(accountId);
    }

    @Override
    public List<String> getRoleList(Object loginId, String loginType) {
        Long accountId = parseAccountId(loginId);
        return accountId == null ? Collections.emptyList() : authorizationGateway.findRoles(accountId);
    }

    private Long parseAccountId(Object loginId) {
        if (loginId == null) {
            return null;
        }
        try {
            return Long.valueOf(loginId.toString());
        } catch (NumberFormatException ex) {
            return null;
        }
    }
}
