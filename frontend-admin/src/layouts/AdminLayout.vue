<template>
  <main class="flex min-h-screen items-center justify-center">
    <el-card class="w-96 text-center">
      <h1 class="text-2xl font-bold">{{ appStore.title }}</h1>
      <p class="mt-4 text-gray-500">管理后台工程骨架已就绪</p>
    </el-card>
  </main>
</template>

<script setup lang="ts">
import { useAppStore } from '@/stores/app'

const appStore = useAppStore()
</script>
