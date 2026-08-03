import { request } from "@/api/http";
import type { LoginPayload, LoginResult } from "@/types/auth";

export function login(payload: LoginPayload) {
  return request<LoginResult>({
    url: "/v1/auth/login",
    method: "POST",
    data: payload
  });
}

export function logout() {
  return request<void>({
    url: "/v1/auth/logout",
    method: "POST"
  });
}
