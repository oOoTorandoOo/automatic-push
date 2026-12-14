<!-- filepath: /packages2/pages/membership/success.vue -->
<template>
  <pc-layout>
    <view class="success-page" :class="containerClass">
      <view class="success-content">
        <view class="success-icon">
          <text class="iconfont icon-icon-check"></text>
        </view>
        <text class="success-title">感谢您的反馈</text>
        <text class="success-desc">我们将尽快处理您的反馈。</text>

        <view class="actions">
          <button class="action-btn primary" @click="goToMembership">
            返回会员中心
          </button>
          <button class="action-btn" @click="goToHome">返回首页</button>
        </view>
      </view>
    </view>
  </pc-layout>
</template>

<script setup lang="ts">
import { ref, onMounted } from "vue";
import PCLayout from "@/components/pc-layout/pc-layout.vue";
import { useLayout } from "@/composables/useLayout";

const { containerClass } = useLayout();

const orderId = ref("");

onMounted(() => {
  // 获取订单ID
  const pages = getCurrentPages();
  const currentPage = pages[pages.length - 1];
  orderId.value = (currentPage as any).$route.query.orderId || "";
});

const goToMembership = () => {
  uni.redirectTo({
    // url: "/packages2/pages/membership/index",
    url: "/packages2/pages/user/user",
  });
};

const goToHome = () => {
  uni.reLaunch({
    url: "/pages/index/index",
  });
};
</script>

<style lang="scss" scoped>
.success-page {
  min-height: 100vh;
  background: #ffffff;
  display: flex;
  padding: 40rpx;
  /* align-items: center; */
  justify-content: center;

  // #ifdef H5
  @media screen and (min-width: 768px) {
    &.device-tablet,
    &.device-desktop {
      padding: 16px;
    }
  }
  // #endif
}

.success-content {
  background: white;
  border-radius: 16rpx;
  padding: 60rpx 40rpx;
  text-align: center;
  width: 100%;
}

.success-icon {
  width: 120rpx;
  height: 120rpx;
  background: #52c41a;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  margin: 0 auto 30rpx;

  .iconfont {
    font-size: 80rpx;
    color: white;
  }
}

.success-title {
  font-size: 36rpx;
  font-weight: 700;
  color: #0f1419;
  display: block;
  margin-bottom: 16rpx;
}

.success-desc {
  font-size: 28rpx;
  color: #536471;
  display: block;
  margin-bottom: 40rpx;
}

.order-info {
  background: #f7f9f9;
  border-radius: 12rpx;
  padding: 30rpx;
  margin-bottom: 40rpx;

  .info-item {
    display: flex;
    justify-content: space-between;
    align-items: center;

    .label {
      font-size: 26rpx;
      color: #536471;
    }

    .value {
      font-size: 26rpx;
      color: #0f1419;
      font-weight: 500;
    }
  }
}

.actions {
  display: flex;
  flex-direction: column;
  gap: 16rpx;

  .action-btn {
    width: 100%;
    // height: 88rpx;
    border-radius: 44rpx;
    font-size: 30rpx;
    font-weight: 700;
    border: none;

    &.primary {
      background: #1d9bf0;
      color: white;
    }

    &:not(.primary) {
      background: white;
      color: #0f1419;
      border: 2rpx solid #cfd9de;
    }
  }
}
</style>