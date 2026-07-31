<template>
  <main class="flex min-h-screen items-center justify-center">
    <div class="text-center">
      <h1 class="text-3xl font-bold">{{ appStore.title }}</h1>
      <p class="mt-4 text-slate-600">用户端工程骨架已就绪</p>
    </div>
  </main>
</template>

<script setup lang="ts">
import { useAppStore } from '@/stores/app'

const appStore = useAppStore()
</script>
