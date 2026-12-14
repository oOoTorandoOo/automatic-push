<template>
  <pc-layout>
    <view class="edit-page" :class="containerClass">
      <u-navbar
        v-if="isH5"
        left-icon="arrow-left"
        @left-click="goBack"
        :title="form.id ? '编辑复盘' : '新增复盘'"
        :background="{ backgroundColor: '#ffffff' }"
        :border="{ bottom: '1rpx solid #f0f0f0' }"
        class="custom-navbar"
      />
      <view
        v-if="isH5"
        :style="{ height: navbarHeight + 'px', flexShrink: 0 }"
      />

      <view v-if="pageLoading" class="first-loading-wrap">
        <view class="loading-spinner" />
        <text class="first-loading-text">加载中...</text>
      </view>

      <scroll-view
        v-else
        class="content-scroll"
        scroll-y
        :show-scrollbar="false"
      >
        <!-- ====== 基础信息 ====== -->
        <view v-if="getUserId()" class="overview-card">
          <view class="overview-top">
            <view class="instrument-info">
              <view class="title-row">
                <text class="instrument-name">{{
                  form.title || form.instrumentId + " 复盘" || "复盘编辑"
                }}</text>
                <text
                  class="dir-badge"
                  :class="
                    form.direction === 1
                      ? 'long'
                      : form.direction === 2
                      ? 'short'
                      : ''
                  "
                >
                  {{
                    form.direction === 1
                      ? "做多"
                      : form.direction === 2
                      ? "做空"
                      : "--"
                  }}
                </text>
              </view>
              <text class="instrument-sub">
                {{ form.instrumentId || "--" }} · 订单#{{
                  form.orderId || "--"
                }}
              </text>
            </view>
            <view class="overview-score" v-if="form.score != null">
              <text
                class="score-value"
                :style="{ color: getScoreColor(form.score) }"
                >{{ form.score }}</text
              >
              <text class="score-unit">分</text>
            </view>
          </view>

          <view class="meta-grid">
            <view class="meta-cell">
              <text class="meta-label">合约</text>
              <text class="meta-value">{{ form.instrumentId || "--" }}</text>
            </view>
            <view class="meta-cell">
              <text class="meta-label">订单</text>
              <text class="meta-value">#{{ form.orderId || "--" }}</text>
            </view>
            <view class="meta-cell">
              <text class="meta-label">方向</text>
              <text
                class="meta-value"
                :class="
                  form.direction === 1
                    ? 'long'
                    : form.direction === 2
                    ? 'short'
                    : ''
                "
              >
                {{
                  form.direction === 1
                    ? "做多"
                    : form.direction === 2
                    ? "做空"
                    : "--"
                }}
              </text>
            </view>
            <view class="meta-cell">
              <text class="meta-label">进度</text>
              <text class="meta-value accent">{{
                statusOptions.find((i) => i.value === form.reviewStatus)
                  ?.label || "草稿"
              }}</text>
            </view>
          </view>

          <view class="field-block">
            <text class="field-label">标题</text>
            <input
              class="field-input"
              v-model="form.title"
              placeholder="如：豆油追多复盘"
              maxlength="100"
            />
          </view>

          <view class="field-block">
            <text class="field-label">复盘进度</text>
            <view class="seg wrap">
              <text
                v-for="opt in statusOptions"
                :key="opt.value"
                class="seg-item"
                :class="{ active: form.reviewStatus === opt.value }"
                @click="form.reviewStatus = opt.value"
                >{{ opt.label }}</text
              >
            </view>
          </view>
        </view>

        <!-- ====== 开仓 A-G ====== -->
        <view class="section-card">
          <view class="section-header">
            <view class="section-title-wrap">
              <view class="section-dot open" />
              <text class="section-title">开仓 A-G 模型</text>
            </view>
            <text class="section-badge open">OPEN</text>
          </view>

          <view class="hint-box open">
            <text class="hint-text"
              >在 [A条件] 下，[B群体] 因为 [C原因] 犯了错误，表现为盘面的
              [D指标] 达到了极端的 [E数值]。此时，我果断执行 [F操作]，预期是得到
              [G结果]。【每项可多选，也可自定义】</text
            >
          </view>

          <view v-for="dim in openDims" :key="dim.key" class="dim-card">
            <view class="dim-card-header">
              <view class="dim-key-badge">{{ dim.key }}</view>
              <text class="dim-card-label">{{ dim.shortLabel }}</text>
              <text class="dim-card-tip">可多选</text>
            </view>

            <view class="check-grid">
              <view
                v-for="opt in dictMap[dim.key] || []"
                :key="opt.id"
                class="check-item"
                :class="{ checked: isChecked(dim.key, opt.id) }"
                @click="toggleDict(dim.key, opt)"
              >
                <view class="box" />
                <text class="check-text">{{ opt.name }}</text>
              </view>
            </view>

            <view class="custom-row">
              <input
                class="field-input sm"
                v-model="customInput[dim.key]"
                :placeholder="'自定义' + dim.shortLabel"
                maxlength="100"
              />
              <view class="add-btn" @click="addCustom(dim.key)">
                <text>添加</text>
              </view>
            </view>

            <view class="selected-wrap" v-if="selectedMap[dim.key]?.length">
              <view
                class="sel-chip"
                v-for="(s, idx) in selectedMap[dim.key]"
                :key="dim.key + '-' + idx"
              >
                <text class="sel-text">{{ s.content }}</text>
                <text class="x" @click="removeSelected(dim.key, idx)">×</text>
              </view>
            </view>
          </view>

          <view class="field-block top">
            <text class="field-label">开仓备注</text>
            <textarea
              class="field-textarea"
              v-model="form.openRemark"
              maxlength="1000"
              placeholder="补充说明（可选）"
            />
          </view>

          <view class="preview-box" v-if="openPreview">
            <text class="preview-label">模型预览</text>
            <text class="preview-text">{{ openPreview }}</text>
          </view>
        </view>

        <!-- ====== 平仓风控 ====== -->
        <view class="section-card">
          <view class="section-header">
            <view class="section-title-wrap">
              <view class="section-dot close" />
              <text class="section-title">平仓风控 H/L</text>
            </view>
            <text class="section-badge close">CLOSE</text>
          </view>

          <view class="hint-box close">
            <text class="hint-text"
              >如果行情未达预期，在 [H位置] 做 [L止损/止盈] 操作。</text
            >
          </view>

          <view class="dim-card">
            <view class="dim-card-header">
              <view class="dim-key-badge close">H</view>
              <text class="dim-card-label">平仓位置</text>
              <text class="dim-card-tip">可多选</text>
            </view>
            <view class="check-grid">
              <view
                v-for="opt in dictMap.H || []"
                :key="opt.id"
                class="check-item close-tone"
                :class="{ checked: isChecked('H', opt.id) }"
                @click="toggleDict('H', opt)"
              >
                <view class="box" />
                <text class="check-text">{{ opt.name }}</text>
              </view>
            </view>
            <view class="custom-row">
              <input
                class="field-input sm"
                v-model="customInput.H"
                placeholder="自定义平仓位置"
                maxlength="100"
              />
              <view class="add-btn close" @click="addCustom('H')">
                <text>添加</text>
              </view>
            </view>
            <view class="selected-wrap" v-if="selectedMap.H?.length">
              <view
                class="sel-chip close"
                v-for="(s, idx) in selectedMap.H"
                :key="'H-' + idx"
              >
                <text class="sel-text">{{ s.content }}</text>
                <text class="x" @click="removeSelected('H', idx)">×</text>
              </view>
            </view>
          </view>

          <view class="field-block">
            <text class="field-label">L 平仓动作</text>
            <view class="seg wrap">
              <text
                v-for="opt in closeActionOptions"
                :key="opt.value"
                class="seg-item close"
                :class="{ active: form.closeAction === opt.value }"
                @click="form.closeAction = opt.value"
                >{{ opt.label }}</text
              >
            </view>
          </view>

          <view class="price-grid">
            <view class="price-field">
              <text class="field-label">计划价</text>
              <input
                class="field-input"
                type="digit"
                v-model="form.closePlanPrice"
                placeholder="可选"
              />
            </view>
            <view class="price-field">
              <text class="field-label">实际价</text>
              <input
                class="field-input"
                type="digit"
                v-model="form.closeActualPrice"
                placeholder="可选"
              />
            </view>
          </view>

          <view class="field-block top">
            <text class="field-label">平仓备注</text>
            <textarea
              class="field-textarea"
              v-model="form.closeRemark"
              maxlength="1000"
              placeholder="补充说明（可选）"
            />
          </view>

          <view class="preview-box close" v-if="closePreview">
            <text class="preview-label">模型预览</text>
            <text class="preview-text">{{ closePreview }}</text>
          </view>
        </view>

        <!-- ====== 总结心得 ====== -->
        <view class="section-card">
          <view class="section-header">
            <view class="section-title-wrap">
              <view class="section-dot summary" />
              <text class="section-title">总结心得</text>
            </view>
            <text class="section-badge summary">REVIEW</text>
          </view>

          <view class="field-block">
            <text class="field-label">交易结果</text>
            <view class="seg wrap">
              <text
                v-for="opt in resultOptions"
                :key="opt.value"
                class="seg-item"
                :class="{
                  active: form.resultType === opt.value,
                  win: opt.value === 1 && form.resultType === 1,
                  lose: opt.value === 2 && form.resultType === 2,
                }"
                @click="form.resultType = opt.value"
                >{{ opt.label }}</text
              >
            </view>
          </view>

          <view class="price-grid">
            <view class="price-field">
              <text class="field-label">盈亏金额</text>
              <input
                class="field-input"
                type="digit"
                v-model="form.closeProfit"
                placeholder="可从订单回填"
              />
            </view>
            <view class="price-field">
              <text class="field-label">是否按计划</text>
              <view class="seg wrap compact">
                <text
                  v-for="opt in planOptions"
                  :key="opt.value"
                  class="seg-item"
                  :class="{ active: form.isPlanFollowed === opt.value }"
                  @click="form.isPlanFollowed = opt.value"
                  >{{ opt.label }}</text
                >
              </view>
            </view>
          </view>

          <view class="dim-card">
            <view class="dim-card-header">
              <view class="dim-key-badge summary">P</view>
              <text class="dim-card-label">心理状态</text>
              <text class="dim-card-tip">可多选</text>
            </view>
            <view class="check-grid">
              <view
                v-for="opt in dictMap.P || []"
                :key="opt.id"
                class="check-item"
                :class="{ checked: isChecked('P', opt.id) }"
                @click="toggleDict('P', opt)"
              >
                <view class="box" />
                <text class="check-text">{{ opt.name }}</text>
              </view>
            </view>
          </view>

          <view class="dim-card">
            <view class="dim-card-header">
              <view class="dim-key-badge danger">M</view>
              <text class="dim-card-label">错误类型</text>
              <text class="dim-card-tip">可多选</text>
            </view>
            <view class="check-grid">
              <view
                v-for="opt in dictMap.M || []"
                :key="opt.id"
                class="check-item danger-tone"
                :class="{ checked: isChecked('M', opt.id) }"
                @click="toggleDict('M', opt)"
              >
                <view class="box" />
                <text class="check-text">{{ opt.name }}</text>
              </view>
            </view>
          </view>

          <view class="summary-fields">
            <view class="summary-field">
              <view class="summary-field-head">
                <view class="summary-icon psych">心</view>
                <text class="field-label">心理描述</text>
              </view>
              <textarea
                class="field-textarea"
                v-model="form.psychologyState"
                maxlength="500"
                placeholder="可选，未填则使用上方多选拼接"
              />
            </view>

            <view class="summary-field">
              <view class="summary-field-head">
                <view class="summary-icon mistake">错</view>
                <text class="field-label">错误复盘</text>
              </view>
              <textarea
                class="field-textarea"
                v-model="form.mistakes"
                maxlength="2000"
                placeholder="犯了哪些错误"
              />
            </view>

            <view class="summary-field">
              <view class="summary-field-head">
                <view class="summary-icon lesson">训</view>
                <text class="field-label">经验教训</text>
              </view>
              <textarea
                class="field-textarea"
                v-model="form.lessons"
                maxlength="2000"
                placeholder="如何避免再犯"
              />
            </view>

            <view class="summary-field">
              <view class="summary-field-head">
                <view class="summary-icon note">结</view>
                <text class="field-label">综合总结</text>
              </view>
              <textarea
                class="field-textarea"
                v-model="form.summary"
                maxlength="2000"
                placeholder="本单心得"
              />
            </view>
          </view>

          <view class="field-block">
            <text class="field-label">本单评分</text>
            <view class="score-grid">
              <text
                v-for="n in 10"
                :key="n"
                class="score-item"
                :class="{ active: form.score === n }"
                :style="
                  form.score === n
                    ? {
                        color: getScoreColor(n),
                        borderColor: getScoreColor(n),
                        background: scoreBg(n),
                      }
                    : {}
                "
                @click="form.score = n"
                >{{ n }}</text
              >
            </view>
          </view>

          <view class="field-block">
            <text class="field-label">标签</text>
            <input
              class="field-input"
              v-model="form.tags"
              placeholder="多个逗号分隔，如：趋势,情绪单"
              maxlength="200"
            />
            <view class="tag-preview" v-if="tagPreview.length">
              <text
                class="tag-chip"
                v-for="(tag, idx) in tagPreview"
                :key="idx"
                >{{ tag }}</text
              >
            </view>
          </view>
        </view>

        <view class="bottom-space" />
      </scroll-view>

      <view class="footer-bar">
        <view class="btn ghost" @click="goBack">取消</view>
        <view
          class="btn primary"
          :class="{ disabled: saving }"
          @click="handleSave"
        >
          {{ saving ? "保存中..." : "保存复盘" }}
        </view>
      </view>
    </view>
  </pc-layout>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted, nextTick } from "vue";
import {
  getReviewById,
  getReviewByOrderId,
  getReviewDictList,
  createReview,
  updateReview,
} from "@/api/review";
import { useLayout } from "@/composables/useLayout";
import PCLayout from "@/components/pc-layout/pc-layout.vue";
import { getPlatform } from "@/utils/platform";
import { getUserId } from "@/utils/auth";

const { containerClass } = useLayout();
const isH5 = ref(false);
const navbarHeight = ref(0);
const pageLoading = ref(true);
const saving = ref(false);

const openDims = [
  { key: "A", label: "A 条件", shortLabel: "条件" },
  { key: "B", label: "B 群体", shortLabel: "群体" },
  { key: "C", label: "C 原因", shortLabel: "原因" },
  { key: "D", label: "D 指标", shortLabel: "指标" },
  { key: "E", label: "E 数值", shortLabel: "数值" },
  { key: "F", label: "F 操作", shortLabel: "操作" },
  { key: "G", label: "G 预期", shortLabel: "预期" },
];
const statusOptions = [
  { value: 0, label: "草稿" },
  { value: 1, label: "开仓" },
  { value: 2, label: "平仓" },
  { value: 3, label: "完成" },
];
const closeActionOptions = [
  { value: 0, label: "未设置" },
  { value: 1, label: "止损" },
  { value: 2, label: "止盈" },
  { value: 3, label: "主动平仓" },
  { value: 4, label: "移动止损" },
  { value: 5, label: "到期/强平" },
  { value: 9, label: "其他" },
];
const resultOptions = [
  { value: 0, label: "未结算" },
  { value: 1, label: "盈利" },
  { value: 2, label: "亏损" },
  { value: 3, label: "持平" },
];
const planOptions = [
  { value: 0, label: "否" },
  { value: 1, label: "是" },
  { value: 2, label: "部分" },
];

const dictMap = ref<Record<string, any[]>>({});
const selectedMap = reactive<Record<string, any[]>>({
  A: [],
  B: [],
  C: [],
  D: [],
  E: [],
  F: [],
  G: [],
  H: [],
  P: [],
  M: [],
});
const customInput = reactive<Record<string, string>>({
  A: "",
  B: "",
  C: "",
  D: "",
  E: "",
  F: "",
  G: "",
  H: "",
  P: "",
  M: "",
});

const form = reactive<any>({
  id: null,
  orderId: null,
  instrumentId: "",
  direction: null,
  title: "",
  reviewStatus: 1,
  openRemark: "",
  openModelText: "",
  closeRemark: "",
  closeModelText: "",
  closeAction: 0,
  closePlanPrice: "",
  closeActualPrice: "",
  closePositionDesc: "",
  resultType: 0,
  closeProfit: "",
  isPlanFollowed: 0,
  psychologyState: "",
  mistakes: "",
  lessons: "",
  summary: "",
  score: null,
  tags: "",
  sourceType: 1,
});

const tagPreview = computed(() => {
  const raw = form.tags;
  if (!raw) return [];
  return String(raw)
    .split(/[,，、\s]+/)
    .map((t) => t.trim())
    .filter(Boolean);
});

function getScoreColor(score: any) {
  if (score == null || score === "") return "#adb5bd";
  const n = Number(score);
  if (Number.isNaN(n)) return "#adb5bd";
  if (n >= 8) return "#19be6b";
  if (n >= 6) return "#ff9900";
  return "#ed4014";
}
function scoreBg(score: number) {
  const c = getScoreColor(score);
  if (c === "#19be6b") return "rgba(25, 190, 107, 0.12)";
  if (c === "#ff9900") return "rgba(255, 153, 0, 0.12)";
  if (c === "#ed4014") return "rgba(237, 64, 20, 0.12)";
  return "rgba(245, 178, 27, 0.12)";
}

function stageOf(dim: string) {
  if (dim === "H" || dim === "L") return 2;
  if (dim === "P" || dim === "M") return 3;
  return 1;
}
function isChecked(dim: string, dictId: number) {
  return (selectedMap[dim] || []).some((i) => i.dictId === dictId);
}
function toggleDict(dim: string, opt: any) {
  const list = selectedMap[dim] || (selectedMap[dim] = []);
  const idx = list.findIndex((i) => i.dictId === opt.id);
  if (idx >= 0) list.splice(idx, 1);
  else {
    list.push({
      dimension: dim,
      stage: stageOf(dim),
      dictId: opt.id,
      dictCode: opt.code || "",
      content: opt.name,
      sortNo: list.length,
    });
  }
}
function addCustom(dim: string) {
  const text = (customInput[dim] || "").trim();
  if (!text) {
    uni.showToast({ title: "请输入自定义内容", icon: "none" });
    return;
  }
  const list = selectedMap[dim] || (selectedMap[dim] = []);
  if (list.some((i) => i.dictId === 0 && i.content === text)) {
    uni.showToast({ title: "已添加", icon: "none" });
    return;
  }
  list.push({
    dimension: dim,
    stage: stageOf(dim),
    dictId: 0,
    dictCode: "",
    content: text,
    sortNo: list.length,
  });
  customInput[dim] = "";
}
function removeSelected(dim: string, idx: number) {
  selectedMap[dim]?.splice(idx, 1);
}
function joinSel(dim: string) {
  return (selectedMap[dim] || [])
    .map((i) => i.content)
    .filter(Boolean)
    .join("、");
}
function closeActionLabel(v: number) {
  return closeActionOptions.find((i) => i.value === v)?.label || "";
}
const openPreview = computed(() => {
  const a = joinSel("A"),
    b = joinSel("B"),
    c = joinSel("C"),
    d = joinSel("D");
  const e = joinSel("E"),
    f = joinSel("F"),
    g = joinSel("G");
  if (![a, b, c, d, e, f, g].some(Boolean)) return "";
  return `在【${a || "-"}】下，【${b || "-"}】因为【${
    c || "-"
  }】犯了错误，表现为盘面的【${d || "-"}】达到了极端的【${
    e || "-"
  }】。此时，我应该果断执行【${f || "-"}】，我的预期是得到【${g || "-"}】。`;
});
const closePreview = computed(() => {
  const h = joinSel("H");
  const l = closeActionLabel(form.closeAction);
  if (!h && (!l || form.closeAction === 0)) return "";
  return `如果行情未达到预期，在【${h || "-"}】做【${l || "-"}】操作。`;
});

function buildItems() {
  const dims = ["A", "B", "C", "D", "E", "F", "G", "H", "P", "M"];
  const items: any[] = [];
  dims.forEach((dim) => {
    (selectedMap[dim] || []).forEach((it, idx) => {
      items.push({
        dimension: dim,
        stage: stageOf(dim),
        dictId: it.dictId ?? 0,
        dictCode: it.dictCode || "",
        content: it.content,
        extraValue: it.extraValue || "",
        sortNo: idx,
      });
    });
  });
  return items;
}

function applyItems(items: any[] = []) {
  Object.keys(selectedMap).forEach((k) => (selectedMap[k] = []));
  items.forEach((it) => {
    const dim = String(it.dimension || "").toUpperCase();
    if (!selectedMap[dim]) return;
    // L 只走主表 closeAction，明细忽略 L
    if (dim === "L") return;
    selectedMap[dim].push({
      dimension: dim,
      stage: it.stage ?? stageOf(dim),
      dictId: it.dictId ?? 0,
      dictCode: it.dictCode || "",
      content: it.content || "",
      extraValue: it.extraValue || "",
      sortNo: it.sortNo || 0,
    });
  });
}

function fillForm(data: any) {
  if (!data) return;
  Object.assign(form, {
    id: data.id ?? null,
    orderId: data.orderId ?? form.orderId,
    instrumentId: data.instrumentId || form.instrumentId || "",
    direction: data.direction ?? form.direction,
    title: data.title || "",
    reviewStatus: data.reviewStatus ?? 1,
    openRemark: data.openRemark || "",
    openModelText: data.openModelText || "",
    closeRemark: data.closeRemark || "",
    closeModelText: data.closeModelText || "",
    closeAction: data.closeAction ?? 0,
    closePlanPrice: data.closePlanPrice ?? "",
    closeActualPrice: data.closeActualPrice ?? "",
    closePositionDesc: data.closePositionDesc || "",
    resultType: data.resultType ?? 0,
    closeProfit: data.closeProfit ?? "",
    isPlanFollowed: data.isPlanFollowed ?? 0,
    psychologyState: data.psychologyState || "",
    mistakes: data.mistakes || "",
    lessons: data.lessons || "",
    summary: data.summary || "",
    score: data.score ?? null,
    tags: data.tags || "",
    sourceType: data.sourceType ?? 1,
  });
  applyItems(data.items || []);
}

async function loadDict() {
  const res: any = await getReviewDictList();
  const data = res?.data || res || {};
  dictMap.value = data;
}

async function loadDetail(id?: string | number, orderId?: string | number) {
  if (id) {
    const res: any = await getReviewById(id);
    fillForm(res?.data || res);
    return;
  }
  if (orderId) {
    const res: any = await getReviewByOrderId(orderId);
    const data = res?.data;
    if (data) fillForm(data);
    else form.orderId = Number(orderId);
  }
}

function goBack() {
  uni.navigateBack({
    fail: () => uni.redirectTo({ url: "/pages/order/review" }),
  });
}

async function handleSave() {
  if (!getUserId()) {
    uni.showModal({
      title: "提示",
      content: "请先登录后再保存",
      showCancel: true,
      cancelText: "取消",
      confirmText: "去登录",
      success: (res) => {
        if (res.confirm) {
          uni.navigateTo({ url: "/packages/pages/login/login" });
        }
      },
    });
    return;
  }

  if (saving.value) return;
  if (!form.orderId) {
    uni.showToast({ title: "缺少订单ID", icon: "none" });
    return;
  }
  const confirmed = await new Promise<boolean>((resolve) => {
    uni.showModal({
      title: "确认保存",
      content: "确定保存该复盘记录吗？",
      success: (r) => resolve(!!r.confirm),
      fail: () => resolve(false),
    });
  });
  if (!confirmed) return;

  saving.value = true;
  try {
    const payload: any = {
      ...form,
      openModelText: openPreview.value || form.openModelText || "",
      closeModelText: closePreview.value || form.closeModelText || "",
      closePositionDesc: joinSel("H"),
      closePlanPrice:
        form.closePlanPrice === "" ? null : Number(form.closePlanPrice),
      closeActualPrice:
        form.closeActualPrice === "" ? null : Number(form.closeActualPrice),
      closeProfit: form.closeProfit === "" ? null : Number(form.closeProfit),
      items: buildItems(),
    };
    // 心理状态若未手填，用多选拼接
    if (!payload.psychologyState) payload.psychologyState = joinSel("P");
    if (!payload.mistakes) payload.mistakes = joinSel("M");

    let res: any;
    if (form.id) res = await updateReview(payload);
    else res = await createReview(payload);

    if (res?.code === 0 || res?.data || res === true) {
      uni.showToast({ title: "保存成功", icon: "success" });
      const id = res?.data?.id || form.id;
      setTimeout(() => {
        if (id) uni.redirectTo({ url: `/pages/order/review-detail?id=${id}` });
        else uni.redirectTo({ url: "/pages/order/review" });
      }, 400);
    } else {
      uni.showToast({ title: res?.msg || "保存失败", icon: "none" });
    }
  } catch (e: any) {
    console.error(e);
    uni.showToast({
      title: typeof e === "string" ? e : "保存失败",
      icon: "none",
    });
  } finally {
    saving.value = false;
  }
}

onMounted(async () => {
  isH5.value = getPlatform() === "h5";
  const sys = uni.getSystemInfoSync();
  navbarHeight.value = isH5.value ? (sys.statusBarHeight || 0) + 44 : 0;

  const pages = getCurrentPages();
  const cur: any = pages[pages.length - 1];
  const options = cur?.options || cur?.$page?.options || {};
  const id = options.id;
  const orderId = options.orderId;
  if (options.instrumentId)
    form.instrumentId = decodeURIComponent(options.instrumentId);
  if (options.direction) form.direction = Number(options.direction);
  if (orderId) form.orderId = Number(orderId);

  try {
    await loadDict();
    await loadDetail(id, orderId);
  } catch (e) {
    console.error("复盘加载失败", e);
    // uni.showToast({ title: "初始化失败", icon: "none" });
  } finally {
    pageLoading.value = false;
    await nextTick();
  }
});
</script>

<style lang="scss" scoped>
.custom-navbar {
  :deep([class*="icon"]) {
    font-size: 20px !important;
  }
}

.edit-page {
  min-height: 100vh;
  background: #f7f8fa;
  padding-bottom: 140rpx;
}

.content-scroll {
  height: calc(100vh - 140rpx);
}

/* ====== 顶部概览 ====== */
.overview-card,
.section-card {
  margin: 20rpx 24rpx 0;
  background: #ffffff;
  border-radius: 20rpx;
  padding: 28rpx;
  box-shadow: 0 4rpx 20rpx rgba(0, 0, 0, 0.06);
}

.overview-card {
  margin-top: 24rpx;
}

.overview-top {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 16rpx;
  margin-bottom: 18rpx;
}

.instrument-info {
  flex: 1;
  min-width: 0;
}

.title-row {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 12rpx;
  margin-bottom: 8rpx;
}

.instrument-name {
  font-size: 32rpx;
  font-weight: 700;
  color: #1a1a2e;
  line-height: 1.3;
}

.instrument-sub {
  display: block;
  font-size: 22rpx;
  color: #adb5bd;
}

.dir-badge {
  font-size: 20rpx;
  padding: 4rpx 14rpx;
  border-radius: 20rpx;
  font-weight: 600;

  &.long {
    background: rgba(220, 53, 69, 0.1);
    color: #dc3545;
  }

  &.short {
    background: rgba(40, 167, 69, 0.1);
    color: #28a745;
  }
}

.overview-score {
  display: flex;
  align-items: baseline;
  gap: 4rpx;
  flex-shrink: 0;

  .score-value {
    font-size: 48rpx;
    font-weight: 700;
    line-height: 1;
  }

  .score-unit {
    font-size: 22rpx;
    color: #adb5bd;
  }
}

.meta-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 12rpx;
  margin-bottom: 18rpx;
}

.meta-cell {
  background: #f9fafb;
  border-radius: 12rpx;
  padding: 16rpx 18rpx;

  .meta-label {
    display: block;
    font-size: 20rpx;
    color: #adb5bd;
    margin-bottom: 6rpx;
  }

  .meta-value {
    font-size: 26rpx;
    font-weight: 600;
    color: #343a40;

    &.long {
      color: #dc3545;
    }

    &.short {
      color: #28a745;
    }

    &.accent {
      color: #f5b21b;
    }
  }
}

/* ====== 分区头 ====== */
.section-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 18rpx;
}

.section-title-wrap {
  display: flex;
  align-items: center;
  gap: 12rpx;
}

.section-dot {
  width: 10rpx;
  height: 28rpx;
  border-radius: 6rpx;

  &.open {
    background: linear-gradient(180deg, #f5b21b, #f7c948);
  }

  &.close {
    background: linear-gradient(180deg, #2d8cf0, #5cadff);
  }

  &.summary {
    background: linear-gradient(180deg, #19be6b, #5dd39e);
  }
}

.section-title {
  font-size: 30rpx;
  font-weight: 700;
  color: #1a1a2e;
}

.section-badge {
  font-size: 18rpx;
  font-weight: 700;
  letter-spacing: 1rpx;
  padding: 4rpx 12rpx;
  border-radius: 8rpx;

  &.open {
    color: #f5b21b;
    background: rgba(245, 178, 27, 0.12);
  }

  &.close {
    color: #2d8cf0;
    background: rgba(45, 140, 240, 0.1);
  }

  &.summary {
    color: #19be6b;
    background: rgba(25, 190, 107, 0.1);
  }
}

.hint-box {
  border-radius: 14rpx;
  padding: 16rpx 18rpx;
  margin-bottom: 18rpx;

  &.open {
    background: linear-gradient(135deg, #fffbf0 0%, #f9fafb 100%);
    border: 1rpx solid rgba(245, 178, 27, 0.18);
  }

  &.close {
    background: linear-gradient(135deg, #f3f8ff 0%, #f9fafb 100%);
    border: 1rpx solid rgba(45, 140, 240, 0.16);
  }

  .hint-text {
    font-size: 22rpx;
    color: #868e96;
    line-height: 1.55;
  }
}

/* ====== 表单字段 ====== */
.field-block {
  margin-bottom: 18rpx;

  &.top {
    align-items: stretch;
  }

  &:last-child {
    margin-bottom: 0;
  }
}

.field-label {
  display: block;
  font-size: 24rpx;
  color: #6c757d;
  font-weight: 500;
  margin-bottom: 12rpx;
}

.field-input {
  width: 100%;
  height: 72rpx;
  background: #f8f9fa;
  border: 1rpx solid #eef0f2;
  border-radius: 12rpx;
  padding: 0 20rpx;
  font-size: 26rpx;
  color: #343a40;
  box-sizing: border-box;

  &.sm {
    height: 64rpx;
    flex: 1;
  }
}

.field-textarea {
  width: 100%;
  min-height: 140rpx;
  background: #f8f9fa;
  border: 1rpx solid #eef0f2;
  border-radius: 12rpx;
  padding: 16rpx 20rpx;
  font-size: 26rpx;
  color: #343a40;
  box-sizing: border-box;
  line-height: 1.5;
}

.seg {
  display: flex;
  flex-wrap: nowrap;
  gap: 10rpx;
  overflow-x: auto;

  &.wrap {
    flex-wrap: wrap;
    overflow: visible;
  }

  &.compact .seg-item {
    padding: 10rpx 18rpx;
  }
}

.seg-item {
  font-size: 22rpx;
  color: #6c757d;
  background: #f1f3f5;
  border-radius: 20rpx;
  padding: 10rpx 20rpx;
  white-space: nowrap;
  border: 1rpx solid transparent;
  transition: all 0.15s ease;

  &.active {
    color: #f5b21b;
    background: rgba(245, 178, 27, 0.12);
    border-color: rgba(245, 178, 27, 0.28);
    font-weight: 600;
  }

  &.close.active {
    color: #2d8cf0;
    background: rgba(45, 140, 240, 0.1);
    border-color: rgba(45, 140, 240, 0.25);
  }

  &.win {
    color: #dc3545 !important;
    background: rgba(220, 53, 69, 0.1) !important;
    border-color: rgba(220, 53, 69, 0.25) !important;
  }

  &.lose {
    color: #28a745 !important;
    background: rgba(40, 167, 69, 0.1) !important;
    border-color: rgba(40, 167, 69, 0.25) !important;
  }
}

/* ====== 维度选择卡 ====== */
.dim-card {
  background: #f9fafb;
  border-radius: 14rpx;
  padding: 18rpx;
  margin-bottom: 16rpx;
  border: 1rpx solid #f0f0f0;
}

.dim-card-header {
  display: flex;
  align-items: center;
  gap: 10rpx;
  margin-bottom: 14rpx;
}

.dim-key-badge {
  min-width: 36rpx;
  height: 36rpx;
  padding: 0 8rpx;
  border-radius: 8rpx;
  background: rgba(245, 178, 27, 0.15);
  color: #f5b21b;
  font-size: 20rpx;
  font-weight: 700;
  display: flex;
  align-items: center;
  justify-content: center;
  box-sizing: border-box;

  &.close {
    background: rgba(45, 140, 240, 0.12);
    color: #2d8cf0;
  }

  &.summary {
    background: rgba(25, 190, 107, 0.12);
    color: #19be6b;
  }

  &.danger {
    background: rgba(237, 64, 20, 0.12);
    color: #ed4014;
  }
}

.dim-card-label {
  font-size: 26rpx;
  font-weight: 600;
  color: #343a40;
  flex: 1;
}

.dim-card-tip {
  font-size: 20rpx;
  color: #ced4da;
}

.check-grid {
  display: flex;
  flex-wrap: wrap;
  gap: 12rpx;
}

.check-item {
  display: flex;
  align-items: center;
  gap: 8rpx;
  background: #ffffff;
  border: 1rpx solid #eef0f2;
  border-radius: 12rpx;
  padding: 12rpx 16rpx;
  max-width: 100%;
  transition: all 0.15s ease;

  .box {
    width: 28rpx;
    height: 28rpx;
    border-radius: 6rpx;
    border: 2rpx solid #ced4da;
    background: #fff;
    flex-shrink: 0;
    position: relative;
    box-sizing: border-box;
  }

  .check-text {
    font-size: 22rpx;
    color: #495057;
    line-height: 1.3;
  }

  &.checked {
    border-color: rgba(245, 178, 27, 0.45);
    background: rgba(245, 178, 27, 0.08);

    .box {
      border-color: #f5b21b;
      background: #f5b21b;

      &::after {
        content: "";
        position: absolute;
        left: 8rpx;
        top: 3rpx;
        width: 8rpx;
        height: 14rpx;
        border: 2rpx solid #fff;
        border-top: 0;
        border-left: 0;
        transform: rotate(45deg);
      }
    }

    .check-text {
      color: #1a1a2e;
      font-weight: 500;
    }
  }

  &.close-tone.checked {
    border-color: rgba(45, 140, 240, 0.4);
    background: rgba(45, 140, 240, 0.08);

    .box {
      border-color: #2d8cf0;
      background: #2d8cf0;
    }
  }

  &.danger-tone.checked {
    border-color: rgba(237, 64, 20, 0.35);
    background: rgba(237, 64, 20, 0.08);

    .box {
      border-color: #ed4014;
      background: #ed4014;
    }
  }
}

.custom-row {
  display: flex;
  align-items: center;
  gap: 12rpx;
  margin-top: 14rpx;
}

.add-btn {
  flex-shrink: 0;
  height: 64rpx;
  padding: 0 22rpx;
  border-radius: 12rpx;
  background: rgba(245, 178, 27, 0.12);
  color: #f5b21b;
  font-size: 24rpx;
  font-weight: 600;
  display: flex;
  align-items: center;
  justify-content: center;

  &.close {
    background: rgba(45, 140, 240, 0.1);
    color: #2d8cf0;
  }

  &:active {
    opacity: 0.85;
  }
}

.selected-wrap {
  display: flex;
  flex-wrap: wrap;
  gap: 10rpx;
  margin-top: 14rpx;
}

.sel-chip {
  display: flex;
  align-items: center;
  gap: 8rpx;
  background: rgba(245, 178, 27, 0.12);
  color: #8a6d1d;
  border-radius: 20rpx;
  padding: 8rpx 14rpx;
  font-size: 22rpx;
  border: 1rpx solid rgba(245, 178, 27, 0.2);

  &.close {
    background: rgba(45, 140, 240, 0.1);
    color: #2d8cf0;
    border-color: rgba(45, 140, 240, 0.2);
  }

  .sel-text {
    max-width: 420rpx;
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
  }

  .x {
    color: #adb5bd;
    font-size: 28rpx;
    line-height: 1;
    padding-left: 2rpx;
  }
}

.preview-box {
  margin-top: 8rpx;
  background: linear-gradient(135deg, #fffbf0 0%, #f9fafb 100%);
  border: 1rpx solid rgba(245, 178, 27, 0.18);
  border-radius: 14rpx;
  padding: 18rpx 20rpx;

  &.close {
    background: linear-gradient(135deg, #f3f8ff 0%, #f9fafb 100%);
    border-color: rgba(45, 140, 240, 0.16);

    .preview-label {
      color: #2d8cf0;
    }
  }

  .preview-label {
    display: block;
    font-size: 20rpx;
    color: #f5b21b;
    font-weight: 600;
    margin-bottom: 8rpx;
  }

  .preview-text {
    font-size: 24rpx;
    color: #495057;
    line-height: 1.6;
  }
}

.price-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 14rpx;
  margin-bottom: 18rpx;
}

.price-field {
  min-width: 0;
}

/* ====== 总结区 ====== */
.summary-fields {
  display: flex;
  flex-direction: column;
  gap: 14rpx;
  margin-bottom: 18rpx;
}

.summary-field {
  background: #f9fafb;
  border-radius: 14rpx;
  padding: 16rpx;
  border: 1rpx solid #f0f0f0;
}

.summary-field-head {
  display: flex;
  align-items: center;
  gap: 12rpx;
  margin-bottom: 12rpx;

  .field-label {
    margin-bottom: 0;
  }
}

.summary-icon {
  width: 40rpx;
  height: 40rpx;
  border-radius: 10rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 20rpx;
  font-weight: 700;
  color: #ffffff;
  flex-shrink: 0;

  &.psych {
    background: linear-gradient(135deg, #f5b21b, #f7c948);
  }

  &.mistake {
    background: linear-gradient(135deg, #ed4014, #f56c6c);
  }

  &.lesson {
    background: linear-gradient(135deg, #2d8cf0, #5cadff);
  }

  &.note {
    background: linear-gradient(135deg, #19be6b, #5dd39e);
  }
}

.score-grid {
  display: grid;
  grid-template-columns: repeat(5, 1fr);
  gap: 12rpx;
}

.score-item {
  height: 68rpx;
  border-radius: 12rpx;
  background: #f1f3f5;
  color: #6c757d;
  font-size: 26rpx;
  font-weight: 600;
  display: flex;
  align-items: center;
  justify-content: center;
  border: 1rpx solid transparent;

  &.active {
    font-weight: 700;
  }
}

.tag-preview {
  display: flex;
  flex-wrap: wrap;
  gap: 10rpx;
  margin-top: 12rpx;
}

.tag-chip {
  font-size: 22rpx;
  color: #f5b21b;
  background: rgba(245, 178, 27, 0.1);
  border: 1rpx solid rgba(245, 178, 27, 0.22);
  border-radius: 20rpx;
  padding: 6rpx 16rpx;
}

/* ====== 底部栏 ====== */
.footer-bar {
  position: fixed;
  left: 0;
  right: 0;
  bottom: 0;
  display: flex;
  gap: 20rpx;
  padding: 16rpx 24rpx calc(16rpx + env(safe-area-inset-bottom));
  background: rgba(255, 255, 255, 0.96);
  backdrop-filter: blur(8px);
  box-shadow: 0 -4rpx 20rpx rgba(0, 0, 0, 0.06);
  z-index: 20;
}

.btn {
  flex: 1;
  text-align: center;
  height: 84rpx;
  line-height: 84rpx;
  border-radius: 16rpx;
  font-size: 28rpx;
  font-weight: 600;

  &.ghost {
    background: #f1f3f5;
    color: #6c757d;
  }

  &.primary {
    background: linear-gradient(135deg, #f5b21b 0%, #f7c948 100%);
    color: #fff;
    box-shadow: 0 8rpx 20rpx rgba(245, 178, 27, 0.28);
  }

  &.disabled {
    opacity: 0.6;
  }

  &:active {
    transform: scale(0.98);
  }
}

.bottom-space {
  height: 40rpx;
}

.first-loading-wrap {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 160rpx 0;
  gap: 28rpx;

  .first-loading-text {
    font-size: 28rpx;
    color: #adb5bd;
  }
}

.loading-spinner {
  width: 64rpx;
  height: 64rpx;
  border: 6rpx solid #f0f0f0;
  border-top-color: #f5b21b;
  border-radius: 50%;
  animation: spin 0.8s linear infinite;
}

@keyframes spin {
  to {
    transform: rotate(360deg);
  }
}
</style>
