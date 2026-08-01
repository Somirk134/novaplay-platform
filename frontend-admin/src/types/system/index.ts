export interface AppConfig {
  defaultAvatar: string;
  defaultHomePath: string;
  defaultLocale: string;
  dynamicTitle: boolean;
  enableRefreshToken: boolean;
  loginExpiredMode: 'modal' | 'page';
  name: string;
  namespace: string;
  watermark: boolean;
  watermarkContent: string;
}
