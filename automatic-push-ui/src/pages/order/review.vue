<template>
  <pc-layout>
    <view class="review-page" :class="containerClass">
      <u-navbar
        v-if="isH5"
        left-icon="arrow-left"
        @left-click="goBack"
        title="复盘记录"
        :background="{ backgroundColor: '#ffffff' }"
        :border="{ bottom: '1rpx solid #f0f0f0' }"
        class="custom-navbar"
      />
      <view
        v-if="isH5"
        :style="{ height: navbarHeight + 'px', flexShrink: 0 }"
      />

      <view class="page-toolbar">
        <text class="toolbar-title">复盘列表</text>
        <view class="toolbar-right-actions">
          <view
            class="filter-chip"
            :class="{ active: filterStatus === null }"
            @click="setStatusFilter(null)"
            >全部</view
          >
          <view
            class="filter-chip"
            :class="{ active: filterStatus === 1 }"
            @click="setStatusFilter(1)"
            >开仓</view
          >
          <view
            class="filter-chip"
            :class="{ active: filterStatus === 2 }"
            @click="setStatusFilter(2)"
            >平仓</view
          >
          <view
            class="filter-chip"
            :class="{ active: filterStatus === 3 }"
            @click="setStatusFilter(3)"
            >完成</view
          >
        </view>
      </view>

      <scroll-view
        class="review-scroll"
        scroll-y
        :style="{ height: scrollHeight + 'px' }"
        :refresher-enabled="true"
        :refresher-triggered="refreshing"
        @refresherrefresh="onRefresh"
        @scrolltolower="onScrollToLower"
        :lower-threshold="80"
        enhanced
        :show-scrollbar="false"
      >
        <view v-if="firstLoading" class="first-loading-wrap">
          <view class="loading-spinner" />
          <text class="first-loading-text">加载中...</text>
        </view>

        <view v-else>
          <view
            v-for="item in list"
            :key="item.id"
            class="review-card"
            @click="goDetail(item)"
          >
            <view class="card-header">
              <view class="instrument-info">
                <text class="instrument-name">{{
                  item.title || item.instrumentId || "未命名复盘"
                }}</text>
                <text class="instrument-id"
                  >{{ item.instrumentId || "--" }} · 订单#{{
                    item.orderId
                  }}</text
                >
              </view>
              <view class="header-tags">
                <text
                  class="status-tag"
                  :class="'st-' + (item.reviewStatus || 0)"
                >
                  {{ statusText(item.reviewStatus) }}
                </text>
                <text
                  class="dir-tag"
                  :class="item.direction === 1 ? 'long' : 'short'"
                >
                  {{
                    item.direction === 1
                      ? "多"
                      : item.direction === 2
                      ? "空"
                      : "-"
                  }}
                </text>
              </view>
            </view>

            <view class="card-body">
              <text class="model-text" v-if="item.openModelText">{{
                item.openModelText
              }}</text>
              <text class="model-text muted" v-else>暂未填写开仓模型</text>
            </view>

            <view class="card-footer">
              <view class="footer-left">
                <text class="result-tag" :class="resultClass(item.resultType)">
                  {{ resultText(item.resultType) }}
                </text>
                <text
                  v-if="item.closeProfit != null"
                  class="profit"
                  :class="profitClass(item.closeProfit)"
                >
                  {{ formatProfit(item.closeProfit) }}
                </text>
              </view>
              <view class="footer-right">
                <text class="time-text">{{
                  formatTime(item.updatedTime || item.createdTime)
                }}</text>
                <!-- 使用 view + stop，避免 text 上 click.stop 在 H5 冒泡导致同时 goDetail -->
                <view class="edit-link" @click.stop.prevent="goEdit(item)">
                  编辑
                </view>
              </view>
            </view>
          </view>

          <view v-if="list.length === 0" class="empty-state">
            <u-icon name="list" size="60" color="#e0e0e0" />
            <text class="empty-title">暂无复盘记录</text>
            <text class="empty-desc">可在订单页对已成交订单添加复盘</text>
          </view>

          <view v-if="list.length > 0" class="loadmore-footer">
            <u-loadmore
              :status="loadStatus"
              bg-color="transparent"
              :icon-size="16"
              :font-size="13"
              :margin-bottom="20"
            />
          </view>
        </view>
      </scroll-view>
    </view>
  </pc-layout>
</template>

<script setup lang="ts">
import { ref, onMounted, nextTick } from "vue";
import { getReviewPage } from "@/api/review";
import { useLayout } from "@/composables/useLayout";
import PCLayout from "@/components/pc-layout/pc-layout.vue";
import { getPlatform } from "@/utils/platform";

const { containerClass } = useLayout();
const isH5 = ref(false);
const navbarHeight = ref(0);
const scrollHeight = ref(500);
const firstLoading = ref(true);
const refreshing = ref(false);
const isLoading = ref(false);
const hasMore = ref(true);
const loadStatus = ref<"loadmore" | "loading" | "nomore">("loadmore");
const currentPage = ref(1);
const PAGE_SIZE = 10;
const filterStatus = ref<number | null>(null);
const list = ref<any[]>([]);

function statusText(s?: number) {
  const map: Record<number, string> = {
    0: "草稿",
    1: "开仓已记",
    2: "平仓已记",
    3: "已完成",
  };
  return map[s ?? 0] || "草稿";
}
function resultText(t?: number) {
  const map: Record<number, string> = {
    0: "未结算",
    1: "盈利",
    2: "亏损",
    3: "持平",
  };
  return map[t ?? 0] || "未结算";
}
function resultClass(t?: number) {
  if (t === 1) return "win";
  if (t === 2) return "lose";
  if (t === 3) return "flat";
  return "pending";
}
function profitClass(v: any) {
  const n = Number(v);
  if (n > 0) return "up";
  if (n < 0) return "down";
  return "";
}
function formatProfit(v: any) {
  const n = Number(v);
  if (Number.isNaN(n)) return "--";
  return (n > 0 ? "+" : "") + n;
}
function formatTime(t?: string) {
  if (!t) return "--";
  return String(t).replace("T", " ").slice(0, 16);
}

function goBack() {
  uni.navigateBack({
    fail: () => uni.switchTab?.({ url: "/pages/index/index" }),
  });
}
/** 防止编辑/详情短时间双触发导致二次跳转 */
let navigating = false;
function withNavLock(fn: () => void) {
  if (navigating) return;
  navigating = true;
  try {
    fn();
  } finally {
    setTimeout(() => {
      navigating = false;
    }, 500);
  }
}

function goDetail(item: any) {
  if (!item?.id) return;
  withNavLock(() => {
    uni.navigateTo({ url: `/pages/order/review-detail?id=${item.id}` });
  });
}
function goEdit(item: any) {
  if (!item?.id) return;
  withNavLock(() => {
    uni.navigateTo({
      url: `/pages/order/review-edit?id=${item.id}&orderId=${
        item.orderId || ""
      }`,
    });
  });
}
function setStatusFilter(status: number | null) {
  filterStatus.value = status;
  fetchList(1, true);
}

async function fetchList(page = 1, replace = false) {
  if (isLoading.value) return;
  if (!replace && !hasMore.value) return;
  isLoading.value = true;
  if (!replace) loadStatus.value = "loading";
  try {
    const params: Record<string, any> = {
      current: page,
      size: PAGE_SIZE,
    };
    if (filterStatus.value !== null) params.reviewStatus = filterStatus.value;
    const res: any = await getReviewPage(params);
    const data = res?.data ?? res;
    const records = data?.records || data?.list || [];
    const total = data?.total ?? records.length;
    list.value = replace ? records : list.value.concat(records);
    currentPage.value = page;
    hasMore.value = list.value.length < total && records.length >= PAGE_SIZE;
    loadStatus.value = hasMore.value ? "loadmore" : "nomore";
  } catch (e) {
    console.error("加载复盘列表失败", e);
    loadStatus.value = "loadmore";
  } finally {
    isLoading.value = false;
    firstLoading.value = false;
    refreshing.value = false;
  }
}

async function onRefresh() {
  refreshing.value = true;
  hasMore.value = true;
  await fetchList(1, true);
}
function onScrollToLower() {
  if (isLoading.value || !hasMore.value) return;
  fetchList(currentPage.value + 1);
}

function calcLayout() {
  try {
    const sys = uni.getSystemInfoSync();
    const statusBar = sys.statusBarHeight || 0;
    navbarHeight.value = isH5.value ? statusBar + 44 : 0;
    const top = (isH5.value ? navbarHeight.value : 0) + 56;
    scrollHeight.value = Math.max(300, (sys.windowHeight || 667) - top);
  } catch (e) {
    scrollHeight.value = 500;
  }
}

onMounted(async () => {
  isH5.value = getPlatform() === "h5";

  await nextTick();
  calcLayout();
  fetchList(1, true);
});
</script>

<style lang="scss" scoped>
.custom-navbar {
  :deep([class*="icon"]) {
    font-size: 20px !important;
  }
}
.review-page {
  min-height: 100vh;
  background: #f7f8fa;
  display: flex;
  flex-direction: column;
}
.page-toolbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 20rpx 24rpx 8rpx;
  .toolbar-title {
    font-size: 30rpx;
    font-weight: 600;
    color: #1a1a2e;
  }
  .toolbar-right-actions {
    display: flex;
    gap: 10rpx;
  }
}
.filter-chip {
  font-size: 22rpx;
  color: #6c757d;
  background: #ffffff;
  border: 1rpx solid #e9ecef;
  border-radius: 24rpx;
  padding: 8rpx 16rpx;
  &.active {
    color: #f5b21b;
    border-color: rgba(245, 178, 27, 0.45);
    background: rgba(245, 178, 27, 0.08);
  }
}
.review-scroll {
  width: 100%;
}
.review-card {
  margin: 20rpx 24rpx 0;
  background: #fff;
  border-radius: 20rpx;
  padding: 28rpx;
  box-shadow: 0 4rpx 20rpx rgba(0, 0, 0, 0.06);
}
.card-header {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 16rpx;
  margin-bottom: 16rpx;
}
.instrument-info {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
  gap: 6rpx;
  .instrument-name {
    font-size: 30rpx;
    font-weight: 600;
    color: #1a1a2e;
  }
  .instrument-id {
    font-size: 22rpx;
    color: #adb5bd;
  }
}
.header-tags {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  gap: 8rpx;
}
.status-tag {
  font-size: 20rpx;
  padding: 4rpx 12rpx;
  border-radius: 8rpx;
  background: #f1f3f5;
  color: #6c757d;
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
.dir-tag {
  font-size: 20rpx;
  padding: 2rpx 12rpx;
  border-radius: 8rpx;
  &.long {
    background: rgba(220, 53, 69, 0.1);
    color: #dc3545;
  }
  &.short {
    background: rgba(40, 167, 69, 0.1);
    color: #28a745;
  }
}
.card-body {
  .model-text {
    font-size: 24rpx;
    color: #495057;
    line-height: 1.55;
    display: -webkit-box;
    -webkit-line-clamp: 3;
    -webkit-box-orient: vertical;
    overflow: hidden;
    &.muted {
      color: #adb5bd;
    }
  }
}
.card-footer {
  margin-top: 18rpx;
  padding-top: 16rpx;
  border-top: 1rpx solid #f5f5f5;
  display: flex;
  align-items: center;
  justify-content: space-between;
}
.footer-left,
.footer-right {
  display: flex;
  align-items: center;
  gap: 12rpx;
}
.result-tag {
  font-size: 22rpx;
  &.win {
    color: #dc3545;
  }
  &.lose {
    color: #28a745;
  }
  &.flat,
  &.pending {
    color: #6c757d;
  }
}
.profit {
  font-size: 24rpx;
  font-weight: 600;
  &.up {
    color: #dc3545;
  }
  &.down {
    color: #28a745;
  }
}
.time-text {
  font-size: 22rpx;
  color: #ced4da;
}
.edit-link {
  font-size: 24rpx;
  color: #f5b21b;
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
.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 160rpx 0;
  gap: 20rpx;
  .empty-title {
    font-size: 30rpx;
    color: #adb5bd;
    font-weight: 500;
  }
  .empty-desc {
    font-size: 24rpx;
    color: #ced4da;
  }
}
.loadmore-footer {
  padding: 32rpx 0 48rpx;
}
</style>
