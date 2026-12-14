<template>
  <view class="suggest">
    <view class="hot-section" v-if="searchData.length">
      <view class="section-head">
        <view class="section-title">
          <view class="title-dot hot"></view>
          <text>热门搜索</text>
        </view>
      </view>
      <view class="tag-list">
        <view
          v-for="(hotItem, index) in searchData"
          :key="`hot-${index}`"
          class="keyword"
          :class="{ highlight: index < 3 }"
          @click="handleHistoreSearch(hotItem)"
        >
          {{ hotItem }}
        </view>
      </view>
    </view>

    <view class="history-section" v-if="his_search.length">
      <view class="section-head">
        <view class="section-title">
          <view class="title-dot"></view>
          <text>历史搜索</text>
        </view>
        <view class="clear-btn" @click="emit('clear')">
          <u-icon name="trash" size="14" color="#9aa0a6" />
          <text>清空</text>
        </view>
      </view>
      <view class="tag-list">
        <view
          v-for="(hisItem, index) in his_search"
          :key="`his-${index}`"
          class="keyword"
          @click="handleHistoreSearch(hisItem)"
        >
          {{ hisItem }}
        </view>
      </view>
    </view>

    <view
      class="empty-suggest"
      v-if="!searchData.length && !his_search.length"
    >
      <view class="empty-icon-wrap">
        <u-icon name="search" size="40" color="#d8dde3" />
      </view>
      <text class="empty-title">搜索合约资讯与策略</text>
      <text class="empty-desc">输入关键词，快速查找你关心的内容</text>
    </view>
  </view>
</template>

<script lang="ts" setup>
import { computed } from "vue";

const emit = defineEmits<{
  (event: "search", value: string): void;
  (event: "clear", value: void): void;
}>();

const props = withDefaults(
  defineProps<{
    hot_search?: string[];
    his_search?: string[];
  }>(),
  {
    hot_search: () => [],
    his_search: () => [],
  }
);

const searchData = computed(() => {
  return (props.hot_search || []).filter((item) => item);
});

const handleHistoreSearch = (text: string) => {
  emit("search", text);
};
</script>

<style lang="scss" scoped>
.suggest {
  min-height: 100%;
  padding: 8rpx 0 40rpx;
}

.hot-section,
.history-section {
  background: #fff;
  margin: 16rpx 20rpx 0;
  border-radius: 20rpx;
  padding: 24rpx 24rpx 28rpx;
  box-shadow: 0 8rpx 24rpx rgba(19, 23, 34, 0.04);
}

.section-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 8rpx;
}

.section-title {
  display: flex;
  align-items: center;
  gap: 10rpx;
  font-size: 30rpx;
  font-weight: 700;
  color: #1a1a2e;
}

.title-dot {
  width: 10rpx;
  height: 10rpx;
  border-radius: 50%;
  background: #f5b21b;
}

.title-dot.hot {
  background: #e74c3c;
}

.clear-btn {
  display: flex;
  align-items: center;
  gap: 6rpx;
  padding: 8rpx 4rpx;
  font-size: 24rpx;
  color: #9aa0a6;
}

.tag-list {
  display: flex;
  flex-wrap: wrap;
  gap: 16rpx;
  padding-top: 16rpx;
}

.keyword {
  max-width: 100%;
  padding: 12rpx 24rpx;
  border-radius: 32rpx;
  background: #f5f6fa;
  color: #4b5563;
  font-size: 24rpx;
  line-height: 1.4;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;

  &:active {
    background: #fff8e6;
    color: #e8a018;
  }

  &.highlight {
    background: #fff8e6;
    color: #e8a018;
    font-weight: 600;
  }
}

.empty-suggest {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 160rpx 40rpx 0;
  text-align: center;
}

.empty-icon-wrap {
  width: 120rpx;
  height: 120rpx;
  border-radius: 50%;
  background: #f5f6fa;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 24rpx;
}

.empty-title {
  font-size: 30rpx;
  font-weight: 600;
  color: #6c757d;
}

.empty-desc {
  margin-top: 10rpx;
  font-size: 24rpx;
  color: #9aa0a6;
}
</style>
