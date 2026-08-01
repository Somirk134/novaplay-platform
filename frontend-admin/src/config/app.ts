import type { AppConfig } from '#/types/system';

export const appConfig: AppConfig = {
  name: import.meta.env.VITE_APP_TITLE,
  namespace: import.meta.env.VITE_APP_NAMESPACE,
  defaultHomePath: '/home',
  defaultLocale: 'zh-CN',
  enableRefreshToken: true,
  loginExpiredMode: 'modal',
  dynamicTitle: true,
  watermark: false,
  watermarkContent: '',
  defaultAvatar: '',
};
