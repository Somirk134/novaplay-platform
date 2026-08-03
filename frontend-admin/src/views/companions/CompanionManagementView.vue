<script setup lang="ts">
import { computed, onMounted, reactive, ref } from "vue";
import { ApiError } from "@/api/http";
import {
  auditCompanionApplication,
  getCompanionApplicationDetail,
  searchCompanionApplications
} from "@/api/companions";
import type { CompanionApplyDetail, CompanionApplyListItem } from "@/types/companion";

const statuses = ["PENDING", "APPROVED", "REJECTED", "CANCELLED"];
const filters = reactive({ applyNo: "", userId: "", status: "", page: 1, size: 20 });
const rows = ref<CompanionApplyListItem[]>([]);
const total = ref(0);
const loading = ref(false);
const errorMessage = ref("");
const selectedApplyId = ref<number>();
const detail = ref<CompanionApplyDetail>();
const detailLoading = ref(false);
const auditVisible = ref(false);
const auditLoading = ref(false);
const auditForm = reactive({ approved: true, rejectReason: "" });

const pageCount = computed(() => Math.max(1, Math.ceil(total.value / filters.size)));
const pendingCount = computed(() => rows.value.filter((row) => row.status === "PENDING").length);

function apiErrorText(error: unknown) {
  return error instanceof ApiError ? `${error.message}${error.traceId ? `（traceId: ${error.traceId}）` : ""}` : "请求失败";
}

function statusClass(status?: string) {
  if (status === "APPROVED") return "green";
  if (status === "PENDING") return "orange";
  if (status === "REJECTED") return "red";
  return "gray";
}

function formatFileSize(size?: number) {
  if (!size) return "-";
  if (size >= 1024 * 1024) return `${(size / 1024 / 1024).toFixed(1)} MB`;
  return `${Math.round(size / 1024)} KB`;
}

async function selectApplication(applyId: number) {
  selectedApplyId.value = applyId;
  detailLoading.value = true;
  try {
    detail.value = await getCompanionApplicationDetail(applyId);
  } catch (error) {
    errorMessage.value = apiErrorText(error);
  } finally {
    detailLoading.value = false;
  }
}

async function loadApplications() {
  loading.value = true;
  errorMessage.value = "";
  try {
    const result = await searchCompanionApplications({
      applyNo: filters.applyNo.trim() || undefined,
      userId: filters.userId.trim() || undefined,
      status: filters.status || undefined,
      page: filters.page - 1,
      size: filters.size
    });
    rows.value = result.items || [];
    total.value = result.total || 0;
    if (!rows.value.length) {
      selectedApplyId.value = undefined;
      detail.value = undefined;
    } else if (!selectedApplyId.value || !rows.value.some((row) => row.applyId === selectedApplyId.value)) {
      await selectApplication(rows.value[0].applyId);
    } else {
      await selectApplication(selectedApplyId.value);
    }
  } catch (error) {
    errorMessage.value = apiErrorText(error);
  } finally {
    loading.value = false;
  }
}

function resetFilters() {
  filters.applyNo = "";
  filters.userId = "";
  filters.status = "";
  filters.page = 1;
  loadApplications();
}

function changePage(page: number) {
  filters.page = Math.min(Math.max(page, 1), pageCount.value);
  loadApplications();
}

function openAudit(approved: boolean) {
  auditForm.approved = approved;
  auditForm.rejectReason = "";
  auditVisible.value = true;
}

async function submitAudit() {
  if (!detail.value) return;
  if (!auditForm.approved && !auditForm.rejectReason.trim()) {
    errorMessage.value = "拒绝申请时必须填写原因";
    return;
  }
  auditLoading.value = true;
  try {
    await auditCompanionApplication({
      applyId: detail.value.applyId,
      approved: auditForm.approved,
      rejectReason: auditForm.rejectReason.trim() || undefined,
      auditorId: 1
    });
    auditVisible.value = false;
    await loadApplications();
  } catch (error) {
    errorMessage.value = apiErrorText(error);
  } finally {
    auditLoading.value = false;
  }
}

onMounted(loadApplications);
</script>

<template>
  <div class="workspace">
    <div class="page-heading">
      <div><span class="title-cn">陪玩审核</span><span class="title-en">Companion Review</span></div>
      <div class="heading-actions"><button class="btn" @click="loadApplications">刷新</button></div>
    </div>

    <div class="metric-grid companion-metrics">
      <div class="metric-card"><div class="metric-icon orange">审</div><div><div class="metric-label">当前页待审核</div><div class="metric-value">{{ pendingCount }}</div></div></div>
      <div class="metric-card"><div class="metric-icon green">实名</div><div><div class="metric-label">审核依据</div><div class="metric-value metric-word">申请与材料</div></div></div>
      <div class="metric-card"><div class="metric-icon">API</div><div><div class="metric-label">真实接口</div><div class="metric-value metric-word">applications</div></div></div>
    </div>

    <div class="split-page">
      <section class="order-left">
        <div class="card filter-card">
          <div class="filters companion-filters">
            <div class="field"><label>申请编号 <small>applyNo</small></label><input v-model="filters.applyNo" placeholder="请输入申请编号" @keyup.enter="loadApplications" /></div>
            <div class="field"><label>用户 ID <small>userId</small></label><input v-model="filters.userId" placeholder="请输入用户 ID" @keyup.enter="loadApplications" /></div>
            <div class="field"><label>审核状态 <small>status</small></label><select v-model="filters.status"><option value="">全部</option><option v-for="status in statuses" :key="status" :value="status">{{ status }}</option></select></div>
            <div class="filter-actions"><button class="btn primary" :disabled="loading" @click="loadApplications">{{ loading ? "查询中..." : "搜索" }}</button><button class="btn" @click="resetFilters">重置</button></div>
          </div>
        </div>

        <div v-if="errorMessage" class="error-alert mb-12">{{ errorMessage }}</div>

        <section class="card">
          <div class="hint-bar"><span>GET /api/v1/admin/companions/applications</span><span>共 {{ total }} 条</span></div>
          <div class="table-wrap">
            <table class="table">
              <thead><tr><th>applyId</th><th>applyNo</th><th>userId</th><th>实名认证</th><th>材料</th><th>申请理由</th><th>status</th></tr></thead>
              <tbody>
                <tr v-if="loading"><td colspan="7">正在加载陪玩申请...</td></tr>
                <tr v-else-if="!rows.length"><td colspan="7">暂无符合条件的陪玩申请</td></tr>
                <template v-else>
                  <tr v-for="row in rows" :key="row.applyId" :class="{ selected: row.applyId === selectedApplyId }" @click="selectApplication(row.applyId)">
                    <td>{{ row.applyId }}</td><td>{{ row.applyNo }}</td><td>{{ row.userId }}</td>
                    <td><span class="tag" :class="row.realNameVerified ? 'green' : 'red'">{{ row.realNameVerified ? "已实名" : "未实名" }}</span></td>
                    <td>{{ row.materialCount }} 份</td><td class="ellipsis-cell">{{ row.applyReason }}</td>
                    <td><span class="tag" :class="statusClass(row.status)">{{ row.status }}</span></td>
                  </tr>
                </template>
              </tbody>
            </table>
          </div>
          <div class="pager"><span>共 {{ total }} 条</span><button class="page" :disabled="filters.page <= 1" @click="changePage(filters.page - 1)">‹</button><button class="page active">{{ filters.page }}</button><button class="page" :disabled="filters.page >= pageCount" @click="changePage(filters.page + 1)">›</button><select v-model.number="filters.size" @change="changePage(1)"><option :value="10">10 条/页</option><option :value="20">20 条/页</option><option :value="50">50 条/页</option></select><span>第 {{ filters.page }} / {{ pageCount }} 页</span></div>
        </section>
      </section>

      <aside class="card side-detail">
        <div class="detail-head"><span>申请详情</span><span v-if="detail" class="muted">{{ detail.applyNo }}</span></div>
        <div v-if="detailLoading" class="detail-section">正在加载申请详情...</div>
        <template v-else-if="detail">
          <div class="detail-section">
            <div class="kv-grid two"><div><span class="muted">审核状态</span><div class="kv-value"><span class="tag" :class="statusClass(detail.status)">{{ detail.status }}</span></div></div><div><span class="muted">实名认证</span><div class="kv-value">{{ detail.realNameVerified ? "已通过" : "未通过" }}</div></div></div>
          </div>
          <div class="detail-section"><div class="section-title">基础信息</div><div class="kv-grid two"><div class="kv"><div class="kv-label">applyId</div><div class="kv-value">{{ detail.applyId }}</div></div><div class="kv"><div class="kv-label">userId</div><div class="kv-value">{{ detail.userId }}</div></div><div class="kv"><div class="kv-label">companionId</div><div class="kv-value">{{ detail.companionId || '-' }}</div></div><div class="kv"><div class="kv-label">applyNo</div><div class="kv-value">{{ detail.applyNo }}</div></div></div><div class="reason-box">{{ detail.applyReason }}</div></div>
          <div class="detail-section"><div class="section-title">认证材料（{{ detail.materials?.length || 0 }} 份）</div><div v-if="!detail.materials?.length" class="muted">暂无认证材料</div><div v-else class="review-materials"><div v-for="material in detail.materials" :key="material.materialId" class="material"><div class="material-img material-file"><span>{{ material.materialType }}</span></div><strong>{{ material.fileName || material.materialType }}</strong><div class="muted material-meta">{{ formatFileSize(material.fileSize) }} · {{ material.auditStatus }}</div></div></div></div>
          <div v-if="detail.rejectReason" class="detail-section"><div class="section-title danger-text">拒绝原因</div><div>{{ detail.rejectReason }}</div></div>
          <div v-if="detail.status === 'PENDING'" class="detail-section"><div class="inline-actions review-actions"><button class="btn danger" @click="openAudit(false)">审核拒绝</button><button class="btn primary" @click="openAudit(true)">审核通过</button></div></div>
        </template>
        <div v-else class="detail-section">请选择一条陪玩申请查看详情</div>
      </aside>

      <div v-if="auditVisible" class="dialog floating-dialog review-dialog">
        <div class="dialog-title"><span>{{ auditForm.approved ? "审核通过" : "审核拒绝" }}</span><button class="btn ghost" @click="auditVisible = false">×</button></div>
        <p class="muted">申请编号：{{ detail?.applyNo }}</p>
        <div class="field"><label>{{ auditForm.approved ? "审核意见" : "拒绝原因 *" }}</label><textarea v-model="auditForm.rejectReason" :placeholder="auditForm.approved ? '可填写审核备注' : '请输入明确的拒绝原因'" /></div>
        <div class="dialog-actions"><button class="btn" @click="auditVisible = false">取消</button><button class="btn" :class="auditForm.approved ? 'primary' : 'danger'" :disabled="auditLoading" @click="submitAudit">{{ auditLoading ? "提交中..." : "确认提交" }}</button></div>
      </div>
    </div>
  </div>
</template>
