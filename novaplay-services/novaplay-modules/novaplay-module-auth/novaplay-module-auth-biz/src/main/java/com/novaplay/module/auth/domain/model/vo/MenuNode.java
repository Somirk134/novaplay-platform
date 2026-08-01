package com.novaplay.module.auth.domain.model.vo;

/**
 * RBAC menu node returned by the authorization gateway.
 *
 * <p>The RBAC tables (sys_role / sys_permission / sys_menu...) belong to
 * the system management domain; the identity domain only consumes them
 * through the {@code AuthorizationGateway} port.
 */
public record MenuNode(
        Long id,
        Long parentId,
        String name,
        String path,
        String component,
        String permission,
        Integer sortOrder) {
}
