import type { PermissionConfig } from '#/types/permission';

export const permissionConfig: PermissionConfig = {
  accessMode: 'frontend',
  defaultRoles: ['admin'],
  loginPath: '/auth/login',
  forbiddenPath: '/403',
  notFoundPath: '/404',
};
