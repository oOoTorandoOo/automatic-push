<template>
  <pc-layout>
    <view class="detail-page" :class="containerClass">
      <u-navbar
        v-if="isH5"
        left-icon="arrow-left"
        @left-click="goBack"
        title="复盘详情"
        :background="{ backgroundColor: '#ffffff' }"
        :border="{ bottom: '1rpx solid #f0f0f0' }"
        class="custom-navbar"
      />
      <view
        v-if="isH5"
        :style="{ height: navbarHeight + 'px', flexShrink: 0 }"
      />

      <view v-if="loading" class="first-loading-wrap">
        <view class="loading-spinner" />
        <text class="first-loading-text">加载中...</text>
      </view>

      <scroll-view
        v-else
        class="content-scroll"
        scroll-y
        :show-scrollbar="false"
      >
        <!-- ====== 概览卡片 ====== -->
        <view class="overview-card">
          <view class="overview-top">
            <view class="instrument-info">
              <view class="title-row">
                <text class="instrument-name">{{
                  detail.title || detail.instrumentId + " 复盘" || "复盘详情"
                }}</text>
                <text
                  class="dir-badge"
                  :class="directionClass(detail.direction)"
                >
                  {{ directionText(detail.direction) }}
                </text>
              </view>
              <text class="instrument-sub">
                {{ detail.instrumentId || "--" }} · 订单#{{
                  detail.orderId || "--"
                }}
              </text>
            </view>

            <view class="overview-score">
              <text
                class="score-value"
                :style="{ color: getScoreColor(detail.score) }"
              >
                {{
                  detail.score != null ? Number(detail.score).toFixed(0) : "--"
                }}
              </text>
              <text class="score-unit">分</text>
            </view>
          </view>

          <view class="overview-tags">
            <text
              class="status-tag"
              :class="'st-' + (detail.reviewStatus || 0)"
            >
              {{ statusText(detail.reviewStatus) }}
            </text>
            <text class="result-tag" :class="resultClass(detail.resultType)">
              {{ resultText(detail.resultType) }}
            </text>
            <text
              v-if="detail.closeProfit != null"
              class="profit-tag"
              :class="profitClass(detail.closeProfit)"
            >
              {{ formatProfit(detail.closeProfit) }}
            </text>
          </view>

          <view class="meta-grid">
            <view class="meta-cell">
              <text class="meta-label">合约</text>
              <text class="meta-value">{{ detail.instrumentId || "--" }}</text>
            </view>
            <view class="meta-cell">
              <text class="meta-label">方向</text>
              <text
                class="meta-value"
                :class="directionClass(detail.direction)"
              >
                {{ directionText(detail.direction) }}
              </text>
            </view>
            <view class="meta-cell">
              <text class="meta-label">订单</text>
              <text class="meta-value">#{{ detail.orderId || "--" }}</text>
            </view>
            <view class="meta-cell">
              <text class="meta-label">结果</text>
              <text class="meta-value" :class="resultClass(detail.resultType)">
                {{ resultText(detail.resultType) }}
              </text>
            </view>
          </view>

          <view class="overview-actions">
            <view class="edit-action" @click="goEdit">
              <u-icon name="edit-pen" size="14" color="#f5b21b" />
              <text>编辑复盘</text>
            </view>
          </view>
        </view>

        <!-- ====== 开仓 A-G 模型 ====== -->
        <view class="section-card">
          <view class="section-header">
            <view class="section-title-wrap">
              <view class="section-dot open" />
              <text class="section-title">开仓 A-G 模型</text>
            </view>
            <text class="section-badge open">OPEN</text>
          </view>

          <view class="model-summary" v-if="detail.openModelText">
            <text class="model-summary-label">模型摘要</text>
            <text class="model-summary-text">{{ detail.openModelText }}</text>
          </view>
          <view class="model-summary empty" v-else>
            <text class="model-summary-text muted">暂未填写开仓模型摘要</text>
          </view>

          <view class="dim-grid">
            <view
              class="dim-card"
              v-for="dim in openDims"
              :key="dim.key"
              :class="{ filled: getItems(dim.key).length }"
            >
              <view class="dim-card-header">
                <view class="dim-key-badge">{{ dim.key }}</view>
                <text class="dim-card-label">{{ dim.shortLabel }}</text>
              </view>
              <view class="chip-wrap" v-if="getItems(dim.key).length">
                <text
                  class="chip"
                  v-for="(it, idx) in getItems(dim.key)"
                  :key="idx"
                  >{{ it.content }}</text
                >
              </view>
              <text v-else class="empty-line">未填写</text>
            </view>
          </view>

          <view class="remark-box" v-if="detail.openRemark">
            <view class="remark-title">
              <u-icon name="chat" size="14" color="#f5b21b" />
              <text>开仓补充说明</text>
            </view>
            <text class="remark-text">{{ detail.openRemark }}</text>
          </view>
        </view>

        <!-- ====== 平仓风控 H/L ====== -->
        <view class="section-card">
          <view class="section-header">
            <view class="section-title-wrap">
              <view class="section-dot close" />
              <text class="section-title">平仓风控 H/L</text>
            </view>
            <text class="section-badge close">CLOSE</text>
          </view>

          <view class="model-summary close-tone" v-if="detail.closeModelText">
            <text class="model-summary-label">模型摘要</text>
            <text class="model-summary-text">{{ detail.closeModelText }}</text>
          </view>
          <view class="model-summary empty" v-else>
            <text class="model-summary-text muted">暂未填写平仓模型摘要</text>
          </view>

          <view class="dim-grid close-grid">
            <view
              class="dim-card"
              v-for="dim in closeDims"
              :key="dim.key"
              :class="{ filled: getItems(dim.key).length }"
            >
              <view class="dim-card-header">
                <view class="dim-key-badge close">{{ dim.key }}</view>
                <text class="dim-card-label">{{ dim.shortLabel }}</text>
              </view>
              <view class="chip-wrap" v-if="getItems(dim.key).length">
                <text
                  class="chip close-chip"
                  v-for="(it, idx) in getItems(dim.key)"
                  :key="idx"
                  >{{ it.content }}</text
                >
              </view>
              <text v-else class="empty-line">未填写</text>
            </view>
          </view>

          <view class="price-panel">
            <view class="price-item">
              <text class="price-label">平仓动作</text>
              <text class="price-value action">{{
                closeActionText(detail.closeAction)
              }}</text>
            </view>
            <view class="price-divider" />
            <view class="price-item">
              <text class="price-label">计划价</text>
              <text class="price-value">{{
                detail.closePlanPrice ?? "--"
              }}</text>
            </view>
            <view class="price-divider" />
            <view class="price-item">
              <text class="price-label">实际价</text>
              <text class="price-value">{{
                detail.closeActualPrice ?? "--"
              }}</text>
            </view>
          </view>

          <view class="remark-box" v-if="detail.closeRemark">
            <view class="remark-title">
              <u-icon name="chat" size="14" color="#007bff" />
              <text>平仓补充说明</text>
            </view>
            <text class="remark-text">{{ detail.closeRemark }}</text>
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

          <view class="summary-list">
            <view class="summary-item">
              <view class="summary-icon psych">心</view>
              <view class="summary-body">
                <text class="summary-label">心理状态</text>
                <text class="summary-value">{{
                  detail.psychologyState || joinDim("P") || "--"
                }}</text>
              </view>
            </view>

            <view class="summary-item">
              <view class="summary-icon mistake">错</view>
              <view class="summary-body">
                <text class="summary-label">错误复盘</text>
                <text class="summary-value">{{
                  detail.mistakes || joinDim("M") || "--"
                }}</text>
              </view>
            </view>

            <view class="summary-item">
              <view class="summary-icon lesson">训</view>
              <view class="summary-body">
                <text class="summary-label">经验教训</text>
                <text class="summary-value">{{ detail.lessons || "--" }}</text>
              </view>
            </view>

            <view class="summary-item">
              <view class="summary-icon note">结</view>
              <view class="summary-body">
                <text class="summary-label">综合总结</text>
                <text class="summary-value">{{ detail.summary || "--" }}</text>
              </view>
            </view>
          </view>

          <view class="tag-row" v-if="tagList.length">
            <text class="tag-row-label">标签</text>
            <view class="tag-list">
              <text class="tag-chip" v-for="(tag, idx) in tagList" :key="idx">{{
                tag
              }}</text>
            </view>
          </view>
          <view class="tag-row empty" v-else>
            <text class="tag-row-label">标签</text>
            <text class="empty-line">暂无标签</text>
          </view>
        </view>

        <view class="bottom-space" />
      </scroll-view>
    </view>
  </pc-layout>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, nextTick } from "vue";
import { getReviewById } from "@/api/review";
import { useLayout } from "@/composables/useLayout";
import PCLayout from "@/components/pc-layout/pc-layout.vue";
import { getPlatform } from "@/utils/platform";

const { containerClass } = useLayout();
const isH5 = ref(false);
const navbarHeight = ref(0);
const loading = ref(true);
const detail = ref<any>({});
const reviewId = ref<number | string>("");

const openDims = [
  { key: "A", label: "A 条件", shortLabel: "条件" },
  { key: "B", label: "B 群体", shortLabel: "群体" },
  { key: "C", label: "C 原因", shortLabel: "原因" },
  { key: "D", label: "D 指标", shortLabel: "指标" },
  { key: "E", label: "E 数值", shortLabel: "数值" },
  { key: "F", label: "F 操作", shortLabel: "操作" },
  { key: "G", label: "G 预期", shortLabel: "预期" },
];
const closeDims = [
  { key: "H", label: "H 平仓位置", shortLabel: "平仓位置" },
  { key: "L", label: "L 平仓动作", shortLabel: "平仓动作" },
];

const items = computed(() => detail.value?.items || []);

const tagList = computed(() => {
  const raw = detail.value?.tags;
  if (!raw) return [];
  if (Array.isArray(raw)) {
    return raw.map((t) => String(t).trim()).filter(Boolean);
  }
  return String(raw)
    .split(/[,，、\s]+/)
    .map((t) => t.trim())
    .filter(Boolean);
});

function getItems(dim: string) {
  return items.value.filter(
    (i: any) => String(i.dimension || "").toUpperCase() === dim
  );
}
function joinDim(dim: string) {
  return getItems(dim)
    .map((i: any) => i.content)
    .filter(Boolean)
    .join("、");
}
function statusText(s?: number) {
  return (
    ({ 0: "草稿", 1: "开仓已记", 2: "平仓已记", 3: "已完成" } as any)[s ?? 0] ||
    "草稿"
  );
}
function resultText(t?: number) {
  return (
    ({ 0: "未结算", 1: "盈利", 2: "亏损", 3: "持平" } as any)[t ?? 0] ||
    "未结算"
  );
}
function resultClass(t?: number) {
  if (t === 1) return "win";
  if (t === 2) return "lose";
  if (t === 3) return "flat";
  return "pending";
}
function directionText(d?: number) {
  if (d === 1) return "做多";
  if (d === 2) return "做空";
  return "--";
}
function directionClass(d?: number) {
  if (d === 1) return "long";
  if (d === 2) return "short";
  return "";
}
function profitClass(v: any) {
  const n = Number(v);
  if (Number.isNaN(n) || n === 0) return "flat";
  return n > 0 ? "up" : "down";
}
function closeActionText(a?: number) {
  return (
    (
      {
        0: "未设置",
        1: "止损",
        2: "止盈",
        3: "主动平仓",
        4: "移动止损",
        5: "到期/强平",
        9: "其他",
      } as any
    )[a ?? 0] || "未设置"
  );
}
function formatProfit(v: any) {
  const n = Number(v);
  if (Number.isNaN(n)) return "";
  return (n > 0 ? "+" : "") + n;
}
/** 评分颜色：与合约评分页一致的语义 */
function getScoreColor(score: any) {
  if (score == null || score === "") return "#adb5bd";
  const n = Number(score);
  if (Number.isNaN(n)) return "#adb5bd";
  if (n >= 80) return "#19be6b";
  if (n >= 60) return "#ff9900";
  return "#ed4014";
}
function goBack() {
  uni.navigateBack({
    fail: () => uni.redirectTo({ url: "/pages/order/review" }),
  });
}
function goEdit() {
  uni.navigateTo({
    url: `/pages/order/review-edit?id=${reviewId.value}&orderId=${
      detail.value.orderId || ""
    }`,
  });
}

async function loadDetail() {
  loading.value = true;
  try {
    const res: any = await getReviewById(reviewId.value);
    detail.value = res?.data || res || {};
  } catch (e) {
    console.error(e);
    uni.showToast({ title: "加载失败", icon: "none" });
  } finally {
    loading.value = false;
  }
}

onMounted(async () => {
  isH5.value = getPlatform() === "h5";

  const pages = getCurrentPages();
  const cur: any = pages[pages.length - 1];
  const options = cur?.options || cur?.$page?.options || {};
  reviewId.value = options.id;
  const sys = uni.getSystemInfoSync();
  navbarHeight.value = isH5.value ? (sys.statusBarHeight || 0) + 44 : 0;
  await nextTick();
  if (!reviewId.value) {
    uni.showToast({ title: "缺少复盘ID", icon: "none" });
    loading.value = false;
    return;
  }
  loadDetail();
});
</script>

<style lang="scss" scoped>
.custom-navbar {
  :deep([class*="icon"]) {
    font-size: 20px !important;
  }
}

.detail-page {
  min-height: 100vh;
  background: #f7f8fa;
}

.content-scroll {
  height: calc(100vh - 20rpx);
}

/* ====== 顶部概览卡片 ====== */
.overview-card {
  margin: 24rpx 24rpx 0;
  background: #ffffff;
  border-radius: 20rpx;
  padding: 28rpx;
  box-shadow: 0 4rpx 20rpx rgba(0, 0, 0, 0.06);
}

.overview-top {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 20rpx;
  margin-bottom: 20rpx;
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
  flex-shrink: 0;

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
  padding-left: 8rpx;

  .score-value {
    font-size: 56rpx;
    font-weight: 700;
    line-height: 1;
  }

  .score-unit {
    font-size: 22rpx;
    color: #adb5bd;
  }
}

.overview-tags {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 12rpx;
  margin-bottom: 22rpx;
}

.status-tag {
  font-size: 20rpx;
  padding: 6rpx 14rpx;
  border-radius: 8rpx;
  background: #f1f3f5;
  color: #6c757d;
  font-weight: 500;

  &.st-1 {
    background: rgba(245, 178, 27, 0.12);
    color: #f5b21b;
  }

  &.st-2 {
    background: rgba(0, 123, 255, 0.1);
    color: #007bff;
  }

  &.st-3 {
    background: rgba(40, 167, 69, 0.12);
    color: #28a745;
  }
}

.result-tag {
  font-size: 20rpx;
  padding: 6rpx 14rpx;
  border-radius: 8rpx;
  font-weight: 500;

  &.win {
    background: rgba(220, 53, 69, 0.1);
    color: #dc3545;
  }

  &.lose {
    background: rgba(40, 167, 69, 0.1);
    color: #28a745;
  }

  &.flat,
  &.pending {
    background: #f1f3f5;
    color: #6c757d;
  }
}

.profit-tag {
  font-size: 22rpx;
  font-weight: 700;
  padding: 4rpx 12rpx;
  border-radius: 8rpx;

  &.up {
    color: #dc3545;
    background: rgba(220, 53, 69, 0.08);
  }

  &.down {
    color: #28a745;
    background: rgba(40, 167, 69, 0.08);
  }

  &.flat {
    color: #6c757d;
    background: #f1f3f5;
  }
}

.meta-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 12rpx;
  padding: 4rpx 0 8rpx;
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

    &.win {
      color: #dc3545;
    }

    &.lose {
      color: #28a745;
    }
  }
}

.overview-actions {
  display: flex;
  justify-content: flex-end;
  margin-top: 18rpx;
  padding-top: 16rpx;
  border-top: 1rpx solid #f5f5f5;
}

.edit-action {
  display: flex;
  align-items: center;
  gap: 8rpx;
  padding: 10rpx 20rpx;
  background: rgba(245, 178, 27, 0.1);
  border-radius: 24rpx;
  font-size: 24rpx;
  color: #f5b21b;
  font-weight: 500;

  &:active {
    opacity: 0.85;
    transform: scale(0.98);
  }
}

/* ====== 通用区块卡片 ====== */
.section-card {
  margin: 20rpx 24rpx 0;
  background: #ffffff;
  border-radius: 20rpx;
  padding: 28rpx;
  box-shadow: 0 4rpx 20rpx rgba(0, 0, 0, 0.06);
}

.section-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 20rpx;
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

/* ====== 模型摘要 ====== */
.model-summary {
  background: linear-gradient(135deg, #fffbf0 0%, #f9fafb 100%);
  border: 1rpx solid rgba(245, 178, 27, 0.18);
  border-radius: 14rpx;
  padding: 18rpx 20rpx;
  margin-bottom: 20rpx;

  &.close-tone {
    background: linear-gradient(135deg, #f3f8ff 0%, #f9fafb 100%);
    border-color: rgba(45, 140, 240, 0.16);

    .model-summary-label {
      color: #2d8cf0;
    }
  }

  &.empty {
    background: #f9fafb;
    border-color: #f0f0f0;
  }

  .model-summary-label {
    display: block;
    font-size: 20rpx;
    color: #f5b21b;
    font-weight: 600;
    margin-bottom: 8rpx;
  }

  .model-summary-text {
    font-size: 26rpx;
    color: #495057;
    line-height: 1.6;

    &.muted {
      color: #ced4da;
      font-size: 24rpx;
    }
  }
}

/* ====== A-G / H-L 维度网格 ====== */
.dim-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 12rpx;

  &.close-grid {
    grid-template-columns: 1fr 1fr;
  }
}

.dim-card {
  background: #f9fafb;
  border-radius: 14rpx;
  padding: 16rpx;
  border: 1rpx solid transparent;
  min-height: 120rpx;
  box-sizing: border-box;

  &.filled {
    background: #ffffff;
    border-color: #f0f0f0;
    box-shadow: 0 2rpx 10rpx rgba(0, 0, 0, 0.03);
  }
}

.dim-card-header {
  display: flex;
  align-items: center;
  gap: 10rpx;
  margin-bottom: 12rpx;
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
}

.dim-card-label {
  font-size: 24rpx;
  font-weight: 600;
  color: #495057;
}

.chip-wrap {
  display: flex;
  flex-wrap: wrap;
  gap: 8rpx;
}

.chip {
  font-size: 22rpx;
  color: #495057;
  background: rgba(245, 178, 27, 0.1);
  border-radius: 8rpx;
  padding: 8rpx 12rpx;
  line-height: 1.4;
  word-break: break-all;

  &.close-chip {
    background: rgba(45, 140, 240, 0.08);
    color: #2d8cf0;
  }
}

.empty-line {
  font-size: 22rpx;
  color: #ced4da;
}

/* ====== 平仓价格面板 ====== */
.price-panel {
  display: flex;
  align-items: stretch;
  margin-top: 18rpx;
  background: #f9fafb;
  border-radius: 14rpx;
  padding: 18rpx 8rpx;
}

.price-item {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8rpx;
  min-width: 0;
}

.price-divider {
  width: 1rpx;
  background: #e9ecef;
  margin: 4rpx 0;
}

.price-label {
  font-size: 20rpx;
  color: #adb5bd;
}

.price-value {
  font-size: 26rpx;
  font-weight: 700;
  color: #343a40;
  text-align: center;
  word-break: break-all;

  &.action {
    color: #2d8cf0;
  }
}

/* ====== 备注框 ====== */
.remark-box {
  margin-top: 18rpx;
  background: #fafbfc;
  border-radius: 12rpx;
  padding: 16rpx 18rpx;
  border: 1rpx dashed #e9ecef;
}

.remark-title {
  display: flex;
  align-items: center;
  gap: 8rpx;
  margin-bottom: 8rpx;
  font-size: 22rpx;
  color: #868e96;
  font-weight: 500;
}

.remark-text {
  font-size: 24rpx;
  color: #495057;
  line-height: 1.55;
}

/* ====== 总结心得 ====== */
.summary-list {
  display: flex;
  flex-direction: column;
  gap: 14rpx;
}

.summary-item {
  display: flex;
  gap: 16rpx;
  padding: 18rpx;
  background: #f9fafb;
  border-radius: 14rpx;
}

.summary-icon {
  width: 48rpx;
  height: 48rpx;
  border-radius: 12rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 22rpx;
  font-weight: 700;
  flex-shrink: 0;
  color: #ffffff;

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

.summary-body {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
  gap: 6rpx;
}

.summary-label {
  font-size: 22rpx;
  color: #adb5bd;
  font-weight: 500;
}

.summary-value {
  font-size: 26rpx;
  color: #343a40;
  line-height: 1.55;
  word-break: break-word;
}

.tag-row {
  display: flex;
  align-items: flex-start;
  gap: 16rpx;
  margin-top: 20rpx;
  padding-top: 18rpx;
  border-top: 1rpx solid #f5f5f5;

  &.empty {
    align-items: center;
  }
}

.tag-row-label {
  font-size: 22rpx;
  color: #adb5bd;
  flex-shrink: 0;
  padding-top: 6rpx;
}

.tag-list {
  display: flex;
  flex-wrap: wrap;
  gap: 10rpx;
  flex: 1;
}

.tag-chip {
  font-size: 22rpx;
  color: #f5b21b;
  background: rgba(245, 178, 27, 0.1);
  border: 1rpx solid rgba(245, 178, 27, 0.22);
  border-radius: 20rpx;
  padding: 6rpx 16rpx;
}

.bottom-space {
  height: 60rpx;
}

/* ====== 加载态 ====== */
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
