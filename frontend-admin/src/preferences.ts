import { appCopyrightPreferences, defineOverridesPreferences } from '@vben/preferences';

import { appConfig } from '#/config/app';
import { permissionConfig } from '#/config/permission';
import { themeConfig } from '#/config/theme';

export const overridesPreferences = defineOverridesPreferences({
  app: {
    accessMode: permissionConfig.accessMode,
    defaultHomePath: appConfig.defaultHomePath,
    dynamicTitle: appConfig.dynamicTitle,
    enableRefreshToken: appConfig.enableRefreshToken,
    locale: appConfig.defaultLocale as 'en-US' | 'zh-CN',
    loginExpiredMode: appConfig.loginExpiredMode,
    name: appConfig.name,
    watermark: appConfig.watermark,
    watermarkContent: appConfig.watermarkContent,
  },
  copyright: appCopyrightPreferences,
  theme: {
    builtinType: themeConfig.builtinType,
    colorDestructive: themeConfig.colorDestructive,
    colorPrimary: themeConfig.colorPrimary,
    colorSuccess: themeConfig.colorSuccess,
    colorWarning: themeConfig.colorWarning,
    radius: themeConfig.radius,
    semiDarkHeader: themeConfig.semiDarkHeader,
    semiDarkSidebar: themeConfig.semiDarkSidebar,
  },
});
