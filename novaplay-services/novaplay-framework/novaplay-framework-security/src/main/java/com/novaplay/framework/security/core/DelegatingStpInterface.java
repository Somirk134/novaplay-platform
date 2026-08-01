package com.novaplay.framework.security.core;

import cn.dev33.satoken.stp.StpInterface;
import com.novaplay.common.security.PermissionService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.ObjectProvider;

import java.util.Collections;
import java.util.List;

/**
 * Sa-Token permission model backed by the pluggable
 * {@link PermissionService}; degrades to empty lists when no business
 * implementation is registered yet.
 */
@RequiredArgsConstructor
public class DelegatingStpInterface implements StpInterface {

    private final ObjectProvider<PermissionService> permissionServiceProvider;

    @Override
    public List<String> getPermissionList(Object loginId, String loginType) {
        PermissionService service = permissionServiceProvider.getIfAvailable();
        return service == null ? Collections.emptyList() : service.getPermissionList(loginId, loginType);
    }

    @Override
    public List<String> getRoleList(Object loginId, String loginType) {
        PermissionService service = permissionServiceProvider.getIfAvailable();
        return service == null ? Collections.emptyList() : service.getRoleList(loginId, loginType);
    }
}
