import type { PermissionCode, RoleCode } from '#/types/permission';

import { useAccess } from '@vben/access';
import { useAccessStore } from '@vben/stores';

export function usePermission() {
  const accessStore = useAccessStore();
  const { hasAccessByCodes, hasAccessByRoles } = useAccess();

  function hasPermission(code: PermissionCode): boolean {
    return hasAccessByCodes([code]);
  }

  function hasRole(role: RoleCode): boolean {
    return hasAccessByRoles([role]);
  }

  function hasAnyPermission(codes: PermissionCode[]): boolean {
    return codes.some((code) => hasPermission(code));
  }

  function hasAllPermissions(codes: PermissionCode[]): boolean {
    return codes.every((code) => hasPermission(code));
  }

  return {
    accessCodes: accessStore.accessCodes,
    hasAllPermissions,
    hasAnyPermission,
    hasPermission,
    hasRole,
  };
}
