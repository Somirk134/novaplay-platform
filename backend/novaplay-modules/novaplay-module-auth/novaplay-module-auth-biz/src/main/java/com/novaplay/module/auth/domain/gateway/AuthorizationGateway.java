package com.novaplay.module.auth.domain.gateway;

import com.novaplay.module.auth.domain.model.vo.MenuNode;

import java.util.List;

/**
 * RBAC authorization port (anti-corruption layer).
 *
 * <p>Roles / permissions / menus live in the system management domain
 * (sys_role, sys_permission, sys_menu...). The identity domain never
 * touches those tables directly; it only consumes this port.
 */
public interface AuthorizationGateway {

    /**
     * Role codes granted to the account.
     */
    List<String> findRoles(Long accountId);

    /**
     * Permission codes granted to the account (e.g. {@code system:user:list}).
     */
    List<String> findPermissions(Long accountId);

    /**
     * Menu tree nodes visible to the account (flat list, tree built by caller).
     */
    List<MenuNode> findMenus(Long accountId);
}
