<script setup lang="ts">
import { computed, reactive, ref } from "vue";
import { useRoute, useRouter } from "vue-router";
import { ApiError } from "@/api/http";
import { useAuthStore } from "@/stores/auth";
import type { LoginMethod } from "@/types/auth";

const route = useRoute();
const router = useRouter();
const auth = useAuthStore();
const loading = ref(false);
const errorMessage = ref("");

const form = reactive({
  loginMethod: "EMAIL_PASSWORD" as LoginMethod,
  identifier: "",
  password: "",
  rememberMe: true,
  manualToken: ""
});

const redirect = computed(() => String(route.query.redirect || "/dashboard"));

async function submitLogin() {
  errorMessage.value = "";
  loading.value = true;
  try {
    await auth.login({
      loginMethod: form.loginMethod,
      identifier: form.identifier.trim(),
      password: form.password,
      rememberMe: form.rememberMe
    });
    router.push(redirect.value);
  } catch (error) {
    errorMessage.value = error instanceof ApiError ? `${error.message}${error.traceId ? `（traceId: ${error.traceId}）` : ""}` : "登录失败";
  } finally {
    loading.value = false;
  }
}

function useManualToken() {
  const token = form.manualToken.trim();
  if (!token) {
    errorMessage.value = "请输入用于联调的 Authorization Token";
    return;
  }
  auth.setTokenManually(token);
  router.push(redirect.value);
}
</script>

<template>
  <main class="login-page">
    <section class="login-panel card">
      <div class="brand login-brand">
        <div class="brand-mark"></div>
        <div>
          <div class="brand-title">NovaPlay</div>
          <div class="brand-subtitle">电竞陪玩开放平台 · 管理端</div>
        </div>
      </div>
      <div class="login-title">管理员登录</div>
      <p class="muted">对接后端 `/api/v1/auth/login`，登录成功后使用返回的 `tokenValue` 写入 `Authorization` Header。</p>
      <div class="form-grid login-form">
        <div class="field">
          <label>登录方式 loginMethod</label>
          <select v-model="form.loginMethod">
            <option value="EMAIL_PASSWORD">EMAIL_PASSWORD</option>
            <option value="PHONE_PASSWORD">PHONE_PASSWORD</option>
            <option value="USERNAME_PASSWORD">USERNAME_PASSWORD</option>
          </select>
        </div>
        <div class="field">
          <label>账号 identifier</label>
          <input v-model="form.identifier" placeholder="请输入邮箱 / 手机 / 用户名" />
        </div>
        <div class="field wide">
          <label>密码 password</label>
          <input v-model="form.password" type="password" placeholder="请输入密码" @keyup.enter="submitLogin" />
        </div>
      </div>
      <label class="remember-line">
        <input v-model="form.rememberMe" type="checkbox" />
        <span>记住登录 rememberMe</span>
      </label>
      <div v-if="errorMessage" class="error-alert">{{ errorMessage }}</div>
      <button class="btn primary login-submit" :disabled="loading" @click="submitLogin">
        {{ loading ? "登录中..." : "登录管理端" }}
      </button>
      <div class="token-box">
        <div class="section-title">接口联调 Token</div>
        <p class="muted">如果后端已有登录态或测试 Token，可直接粘贴进入管理端，不绕过接口层。</p>
        <textarea v-model="form.manualToken" placeholder="粘贴 Authorization Token"></textarea>
        <button class="btn" @click="useManualToken">使用 Token 进入</button>
      </div>
    </section>
  </main>
</template>
