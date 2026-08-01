<script lang="ts" setup>
import { Fallback } from '@vben/common-ui';

defineOptions({ name: 'ForbiddenPage' });
</script>

<template>
  <Fallback status="403" />
</template>
