<template>
  <view class="privacy-container">
    <!-- 顶部导航 -->
    <view class="nav-bar" v-if="isH5">
      <view class="nav-back" @click="goBack">
        <text class="icon">←</text>
        <text>返回</text>
      </view>
      <text class="nav-title">隐私政策</text>
      <view class="nav-placeholder"></view>
    </view>

    <!-- 协议内容 -->
    <scroll-view class="content-scroll" scroll-y>
      <view class="privacy-content">
        <view class="header-section">
          <text class="title">隐私政策</text>
          <text class="update-time">最后更新日期：{{ currentDate }}</text>
        </view>

        <view class="section">
          <text class="section-text">
            {{ appName }} 由 {{
              developerName
            }}（以下简称"我们"）开发并运营。我们非常重视用户的隐私保护。本隐私政策旨在向您说明我们如何收集、使用、存储、共享和保护您的个人信息，以及您如何行使您的隐私权利。
          </text>
        </view>

        <view class="section">
          <text class="section-title">开发者信息</text>
          <text class="section-text">开发者名称：{{ developerName }}</text>
          <text class="section-text">应用名称：{{ appName }}</text>
          <text class="section-text">联系邮箱：{{ serviceEmail }}</text>
        </view>

        <view class="section">
          <text class="section-title">一、信息收集</text>
          <text class="section-subtitle">1.1 账户信息</text>
          <text class="section-text">
            当您注册账户时，我们会收集您的手机号码或邮箱地址等必要信息。当修改用户头像时，需要上传照片信息，我们将会使用您的相册。
          </text>

          <text class="section-subtitle">1.2 设备信息</text>
          <text class="section-text">
            为保障服务安全稳定运行，我们会收集设备型号、操作系统版本、唯一设备标识符等信息。
          </text>

          <text class="section-subtitle">1.3 使用数据</text>
          <text class="section-text">
            我们会记录您使用本软件的功能、页面浏览、点击操作等行为信息，用于优化服务体验。
          </text>
        </view>

        <view class="section">
          <text class="section-title">二、信息使用</text>
          <text class="section-text">
            2.1 为您提供核心的交易策略分析、信号提醒服务。
          </text>
          <text class="section-text"> 2.2 优化产品功能，提升用户体验。 </text>
          <text class="section-text"> 2.3 保障账户安全，防范欺诈行为。 </text>
          <text class="section-text"> 2.4 在法律要求时履行我们的义务。 </text>
        </view>

        <view class="section">
          <text class="section-title">三、信息共享</text>
          <text class="section-text">
            我们不会将您的个人信息出售给第三方。仅在以下情况下，我们可能会共享信息：
          </text>
          <text class="section-text"> • 获得您的明确授权 </text>
          <text class="section-text"> • 为提供您要求的服务所必需 </text>
          <text class="section-text"> • 遵守法律法规或政府机关要求 </text>
          <text class="section-text"> • 保护我们或他人的合法权益 </text>
        </view>

        <view class="section">
          <text class="section-title">四、数据安全</text>
          <text class="section-text">
            我们采用行业标准的安全防护措施，包括加密技术、访问控制等，保护您的个人信息不被未经授权的访问、使用或泄漏。
          </text>
        </view>

        <view class="section">
          <text class="section-title">五、您的权利</text>
          <text class="section-text">
            您有权访问、更正、删除您的个人信息，以及注销账户。您可以通过以下方式联系我们行使这些权利：
          </text>
          <text class="contact-info"> 邮箱：{{ serviceEmail }} </text>
        </view>

        <view class="section">
          <text class="section-title">六、政策更新</text>
          <text class="section-text">
            我们可能会适时更新本隐私政策。更新后，我们会通过适当方式通知您，并更新文首的"最后更新日期"。
          </text>
        </view>

        <view class="agree-section">
          <view class="agree-item" @click="toggleAgree">
            <view class="agree-box" :class="{ checked: hasAgreed }">
              <text v-if="hasAgreed" class="agree-mark">✓</text>
            </view>
            <text class="agree-text">我已阅读并同意《隐私政策》</text>
          </view>
        </view>
      </view>
    </scroll-view>
  </view>
</template>

<script setup>
import { ref, computed } from 'vue'
import { onMounted, onUnmounted } from "vue";
import { APP_NAME, DEVELOPER_NAME, SERVICE_EMAIL } from "@/config/brand";

const appName = APP_NAME;
const developerName = DEVELOPER_NAME;
const serviceEmail = SERVICE_EMAIL;

const hasAgreed = ref(false)

const currentDate = computed(() => {
  return new Date().toLocaleDateString('zh-CN', {
    year: 'numeric',
    month: 'long',
    day: 'numeric'
  })
})

const toggleAgree = () => {
  hasAgreed.value = !hasAgreed.value
}

const goBack = () => {
  uni.navigateBack()
}
const isApp = ref(false);
const isH5 = ref(false);
const isWeChat = ref(false);

onMounted(async () => {
  const platform = uni.getDeviceInfo().platform;
  isApp.value = platform === "android" || platform === "ios";
  isH5.value = platform === "web";
  isWeChat.value = platform === "wechat";
  console.log("当前平台:", platform);
});

</script>

<style scoped>
.privacy-container {
  height: 100vh;
  background-color: #f5f5f5;
}

.nav-bar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 20rpx 30rpx;
  background-color: #ffffff;
  border-bottom: 1rpx solid #eee;
  position: sticky;
  top: 0;
  z-index: 100;
}

.nav-back {
  display: flex;
  align-items: center;
  font-size: 28rpx;
  color: #007aff;
}

.icon {
  margin-right: 10rpx;
  font-size: 32rpx;
}

.nav-title {
  font-size: 32rpx;
  font-weight: 600;
  color: #333;
}

.nav-placeholder {
  width: 120rpx;
}

.content-scroll {
  height: calc(100vh - 120rpx);
}

.privacy-content {
  padding: 40rpx 30rpx;
  background-color: #ffffff;
  margin: 20rpx;
  border-radius: 16rpx;
}

.header-section {
  text-align: center;
  margin-bottom: 60rpx;
  padding-bottom: 40rpx;
  border-bottom: 1rpx solid #f0f0f0;
}

.title {
  display: block;
  font-size: 36rpx;
  font-weight: 700;
  color: #333;
  margin-bottom: 20rpx;
}

.update-time {
  font-size: 24rpx;
  color: #999;
}

.section {
  margin-bottom: 50rpx;
}

.section-title {
  display: block;
  font-size: 30rpx;
  font-weight: 600;
  color: #333;
  margin-bottom: 20rpx;
}

.section-subtitle {
  display: block;
  font-size: 28rpx;
  font-weight: 500;
  color: #444;
  margin: 15rpx 0 10rpx 0;
}

.section-text {
  display: block;
  font-size: 28rpx;
  line-height: 1.8;
  color: #666;
  margin-bottom: 15rpx;
  text-align: justify;
}

.contact-info {
  display: block;
  font-size: 28rpx;
  color: #007aff;
  margin: 20rpx 0;
  font-weight: 500;
}

.agree-section {
  margin-top: 60rpx;
  padding: 30rpx 0;
  border-top: 1rpx solid #f0f0f0;
}

.agree-item {
  display: flex;
  align-items: center;
  padding: 20rpx 0;
}

.agree-box {
  width: 32rpx;
  height: 32rpx;
  border: 2rpx solid #cccccc;
  border-radius: 6rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.agree-box.checked {
  background: #f5b21b;
  border-color: #f5b21b;
}

.agree-mark {
  color: #ffffff;
  font-size: 22rpx;
  line-height: 1;
}

.agree-text {
  font-size: 28rpx;
  color: #333;
  margin-left: 20rpx;
}
</style>