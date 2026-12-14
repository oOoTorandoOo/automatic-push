<template>
  <z-paging
    auto-show-back-to-top
    :auto="i == index"
    ref="paging"
    v-model="dataList"
    :data-key="i"
    @query="queryList"
    :fixed="false"
    height="100%"
    :refresher-enabled="false"
    refresher-default-style="black"
    @refresherrefresh="onRefresh"
    :loading-more-enabled="true"
    :show-refresher-when-reload="true"
    :show-scrollbar="false"
  >
    <!-- 新闻列表 -->
    <view class="news-list-container">
      <!-- 加载状态 - 修改条件判断 -->
      <view v-if="isLoading && dataList.length === 0" class="loading-skeleton">
        <view v-for="n in 5" :key="n" class="skeleton-item">
          <view class="skeleton-image"></view>
          <view class="skeleton-content">
            <view class="skeleton-title"></view>
            <view class="skeleton-subtitle"></view>
            <view class="skeleton-meta"></view>
          </view>
        </view>
      </view>

      <!-- 新闻卡片列表 - 修改显示条件 -->
      <view v-else-if="dataList.length > 0" class="news-cards">
        <view
          v-for="(newsItem, newsIndex) in dataList"
          :key="newsItem.id || newsIndex"
          class="news-card-wrapper"
          @click="navigateToDetail(newsItem)"
        >
          <enhanced-news-card
            :item="newsItem"
            :index="newsIndex"
            :newsId="newsItem.id"
          />
        </view>
      </view>

      <!-- 空状态 - 确保只在非加载状态且无数据时显示 -->
      <!-- <view v-else-if="!isLoading && dataList.length === 0" class="empty-state">
        <view class="empty-icon">📰</view>
        <text class="empty-title">暂无新闻资讯</text>
        <text class="empty-subtitle">稍后再来看看吧</text>
        <button class="retry-btn" @click="retryLoad">重新加载</button>
      </view> -->
    </view>

    <!-- 自定义加载更多 -->
    <template #loadingmore>
      <view class="custom-loading-more">
        <view class="loading-spinner"></view>
        <text class="loading-text">加载更多内容...</text>
      </view>
    </template>
  </z-paging>
</template>

<script lang="ts" setup>
import { ref, watch, nextTick, shallowRef, onMounted } from "vue";
import { getArticleList } from "@/api/news";
// 导入组件
import EnhancedNewsCard from "@/components/news-card/enhanced-news-card.vue";

const props = withDefaults(
  defineProps<{
    cid: string;
    i: number;
    index: number;
  }>(),
  {
    cid: "0",
  }
);

const paging = shallowRef<any>(null);
const dataList = ref([]);
const isFirst = ref<boolean>(true);
const isLoading = ref(false);

const tryInitLoad = async () => {
  if (props.i !== props.index || !isFirst.value) return;

  await nextTick();
  if (!paging.value) return;

  isFirst.value = false;
  paging.value.reload();
};

watch(
  () => props.index,
  async () => {
    await tryInitLoad();
  },
  { immediate: true }
);

watch(
  () => paging.value,
  async (val) => {
    if (val) {
      await tryInitLoad();
    }
  }
);

const queryList = async (current: number, size: number) => {
  try {
    if (!paging.value) return;
    // 只在第一页时显示loading
    if (current === 1) {
      isLoading.value = true;
    }

    console.log("开始请求数据:", { current, size, cid: props.cid });

    const response = await getArticleList({
      cid: props.cid === "0" ? "" : props.cid,
      current,
      size: size || 10,
      delFlag: "0",
    });

    console.log("API返回数据:", response.data);

    // 处理返回的数据
    let records = [];
    if (response.code == 0 && response.data) {
      records = response.data.records;
    } else if (Array.isArray(response.data)) {
      records = response.data;
    } else {
      console.warn("API返回数据格式异常:", response.data);
      records = [];
    }

    console.log("处理后的记录数量:", records.length);

    // 完成数据加载
    paging.value.complete(records);
  } catch (e) {
    console.error("获取新闻列表失败:", e);
    paging.value.complete(false);

    // 显示错误提示
    uni.showToast({
      title: "加载失败，请重试",
      icon: "none",
      duration: 2000,
    });
  } finally {
    // 确保loading状态被重置
    isLoading.value = false;
    console.log("加载状态重置，isLoading:", false);
  }
};

// 下拉刷新
const onRefresh = () => {
  console.log("触发下拉刷新");
  paging.value?.reload();
};

// 重新加载
const retryLoad = () => {
  console.log("重新加载数据");
  isLoading.value = true; // 显示loading
  paging.value?.reload();
};

// 跳转到详情页
const navigateToDetail = (newsItem: any) => {
  console.log("点击新闻项:", newsItem);

  if (!newsItem.id) {
    console.warn("新闻项缺少ID");
    return;
  }
  //跳转到外表链接
  //   uni.navigateTo({
  //     url: `/pages/webview/webview?url=${encodeURIComponent(
  //       "https://www.sangedian.com/article/28"
  //     )}&id=${encodeURIComponent(newsItem.id || "新闻详情")}`,
  //   });
  uni.navigateTo({
    url: `/pages/news/detail?id=${newsItem.id}&title=${encodeURIComponent(
      newsItem.title || ""
    )}`,
  });
};

// 监听dataList变化，用于调试
// watch(
//   dataList,
//   (newVal) => {
//     console.log("dataList更新:", newVal.length, "条数据");
//     console.log("当前isLoading状态:", isLoading.value);
//   },
//   { deep: true }
// );
onMounted(async () => {
  await tryInitLoad();
});
</script>

<style lang="scss" scoped>
// 样式保持不变
.news-list-container {
  padding: 0 20rpx;
  background: #f3f4f6;
  min-height: 100%;
}

// 骨架屏样式
.loading-skeleton {
  padding: 20rpx 0;

  .skeleton-item {
    display: flex;
    margin-bottom: 24rpx;
    padding: 24rpx;
    background: white;
    border-radius: 16rpx;
    box-shadow: 0 2rpx 12rpx rgba(0, 0, 0, 0.06);

    .skeleton-image {
      width: 160rpx;
      height: 120rpx;
      background: linear-gradient(90deg, #f0f0f0 25%, #e0e0e0 50%, #f0f0f0 75%);
      background-size: 200% 100%;
      border-radius: 12rpx;
      animation: skeleton-loading 1.5s infinite;
      margin-right: 20rpx;
      flex-shrink: 0;
    }

    .skeleton-content {
      flex: 1;

      .skeleton-title {
        height: 32rpx;
        background: linear-gradient(
          90deg,
          #f0f0f0 25%,
          #e0e0e0 50%,
          #f0f0f0 75%
        );
        background-size: 200% 100%;
        border-radius: 4rpx;
        animation: skeleton-loading 1.5s infinite;
        margin-bottom: 16rpx;
      }

      .skeleton-subtitle {
        height: 24rpx;
        width: 80%;
        background: linear-gradient(
          90deg,
          #f0f0f0 25%,
          #e0e0e0 50%,
          #f0f0f0 75%
        );
        background-size: 200% 100%;
        border-radius: 4rpx;
        animation: skeleton-loading 1.5s infinite;
        animation-delay: 0.2s;
        margin-bottom: 20rpx;
      }

      .skeleton-meta {
        height: 20rpx;
        width: 60%;
        background: linear-gradient(
          90deg,
          #f0f0f0 25%,
          #e0e0e0 50%,
          #f0f0f0 75%
        );
        background-size: 200% 100%;
        border-radius: 4rpx;
        animation: skeleton-loading 1.5s infinite;
        animation-delay: 0.4s;
      }
    }
  }
}

// 新闻卡片容器
.news-cards {
  padding: 20rpx 0;

  .news-card-wrapper {
    margin-bottom: 24rpx;
    transition: all 0.3s ease;

    &:active {
      transform: scale(0.98);
    }

    &:last-child {
      margin-bottom: 40rpx;
    }
  }
}

// 空状态样式
.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 120rpx 40rpx;
  text-align: center;

  .empty-icon {
    font-size: 120rpx;
    margin-bottom: 30rpx;
    opacity: 0.6;
  }

  .empty-title {
    font-size: 32rpx;
    color: #333;
    font-weight: 600;
    margin-bottom: 16rpx;
  }

  .empty-subtitle {
    font-size: 28rpx;
    color: #666;
    margin-bottom: 40rpx;
  }

  .retry-btn {
    background: linear-gradient(135deg, #f5b21b, #764ba2);
    color: white;
    border: none;
    border-radius: 50rpx;
    padding: 0 40rpx;
    font-size: 28rpx;
    font-weight: 600;
    box-shadow: 0 8rpx 24rpx rgba(102, 126, 234, 0.3);

    &:active {
      transform: scale(0.95);
    }
  }
}

// 自定义加载更多样式
.custom-loading-more {
  display: flex;
  justify-content: center;
  align-items: center;
  padding: 40rpx;

  .loading-spinner {
    width: 32rpx;
    height: 32rpx;
    border: 3rpx solid #f3f3f3;
    border-top: 3rpx solid #f5b21b;
    border-radius: 50%;
    animation: spin 1s linear infinite;
    margin-right: 16rpx;
  }

  .loading-text {
    font-size: 24rpx;
    color: #666;
  }
}

// 动画
@keyframes skeleton-loading {
  0% {
    background-position: -200% 0;
  }
  100% {
    background-position: 200% 0;
  }
}

@keyframes spin {
  0% {
    transform: rotate(0deg);
  }
  100% {
    transform: rotate(360deg);
  }
}

// 响应式适配
@media screen and (max-width: 750rpx) {
  .news-list-container {
    padding: 0 16rpx;
  }

  .loading-skeleton .skeleton-item {
    padding: 20rpx;

    .skeleton-image {
      width: 140rpx;
      height: 100rpx;
    }
  }
}
</style>
