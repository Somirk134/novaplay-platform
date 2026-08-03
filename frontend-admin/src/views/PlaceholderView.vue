<script setup lang="ts">
import { computed } from "vue";
import { useRoute } from "vue-router";

const route = useRoute();
const moduleName = computed(() => String(route.params.module || "module"));
</script>

<template>
  <div class="workspace">
    <div class="page-heading">
      <div><span class="title-cn">模块建设中</span><span class="title-en">{{ moduleName }}</span></div>
    </div>
    <section class="card full-height">
      <div class="card-body">
        <div class="risk-box">
          当前阶段只交付“订单管理”真实接口闭环。该模块会按计划在后续阶段接入，避免多个模块同时半成品。
        </div>
      </div>
    </section>
  </div>
</template>
