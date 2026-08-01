package com.novaplay.common.security;

import java.util.Collections;
import java.util.List;

/**
 * Permission data provider contract for the security framework.
 *
 * <p>Business modules implement this interface to feed roles and
 * permissions into the Sa-Token permission model. The framework falls back
 * to empty lists when no implementation is present.
 */
public interface PermissionService {

    default List<String> getPermissionList(Object loginId, String loginType) {
        return Collections.emptyList();
    }

    default List<String> getRoleList(Object loginId, String loginType) {
        return Collections.emptyList();
    }
}
