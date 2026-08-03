export type LoginMethod = "PHONE_PASSWORD" | "EMAIL_PASSWORD" | "USERNAME_PASSWORD";

export interface LoginPayload {
  loginMethod: LoginMethod;
  identifier: string;
  password: string;
  clientType: "ADMIN";
  deviceId?: string;
  deviceName?: string;
  deviceType?: string;
  rememberMe: boolean;
}

export interface LoginResult {
  accountId: number;
  tokenValue: string;
  expiresInSeconds: number;
}
