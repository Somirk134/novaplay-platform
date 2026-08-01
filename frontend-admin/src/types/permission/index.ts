export type PermissionCode = string;

export type RoleCode = string;

export type MenuCode = string;

export interface PermissionConfig {
  accessMode: 'backend' | 'frontend' | 'mixed';
  defaultRoles: RoleCode[];
  forbiddenPath: string;
  loginPath: string;
  notFoundPath: string;
}

export interface PermissionContext {
  codes: PermissionCode[];
  roles: RoleCode[];
}
