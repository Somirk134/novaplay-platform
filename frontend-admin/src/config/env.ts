export const envConfig = {
  isDev: import.meta.env.DEV,
  isProd: import.meta.env.PROD,
  apiURL: import.meta.env.VITE_GLOB_API_URL,
  appTitle: import.meta.env.VITE_APP_TITLE,
  appNamespace: import.meta.env.VITE_APP_NAMESPACE,
  appVersion: import.meta.env.VITE_APP_VERSION,
  base: import.meta.env.VITE_BASE,
};
