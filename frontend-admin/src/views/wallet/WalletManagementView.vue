<script setup lang="ts">
import { computed, onMounted, reactive, ref } from "vue";
import { ApiError } from "@/api/http";
import { auditWithdrawal, getWithdrawalDetail, searchWithdrawals } from "@/api/wallet";
import type { WithdrawDetail } from "@/types/wallet";
import { formatDateTime, formatMoneyFen } from "@/utils/format";

const withdrawStatuses = ["PENDING", "PROCESSING", "SUCCESS", "FAILED", "CANCELLED"];
const auditStatuses = ["PENDING", "APPROVED", "REJECTED"];
const filters = reactive({ withdrawNo: "", accountId: "", status: "", auditStatus: "", page: 1, size: 20 });
const rows = ref<WithdrawDetail[]>([]);
const total = ref(0);
const loading = ref(false);
const errorMessage = ref("");
const selectedWithdrawId = ref<number>();
const detail = ref<WithdrawDetail>();
const detailLoading = ref(false);
const auditVisible = ref(false);
const auditLoading = ref(false);
const auditForm = reactive<{ auditStatus: "APPROVED" | "REJECTED"; remark: string }>({ auditStatus: "APPROVED", remark: "" });

const pageCount = computed(() => Math.max(1, Math.ceil(total.value / filters.size)));
const pendingCount = computed(() => rows.value.filter((row) => row.auditStatus === "PENDING").length);
const pendingAmount = computed(() => rows.value.filter((row) => row.auditStatus === "PENDING").reduce((sum, row) => sum + row.amount, 0));

function apiErrorText(error: unknown) {
  return error instanceof ApiError ? `${error.message}${error.traceId ? `（traceId: ${error.traceId}）` : ""}` : "请求失败";
}

function statusClass(status?: string) {
  if (["SUCCESS", "APPROVED"].includes(String(status))) return "green";
  if (["PENDING", "PROCESSING"].includes(String(status))) return "orange";
  if (["FAILED", "CANCELLED", "REJECTED"].includes(String(status))) return "red";
  return "gray";
}

async function selectWithdrawal(withdrawId: number) {
  selectedWithdrawId.value = withdrawId;
  detailLoading.value = true;
  try {
    detail.value = await getWithdrawalDetail(withdrawId);
  } catch (error) {
    errorMessage.value = apiErrorText(error);
  } finally {
    detailLoading.value = false;
  }
}

async function loadWithdrawals() {
  loading.value = true;
  errorMessage.value = "";
  try {
    const result = await searchWithdrawals({
      withdrawNo: filters.withdrawNo.trim() || undefined,
      accountId: filters.accountId.trim() || undefined,
      status: filters.status || undefined,
      auditStatus: filters.auditStatus || undefined,
      page: filters.page - 1,
      size: filters.size
    });
    rows.value = result.items || [];
    total.value = result.total || 0;
    if (!rows.value.length) {
      selectedWithdrawId.value = undefined;
      detail.value = undefined;
    } else if (!selectedWithdrawId.value || !rows.value.some((row) => row.withdrawId === selectedWithdrawId.value)) {
      await selectWithdrawal(rows.value[0].withdrawId);
    } else {
      await selectWithdrawal(selectedWithdrawId.value);
    }
  } catch (error) {
    errorMessage.value = apiErrorText(error);
  } finally {
    loading.value = false;
  }
}

function resetFilters() {
  filters.withdrawNo = "";
  filters.accountId = "";
  filters.status = "";
  filters.auditStatus = "";
  filters.page = 1;
  loadWithdrawals();
}

function changePage(page: number) {
  filters.page = Math.min(Math.max(page, 1), pageCount.value);
  loadWithdrawals();
}

function openAudit(status: "APPROVED" | "REJECTED") {
  auditForm.auditStatus = status;
  auditForm.remark = "";
  auditVisible.value = true;
}

async function submitAudit() {
  if (!detail.value) return;
  if (auditForm.auditStatus === "REJECTED" && !auditForm.remark.trim()) {
    errorMessage.value = "拒绝提现时必须填写原因";
    return;
  }
  auditLoading.value = true;
  try {
    await auditWithdrawal(detail.value.withdrawId, { auditStatus: auditForm.auditStatus, remark: auditForm.remark.trim() });
    auditVisible.value = false;
    await loadWithdrawals();
  } catch (error) {
    errorMessage.value = apiErrorText(error);
  } finally {
    auditLoading.value = false;
  }
}

onMounted(loadWithdrawals);
</script>

<template>
  <div class="workspace">
    <div class="page-heading">
      <div><span class="title-cn">钱包与提现</span><span class="title-en">Wallet & Withdrawal</span></div>
      <div class="heading-actions"><button class="btn" @click="loadWithdrawals">刷新</button></div>
    </div>

    <div class="metric-grid wallet-metrics">
      <div class="metric-card"><div class="metric-icon orange">提</div><div><div class="metric-label">当前页待审核</div><div class="metric-value">{{ pendingCount }}</div></div></div>
      <div class="metric-card"><div class="metric-icon red">¥</div><div><div class="metric-label">待审核金额</div><div class="metric-value">{{ formatMoneyFen(pendingAmount) }}</div></div></div>
      <div class="metric-card"><div class="metric-icon green">审</div><div><div class="metric-label">审核结果</div><div class="metric-value metric-word">通过或拒绝</div></div></div>
    </div>

    <div class="split-page">
      <section class="order-left">
        <div class="card filter-card">
          <div class="filters wallet-filters">
            <div class="field"><label>提现单号 <small>withdrawNo</small></label><input v-model="filters.withdrawNo" placeholder="请输入提现单号" @keyup.enter="loadWithdrawals" /></div>
            <div class="field"><label>账户 ID <small>accountId</small></label><input v-model="filters.accountId" placeholder="请输入账户 ID" @keyup.enter="loadWithdrawals" /></div>
            <div class="field"><label>提现状态 <small>status</small></label><select v-model="filters.status"><option value="">全部</option><option v-for="status in withdrawStatuses" :key="status" :value="status">{{ status }}</option></select></div>
            <div class="field"><label>审核状态 <small>auditStatus</small></label><select v-model="filters.auditStatus"><option value="">全部</option><option v-for="status in auditStatuses" :key="status" :value="status">{{ status }}</option></select></div>
            <div class="filter-actions"><button class="btn primary" :disabled="loading" @click="loadWithdrawals">{{ loading ? "查询中..." : "搜索" }}</button><button class="btn" @click="resetFilters">重置</button></div>
          </div>
        </div>

        <div v-if="errorMessage" class="error-alert mb-12">{{ errorMessage }}</div>

        <section class="card">
          <div class="hint-bar"><span>GET /api/v1/admin/wallets/withdraw</span><span>共 {{ total }} 条</span></div>
          <div class="table-wrap">
            <table class="table">
              <thead><tr><th>withdrawId</th><th>withdrawNo</th><th>accountId</th><th>金额</th><th>手续费</th><th>提现状态</th><th>审核状态</th><th>创建时间</th></tr></thead>
              <tbody>
                <tr v-if="loading"><td colspan="8">正在加载提现申请...</td></tr>
                <tr v-else-if="!rows.length"><td colspan="8">暂无符合条件的提现申请</td></tr>
                <template v-else>
                  <tr v-for="row in rows" :key="row.withdrawId" :class="{ selected: row.withdrawId === selectedWithdrawId }" @click="selectWithdrawal(row.withdrawId)">
                    <td>{{ row.withdrawId }}</td><td>{{ row.withdrawNo }}</td><td>{{ row.accountId }}</td><td>{{ formatMoneyFen(row.amount) }}</td><td>{{ formatMoneyFen(row.fee) }}</td>
                    <td><span class="tag" :class="statusClass(row.status)">{{ row.status }}</span></td><td><span class="tag" :class="statusClass(row.auditStatus)">{{ row.auditStatus }}</span></td><td>{{ formatDateTime(row.createdAt) }}</td>
                  </tr>
                </template>
              </tbody>
            </table>
          </div>
          <div class="pager"><span>共 {{ total }} 条</span><button class="page" :disabled="filters.page <= 1" @click="changePage(filters.page - 1)">‹</button><button class="page active">{{ filters.page }}</button><button class="page" :disabled="filters.page >= pageCount" @click="changePage(filters.page + 1)">›</button><select v-model.number="filters.size" @change="changePage(1)"><option :value="10">10 条/页</option><option :value="20">20 条/页</option><option :value="50">50 条/页</option></select><span>第 {{ filters.page }} / {{ pageCount }} 页</span></div>
        </section>
      </section>

      <aside class="card side-detail">
        <div class="detail-head"><span>提现申请详情</span><span v-if="detail" class="muted">{{ detail.withdrawNo }}</span></div>
        <div v-if="detailLoading" class="detail-section">正在加载提现详情...</div>
        <template v-else-if="detail">
          <div class="detail-section"><div class="kv-grid two"><div><span class="muted">提现状态</span><div class="kv-value"><span class="tag" :class="statusClass(detail.status)">{{ detail.status }}</span></div></div><div><span class="muted">审核状态</span><div class="kv-value"><span class="tag" :class="statusClass(detail.auditStatus)">{{ detail.auditStatus }}</span></div></div></div></div>
          <div class="detail-section"><div class="section-title">基础信息</div><div class="kv-grid two"><div class="kv"><div class="kv-label">withdrawId</div><div class="kv-value">{{ detail.withdrawId }}</div></div><div class="kv"><div class="kv-label">accountId</div><div class="kv-value">{{ detail.accountId }}</div></div><div class="kv"><div class="kv-label">bankAccountId</div><div class="kv-value">{{ detail.bankAccountId }}</div></div><div class="kv"><div class="kv-label">withdrawNo</div><div class="kv-value">{{ detail.withdrawNo }}</div></div><div class="kv"><div class="kv-label">amount</div><div class="kv-value">{{ formatMoneyFen(detail.amount) }}</div></div><div class="kv"><div class="kv-label">fee</div><div class="kv-value">{{ formatMoneyFen(detail.fee) }}</div></div></div></div>
          <div class="detail-section"><div class="section-title">时间信息</div><div class="kv"><div class="kv-label">createdAt</div><div class="kv-value">{{ formatDateTime(detail.createdAt) }}</div></div></div>
          <div v-if="detail.auditStatus === 'PENDING'" class="detail-section"><div class="inline-actions review-actions"><button class="btn danger" @click="openAudit('REJECTED')">审核拒绝</button><button class="btn primary" @click="openAudit('APPROVED')">审核通过</button></div></div>
        </template>
        <div v-else class="detail-section">请选择一笔提现申请查看详情</div>
      </aside>

      <div v-if="auditVisible" class="dialog floating-dialog review-dialog">
        <div class="dialog-title"><span>{{ auditForm.auditStatus === 'APPROVED' ? '审核通过' : '审核拒绝' }}</span><button class="btn ghost" @click="auditVisible = false">×</button></div>
        <p class="muted">提现单号：{{ detail?.withdrawNo }}</p>
        <div class="field"><label>{{ auditForm.auditStatus === 'APPROVED' ? '审核备注' : '拒绝原因 *' }}</label><textarea v-model="auditForm.remark" :placeholder="auditForm.auditStatus === 'APPROVED' ? '可填写审核备注' : '请输入拒绝原因'" /></div>
        <div class="dialog-actions"><button class="btn" @click="auditVisible = false">取消</button><button class="btn" :class="auditForm.auditStatus === 'APPROVED' ? 'primary' : 'danger'" :disabled="auditLoading" @click="submitAudit">{{ auditLoading ? "提交中..." : "确认提交" }}</button></div>
      </div>
    </div>
  </div>
</template>
