<template>
  <view class="empty-page">
    <view class="empty-content">
      <!-- 404 图片 -->
      <image
        class="empty-image"
        src="https://yshan.oss-cn-shanghai.aliyuncs.com/static/images/not%20found.png"
        mode="aspectFit"
      />
      <!-- 错误信息 -->
      <view class="empty-text">
        <text class="empty-title">{{ errorTitle }}</text>
        <text class="empty-desc" v-if="errorMsg">{{ errorMsg }}</text>
      </view>
      <!-- 返回按钮 -->
      <view class="empty-btn" @click="handleBack">
        <text class="empty-btn-text">{{ btnText }}</text>
      </view>
    </view>
  </view>
</template>

<script setup lang="ts">
import { ref } from "vue";
import { onLoad } from "@dcloudio/uni-app";

const errorTitle = ref("页面不存在");
const errorMsg = ref("");
const btnText = ref("返回上一页");

onLoad((options: any) => {
  // 从 URL 参数中获取错误信息
  if (options.msg) {
    errorMsg.value = decodeURIComponent(options.msg);
  } else if (options.message) {
    errorMsg.value = decodeURIComponent(options.message);
  } else if (options.error) {
    errorMsg.value = decodeURIComponent(options.error);
  }

  // 自定义标题
  if (options.title) {
    errorTitle.value = decodeURIComponent(options.title);
  }

  // 自定义按钮文字
  if (options.btnText) {
    btnText.value = decodeURIComponent(options.btnText);
  }
});

const handleBack = () => {
  // 尝试返回上一页，如果没有上一页则跳转到首页
  const pages = getCurrentPages();
  if (pages.length > 1) {
    uni.navigateBack({
      delta: 1,
      fail: () => {
        uni.switchTab({
          url: "/pages/index/index",
        });
      },
    });
  } else {
    uni.switchTab({
      url: "/pages/index/index",
    });
  }
};
</script>

<style lang="scss" scoped>
.empty-page {
  display: flex;
  align-items: center;
  justify-content: center;
  min-height: 100vh;
  background-color: #fff;
  padding: 40rpx;
}

.empty-content {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
}

.empty-image {
  width: 360rpx;
  height: 360rpx;
  margin-bottom: 40rpx;
}

.empty-text {
  display: flex;
  flex-direction: column;
  align-items: center;
  margin-bottom: 60rpx;
}

.empty-title {
  font-size: 32rpx;
  font-weight: 600;
  color: #333;
  margin-bottom: 16rpx;
}

.empty-desc {
  font-size: 26rpx;
  color: #999;
  text-align: center;
  line-height: 1.6;
  padding: 0 40rpx;
}

.empty-btn {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 320rpx;
  height: 80rpx;
  border-radius: 40rpx;
  background: linear-gradient(135deg, #f5b21b, #f5b21b);
  box-shadow: 0 8rpx 24rpx rgba(21, 101, 192, 0.3);
}

.empty-btn-text {
  font-size: 28rpx;
  font-weight: 500;
  color: #fff;
}
</style>
