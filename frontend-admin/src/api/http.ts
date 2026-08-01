import type { AxiosRequestConfig } from 'axios';

import axios from 'axios';

import { requestConfig } from '#/config';

const pendingRequests = new Map<string, AbortController>();

function getRequestKey(config: AxiosRequestConfig): string {
  const { method = 'get', url = '', params, data } = config;
  return [method, url, JSON.stringify(params), JSON.stringify(data)].join('&');
}

export const http = axios.create({
  baseURL: requestConfig.baseURL,
  timeout: requestConfig.timeout,
  withCredentials: requestConfig.withCredentials,
});

http.interceptors.request.use((config) => {
  if (requestConfig.enableCancelDuplicate) {
    const key = getRequestKey(config);
    const controller = pendingRequests.get(key);
    if (controller) {
      controller.abort();
    }
    const abortController = new AbortController();
    config.signal = abortController.signal;
    pendingRequests.set(key, abortController);
  }

  if (requestConfig.enableRequestLog && import.meta.env.DEV) {
    void config.method;
  }

  return config;
});

http.interceptors.response.use(
  (response) => {
    if (requestConfig.enableCancelDuplicate) {
      const key = getRequestKey(response.config);
      pendingRequests.delete(key);
    }
    return response;
  },
  (error) => {
    if (requestConfig.enableCancelDuplicate && error.config) {
      const key = getRequestKey(error.config);
      pendingRequests.delete(key);
    }
    return Promise.reject(error);
  },
);

export function cancelAllPendingRequests(): void {
  pendingRequests.forEach((controller) => controller.abort());
  pendingRequests.clear();
}
