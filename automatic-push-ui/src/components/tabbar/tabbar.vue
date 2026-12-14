<template>
  <view class="custom-tabbar">
    <!-- 左侧两个导航 -->
    <view
      v-for="(tab, index) in leftTabs"
      :key="tab.key"
      class="tabbar-item"
      :class="{ active: isActive(tab.key) }"
      @click="navigateTab(tab.url, tab.key, index)"
    >
      <text class="iconfont" :class="tab.icon"></text>
      <text class="tabbar-label">{{ tab.label }}</text>
    </view>

    <!-- 中间核心模块 -->
    <view
      class="tabbar-item center-item"
      :class="{ active: isActive(centerTab.key) }"
      @click="navigateTab(centerTab.url, centerTab.key, 2)"
    >
      <view class="center-icon-wrapper">
        <!-- 背景图片 -->
        <image
          src="/static/images/logo/logo.png"
          class="center-bg-image"
          mode="aspectFill"
        />
        <text class="iconfont center-icon" :class="centerTab.icon"></text>
        <!-- 可选的呼吸灯效果 -->
        <view class="pulse-ring"></view>
      </view>
      <!-- 移除中心模块的文字标签 -->
    </view>

    <!-- 右侧两个导航 -->
    <view
      v-for="(tab, index) in rightTabs"
      :key="tab.key"
      class="tabbar-item"
      :class="{ active: isActive(tab.key) }"
      @click="navigateTab(tab.url, tab.key, index + 3)"
    >
      <text class="iconfont" :class="tab.icon"></text>
      <text class="tabbar-label">{{ tab.label }}</text>
    </view>
  </view>
</template>

<script lang="ts" setup>
import { ref, computed, onMounted, nextTick } from "vue";
import { onShow as onPageShow } from "@dcloudio/uni-app";
import { useAppStore } from "@/stores/app";
import { storeToRefs } from "pinia";
// 获取全局配置
const appStore = useAppStore();
const { isAuditMode } = storeToRefs(appStore);

// 当前选中tab索引
const currentTabIndex = ref(0);

// tab配置 - 拆分为左右和中心
const leftTabs = [
  {
    key: "index",
    label: "首页",
    icon: "icon-a-shouyeshuxing1shouye-xuanze",
    url: "/pages/index/index",
  },
  {
    key: "signal",
    label: "策略",
    icon: "icon-jiaoyicelve",
    url: "/pages/strategy/index",
  },
];

// 中间核心模块 - 您可以根据实际业务修改
const centerTab = {
  key: "trading",
  label: "信号",
  icon: "icon-jiaoyi", // 请替换为实际的交易图标
  url: "/packages/pages/signal/index",
};

const rightTabs = [
  {
    key: "news",
    label: !isAuditMode.value ? "行情分析" : "资讯",
    icon: "icon-zixun",
    url: "/packages2/pages/article/ArticleList",
  },
  {
    key: "user",
    label: "我的",
    icon: "icon-wode2",
    url: "/packages2/pages/user/user",
  },
];

// 合并所有tabs用于索引计算
const allTabs = [...leftTabs, centerTab, ...rightTabs];

// 当前tab的key
const currentTab = computed(() => {
  return allTabs[currentTabIndex.value]?.key || "index";
});

// 判断是否激活
const isActive = (tabKey: string) => {
  return currentTab.value === tabKey;
};

// 页面路径映射 - 更新索引
const pageMap: Record<string, number> = {
  "/pages/index/index": 0,
  "pages/index/index": 0,
  "/pages/strategy/index": 1, // 新增交易页面
  "pages/strategy/index": 1,
  "/packages/pages/signal/index": 2,
  "packages/pages/signal/index": 2,
  "/packages2/pages/article/ArticleList": 3,
  "packages2/pages/article/ArticleList": 3,
  "/packages2/pages/user/user": 4,
  "packages2/pages/user/user": 4,
};

// 导航切换
const navigateTab = (url: string, tabKey: string, index: number) => {
  console.log("点击导航:", tabKey, "索引:", index);

  currentTabIndex.value = index;

  uni.reLaunch({
    url: url,
    success: () => {
      console.log("跳转成功:", url);
    },
    fail: (err) => {
      console.log("switchTab失败，使用navigateTo:", err);
      uni.navigateTo({ url: url });
    },
  });
};

// 更新当前tab状态
const updateCurrentTab = () => {
  try {
    const pages = getCurrentPages();
    if (pages.length > 0) {
      const currentPage = pages[pages.length - 1];
      let currentRoute = currentPage.route;

      if (!currentRoute.startsWith("/")) {
        currentRoute = "/" + currentRoute;
      }

      //   console.log("当前路由:", currentRoute);

      const tabIndex = pageMap[currentRoute];
      if (tabIndex !== undefined && tabIndex !== currentTabIndex.value) {
        currentTabIndex.value = tabIndex;
        console.log("更新tabIndex为:", tabIndex);
      }
    }
  } catch (error) {
    console.error("获取当前页面失败:", error);
    currentTabIndex.value = 0;
  }
};

onMounted(() => {
  updateCurrentTab();
});

onPageShow(() => {
  nextTick(() => {
    updateCurrentTab();
  });
});

defineExpose({
  updateCurrentTab,
  currentTab,
});
</script>

<style lang="scss">
.custom-tabbar {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  background: rgba(255, 255, 255, 0.98);
  backdrop-filter: blur(20rpx);
  border-top: 1rpx solid rgba(0, 0, 0, 0.08);
  display: flex;
  align-items: center;
  justify-content: space-around;
  box-shadow: 0 -4rpx 32rpx rgba(0, 0, 0, 0.1);
  z-index: 1000;
  //   height: 120rpx;
  /* 安全区域适配：在固定高度基础上增加底部安全区域 */
  padding-bottom: env(safe-area-inset-bottom);
  padding-bottom: constant(safe-area-inset-bottom);

  /* PC 端适配：限制宽度并居中 */
  // #ifdef H5
  @media screen and (min-width: 768px) {
    max-width: 600px;
    margin: 0 auto;
    border-radius: 16px 16px 0 0;
    box-shadow: 0 -2px 16px rgba(0, 0, 0, 0.1);
  }

  @media screen and (min-width: 1024px) {
    max-width: 800px;
  }

  @media screen and (min-width: 1920px) {
    max-width: 1000px;
  }
  // #endif

  .tabbar-item {
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    position: relative;
    transition: all 0.3s ease;
    padding: 20rpx 8rpx 20rpx 8rpx;
    cursor: pointer;
    flex: 1;

    height: 100%;

    &:active {
      transform: scale(0.95);
    }

    // 普通导航项样式
    &:not(.center-item) {
      .iconfont {
        font-family: "iconfont" !important;
        font-size: 44rpx !important;
        font-style: normal !important;
        font-weight: normal !important;
        -webkit-font-smoothing: antialiased;
        -moz-osx-font-smoothing: grayscale;
        margin-bottom: 4rpx;
        transition: all 0.3s ease;
        color: #999 !important;
        display: block !important;
        line-height: 1 !important;
        text-align: center !important;

        &::before {
          display: inline-block !important;
        }
      }

      .tabbar-label {
        font-size: 18rpx;
        color: #999;
        font-weight: 500;
        transition: all 0.3s ease;
        text-align: center;
        margin-top: 2rpx;
      }

      // 激活状态
      &.active {
        .iconfont {
          color: #f5b21b !important;
          transform: scale(1.1);
          text-shadow: 0 0 8rpx rgba(102, 126, 234, 0.3);
        }

        .tabbar-label {
          color: #f5b21b;
          font-weight: 600;
        }
      }

      // 悬停效果
      &:hover:not(.active) {
        .iconfont {
          color: #f5b21b !important;
          opacity: 0.8;
        }

        .tabbar-label {
          color: #f5b21b;
          opacity: 0.8;
        }
      }
    }

    // 中心核心模块特殊样式
    &.center-item {
      padding: 6rpx 8rpx;

      .center-icon-wrapper {
        position: relative;
        display: flex;
        align-items: center;
        justify-content: center;
        width: 80rpx;
        height: 80rpx;
        border-radius: 50%;
        // box-shadow: 0 6rpx 20rpx rgba(102, 126, 234, 0.4);
        box-shadow: 0 0.25rem 0.75rem #4caf50;
        transition: all 0.3s ease;
        overflow: hidden; // 确保图片不溢出圆形容器

        // 背景图片
        .center-bg-image {
          position: absolute;
          top: 0;
          left: 0;
          width: 100%;
          height: 100%;
          z-index: 1;
        }

        .center-icon {
          font-family: "iconfont" !important;
          font-size: 48rpx !important;
          color: white !important;
          font-style: normal !important;
          font-weight: normal !important;
          -webkit-font-smoothing: antialiased;
          -moz-osx-font-smoothing: grayscale;
          z-index: 2;
          text-shadow: 0 1rpx 3rpx rgba(0, 0, 0, 0.3); // 添加阴影确保图标可见

          &::before {
            display: inline-block !important;
          }
        }

        // 呼吸灯效果
        .pulse-ring {
          position: absolute;
          top: -4rpx;
          left: -4rpx;
          right: -4rpx;
          bottom: -4rpx;
          border: 2rpx solid rgba(102, 126, 234, 0.3);
          border-radius: 50%;
          animation: centerPulse 2s ease-in-out infinite;
          z-index: 3;
        }
      }

      // 激活状态
      &.active {
        .center-icon-wrapper {
          transform: scale(1.1);
          //   box-shadow: 0 8rpx 24rpx rgba(102, 126, 234, 0.6);
        }
      }

      // 按下效果
      &:active {
        .center-icon-wrapper {
          transform: scale(0.9);
        }
      }
    }

    // 信号徽章
    .signal-badge {
      position: absolute;
      top: 6rpx;
      right: 12rpx;
      background: linear-gradient(135deg, #ff4757, #ff3838);
      color: white;
      font-size: 16rpx;
      font-weight: 600;
      padding: 3rpx 6rpx;
      border-radius: 12rpx;
      min-width: 20rpx;
      height: 20rpx;
      display: flex;
      align-items: center;
      justify-content: center;
      box-shadow: 0 2rpx 8rpx rgba(255, 71, 87, 0.4);
      animation: pulse 2s infinite;
    }
  }
}

// 中心按钮呼吸灯动画
@keyframes centerPulse {
  0% {
    transform: scale(1);
    opacity: 1;
  }
  50% {
    transform: scale(1.05);
    opacity: 0.8;
  }
  100% {
    transform: scale(1);
    opacity: 1;
  }
}

// 原有的脉冲动画
@keyframes pulse {
  0% {
    transform: scale(1);
    box-shadow: 0 2rpx 8rpx rgba(255, 71, 87, 0.4);
  }
  50% {
    transform: scale(1.05);
    box-shadow: 0 4rpx 16rpx rgba(255, 71, 87, 0.6);
  }
  100% {
    transform: scale(1);
    box-shadow: 0 2rpx 8rpx rgba(255, 71, 87, 0.4);
  }
}
</style>