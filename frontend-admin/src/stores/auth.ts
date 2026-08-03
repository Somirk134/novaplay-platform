import { defineStore } from "pinia";
import { computed, ref } from "vue";
import { clearStoredAuth, getStoredAccountId, getStoredToken, setStoredAuth } from "@/api/http";
import { login as loginApi, logout as logoutApi } from "@/api/auth";
import type { LoginMethod } from "@/types/auth";

export const useAuthStore = defineStore("auth", () => {
  const token = ref(getStoredToken());
  const accountId = ref<number | undefined>(getStoredAccountId());
  const isLoggedIn = computed(() => Boolean(token.value));

  async function login(payload: {
    loginMethod: LoginMethod;
    identifier: string;
    password: string;
    rememberMe: boolean;
  }) {
    const result = await loginApi({
      ...payload,
      clientType: "ADMIN",
      deviceId: "novaplay-admin-web",
      deviceName: "NovaPlay Admin Web",
      deviceType: "BROWSER"
    });
    token.value = result.tokenValue;
    accountId.value = result.accountId;
    setStoredAuth(result.tokenValue, result.accountId);
  }

  function setTokenManually(value: string) {
    token.value = value;
    setStoredAuth(value, accountId.value);
  }

  async function logout() {
    try {
      if (token.value) {
        await logoutApi();
      }
    } finally {
      token.value = "";
      accountId.value = undefined;
      clearStoredAuth();
    }
  }

  return {
    token,
    accountId,
    isLoggedIn,
    login,
    setTokenManually,
    logout
  };
});
