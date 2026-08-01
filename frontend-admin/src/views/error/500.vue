<script lang="ts" setup>
import { Fallback } from '@vben/common-ui';

defineOptions({ name: 'InternalErrorPage' });
</script>

<template>
  <Fallback status="500" />
</template>
