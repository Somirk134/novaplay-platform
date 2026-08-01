<script lang="ts" setup>
import { $t } from '#/locales';

defineOptions({ name: 'HomePage' });
</script>

<template>
  <div class="flex h-full flex-col items-center justify-center p-8">
    <h1 class="text-foreground mb-2 text-3xl font-semibold">
      {{ $t('page.home.title') }}
    </h1>
    <p class="text-muted-foreground text-base">
      {{ $t('page.home.description') }}
    </p>
  </div>
</template>
