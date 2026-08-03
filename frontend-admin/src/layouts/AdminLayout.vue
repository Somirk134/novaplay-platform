<script setup lang="ts">
import { computed } from "vue";
import { useRoute, useRouter } from "vue-router";
import BrandLogo from "@/components/BrandLogo.vue";
import SvgIcon from "@/components/SvgIcon.vue";
import { useAuthStore } from "@/stores/auth";

const route = useRoute();
const router = useRouter();
const auth = useAuthStore();

const menu = [
  ["dashboard", "工作台", "Dashboard", "home"],
  ["orders", "订单管理", "Order Management", "order"],
  ["payments", "支付管理", "Payment Management", "wallet"],
  ["wallet", "钱包与提现", "Wallet & Withdrawal", "wallet"],
  ["companions", "陪玩管理", "Companion Management", "companion"],
  ["studios", "工作室管理", "Studio Management", "studio"],
  ["games", "游戏内容管理", "Game Content Management", "game"],
  ["governance", "评价与举报治理", "Reviews & Reports Governance", "shield"],
  ["social", "社交内容管理", "Social Content Management", "chat"],
  ["marketing", "营销中心", "Marketing Center", "gift"],
  ["operations", "运营配置", "Operations Configuration", "gear"],
  ["search", "搜索运营", "Search Operations", "search"],
  ["settings", "系统设置", "System Settings", "gear"]
];

const activeKey = computed(() => route.path.split("/")[1] || "dashboard");
const title = computed(() => String(route.meta.title || menu.find((item) => item[0] === activeKey.value)?.[1] || "管理端"));
const subtitle = computed(() => String(route.meta.subtitle || menu.find((item) => item[0] === activeKey.value)?.[2] || "Admin"));

async function handleLogout() {
  await auth.logout();
  router.push("/login");
}
</script>

<template>
  <div class="app-shell">
    <aside class="sidebar">
      <BrandLogo />
      <nav class="nav">
        <RouterLink
          v-for="[id, label, , icon] in menu"
          :key="id"
          class="nav-item"
          :class="{ active: activeKey === id }"
          :to="`/${id}`"
        >
          <span class="nav-ico"><SvgIcon :name="icon" /></span>
          <span class="nav-label">{{ label }}</span>
          <span class="nav-chevron">⌄</span>
        </RouterLink>
      </nav>
      <div class="sidebar-foot"><span class="hamburger">☰</span><span>收起菜单</span></div>
    </aside>
    <main class="main-shell">
      <header class="topbar">
        <div class="crumb">
          <span class="hamburger">☰</span>
          <span>{{ title }}</span>
          <span>/</span>
          <span class="crumb-en">{{ subtitle }}</span>
        </div>
        <div class="top-actions">
          <span class="top-icon"><SvgIcon name="search" /></span>
          <span class="top-icon"><SvgIcon name="bell" /><b class="badge">12</b></span>
          <span class="top-icon"><SvgIcon name="mail" /><b class="badge">6</b></span>
          <span class="top-icon">?</span>
          <span class="avatar sm">管</span>
          <span>超级管理员</span>
          <button class="btn ghost" @click="handleLogout">退出</button>
        </div>
      </header>
      <RouterView />
    </main>
  </div>
</template>
