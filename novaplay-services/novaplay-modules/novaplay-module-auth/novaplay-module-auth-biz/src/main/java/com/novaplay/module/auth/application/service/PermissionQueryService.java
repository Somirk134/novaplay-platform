package com.novaplay.module.auth.application.service;

import com.novaplay.module.auth.application.assembler.AuthAssembler;
import com.novaplay.module.auth.application.dto.PermissionInfoDTO;
import com.novaplay.module.auth.application.query.PermissionQuery;
import com.novaplay.module.auth.domain.gateway.AuthorizationGateway;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * RBAC read model for the current account: roles, permissions and the
 * visible menu tree, all sourced from the authorization gateway.
 */
@Service
@RequiredArgsConstructor
public class PermissionQueryService {

    private final AuthorizationGateway authorizationGateway;

    public PermissionInfoDTO getPermissionInfo(PermissionQuery query) {
        Long accountId = query.accountId();
        return PermissionInfoDTO.builder()
                .accountId(accountId)
                .roles(authorizationGateway.findRoles(accountId))
                .permissions(authorizationGateway.findPermissions(accountId))
                .menus(AuthAssembler.toMenuTree(authorizationGateway.findMenus(accountId)))
                .build();
    }
}
