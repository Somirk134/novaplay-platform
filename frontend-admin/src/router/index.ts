import { createRouter, createWebHistory, type RouteRecordRaw } from "vue-router";
import { useAuthStore } from "@/stores/auth";

const routes: RouteRecordRaw[] = [
  {
    path: "/login",
    name: "login",
    component: () => import("@/views/LoginView.vue"),
    meta: { public: true }
  },
  {
    path: "/",
    component: () => import("@/layouts/AdminLayout.vue"),
    children: [
      {
        path: "",
        redirect: "/dashboard"
      },
      {
        path: "dashboard",
        name: "dashboard",
        component: () => import("@/views/DashboardView.vue"),
        meta: { title: "工作台", subtitle: "Dashboard" }
      },
      {
        path: "orders",
        name: "orders",
        component: () => import("@/views/orders/OrderManagementView.vue"),
        meta: { title: "订单管理", subtitle: "Order Management" }
      },
      {
        path: "companions",
        name: "companions",
        component: () => import("@/views/companions/CompanionManagementView.vue"),
        meta: { title: "陪玩审核", subtitle: "Companion Review" }
      },
      {
        path: "wallet",
        name: "wallet",
        component: () => import("@/views/wallet/WalletManagementView.vue"),
        meta: { title: "钱包与提现", subtitle: "Wallet & Withdrawal" }
      },
      {
        path: "games",
        name: "games",
        component: () => import("@/views/games/GameManagementView.vue"),
        meta: { title: "游戏内容管理", subtitle: "Game Content Management" }
      },
      {
        path: ":module",
        name: "placeholder",
        component: () => import("@/views/PlaceholderView.vue")
      }
    ]
  }
];

const router = createRouter({
  history: createWebHistory(),
  routes,
  scrollBehavior: () => ({ top: 0 })
});

router.beforeEach((to) => {
  const auth = useAuthStore();
  if (!to.meta.public && !auth.isLoggedIn) {
    return {
      path: "/login",
      query: { redirect: to.fullPath }
    };
  }
  if (to.name === "login" && auth.isLoggedIn) {
    return "/dashboard";
  }
  return true;
});

export default router;
