<template>
  <pc-layout>
    <view class="success-page" :class="containerClass">
      <!-- 导航栏 -->
      <u-navbar
        v-if="isH5"
        left-icon="arrow-left"
        @left-click="goToBusiness"
        title="支付成功"
        :background="{ backgroundColor: '#ffffff' }"
        :border="{ bottom: '1rpx solid #f0f0f0' }"
        class="custom-navbar"
      />

      <view class="success-content">
        <!-- 成功图标 -->
        <view class="success-icon-wrapper">
          <view class="success-icon">
            <text class="iconfont icon-icon-check"></text>
          </view>
        </view>

        <!-- 成功文案 -->
        <text class="success-title">支付成功</text>
        <text class="success-desc">{{ successDesc }}</text>

        <!-- 成功操作 -->
        <view class="success-actions">
          <button class="action-btn primary" @click="goToBusiness">
            {{ returnLabel }}
          </button>
          <button class="action-btn secondary" @click="goHome">返回首页</button>
        </view>
      </view>
    </view>
  </pc-layout>
</template>

<script setup lang="ts">
import { computed, onMounted, onUnmounted, ref } from "vue";
import { onBackPress } from "@dcloudio/uni-app";
import { useLayout } from "@/composables/useLayout";
import {
  PAY_HOME_URL,
  clearPaySuccessContext,
  navigateToBusiness,
  readPaySuccessContext,
  type PaySuccessContext,
} from "@/api/pay";

const { containerClass } = useLayout();

const isH5 = computed(() => {
  // #ifdef H5
  return true;
  // #endif
  // #ifndef H5
  return false;
  // #endif
});

const fallbackCtx: PaySuccessContext = {
  scene: "REPORT_SUBSCRIBE",
  desc: "支付已完成",
  returnLabel: "返回首页",
  returnUrl: PAY_HOME_URL,
};

const ctx = ref<PaySuccessContext>(readPaySuccessContext() || fallbackCtx);

const successDesc = computed(() => ctx.value.desc);
const returnLabel = computed(() => ctx.value.returnLabel);

let leaving = false;

const goToBusiness = () => {
  if (leaving) return;
  leaving = true;
  const returnUrl = ctx.value.returnUrl;
  clearPaySuccessContext();
  navigateToBusiness(returnUrl);
};

const goHome = () => {
  if (leaving) return;
  leaving = true;
  clearPaySuccessContext();
  navigateToBusiness();
};

onBackPress(() => {
  goToBusiness();
  return true;
});

let popstateHandler: (() => void) | null = null;

onMounted(() => {
  ctx.value = readPaySuccessContext() || fallbackCtx;

  // #ifdef H5
  try {
    window.history.pushState({ paySuccess: true }, "", window.location.href);
    popstateHandler = () => {
      goToBusiness();
    };
    window.addEventListener("popstate", popstateHandler);
  } catch {
    // ignore
  }
  // #endif
});

onUnmounted(() => {
  // #ifdef H5
  if (popstateHandler) {
    try {
      window.removeEventListener("popstate", popstateHandler);
    } catch {
      // ignore
    }
  }
  // #endif
});
</script>

<style lang="scss" scoped>
/* 自定义导航栏样式 - 覆盖返回图标大小 */
.custom-navbar {
  :deep([class*="icon"]) {
    font-size: 20px !important;
  }
}

.success-page {
  min-height: 100vh;
  background: #f5f6f8;
}

.success-content {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding-top: 160rpx;

  .success-icon-wrapper {
    margin-bottom: 40rpx;

    .success-icon {
      width: 140rpx;
      height: 140rpx;
      border-radius: 50%;
      background: linear-gradient(135deg, #07c160, #06ad56);
      display: flex;
      align-items: center;
      justify-content: center;
      box-shadow: 0 8rpx 32rpx rgba(7, 193, 96, 0.3);

      .iconfont {
        font-size: 72rpx;
        color: #fff;
      }
    }
  }

  .success-title {
    font-size: 44rpx;
    font-weight: 700;
    color: #1a1a1a;
    margin-bottom: 16rpx;
  }

  .success-desc {
    font-size: 28rpx;
    color: #999;
    margin-bottom: 80rpx;
  }

  .success-actions {
    width: 100%;
    padding: 0 64rpx;
    display: flex;
    flex-direction: column;
    gap: 24rpx;

    .action-btn {
      width: 100%;
      height: 86rpx;
      line-height: 86rpx;
      text-align: center;
      border-radius: 48rpx;
      font-size: 32rpx;
      font-weight: 600;
      border: none;

      &.primary {
        background: linear-gradient(135deg, #f5b21b, #e09600);
        color: #fff;
        box-shadow: 0 8rpx 24rpx rgba(245, 178, 27, 0.35);

        &:active {
          transform: scale(0.98);
          opacity: 0.9;
        }
      }

      &.secondary {
        background: #fff;
        color: #666;
        border: 2rpx solid #e0e0e0;

        &:active {
          background: #f5f5f5;
        }
      }
    }
  }
}

// #ifdef H5
@media screen and (min-width: 768px) {
  .success-page {
    .success-content {
      max-width: 600px;
      margin: 0 auto;
    }
  }
}
// #endif
</style>
