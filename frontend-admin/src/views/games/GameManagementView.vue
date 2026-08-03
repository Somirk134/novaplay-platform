<script setup lang="ts">
import { computed, onMounted, reactive, ref } from "vue";
import {
  createGame, createGameVersion, getGameDetail, listGameCategories, listGameVersions,
  publishGameVersion, runGameLifecycleAction, searchGames, switchGameVersion,
  updateGameCover, updateGameDisplay, updateGameIcon, updateGameSortOrder, updateGameStatus
} from "@/api/games";
import { formatMoneyFen } from "@/utils/format";
import type { GameBrief, GameCategory, GameDetail, GameVersion } from "@/types/game";

const statuses = ["DRAFT", "ENABLED", "DISABLED", "OFFLINE"];
const rows = ref<GameBrief[]>([]);
const detail = ref<GameDetail>();
const versions = ref<GameVersion[]>([]);
const categories = ref<GameCategory[]>([]);
const selectedGameId = ref<number>();
const total = ref(0);
const loading = ref(false);
const detailLoading = ref(false);
const saving = ref(false);
const errorMessage = ref("");
const successMessage = ref("");
const filters = reactive({ gameId: "", gameCode: "", gameName: "", status: "", hot: "", newGame: "", page: 1, size: 20 });
const editForm = reactive({ gameName: "", description: "", hot: false, newGame: false, sortOrder: 0, iconUrl: "", coverUrl: "" });
const createVisible = ref(false);
const createForm = reactive({ gameCode: "", gameName: "" });
const versionVisible = ref(false);
const versionForm = reactive({ versionCode: "", versionName: "" });
const actionVisible = ref(false);
const pendingAction = reactive({
  type: "" as "lifecycle" | "restore" | "publishVersion" | "switchVersion" | "",
  action: "" as "enable" | "disable" | "publish" | "offline" | "",
  versionId: 0,
  title: "",
  message: ""
});

const pageCount = computed(() => Math.max(1, Math.ceil(total.value / filters.size)));
const enabledCount = computed(() => rows.value.filter((row) => row.status === "ENABLED").length);
const draftCount = computed(() => rows.value.filter((row) => row.status === "DRAFT").length);
const categoryMap = computed(() => new Map(categories.value.map((category) => [category.categoryId, category.categoryName])));
const selectedCategoryNames = computed(() => detail.value?.categoryIds.map((id) => categoryMap.value.get(id) || String(id)) || []);
const primaryAction = computed(() => {
  if (!detail.value) return undefined;
  if (detail.value.status === "DRAFT") return { label: "发布游戏", action: "publish" as const };
  if (detail.value.status === "ENABLED") return { label: "下线游戏", action: "offline" as const };
  if (detail.value.status === "DISABLED") return { label: "启用游戏", action: "enable" as const };
  return { label: "恢复上线", action: "restore" as const };
});

function boolFilter(value: string) {
  return value === "" ? undefined : value === "true";
}

async function loadGames(keepSelection = true) {
  loading.value = true;
  errorMessage.value = "";
  try {
    const result = await searchGames({
      gameId: filters.gameId.trim() || undefined,
      gameCode: filters.gameCode.trim() || undefined,
      gameName: filters.gameName.trim() || undefined,
      status: filters.status || undefined,
      hot: boolFilter(filters.hot),
      newGame: boolFilter(filters.newGame),
      page: filters.page - 1,
      size: filters.size
    });
    rows.value = result.items || [];
    total.value = Number(result.total || 0);
    const stillExists = keepSelection && selectedGameId.value
      && rows.value.some((row) => row.gameId === selectedGameId.value);
    if (stillExists) await selectGame(selectedGameId.value!);
    else if (rows.value.length) await selectGame(rows.value[0].gameId);
    else {
      selectedGameId.value = undefined;
      detail.value = undefined;
      versions.value = [];
    }
  } catch (error) {
    errorMessage.value = error instanceof Error ? error.message : "加载游戏列表失败";
  } finally {
    loading.value = false;
  }
}

async function selectGame(gameId: number) {
  selectedGameId.value = gameId;
  detailLoading.value = true;
  try {
    const [game, versionList] = await Promise.all([getGameDetail(gameId), listGameVersions(gameId)]);
    detail.value = game;
    versions.value = versionList || [];
    Object.assign(editForm, {
      gameName: game.gameName,
      description: game.description || "",
      hot: game.hot,
      newGame: game.newGame,
      sortOrder: game.sortOrder,
      iconUrl: game.iconUrl || "",
      coverUrl: game.coverUrl || ""
    });
  } catch (error) {
    errorMessage.value = error instanceof Error ? error.message : "加载游戏详情失败";
  } finally {
    detailLoading.value = false;
  }
}

async function saveDetail() {
  if (!detail.value || !editForm.gameName.trim()) return;
  saving.value = true;
  errorMessage.value = "";
  try {
    await Promise.all([
      updateGameDisplay(detail.value.gameId, {
        gameName: editForm.gameName.trim(), description: editForm.description.trim(),
        hot: editForm.hot, newGame: editForm.newGame
      }),
      updateGameSortOrder(detail.value.gameId, Number(editForm.sortOrder)),
      updateGameIcon(detail.value.gameId, editForm.iconUrl.trim()),
      updateGameCover(detail.value.gameId, editForm.coverUrl.trim())
    ]);
    successMessage.value = "游戏基础信息已保存";
    await loadGames();
  } catch (error) {
    errorMessage.value = error instanceof Error ? error.message : "保存失败";
  } finally {
    saving.value = false;
  }
}

function openLifecycleAction(action: "enable" | "disable" | "publish" | "offline" | "restore") {
  if (!detail.value) return;
  const labels = { enable: "启用游戏", disable: "禁用游戏", publish: "发布游戏", offline: "下线游戏", restore: "恢复上线" };
  pendingAction.type = action === "restore" ? "restore" : "lifecycle";
  pendingAction.action = action === "restore" ? "" : action;
  pendingAction.title = labels[action];
  pendingAction.message = `确认对「${detail.value.gameName}」执行${labels[action]}？`;
  actionVisible.value = true;
}

function openVersionAction(type: "publishVersion" | "switchVersion", version: GameVersion) {
  pendingAction.type = type;
  pendingAction.versionId = version.versionId;
  pendingAction.title = type === "publishVersion" ? "发布版本" : "切换当前版本";
  pendingAction.message = `确认操作版本 ${version.versionCode}（${version.versionName}）？`;
  actionVisible.value = true;
}

async function confirmAction() {
  if (!detail.value) return;
  saving.value = true;
  errorMessage.value = "";
  try {
    if (pendingAction.type === "lifecycle" && pendingAction.action) {
      await runGameLifecycleAction(detail.value.gameId, pendingAction.action);
    }
    if (pendingAction.type === "restore") await updateGameStatus(detail.value.gameId, "ENABLED");
    if (pendingAction.type === "publishVersion") await publishGameVersion(detail.value.gameId, pendingAction.versionId);
    if (pendingAction.type === "switchVersion") await switchGameVersion(detail.value.gameId, pendingAction.versionId);
    actionVisible.value = false;
    successMessage.value = `${pendingAction.title}成功`;
    await loadGames();
  } catch (error) {
    errorMessage.value = error instanceof Error ? error.message : `${pendingAction.title}失败`;
  } finally {
    saving.value = false;
  }
}

async function submitCreateGame() {
  if (!createForm.gameCode.trim() || !createForm.gameName.trim()) return;
  saving.value = true;
  try {
    const created = await createGame({ gameCode: createForm.gameCode.trim(), gameName: createForm.gameName.trim() });
    createVisible.value = false;
    createForm.gameCode = "";
    createForm.gameName = "";
    await loadGames(false);
    await selectGame(created.gameId);
  } catch (error) {
    errorMessage.value = error instanceof Error ? error.message : "创建游戏失败";
  } finally {
    saving.value = false;
  }
}

async function submitCreateVersion() {
  if (!detail.value || !versionForm.versionCode.trim() || !versionForm.versionName.trim()) return;
  saving.value = true;
  try {
    await createGameVersion(detail.value.gameId, {
      versionCode: versionForm.versionCode.trim(), versionName: versionForm.versionName.trim()
    });
    versionVisible.value = false;
    versionForm.versionCode = "";
    versionForm.versionName = "";
    versions.value = await listGameVersions(detail.value.gameId);
  } catch (error) {
    errorMessage.value = error instanceof Error ? error.message : "创建版本失败";
  } finally {
    saving.value = false;
  }
}

function resetFilters() {
  Object.assign(filters, { gameId: "", gameCode: "", gameName: "", status: "", hot: "", newGame: "", page: 1 });
  loadGames(false);
}

function changePage(page: number) {
  filters.page = Math.min(Math.max(page, 1), pageCount.value);
  loadGames(false);
}

function hideBrokenImage(event: Event) {
  (event.target as HTMLImageElement).style.display = "none";
}

onMounted(async () => {
  categories.value = await listGameCategories().catch(() => []);
  await loadGames(false);
});
</script>

<template>
  <div class="workspace">
    <div class="page-heading">
      <div><span class="title-cn">游戏内容管理</span><span class="title-en">Game Content Management</span></div>
      <div class="heading-actions"><button class="btn" @click="loadGames()">刷新</button><button class="btn primary" @click="createVisible = true">＋ 新建游戏</button></div>
    </div>

    <div v-if="errorMessage" class="alert error">{{ errorMessage }}<button @click="errorMessage = ''">×</button></div>
    <div v-if="successMessage" class="alert success">{{ successMessage }}<button @click="successMessage = ''">×</button></div>

    <section class="card filter-card">
      <div class="filters compact game-filters">
        <div class="field"><label>gameId</label><input v-model="filters.gameId" placeholder="请输入 gameId" @keyup.enter="loadGames(false)" /></div>
        <div class="field"><label>gameCode</label><input v-model="filters.gameCode" placeholder="请输入 gameCode" @keyup.enter="loadGames(false)" /></div>
        <div class="field"><label>gameName</label><input v-model="filters.gameName" placeholder="请输入游戏名称" @keyup.enter="loadGames(false)" /></div>
        <div class="field"><label>状态 status</label><select v-model="filters.status"><option value="">全部</option><option v-for="status in statuses" :key="status" :value="status">{{ status }}</option></select></div>
        <div class="field"><label>热门 isHot</label><select v-model="filters.hot"><option value="">全部</option><option value="true">是</option><option value="false">否</option></select></div>
        <div class="field"><label>新游 isNew</label><select v-model="filters.newGame"><option value="">全部</option><option value="true">是</option><option value="false">否</option></select></div>
      </div>
      <div class="filter-actions"><button class="btn primary" @click="filters.page = 1; loadGames(false)">查询</button><button class="btn" @click="resetFilters">重置</button><span class="muted">GET /api/v1/admin/games</span></div>
    </section>

    <section class="card mb-12">
      <div class="toolbar">
        <div class="toolbar-left"><span>共 {{ total }} 个游戏</span><span class="status-tag enabled">ENABLED {{ enabledCount }}</span><span class="status-tag draft">DRAFT {{ draftCount }}</span></div>
        <div v-if="detail && primaryAction" class="toolbar-right"><button class="btn primary" @click="openLifecycleAction(primaryAction.action)">{{ primaryAction.label }}</button><button v-if="detail.status === 'ENABLED'" class="btn danger" @click="openLifecycleAction('disable')">禁用</button></div>
      </div>
      <div class="table-wrap">
        <table class="table game-table">
          <thead><tr><th>gameId</th><th>游戏</th><th>cover</th><th>陪玩数</th><th>均价</th><th>热门</th><th>新游</th><th>排序</th><th>status</th><th>currentVersionId</th></tr></thead>
          <tbody>
            <tr v-if="loading"><td colspan="10">正在加载游戏...</td></tr>
            <tr v-for="row in rows" :key="row.gameId" :class="{ selected: row.gameId === selectedGameId }" @click="selectGame(row.gameId)">
              <td>{{ row.gameId }}</td>
              <td><div class="game-name-cell"><span class="game-art icon"><b>{{ row.gameName.slice(0, 1) }}</b><img v-if="row.iconUrl" :src="row.iconUrl" :alt="row.gameName" @error="hideBrokenImage" /></span><span><strong>{{ row.gameName }}</strong><small>{{ row.gameCode }}</small></span></div></td>
              <td><span class="game-art cover"><b>{{ row.gameCode }}</b><img v-if="row.coverUrl" :src="row.coverUrl" :alt="`${row.gameName}封面`" @error="hideBrokenImage" /></span></td>
              <td>{{ row.companionCount.toLocaleString() }}</td><td>{{ formatMoneyFen(row.avgPrice) }}</td>
              <td><span :class="['boolean-mark', { on: row.hot }]">{{ row.hot ? '是' : '否' }}</span></td><td><span :class="['boolean-mark', { on: row.newGame }]">{{ row.newGame ? '是' : '否' }}</span></td>
              <td>{{ row.sortOrder }}</td><td><span :class="['status-tag', row.status.toLowerCase()]">{{ row.status }}</span></td><td>{{ row.currentVersionId || '-' }}</td>
            </tr>
            <tr v-if="!loading && !rows.length"><td colspan="10">暂无符合条件的游戏</td></tr>
          </tbody>
        </table>
      </div>
      <div class="pager"><span>共 {{ total }} 条</span><button class="page" :disabled="filters.page <= 1" @click="changePage(filters.page - 1)">‹</button><button class="page active">{{ filters.page }}</button><button class="page" :disabled="filters.page >= pageCount" @click="changePage(filters.page + 1)">›</button><select v-model.number="filters.size" @change="changePage(1)"><option :value="10">10 条/页</option><option :value="20">20 条/页</option><option :value="50">50 条/页</option></select><span>第 {{ filters.page }} / {{ pageCount }} 页</span></div>
    </section>

    <section class="card game-detail-card">
      <div class="detail-head"><span>游戏详情：{{ detail?.gameName || '-' }} <small class="muted">{{ detail?.gameCode }}</small></span><span v-if="detail" :class="['status-tag', detail.status.toLowerCase()]">{{ detail.status }}</span></div>
      <div v-if="detailLoading" class="card-body">正在加载游戏详情...</div>
      <div v-else-if="detail" class="game-detail-grid">
        <div class="game-editor">
          <div class="section-title">基础信息</div>
          <div class="game-media-row"><span class="game-art icon large"><b>{{ detail.gameName.slice(0, 1) }}</b><img v-if="detail.iconUrl" :src="detail.iconUrl" :alt="detail.gameName" @error="hideBrokenImage" /></span><span class="game-art cover large"><b>{{ detail.gameCode }}</b><img v-if="detail.coverUrl" :src="detail.coverUrl" :alt="`${detail.gameName}封面`" @error="hideBrokenImage" /></span><div class="chips"><span v-for="name in selectedCategoryNames" :key="name" class="chip">{{ name }}</span></div></div>
          <div class="form-grid game-form">
            <div class="field"><label>gameId</label><input :value="detail.gameId" disabled /></div><div class="field"><label>gameCode</label><input :value="detail.gameCode" disabled /></div>
            <div class="field"><label>游戏名称 gameName</label><input v-model="editForm.gameName" /></div><div class="field"><label>排序 sortOrder</label><input v-model.number="editForm.sortOrder" type="number" min="0" /></div>
            <div class="field span-2"><label>iconUrl</label><input v-model="editForm.iconUrl" /></div><div class="field span-2"><label>coverUrl</label><input v-model="editForm.coverUrl" /></div>
            <div class="field span-2"><label>描述 description</label><textarea v-model="editForm.description" maxlength="200" /></div>
          </div>
          <div class="toggle-row"><label><input v-model="editForm.hot" type="checkbox" /> 热门游戏 isHot</label><label><input v-model="editForm.newGame" type="checkbox" /> 新游 isNew</label><span>陪玩数 {{ detail.companionCount.toLocaleString() }}</span><span>均价 {{ formatMoneyFen(detail.avgPrice) }}</span></div>
          <div class="dialog-actions"><button class="btn" @click="selectGame(detail.gameId)">取消修改</button><button class="btn primary" :disabled="saving" @click="saveDetail">{{ saving ? '保存中...' : '保存基础信息' }}</button></div>
        </div>

        <div class="version-panel">
          <div class="version-head"><div class="section-title">版本历史</div><button class="btn primary" @click="versionVisible = true">＋ 创建版本</button></div>
          <div class="version-list">
            <div v-for="version in versions" :key="version.versionId" :class="['version-item', { current: version.versionId === detail.currentVersionId }]">
              <span class="version-dot"></span><div><strong>{{ version.versionCode }}</strong><div>{{ version.versionName }}</div><small>{{ version.publishedAt || '尚未发布' }}</small></div>
              <div class="version-actions"><span :class="['status-tag', version.status.toLowerCase()]">{{ version.status }}</span><button v-if="version.status === 'DRAFT'" class="link-btn" @click="openVersionAction('publishVersion', version)">发布</button><button v-if="version.status === 'PUBLISHED' && version.versionId !== detail.currentVersionId" class="link-btn" @click="openVersionAction('switchVersion', version)">切换</button><span v-if="version.versionId === detail.currentVersionId" class="current-label">当前</span></div>
            </div>
            <div v-if="!versions.length" class="empty-state">暂无版本</div>
          </div>
        </div>
      </div>
      <div v-else class="card-body muted">请选择一个游戏查看详情</div>
    </section>

    <div v-if="createVisible" class="dialog-mask"><div class="dialog review-dialog"><div class="dialog-title"><span>新建游戏</span><button class="btn ghost" @click="createVisible = false">×</button></div><div class="field"><label>gameCode *</label><input v-model="createForm.gameCode" placeholder="例如 game_1006" /></div><div class="field"><label>gameName *</label><input v-model="createForm.gameName" placeholder="请输入游戏名称" /></div><div class="dialog-actions"><button class="btn" @click="createVisible = false">取消</button><button class="btn primary" :disabled="saving" @click="submitCreateGame">确认创建</button></div></div></div>
    <div v-if="versionVisible" class="dialog-mask"><div class="dialog review-dialog"><div class="dialog-title"><span>创建游戏版本</span><button class="btn ghost" @click="versionVisible = false">×</button></div><p class="muted">{{ detail?.gameName }} · 新版本默认处于 DRAFT</p><div class="field"><label>versionCode *</label><input v-model="versionForm.versionCode" placeholder="例如 v1001_20250610" /></div><div class="field"><label>versionName *</label><input v-model="versionForm.versionName" placeholder="请输入版本名称" /></div><div class="dialog-actions"><button class="btn" @click="versionVisible = false">取消</button><button class="btn primary" :disabled="saving" @click="submitCreateVersion">确认创建</button></div></div></div>
    <div v-if="actionVisible" class="dialog-mask"><div class="dialog review-dialog"><div class="dialog-title"><span>{{ pendingAction.title }}</span><button class="btn ghost" @click="actionVisible = false">×</button></div><p>{{ pendingAction.message }}</p><div class="dialog-actions"><button class="btn" @click="actionVisible = false">取消</button><button class="btn primary" :disabled="saving" @click="confirmAction">确认执行</button></div></div></div>
  </div>
</template>
