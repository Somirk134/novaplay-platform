import type { RequestConfig } from '#/types/api';

export const requestConfig: RequestConfig = {
  baseURL: import.meta.env.VITE_GLOB_API_URL,
  timeout: 30_000,
  withCredentials: true,
  successCode: 0,
  codeField: 'code',
  dataField: 'data',
  messageField: 'message',
  enableRefreshToken: true,
  enableRequestLog: import.meta.env.DEV,
  enableCancelDuplicate: true,
};
