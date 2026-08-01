package com.novaplay.module.auth.application.dto;

import lombok.Builder;
import lombok.Data;

import java.util.List;

/**
 * RBAC snapshot of the current account: roles, permissions and the
 * visible menu tree.
 */
@Data
@Builder
public class PermissionInfoDTO {

    private Long accountId;
    private List<String> roles;
    private List<String> permissions;
    private List<MenuDTO> menus;
}
