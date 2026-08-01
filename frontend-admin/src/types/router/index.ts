import type { RouteMeta as VbenRouteMeta } from '@vben/types';

export type RouteMeta = VbenRouteMeta;

export interface AppRouteRecord {
  children?: AppRouteRecord[];
  component?: string;
  meta?: RouteMeta;
  name: string;
  path: string;
  redirect?: string;
}
