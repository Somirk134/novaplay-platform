import type { BasicUserInfo } from '@vben/types';

export type UserInfo = BasicUserInfo;

export interface LoginParams {
  password: string;
  rememberMe?: boolean;
  username: string;
}

export interface LoginResult {
  accessToken: string;
  refreshToken?: string;
}

export interface RefreshTokenResult {
  accessToken: string;
}
