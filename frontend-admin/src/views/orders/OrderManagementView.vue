<script setup lang="ts">
import { computed, onMounted, reactive, ref } from "vue";
import { ApiError } from "@/api/http";
import { closeOrder, getOrderDetail, searchOrders } from "@/api/orders";
import type { OrderDetail, OrderListItem } from "@/types/order";
import { cleanParams, formatDateTime, formatMoneyFen } from "@/utils/format";

const orderStatuses = [
  "CREATED",
  "PENDING_PAYMENT",
  "PAID",
  "PENDING_ACCEPT",
  "ACCEPTED",
  "IN_SERVICE",
  "PENDING_CONFIRM",
  "PENDING_REVIEW",
  "COMPLETED",
  "CANCELLED",
  "REFUNDING",
  "REFUNDED",
  "REJECTED",
  "DISPUTING",
  "CLOSED",
  "EXPIRED"
];

const normalFlow = ["CREATED", "PENDING_PAYMENT", "PAID", "PENDING_ACCEPT", "ACCEPTED", "IN_SERVICE", "PENDING_CONFIRM", "PENDING_REVIEW", "COMPLETED"];
const exceptionFlow = ["CANCELLED", "REFUNDING", "REFUNDED", "REJECTED", "DISPUTING", "CLOSED", "EXPIRED"];

const filters = reactive({
  orderNo: "",
  userId: "",
  companionId: "",
  studioId: "",
  status: "",
  page: 1,
  size: 20
});

const rows = ref<OrderListItem[]>([]);
const total = ref(0);
const loading = ref(false);
const errorMessage = ref("");
const selectedOrderId = ref<number>();
const detail = ref<OrderDetail>();
const detailLoading = ref(false);
const closeVisible = ref(false);
const closeReason = ref("");
const closeLoading = ref(false);

const pageCount = computed(() => Math.max(1, Math.ceil(total.value / filters.size)));
const selectedStatusIndex = computed(() => detail.value ? normalFlow.indexOf(String(detail.value.status)) : -1);

function statusClass(status?: string) {
  const green = ["PAID", "ACCEPTED", "IN_SERVICE", "COMPLETED"];
  const orange = ["CREATED", "PENDING_PAYMENT", "PENDING_ACCEPT", "PENDING_CONFIRM", "PENDING_REVIEW"];
  const red = ["CANCELLED", "REJECTED"];
  const purple = ["REFUNDING", "REFUNDED", "DISPUTING"];
  if (green.includes(String(status))) return "green";
  if (orange.includes(String(status))) return "orange";
  if (red.includes(String(status))) return "red";
  if (purple.includes(String(status))) return "purple";
  return "gray";
}

function apiErrorText(error: unknown) {
  return error instanceof ApiError ? `${error.message}${error.traceId ? `（traceId: ${error.traceId}）` : ""}` : "请求失败";
}

async function loadOrders() {
  loading.value = true;
  errorMessage.value = "";
  try {
    const params = cleanParams({
      orderNo: filters.orderNo.trim(),
      userId: filters.userId.trim(),
      companionId: filters.companionId.trim(),
      studioId: filters.studioId.trim(),
      status: filters.status,
      page: filters.page - 1,
      size: filters.size
    }) as unknown as { page: number; size: number };
    const result = await searchOrders(params);
    rows.value = result.items || [];
    total.value = result.total || 0;
    if (!rows.value.length) {
      selectedOrderId.value = undefined;
      detail.value = undefined;
    } else if (!selectedOrderId.value || !rows.value.some((row) => row.orderId === selectedOrderId.value)) {
      await selectOrder(rows.value[0].orderId);
    }
  } catch (error) {
    errorMessage.value = apiErrorText(error);
  } finally {
    loading.value = false;
  }
}

async function selectOrder(orderId: number) {
  selectedOrderId.value = orderId;
  detailLoading.value = true;
  try {
    detail.value = await getOrderDetail(orderId);
  } catch (error) {
    errorMessage.value = apiErrorText(error);
  } finally {
    detailLoading.value = false;
  }
}

function resetFilters() {
  filters.orderNo = "";
  filters.userId = "";
  filters.companionId = "";
  filters.studioId = "";
  filters.status = "";
  filters.page = 1;
  loadOrders();
}

function changePage(page: number) {
  filters.page = Math.min(Math.max(1, page), pageCount.value);
  loadOrders();
}

function openCloseDialog() {
  closeReason.value = "";
  closeVisible.value = true;
}

async function submitCloseOrder() {
  if (!detail.value || !closeReason.value.trim()) {
    errorMessage.value = "请填写关闭原因";
    return;
  }
  closeLoading.value = true;
  try {
    await closeOrder(detail.value.orderId, closeReason.value.trim());
    closeVisible.value = false;
    await loadOrders();
    await selectOrder(detail.value.orderId);
  } catch (error) {
    errorMessage.value = apiErrorText(error);
  } finally {
    closeLoading.value = false;
  }
}

onMounted(loadOrders);
</script>

<template>
  <div class="workspace">
    <div class="page-heading">
      <div><span class="title-cn">订单管理</span><span class="title-en">Order Management</span></div>
      <div class="heading-actions">
        <button class="btn" @click="loadOrders">刷新</button>
      </div>
    </div>

    <div class="split-page">
      <section class="order-left">
        <div class="card filter-card">
          <div class="filters">
            <div class="field">
              <label>订单号 <small>orderNo</small></label>
              <input v-model="filters.orderNo" placeholder="请输入订单号" @keyup.enter="loadOrders" />
            </div>
            <div class="field">
              <label>用户 ID <small>userId</small></label>
              <input v-model="filters.userId" placeholder="请输入用户 ID" @keyup.enter="loadOrders" />
            </div>
            <div class="field">
              <label>陪玩 ID <small>companionId</small></label>
              <input v-model="filters.companionId" placeholder="请输入陪玩 ID" @keyup.enter="loadOrders" />
            </div>
            <div class="field">
              <label>工作室 ID <small>studioId</small></label>
              <input v-model="filters.studioId" placeholder="请输入工作室 ID" @keyup.enter="loadOrders" />
            </div>
            <div class="field">
              <label>订单状态 <small>status</small></label>
              <select v-model="filters.status">
                <option value="">全部</option>
                <option v-for="status in orderStatuses" :key="status" :value="status">{{ status }}</option>
              </select>
            </div>
            <div class="filter-actions">
              <button class="btn primary" :disabled="loading" @click="loadOrders">{{ loading ? "查询中..." : "搜索" }}</button>
              <button class="btn" @click="resetFilters">重置</button>
            </div>
          </div>
        </div>

        <div v-if="errorMessage" class="error-alert mb-12">{{ errorMessage }}</div>

        <section class="card">
          <div class="hint-bar">
            <span>真实接口：GET /api/v1/admin/orders/search</span>
            <span>当前筛选结果：共 {{ total }} 条</span>
          </div>
          <div class="table-wrap">
            <table class="table">
              <thead>
                <tr>
                  <th>orderId</th>
                  <th>orderNo</th>
                  <th>userId</th>
                  <th>companionId</th>
                  <th>studioId</th>
                  <th>gameName</th>
                  <th>serviceTitle</th>
                  <th>status</th>
                  <th>payAmount</th>
                  <th>createdAt</th>
                </tr>
              </thead>
              <tbody>
                <tr v-if="loading">
                  <td colspan="10">正在加载订单数据...</td>
                </tr>
                <tr v-else-if="!rows.length">
                  <td colspan="10">暂无订单数据，请确认后端服务和筛选条件。</td>
                </tr>
                <tr
                  v-for="row in rows"
                  v-else
                  :key="row.orderId"
                  :class="{ selected: row.orderId === selectedOrderId }"
                  @click="selectOrder(row.orderId)"
                >
                  <td>{{ row.orderId }}</td>
                  <td>{{ row.orderNo }}</td>
                  <td>{{ row.userId }}</td>
                  <td>{{ row.companionId }}</td>
                  <td>{{ row.studioId }}</td>
                  <td>{{ row.gameName }}</td>
                  <td>{{ row.serviceTitle }}</td>
                  <td><span class="tag" :class="statusClass(row.status)">{{ row.status }}</span></td>
                  <td>{{ formatMoneyFen(row.payAmount) }}</td>
                  <td>{{ formatDateTime(row.createdAt) }}</td>
                </tr>
              </tbody>
            </table>
          </div>
          <div class="pager">
            <span>共 {{ total }} 条</span>
            <button class="page" :disabled="filters.page <= 1" @click="changePage(filters.page - 1)">‹</button>
            <button
              v-for="page in Math.min(pageCount, 5)"
              :key="page"
              class="page"
              :class="{ active: filters.page === page }"
              @click="changePage(page)"
            >
              {{ page }}
            </button>
            <span v-if="pageCount > 5">...</span>
            <button class="page" :disabled="filters.page >= pageCount" @click="changePage(filters.page + 1)">›</button>
            <select v-model.number="filters.size" @change="changePage(1)">
              <option :value="10">10 条/页</option>
              <option :value="20">20 条/页</option>
              <option :value="50">50 条/页</option>
            </select>
            <span>第 {{ filters.page }} / {{ pageCount }} 页</span>
          </div>
        </section>
      </section>

      <aside class="card side-detail">
        <div class="detail-head">
          <span>订单详情</span>
          <span v-if="detail" class="muted">{{ detail.orderNo }}</span>
        </div>
        <div v-if="detailLoading" class="detail-section">正在加载详情...</div>
        <template v-else-if="detail">
          <div class="detail-section">
            <div class="kv-grid two">
              <div><span class="muted">订单状态</span> · <span class="tag" :class="statusClass(detail.status)">{{ detail.status }}</span></div>
              <div><span class="muted">订单号</span> {{ detail.orderNo }}</div>
            </div>
          </div>
          <div class="detail-section">
            <div class="section-title">基础信息</div>
            <div class="kv-grid">
              <div class="kv"><div class="kv-label">orderId</div><div class="kv-value">{{ detail.orderId }}</div></div>
              <div class="kv"><div class="kv-label">userId</div><div class="kv-value">{{ detail.userId }}</div></div>
              <div class="kv"><div class="kv-label">companionId</div><div class="kv-value">{{ detail.companionId }}</div></div>
              <div class="kv"><div class="kv-label">studioId</div><div class="kv-value">{{ detail.studioId }}</div></div>
              <div class="kv"><div class="kv-label">gameId</div><div class="kv-value">{{ detail.gameId }}</div></div>
              <div class="kv"><div class="kv-label">serviceId</div><div class="kv-value">{{ detail.serviceId }}</div></div>
              <div class="kv"><div class="kv-label">fulfillType</div><div class="kv-value">{{ detail.fulfillType || "-" }}</div></div>
              <div class="kv"><div class="kv-label">pricingType</div><div class="kv-value">{{ detail.pricingType || "-" }}</div></div>
              <div class="kv"><div class="kv-label">quantity</div><div class="kv-value">{{ detail.quantity }}</div></div>
              <div class="kv"><div class="kv-label">unitPrice</div><div class="kv-value">{{ formatMoneyFen(detail.unitPrice) }}</div></div>
              <div class="kv"><div class="kv-label">totalAmount</div><div class="kv-value">{{ formatMoneyFen(detail.totalAmount) }}</div></div>
              <div class="kv"><div class="kv-label">discountAmount</div><div class="kv-value">{{ formatMoneyFen(detail.discountAmount) }}</div></div>
              <div class="kv"><div class="kv-label">payAmount</div><div class="kv-value">{{ formatMoneyFen(detail.payAmount) }}</div></div>
              <div class="kv"><div class="kv-label">platformFee</div><div class="kv-value">{{ formatMoneyFen(detail.platformFee) }}</div></div>
              <div class="kv"><div class="kv-label">userRemark</div><div class="kv-value">{{ detail.userRemark || "-" }}</div></div>
              <div class="kv"><div class="kv-label">rejectReason</div><div class="kv-value">{{ detail.rejectReason || "-" }}</div></div>
            </div>
          </div>
          <div class="detail-section">
            <div class="section-title">时间信息</div>
            <div class="kv-grid two">
              <div class="kv"><div class="kv-label">createdAt</div><div>{{ formatDateTime(detail.createdAt) }}</div></div>
              <div class="kv"><div class="kv-label">paidAt</div><div>{{ formatDateTime(detail.paidAt) }}</div></div>
              <div class="kv"><div class="kv-label">acceptedAt</div><div>{{ formatDateTime(detail.acceptedAt) }}</div></div>
              <div class="kv"><div class="kv-label">serviceStartAt</div><div>{{ formatDateTime(detail.serviceStartAt) }}</div></div>
              <div class="kv"><div class="kv-label">serviceEndAt</div><div>{{ formatDateTime(detail.serviceEndAt) }}</div></div>
              <div class="kv"><div class="kv-label">completedAt</div><div>{{ formatDateTime(detail.completedAt) }}</div></div>
              <div class="kv"><div class="kv-label">cancelledAt</div><div>{{ formatDateTime(detail.cancelledAt) }}</div></div>
              <div class="kv"><div class="kv-label">expirePayAt</div><div>{{ formatDateTime(detail.expirePayAt) }}</div></div>
              <div class="kv"><div class="kv-label">expireAcceptAt</div><div>{{ formatDateTime(detail.expireAcceptAt) }}</div></div>
            </div>
          </div>
          <div class="detail-section">
            <div class="section-title">订单状态流程</div>
            <div class="status-flow">
              <div v-for="(status, index) in normalFlow" :key="status" class="flow-node" :class="{ done: selectedStatusIndex >= index, current: detail.status === status }">
                <span class="flow-dot">{{ selectedStatusIndex >= index ? "✓" : "" }}</span>
                <span>{{ status }}</span>
              </div>
            </div>
            <div class="exception-row mt-12">
              <span>异常流程</span>
              <span v-for="status in exceptionFlow" :key="status" class="tag" :class="statusClass(status)">{{ status }}</span>
            </div>
          </div>
          <div class="detail-section">
            <div class="section-title">操作记录</div>
            <div class="table-wrap">
              <table class="table">
                <thead><tr><th>createdAt</th><th>fromStatus</th><th>toStatus</th><th>operator</th><th>changeReason</th></tr></thead>
                <tbody>
                  <tr v-if="!detail.statusLogs?.length"><td colspan="5">暂无状态日志</td></tr>
                  <tr v-for="log in detail.statusLogs" :key="log.id">
                    <td>{{ formatDateTime(log.createdAt) }}</td>
                    <td>{{ log.fromStatus || "-" }}</td>
                    <td>{{ log.toStatus }}</td>
                    <td>{{ log.operatorType || "-" }} {{ log.operatorId || "" }}</td>
                    <td>{{ log.changeReason || "-" }}</td>
                  </tr>
                </tbody>
              </table>
            </div>
          </div>
          <div class="detail-section">
            <div class="inline-actions">
              <button class="btn">查看支付单</button>
              <button class="btn">查看用户</button>
              <button class="btn">查看陪玩</button>
              <button class="btn danger" @click="openCloseDialog">关闭订单</button>
            </div>
          </div>
        </template>
        <div v-else class="detail-section">请选择一笔订单查看详情。</div>
      </aside>

      <div v-if="closeVisible" class="dialog floating-dialog">
        <div class="dialog-title"><span>关闭订单</span><button class="btn ghost" @click="closeVisible = false">×</button></div>
        <p class="muted">关闭后订单将终止服务，请确认该操作符合平台规则。</p>
        <div class="field">
          <label>关闭原因 <span class="danger-text">*</span></label>
          <textarea v-model="closeReason" placeholder="请填写关闭原因"></textarea>
        </div>
        <div class="dialog-actions">
          <button class="btn" @click="closeVisible = false">取消</button>
          <button class="btn danger" :disabled="closeLoading" @click="submitCloseOrder">
            {{ closeLoading ? "提交中..." : "确认关闭" }}
          </button>
        </div>
      </div>
    </div>
  </div>
</template>
