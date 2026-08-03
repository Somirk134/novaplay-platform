import axios, { AxiosError, type AxiosRequestConfig } from "axios";
import type { ApiResult } from "@/types/api";

const TOKEN_KEY = "novaplay-admin-token";
const ACCOUNT_KEY = "novaplay-admin-account-id";

export function getStoredToken() {
  return localStorage.getItem(TOKEN_KEY) || "";
}

export function setStoredAuth(token: string, accountId?: number) {
  localStorage.setItem(TOKEN_KEY, token);
  if (accountId != null) {
    localStorage.setItem(ACCOUNT_KEY, String(accountId));
  }
}

export function clearStoredAuth() {
  localStorage.removeItem(TOKEN_KEY);
  localStorage.removeItem(ACCOUNT_KEY);
}

export function getStoredAccountId() {
  const value = localStorage.getItem(ACCOUNT_KEY);
  return value ? Number(value) : undefined;
}

export class ApiError extends Error {
  constructor(
    message: string,
    public readonly code?: number,
    public readonly traceId?: string
  ) {
    super(message);
    this.name = "ApiError";
  }
}

const http = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL || "/api",
  timeout: 15000
});

http.interceptors.request.use((config) => {
  const token = getStoredToken();
  if (token) {
    config.headers.Authorization = token;
  }
  return config;
});

http.interceptors.response.use(
  (response) => {
    const result = response.data as ApiResult<unknown>;
    if (typeof result?.code === "number") {
      if (result.code === 0) {
        return result.data;
      }
      if (result.code === 401) {
        clearStoredAuth();
      }
      throw new ApiError(result.message || "接口请求失败", result.code, result.traceId);
    }
    return response.data;
  },
  (error: AxiosError<ApiResult<unknown>>) => {
    const result = error.response?.data;
    if (result?.code === 401) {
      clearStoredAuth();
    }
    throw new ApiError(result?.message || error.message || "网络请求失败", result?.code, result?.traceId);
  }
);

export function request<T>(config: AxiosRequestConfig) {
  return http.request<unknown, T>(config);
}
