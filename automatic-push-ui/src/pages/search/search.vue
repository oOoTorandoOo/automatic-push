<template>
  <pc-layout>
    <view class="search-page" :class="containerClass">
      <view class="search-header">
        <view class="back-btn" v-if="isH5" @click="goBack">
          <u-icon name="arrow-left" size="18" color="#131722" />
        </view>
        <view class="search-box" :class="{ focused: inputFocused }">
          <u-icon name="search" size="16" color="#c0c4cc" />
          <input
            class="search-input"
            type="text"
            confirm-type="search"
            :focus="autoFocus"
            :placeholder="placeholder"
            v-model="keyword"
            @confirm="handleSearch(keyword)"
            @focus="inputFocused = true"
            @blur="inputFocused = false"
            @input="onKeywordInput"
          />
          <view v-if="keyword" class="clear-icon" @click.stop="clearKeyword">
            <u-icon name="close-circle-fill" size="16" color="#cfd4da" />
          </view>
        </view>
        <view
          class="action-btn"
          :class="{ active: !!keyword.trim() }"
          @click="handleSearch(keyword)"
        >
          <text>{{ keyword.trim() ? "搜索" : "取消" }}</text>
        </view>
      </view>

      <suggest
        v-if="!search.searching"
        :hot_search="search.hot_search"
        :his_search="search.his_search"
        @search="handleSearch"
        @clear="handleClear"
      />

      <scroll-view
        v-else
        class="result-scroll"
        scroll-y
        :style="{ height: resultHeight + 'px' }"
        :show-scrollbar="false"
        @scrolltolower="loadMore"
        :lower-threshold="80"
      >
        <view v-if="search.result.length" class="result-list">
          <view
            v-for="item in search.result"
            :key="item.id"
            class="result-card"
          >
            <news-card :item="item" :newsId="item.id"></news-card>
          </view>
          <view class="list-status">
            <text v-if="loading">加载中...</text>
            <text v-else-if="noMore">没有更多了</text>
          </view>
        </view>
        <view v-else-if="loading" class="empty-state">
          <u-loading-icon mode="spinner" size="24" />
          <text class="empty-desc">正在搜索...</text>
        </view>
        <view v-else class="empty-state">
          <u-icon name="search" size="40" color="#d8dde3" />
          <text class="empty-title">未找到相关内容</text>
          <text class="empty-desc">换个关键词再试试</text>
        </view>
      </scroll-view>
    </view>
  </pc-layout>
</template>

<script lang="ts" setup>
import { onMounted, reactive, ref } from "vue";
import Suggest from "./component/suggest.vue";
import { HISTORY } from "@/enums/cacheEnums";
import { getArticleList } from "@/api/news";
import cache from "@/utils/cache";
import PCLayout from "@/components/pc-layout/pc-layout.vue";
import { useLayout } from "@/composables/useLayout";

const { containerClass } = useLayout();

interface Search {
  hot_search: string[];
  his_search: string[];
  result: any[];
  searching: boolean;
}

const isH5 = ref(false);
const autoFocus = ref(false);
const inputFocused = ref(false);
const loading = ref(false);
const noMore = ref(false);
const pageNo = ref(1);
const pageSize = 10;
const resultHeight = ref(500);
const placeholder = "搜索资讯、报告";
const search = reactive<Search>({
  hot_search: [],
  his_search: [],
  result: [],
  searching: false,
});
const keyword = ref("");

const goBack = () => {
  uni.navigateBack();
};

const saveHistory = (value: string) => {
  if (!value) return;
  const next = search.his_search.filter((item) => item !== value);
  next.unshift(value);
  search.his_search = next.slice(0, 20);
  cache.set(HISTORY, search.his_search);
};

const extractRecords = (res: any): any[] => {
  const payload = res?.data ?? res;
  if (Array.isArray(payload)) return payload;
  if (Array.isArray(payload?.records)) return payload.records;
  if (Array.isArray(payload?.list)) return payload.list;
  if (Array.isArray(payload?.data)) return payload.data;
  return [];
};

const fetchList = async (reset = false) => {
  if (loading.value) return;
  if (!reset && noMore.value) return;
  loading.value = true;
  if (reset) {
    pageNo.value = 1;
    noMore.value = false;
  }
  try {
    const res: any = await getArticleList({
      title: keyword.value,
      current: pageNo.value,
      size: pageSize,
    });
    const records = extractRecords(res);
    if (pageNo.value === 1) {
      search.result = records;
    } else {
      search.result = search.result.concat(records);
    }
    noMore.value = records.length < pageSize;
  } catch (e) {
    console.log("搜索失败=>", e);
    if (pageNo.value === 1) search.result = [];
    uni.showToast({ title: "搜索失败，请重试", icon: "none" });
  } finally {
    loading.value = false;
  }
};

const handleSearch = (value: string) => {
  const nextKeyword = (value || "").trim();
  if (!nextKeyword) {
    if (search.searching) {
      search.searching = false;
      search.result = [];
      return;
    }
    goBack();
    return;
  }
  keyword.value = nextKeyword;
  saveHistory(nextKeyword);
  search.searching = true;
  fetchList(true);
};

const loadMore = () => {
  if (loading.value || noMore.value || !search.searching) return;
  pageNo.value += 1;
  fetchList();
};

const onKeywordInput = () => {
  if (!keyword.value && search.searching) {
    search.searching = false;
    search.result = [];
  }
};

const clearKeyword = () => {
  keyword.value = "";
  search.searching = false;
  search.result = [];
};

const getHotSearchFunc = async () => {
  try {
    search.hot_search = [];
  } catch (e) {
    console.log("获取热门搜索失败=>", e);
  }
};

const handleClear = async (): Promise<void> => {
  const resModel: any = await uni.showModal({
    title: "温馨提示",
    content: "是否清空历史记录？",
  });
  if (resModel.confirm) {
    cache.set(HISTORY, "");
    search.his_search = [];
  }
};

const calcHeights = () => {
  uni.getSystemInfo({
    success: (res) => {
      resultHeight.value = Math.max(320, res.windowHeight - 52);
    },
  });
};

onMounted(() => {
  try {
    const platform = uni.getDeviceInfo().platform;
    isH5.value = platform === "web";
  } catch {}
  autoFocus.value = true;
  calcHeights();
  getHotSearchFunc();
  search.his_search = cache.get(HISTORY) || [];
});
</script>

<style lang="scss" scoped>
.search-page {
  min-height: 100vh;
  background: #f5f6fa;
}

.search-header {
  position: sticky;
  top: 0;
  z-index: 20;
  display: flex;
  align-items: center;
  gap: 12rpx;
  padding: 16rpx 20rpx;
  background: #fff;
  border-bottom: 1rpx solid #f0f2f5;
}

.back-btn {
  width: 56rpx;
  height: 56rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.search-box {
  flex: 1;
  min-width: 0;
  height: 72rpx;
  display: flex;
  align-items: center;
  gap: 10rpx;
  padding: 0 20rpx;
  background: #f5f6fa;
  border-radius: 36rpx;
  border: 1rpx solid transparent;

  &.focused {
    background: #fffbf0;
    border-color: #f5b21b;
  }
}

.search-input {
  flex: 1;
  min-width: 0;
  height: 72rpx;
  font-size: 28rpx;
  color: #131722;
  background: transparent;
  border: none;
}

.clear-icon {
  padding: 8rpx;
}

.action-btn {
  flex-shrink: 0;
  padding: 0 8rpx;
  font-size: 28rpx;
  color: #6c757d;

  &.active {
    color: #e8a018;
    font-weight: 600;
  }
}

.result-scroll {
  width: 100%;
}

.result-list {
  padding-bottom: 40rpx;
}

.result-card {
  background: #fff;
  border-radius: 16rpx;
  overflow: hidden;
  margin: 16rpx 20rpx 0;
  box-shadow: 0 8rpx 24rpx rgba(19, 23, 34, 0.04);
}

.list-status {
  padding: 24rpx 0 12rpx;
  text-align: center;
  font-size: 24rpx;
  color: #9aa0a6;
}

.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 160rpx 40rpx 0;
  text-align: center;
}

.empty-title {
  margin-top: 16rpx;
  font-size: 30rpx;
  font-weight: 600;
  color: #6c757d;
}

.empty-desc {
  margin-top: 10rpx;
  font-size: 24rpx;
  color: #9aa0a6;
}

// #ifdef H5
@media screen and (min-width: 768px) {
  .search-page.device-tablet,
  .search-page.device-desktop {
    max-width: 780px;
    margin: 0 auto;
  }
}
// #endif
</style>
