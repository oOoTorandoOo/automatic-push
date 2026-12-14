<template>
  <pc-layout>
    <view class="messages-page" :class="containerClass" :style="pageFillStyle">
      <u-navbar
        v-if="isH5"
        left-icon="arrow-left"
        @left-click="goBack"
        title="消息通知"
        :background="{ backgroundColor: '#ffffff' }"
        :border="{ bottom: '1rpx solid #f0f0f0' }"
        class="custom-navbar"
      />
      <view v-if="isH5" :style="{ height: navbarHeight + 'px', flexShrink: 0 }" />

      <view class="tab-toolbar">
        <view class="card-top">
          <scroll-view class="card-art" scroll-x="true" :show-scrollbar="false">
            <view
              v-for="tab in tabs"
              :key="tab.bizType"
              :class="
                activeBizType === tab.bizType
                  ? 'card-body-btn-select'
                  : 'card-body-btn'
              "
              @tap="switchTab(tab.bizType)"
            >
              <text class="type-link">{{ tab.label }}</text>
              <text class="tab-badge" v-if="unreadOf(tab.bizType) > 0">
                {{ displayUnread(unreadOf(tab.bizType)) }}
              </text>
            </view>
          </scroll-view>
        </view>
        <view
          class="read-all-action"
          :class="{ disabled: totalUnread <= 0 || markingAll }"
          @tap="onMarkAllRead"
        >
          <text class="read-all-text">全部已读</text>
        </view>
      </view>

      <scroll-view
        class="message-scroll"
        :scroll-y="true"
        :refresher-enabled="true"
        :refresher-triggered="refreshing"
        :lower-threshold="120"
        :show-scrollbar="false"
        :style="scrollViewStyle"
        @refresherrefresh="onRefresh"
        @scrolltolower="onScrollToLower"
        @scroll="onScroll"
      >
        <view v-if="loading && messageList.length === 0" class="loading-state">
          <text class="loading-text">加载中...</text>
        </view>

        <view v-else-if="messageList.length > 0" class="message-list">
          <view
            v-for="item in messageList"
            :key="item.id"
            class="message-card"
            :class="{ unread: item.isRead !== 1 }"
            @click="onOpenMessage(item)"
          >
            <view class="unread-dot" v-if="item.isRead !== 1"></view>
            <view class="message-body">
              <view class="message-top">
                <text class="message-title">{{
                  item.title || "未命名消息"
                }}</text>
                <text class="message-time">{{
                  formatTime(item.createdTime)
                }}</text>
              </view>
              <view
                class="message-content"
                :class="{
                  collapsed:
                    isContentLong(item.content) && !isExpanded(item.id),
                }"
                >{{ item.content || "暂无内容" }}</view
              >
              <view
                v-if="isContentLong(item.content)"
                class="expand-toggle"
                @tap.stop="toggleExpand(item)"
              >
                <text class="expand-toggle-text">
                  {{ isExpanded(item.id) ? "收起" : "展开" }}
                </text>
              </view>
            </view>
          </view>
        </view>

        <view v-else class="empty-state">
          <text class="empty-title">暂无{{ currentTabLabel }}</text>
          <text class="empty-desc">有新消息时会显示在这里</text>
        </view>

        <view v-if="loading && messageList.length > 0" class="load-more-state">
          <text class="load-more-text">加载中...</text>
        </view>
        <view
          v-else-if="!hasMore && messageList.length > 0 && !loading"
          class="load-more-state"
        >
          <text class="load-more-text">没有更多了</text>
        </view>
      </scroll-view>
    </view>
  </pc-layout>
</template>

<script setup lang="ts">
import { computed, getCurrentInstance, nextTick, onMounted, onUnmounted, ref } from "vue";
import { onShow } from "@dcloudio/uni-app";
import {
  getMessageList,
  getMessageUnreadCount,
  markAllMessagesRead,
  markMessageRead,
  type UserMessageDTO,
} from "@/api/message";
import PCLayout from "@/components/pc-layout/pc-layout.vue";
import { useLayout } from "@/composables/useLayout";

const { containerClass } = useLayout();

const tabs = [
  { bizType: "all", label: "全部" },
  { bizType: "signal", label: "信号" },
  { bizType: "notice", label: "系统" },
  //   { bizType: "strong_signal", label: "强信号" },
  { bizType: "order", label: "订单" },
  //   { bizType: "member", label: "会员" },
  //   { bizType: "news", label: "资讯" },
  //   { bizType: "report", label: "报告" },
] as const;

const isH5 = ref(false);
const navbarHeight = ref(44);
const loading = ref(false);
const refreshing = ref(false);
const markingAll = ref(false);
const activeBizType = ref<(typeof tabs)[number]["bizType"]>("all");
const messageList = ref<UserMessageDTO[]>([]);
const unreadMap = ref<Record<string, number>>({});
const expandedMap = ref<Record<number, boolean>>({});
const pageNo = ref(1);
const pageSizeByHeight = ref(8);
const hasMore = ref(true);
const pageSizeUpdating = ref(false);
const pageInstance = getCurrentInstance();
const scrollViewHeight = ref(0);
const pageHeight = ref(0);
let resizeHandler: (() => void) | null = null;

const pageFillStyle = computed(() => {
  if (!pageHeight.value) return {};
  return { height: `${pageHeight.value}px` };
});

const scrollViewStyle = computed(() => {
  if (!scrollViewHeight.value) return {};
  return { height: `${scrollViewHeight.value}px` };
});

const getViewportHeight = () => {
  const sys = uni.getSystemInfoSync();
  let vh = Number(sys.windowHeight || 0);
  // #ifdef H5
  if (typeof window !== "undefined") {
    vh = Math.round(
      Number(window.visualViewport?.height || window.innerHeight || vh)
    );
  }
  // #endif
  if (!vh || vh < 200) {
    vh =
      Number(sys.screenHeight || 667) -
      Number(sys.statusBarHeight || 0) -
      Number((sys as any).navigationBarHeight || 0);
  }
  return vh;
};

const applyListLayout = () => {
  return new Promise<void>((resolve) => {
    const vh = getViewportHeight();
    pageHeight.value = vh;
    const toolbarFallback = uni.upx2px(88);
    const navbarH = isH5.value ? navbarHeight.value : 0;
    scrollViewHeight.value = Math.max(
      280,
      Math.floor(vh - navbarH - toolbarFallback)
    );

    nextTick(() => {
      const query = uni.createSelectorQuery();
      query.select(".messages-page").boundingClientRect();
      query.select(".tab-toolbar").boundingClientRect();
      query.exec((res) => {
        const pageRect = res?.[0] as UniApp.NodeInfo | undefined;
        const tabRect = res?.[1] as UniApp.NodeInfo | undefined;
        if (tabRect && typeof tabRect.bottom === "number") {
          const pageBottom = pageRect
            ? Number(pageRect.top) + Number(pageRect.height)
            : vh;
          const next = Math.floor(pageBottom - Number(tabRect.bottom));
          if (next >= 240) scrollViewHeight.value = next;
        }
        syncPageSizeByViewport();
        resolve();
      });
    });
  });
};

const estimatedCardHeight = () => Math.max(72, uni.upx2px(168) || 84);

const syncPageSizeByViewport = () => {
  const viewH = scrollViewHeight.value || getViewportHeight();
  const itemH = estimatedCardHeight();
  pageSizeByHeight.value = Math.max(10, Math.ceil(viewH / itemH) + 3);
};

const CONTENT_COLLAPSE_LEN = 72;

const isContentLong = (content?: string) => {
  const text = String(content || "");
  return text.length > CONTENT_COLLAPSE_LEN || text.includes("\n");
};

const isExpanded = (id: number) => !!expandedMap.value[id];

const toggleExpand = (item: UserMessageDTO) => {
  expandedMap.value = {
    ...expandedMap.value,
    [item.id]: !expandedMap.value[item.id],
  };
  if (item.isRead !== 1) {
    onOpenMessage(item);
  }
};

const currentTabLabel = computed(() => {
  return tabs.find((t) => t.bizType === activeBizType.value)?.label || "消息";
});

const totalUnread = computed(() => unreadMap.value.all || 0);

const unreadOf = (bizType: string) => Number(unreadMap.value[bizType] || 0);

const displayUnread = (count: number) => (count > 99 ? "99+" : String(count));

const parseUnreadList = (raw: any): Record<string, number> => {
  const list = Array.isArray(raw)
    ? raw
    : Array.isArray(raw?.data)
    ? raw.data
    : [];
  const map: Record<string, number> = {};
  list.forEach((item: any) => {
    const type = String(item?.bizType || "");
    if (!type) return;
    map[type] = Number(item.unreadCount ?? item.cnt ?? 0);
  });
  return map;
};

const normalizeList = (raw: any): UserMessageDTO[] => {
  const list = Array.isArray(raw)
    ? raw
    : Array.isArray(raw?.list)
    ? raw.list
    : Array.isArray(raw?.records)
    ? raw.records
    : [];
  return list.map((item: any) => ({
    id: Number(item.id),
    bizType: String(item.bizType || ""),
    bizId: item.bizId != null ? Number(item.bizId) : undefined,
    title: item.title,
    content: item.content,
    payload: item.payload,
    isRead: Number(item.isRead ?? 0),
    createdTime: item.createdTime,
  }));
};

// 暂不跳转业务页，仅展示消息内容
// const parsePayload = (raw?: string | Record<string, any>) => {
//   if (!raw) return null;
//   if (typeof raw === "object") return raw;
//   try {
//     return JSON.parse(raw);
//   } catch {
//     return null;
//   }
// };
//
// const navigateByPayload = (item: UserMessageDTO) => {
//   const payload = parsePayload(item.payload);
//   const type = payload?.type || item.bizType;
//   const id = payload?.id ?? item.bizId;
//   const path = payload?.path || payload?.data;
//
//   const routeMap: Record<string, string | undefined> = {
//     signal: id ? `/packages/pages/signal/detail?type=2&id=${id}` : "/packages/pages/signal/index",
//     signals: id ? `/packages/pages/signal/detail?type=1&id=${id}` : "/packages/pages/signal/strong_list",
//     strong_signal: id
//       ? `/packages/pages/signal/detail?type=1&id=${id}`
//       : "/packages/pages/signal/strong_list",
//     strategy: id ? `/pages/strategy/detail?id=${id}` : "/pages/strategy/index",
//     news: id ? `/pages/news/detail?id=${id}` : "/pages/news/news",
//     notice: "/packages/pages/notice/index",
//     order: "/pages/order/index",
//     member: "/pages/mine/plans",
//     report: id
//       ? `/packages2/pages/plan/report-detail?id=${id}`
//       : "/packages2/pages/plan/report-list",
//     url: typeof path === "string" ? path : undefined,
//   };
//
//   const targetUrl = routeMap[type];
//   if (targetUrl) {
//     uni.navigateTo({ url: targetUrl });
//   }
// };

const formatTime = (value?: string) => {
  if (!value) return "";
  const text = String(value).replace("T", " ");
  return text.length >= 16 ? text.substring(0, 16) : text;
};

const updatePageSizeByHeight = async () => {
  if (pageSizeUpdating.value) return;
  pageSizeUpdating.value = true;
  try {
    await nextTick();
    if (!pageInstance) {
      syncPageSizeByViewport();
      return;
    }
    await new Promise<void>((resolve) => {
      const query = uni.createSelectorQuery().in(pageInstance);
      query.select(".message-scroll").boundingClientRect();
      query.selectAll(".message-card").boundingClientRect();
      query.exec((res) => {
        const scrollRect = res?.[0];
        const cardRects = (res?.[1] as UniApp.NodeInfo[]) || [];
        const availableHeight = Number(scrollRect?.height || scrollViewHeight.value || 0);
        if (availableHeight > 0) {
          scrollViewHeight.value = Math.floor(availableHeight);
        }
        if (cardRects.length) {
          const cardHeight = cardRects[0]?.height || 0;
          const gap =
            cardRects.length >= 2
              ? Math.max(
                  0,
                  (cardRects[1].top || 0) -
                    (cardRects[0].top || 0) -
                    (cardRects[0].height || 0)
                )
              : uni.upx2px(16);
          const itemHeight = cardHeight + gap;
          if (itemHeight > 0 && availableHeight > 0) {
            pageSizeByHeight.value = Math.max(
              10,
              Math.ceil(availableHeight / itemHeight) + 2
            );
          }
        } else {
          syncPageSizeByViewport();
        }
        resolve();
      });
    });
  } finally {
    pageSizeUpdating.value = false;
  }
};

const isListShorterThanView = () => {
  return new Promise<boolean>((resolve) => {
    const query = uni.createSelectorQuery();
    query.select(".message-scroll").boundingClientRect();
    query.select(".message-list").boundingClientRect();
    query.exec((res) => {
      const viewH = Number(res?.[0]?.height || scrollViewHeight.value || 0);
      const listH = Number(res?.[1]?.height || 0);
      resolve(viewH > 0 && listH > 0 && listH <= viewH - 24);
    });
  });
};

const fillUntilScrollable = async () => {
  for (let i = 0; i < 6; i++) {
    if (!hasMore.value || loading.value) break;
    await nextTick();
    const shorter = await isListShorterThanView();
    if (!shorter) break;
    await onScrollToLower();
  }
};

const loadUnreadCount = async () => {
  try {
    const response = await getMessageUnreadCount();
    if (response?.code === 0) {
      unreadMap.value = parseUnreadList(response.data);
    }
  } catch (error) {
    console.error("获取未读数量失败:", error);
  }
};

const loadMessages = async (reset = false) => {
  if (loading.value) return false;
  if (!reset && !hasMore.value) return false;

  loading.value = true;
  if (reset) {
    pageNo.value = 1;
    hasMore.value = true;
  }

  try {
    const payload: {
      bizType?: string;
      page: number;
      current: number;
      size: number;
    } = {
      page: pageNo.value,
      current: pageNo.value,
      size: pageSizeByHeight.value,
    };
    if (activeBizType.value && activeBizType.value !== "all") {
      payload.bizType = activeBizType.value;
    }

    const response = await getMessageList(payload);
    if (response?.code === 0) {
      const list = normalizeList(response.data);
      if (pageNo.value === 1) {
        expandedMap.value = {};
        messageList.value = list;
      } else {
        messageList.value.push(...list);
      }
      hasMore.value = list.length >= pageSizeByHeight.value;
      return true;
    }
    if (reset) messageList.value = [];
    hasMore.value = false;
    return false;
  } catch (error) {
    console.error("获取消息列表失败:", error);
    if (reset) messageList.value = [];
    uni.showToast({ title: "消息加载失败", icon: "none" });
    return false;
  } finally {
    loading.value = false;
  }
};

const onScrollToLower = async () => {
  if (loading.value || refreshing.value || !hasMore.value) return;
  const prevPage = pageNo.value;
  pageNo.value += 1;
  const ok = await loadMessages(false);
  if (!ok) pageNo.value = prevPage;
};

const onScroll = (e: any) => {
  const scrollTop = Number(e?.detail?.scrollTop || 0);
  const scrollHeight = Number(e?.detail?.scrollHeight || 0);
  const viewH = scrollViewHeight.value;
  if (!viewH || !scrollHeight) return;
  if (scrollHeight - scrollTop - viewH <= 80) {
    onScrollToLower();
  }
};

const switchTab = async (bizType: (typeof tabs)[number]["bizType"]) => {
  if (activeBizType.value === bizType) {
    return;
  }
  activeBizType.value = bizType;
  messageList.value = [];
  await applyListLayout();
  await loadMessages(true);
  await updatePageSizeByHeight();
  await fillUntilScrollable();
};

const onRefresh = async () => {
  refreshing.value = true;
  try {
    await applyListLayout();
    await Promise.all([loadMessages(true), loadUnreadCount()]);
    await updatePageSizeByHeight();
    await fillUntilScrollable();
  } finally {
    refreshing.value = false;
  }
};

const onOpenMessage = async (item: UserMessageDTO) => {
  if (item.isRead !== 1) {
    item.isRead = 1;
    const type = item.bizType;
    if (unreadMap.value[type] > 0) {
      unreadMap.value[type] -= 1;
    }
    if (unreadMap.value.all > 0) {
      unreadMap.value.all -= 1;
    }
    try {
      await markMessageRead(item.id);
    } catch (error) {
      console.error("标记已读失败:", error);
    }
  }
  // 暂不跳转到对应业务模块
  // navigateByPayload(item);
};

const onMarkAllRead = () => {
  if (totalUnread.value <= 0 || markingAll.value) return;
  uni.showModal({
    title: "全部已读",
    content: "将把所有类型的未读消息标记为已读，是否继续？",
    success: async (res) => {
      if (!res.confirm) return;
      markingAll.value = true;
      try {
        const response = await markAllMessagesRead();
        if (response?.code === 0) {
          messageList.value = messageList.value.map((item) => ({
            ...item,
            isRead: 1,
          }));
          unreadMap.value = {};
          uni.showToast({ title: "已全部标为已读", icon: "none" });
        } else {
          uni.showToast({ title: response?.msg || "操作失败", icon: "none" });
        }
      } catch (error) {
        console.error("全部已读失败:", error);
        uni.showToast({ title: "操作失败", icon: "none" });
      } finally {
        markingAll.value = false;
      }
    },
  });
};

const goBack = () => uni.navigateBack();

onMounted(async () => {
  // #ifdef H5
  isH5.value = true;
  // #endif
  // #ifdef APP-PLUS || APP-HARMONY
  isH5.value = false;
  // #endif
  if (!isH5.value) {
    isH5.value = uni.getDeviceInfo().platform === "web";
  }

  syncPageSizeByViewport();
  await applyListLayout();
  await nextTick();
  await applyListLayout();
  await new Promise((r) => setTimeout(r, 80));
  await applyListLayout();

  // #ifdef H5
  resizeHandler = () => applyListLayout();
  window.addEventListener("resize", resizeHandler);
  window.visualViewport?.addEventListener("resize", resizeHandler);
  // #endif

  await Promise.all([loadMessages(true), loadUnreadCount()]);
  await updatePageSizeByHeight();
  await fillUntilScrollable();
});

onShow(() => {
  applyListLayout();
});

onUnmounted(() => {
  // #ifdef H5
  if (resizeHandler && typeof window !== "undefined") {
    window.removeEventListener("resize", resizeHandler);
    window.visualViewport?.removeEventListener("resize", resizeHandler);
  }
  // #endif
});
</script>

<style lang="scss" scoped>
.messages-page {
  background: #f8f9fd;
  display: flex;
  flex-direction: column;
  overflow: hidden;
  box-sizing: border-box;
}

.tab-toolbar {
  flex-shrink: 0;
  display: flex;
  align-items: flex-end;
  padding: 24rpx 16rpx 0 0;
  background: #ffffff;
}

.card-top {
  flex: 1;
  min-width: 0;
  height: 70rpx;
  border-bottom: 1rpx solid rgb(227, 225, 225);
}

.card-art {
  white-space: nowrap;
  line-height: 2.5;
  color: rgba(117, 117, 117, 1);
}

.card-body-btn,
.card-body-btn-select {
  position: relative;
  display: inline-block;
  padding-left: 50rpx;
  padding-right: 40rpx;
  font-size: 24rpx;
  color: inherit;
  flex-shrink: 0;
}

.card-body-btn {
  padding-bottom: 1rpx;
}

.card-body-btn-select {
  border-bottom: 1rpx solid #999;
}

.type-link {
  color: rgba(117, 117, 117, 1);
}

.card-body-btn-select .type-link {
  color: rgba(85, 85, 85, 1);
  font-weight: 500;
}

.tab-badge {
  position: absolute;
  top: 4rpx;
  right: 8rpx;
  min-width: 28rpx;
  height: 28rpx;
  padding: 0 6rpx;
  border-radius: 999rpx;
  background: #ff4d4f;
  color: #ffffff;
  font-size: 18rpx;
  line-height: 28rpx;
  text-align: center;
  box-sizing: border-box;
}

.read-all-action {
  flex-shrink: 0;
  margin: 0 16rpx 12rpx 8rpx;
  padding: 10rpx 22rpx;
  //   border-radius: 999rpx;
  //   background: #f5b21b;

  &.disabled {
    background: #eef1f6;
  }
}

.read-all-text {
  font-size: 22rpx;
  font-weight: 600;
  color: #9a9fa6;
  line-height: 1;
}

.read-all-action.disabled .read-all-text {
  color: #b0b6be;
}

.message-scroll {
  width: 100%;
  box-sizing: border-box;
  padding: 20rpx 24rpx 40rpx;
}

.message-card {
  position: relative;
  display: flex;
  align-items: flex-start;
  gap: 16rpx;
  background: #fff;
  border-radius: 16rpx;
  padding: 24rpx;
  margin-bottom: 16rpx;
  border: 1rpx solid #f0f2f5;

  &.unread {
    background: #fffdf8;
    border-color: #fde9b5;
  }
}

.unread-dot {
  width: 14rpx;
  height: 14rpx;
  margin-top: 12rpx;
  border-radius: 50%;
  background: #ff4d4f;
  flex-shrink: 0;
}

.message-body {
  flex: 1;
  min-width: 0;
}

.message-top {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 16rpx;
}

.message-title {
  flex: 1;
  font-size: 28rpx;
  font-weight: 600;
  color: #1a1a1a;
}

.message-time {
  flex-shrink: 0;
  font-size: 22rpx;
  color: #9aa0a6;
}

.message-content {
  margin-top: 10rpx;
  font-size: 24rpx;
  line-height: 1.5;
  color: #6c757d;
  word-break: break-word;
  white-space: pre-wrap;

  &.collapsed {
    display: -webkit-box;
    -webkit-box-orient: vertical;
    -webkit-line-clamp: 2;
    overflow: hidden;
    white-space: normal;
  }
}

.expand-toggle {
  margin-top: 8rpx;
}

.expand-toggle-text {
  font-size: 22rpx;
  color: #f5b21b;
}

.loading-state,
.empty-state {
  padding: 160rpx 40rpx;
  text-align: center;
}

.loading-text,
.empty-title {
  display: block;
  font-size: 30rpx;
  color: #6c757d;
  font-weight: 600;
}

.empty-desc {
  display: block;
  margin-top: 8rpx;
  font-size: 24rpx;
  color: #9aa0a6;
}

.load-more-state {
  padding: 16rpx 0 32rpx;
  text-align: center;
}

.load-more-text {
  font-size: 22rpx;
  color: #9aa0a6;
}

// #ifdef H5
@media screen and (min-width: 768px) {
  .messages-page.device-tablet,
  .messages-page.device-desktop {
    padding: 16px;
  }

  .message-scroll {
    max-width: 720px;
    margin: 0 auto;
    width: 100%;
  }

  .tab-toolbar {
    max-width: 720px;
    margin: 0 auto;
    width: 100%;
  }
}
// #endif
</style>
