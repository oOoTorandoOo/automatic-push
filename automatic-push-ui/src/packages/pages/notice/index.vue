<template>
  <pc-layout>
    <view class="notice-page" :class="containerClass">
      <u-navbar
        v-if="isH5"
        title="系统公告"
        :autoBack="true"
        :immersive="true"
        class="custom-navbar"
      />

      <scroll-view
        scroll-y
        class="page-scroll"
        :style="{ height: scrollHeight + 'px', marginTop: navbarOffset + 'px' }"
      >
        <!-- 加载状态 -->
        <view class="loading-state" v-if="loading">
          <u-loading mode="circle" size="48" color="#f5b21b" />
          <text class="loading-text">加载中...</text>
        </view>

        <!-- 公告列表 -->
        <view class="notice-list" v-else-if="noticeList.length > 0">
          <view
            v-for="(item, index) in noticeList"
            :key="index"
            class="notice-card"
            :class="{ expanded: expandedIndex === index }"
            @click="toggleExpand(index)"
          >
            <!-- 卡片头部 -->
            <view class="card-header">
              <view class="header-left">
                <view class="notice-icon">
                  <text class="iconfont icon-tixing2"></text>
                </view>
                <view class="notice-title-section">
                  <text class="notice-title">{{ item.name }}</text>
                  <text class="notice-time" v-if="item.remark">{{
                    item.remark
                  }}</text>
                </view>
              </view>
              <view
                class="expand-arrow"
                :class="{ rotated: expandedIndex === index }"
              >
                <u-icon name="arrow-down" size="14" color="#999" />
              </view>
            </view>

            <!-- 卡片内容（展开时显示） -->
            <view class="card-body" v-if="expandedIndex === index">
              <view class="notice-content">
                <rich-text :nodes="formatContent(item.value)" />
              </view>
            </view>
          </view>
        </view>

        <!-- 空状态 -->
        <view class="empty-state" v-else>
          <view class="empty-icon">
            <u-icon name="bell" size="60" color="#e0e0e0" />
          </view>
          <text class="empty-title">暂无公告</text>
          <text class="empty-desc">当前没有新的系统公告</text>
        </view>
      </scroll-view>
    </view>
  </pc-layout>
</template>

<script setup lang="ts">
import { ref, onMounted } from "vue";
import { getDataByGroupName } from "@/api/app";
import { useLayout } from "@/composables/useLayout";
import { onLoad, onResize } from "@dcloudio/uni-app";

const { containerClass } = useLayout();

const isH5 = ref(false);
// #ifdef H5
isH5.value = true;
// #endif

const loading = ref(true);
const noticeList = ref<any[]>([]);
const expandedIndex = ref<number | null>(null);
const scrollHeight = ref(600);
const navbarOffset = ref(0);

/** 切换展开/收起 */
const toggleExpand = (index: number) => {
  expandedIndex.value = expandedIndex.value === index ? null : index;
};

/** 格式化公告内容：将换行符转为HTML换行 */
const formatContent = (content: string) => {
  if (!content) return "";
  return content
    .replace(/&/g, "&amp;")
    .replace(/</g, "&lt;")
    .replace(/>/g, "&gt;")
    .replace(/\n/g, "<br/>");
};

/** 获取公告数据 */
const fetchNotices = async () => {
  loading.value = true;
  try {
    const res = await getDataByGroupName("system_notice");
    if (res && res.data) {
      noticeList.value = Array.isArray(res.data) ? res.data : [];
      if (noticeList.value.length > 0) {
        expandedIndex.value = 0;
      }
    }
  } catch (error) {
    console.error("获取系统公告失败:", error);
    uni.showToast({ title: "获取公告失败", icon: "none" });
  } finally {
    loading.value = false;
  }
};

/** 计算滚动区域高度 */
const calcScrollHeight = () => {
  const systemInfo = uni.getWindowInfo();
  const statusBarHeight = isH5.value ? systemInfo.statusBarHeight || 0 : 0;
  const navHeight = isH5.value ? 44 : 0;
  navbarOffset.value = statusBarHeight + navHeight;
  scrollHeight.value = systemInfo.windowHeight - navbarOffset.value;

  if (scrollHeight.value < 300) {
    scrollHeight.value = 300;
  }
};

onLoad(() => {
  calcScrollHeight();
  fetchNotices();
});

onMounted(() => {
  calcScrollHeight();
});

onResize(() => {
  calcScrollHeight();
});
</script>

<style lang="scss" scoped>
.notice-page {
  min-height: 100vh;
  background: #f5f7fa;
  width: 100%;
  box-sizing: border-box;
  overflow-x: hidden;
}

/* 自定义导航栏样式 - 覆盖返回图标大小 */
.custom-navbar {
  :deep([class*="icon"]) {
    font-size: 20px !important;
  }
}

.page-scroll {
  padding: 24rpx;
  width: 100%;
  box-sizing: border-box;
}

/* 加载状态 */
.loading-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding-top: 200rpx;

  .loading-text {
    margin-top: 20rpx;
    font-size: 28rpx;
    color: #999;
  }
}

/* 公告列表 */
.notice-list {
  display: flex;
  flex-direction: column;
  gap: 24rpx;
  //   margin-top: 80rpx;
}

/* 公告卡片 */
.notice-card {
  background: #ffffff;
  border-radius: 20rpx;
  padding: 32rpx;
  box-sizing: border-box;
  box-shadow: 0 2rpx 16rpx rgba(0, 0, 0, 0.06);
  transition: all 0.3s ease;
  overflow: hidden;

  &.expanded {
    box-shadow: 0 4rpx 24rpx rgba(245, 178, 27, 0.15);
    // border: 1rpx solid rgba(245, 178, 27, 0.2);
  }

  &:active {
    transform: scale(0.99);
  }
}

.card-header {
  display: flex;
  align-items: center;
  justify-content: space-between;

  .header-left {
    display: flex;
    align-items: center;
    flex: 1;
    min-width: 0;
  }
}

.notice-icon {
  width: 72rpx;
  height: 72rpx;
  border-radius: 16rpx;
  background: linear-gradient(135deg, #fff8e6, #fff0c2);
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 24rpx;
  flex-shrink: 0;

  .iconfont {
    font-size: 36rpx;
    color: #f5b21b;
  }
}

.notice-title-section {
  flex: 1;
  min-width: 0;

  .notice-title {
    font-size: 30rpx;
    font-weight: 600;
    color: #131722;
    display: block;
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
  }

  .notice-time {
    font-size: 24rpx;
    color: #999;
    margin-top: 6rpx;
    display: block;
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
  }
}

.expand-arrow {
  transition: transform 0.3s ease;
  padding: 10rpx;

  &.rotated {
    transform: rotate(180deg);
  }
}

/* 卡片内容 */
.card-body {
  margin-top: 24rpx;
  padding: 10rpx;
  border-top: 1rpx solid #f0f2f5;
  animation: slideDown 0.3s ease;
}

@keyframes slideDown {
  from {
    opacity: 0;
    max-height: 0;
  }
  to {
    opacity: 1;
    max-height: 1000rpx;
  }
}

.notice-content {
  font-size: 24rpx;
  color: #444;
  line-height: 2;
  word-break: break-word;
  overflow: hidden;
}

/* 空状态 */
.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding-top: 260rpx;

  .empty-icon {
    margin-bottom: 30rpx;
  }

  .empty-title {
    font-size: 32rpx;
    font-weight: 600;
    color: #999;
    margin-bottom: 12rpx;
  }

  .empty-desc {
    font-size: 26rpx;
    color: #bbb;
  }
}

/* PC端适配 */
.device-desktop,
.device-tablet {
  .page-scroll {
    padding: 32rpx 48rpx;
  }

  .notice-card {
    padding: 40rpx;
    border-radius: 24rpx;

    &:hover {
      box-shadow: 0 4rpx 24rpx rgba(0, 0, 0, 0.1);
      cursor: pointer;
    }
  }
}
</style>
