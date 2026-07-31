package com.novaplay.module.auth.interfaces.controller;

import com.novaplay.common.exception.BusinessException;
import com.novaplay.common.pojo.Result;
import com.novaplay.framework.security.core.LoginHelper;
import com.novaplay.module.auth.application.dto.PermissionInfoDTO;
import com.novaplay.module.auth.application.query.PermissionQuery;
import com.novaplay.module.auth.application.service.PermissionQueryService;
import com.novaplay.module.auth.domain.enums.AuthErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * RBAC read endpoints: roles, permissions and menu tree of the current
 * account (data sourced from the system domain via the gateway port).
 */
@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class PermissionController {

    private final PermissionQueryService permissionQueryService;

    @GetMapping("/permissions")
    public Result<PermissionInfoDTO> permissions() {
        Long accountId = LoginHelper.getUserId();
        if (accountId == null) {
            throw new BusinessException(AuthErrorCode.TOKEN_INVALID);
        }
        return Result.success(permissionQueryService.getPermissionInfo(new PermissionQuery(accountId)));
    }
}
