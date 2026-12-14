<template>
  <view class="agreement-container">
    <!-- 顶部导航 -->
    <view class="nav-bar" v-if="isH5">
      <view class="nav-back" @click="goBack">
        <text class="icon">←</text>
        <text>返回</text>
      </view>
      <text class="nav-title">用户服务协议</text>
      <view class="nav-placeholder"></view>
    </view>

    <!-- 协议内容 -->
    <scroll-view class="content-scroll" scroll-y>
      <view class="agreement-content">
        <view class="header-section">
          <text class="title">{{ appName }}用户服务协议</text>
          <text class="update-time">最后更新日期：{{ currentDate }}</text>
        </view>

        <view class="section">
          <text class="section-title">重要提示</text>
          <text class="section-text">
            欢迎您使用"{{
              appName
            }}"量化策略学习工具及相关服务！在您注册、登录、使用本软件服务前，请务必审慎阅读、充分理解本协议各条款内容，特别是免除或限制责任的条款、法律适用和争议解决条款。
          </text>
        </view>

        <view class="section">
          <text class="section-title">一、服务说明</text>
          <text class="section-text">
            1.1 "{{
              appName
            }}"是一款为投资者提供交易策略分析、市场信号提醒、基本面资讯等服务的学习工具。
          </text>
          <text class="section-text">
            1.2
            本软件提供的所有交易信号、分析数据、资讯信息仅供参考，不构成任何投资建议或交易指导。
          </text>
          <text class="section-text">
            1.3
            您理解并同意，金融市场存在风险，投资需谨慎，本软件不对您的投资决策和结果承担任何责任。
          </text>
        </view>

        <view class="section">
          <text class="section-title">二、用户权利义务</text>
          <text class="section-text">
            2.1 您应保证注册信息的真实性、准确性、完整性，并及时更新。
          </text>
          <text class="section-text">
            2.2
            您不得利用本服务从事任何违法违规活动，包括但不限于市场操纵、内幕交易等行为。
          </text>
          <text class="section-text">
            2.3 您应对使用本服务的一切行为承担法律责任。
          </text>
        </view>

        <view class="section">
          <text class="section-title">三、免责声明</text>
          <text class="section-text">
            3.1
            本软件基于公开信息和技术分析提供数据服务，但不保证信息的准确性、及时性和完整性。
          </text>
          <text class="section-text">
            3.2
            因不可抗力、网络问题、系统维护等原因导致的服务中断，本软件不承担相应责任。
          </text>
          <text class="section-text">
            3.3 您应独立判断交易决策，并自行承担投资风险。
          </text>
        </view>

        <view class="section">
          <text class="section-title">四、服务变更与终止</text>
          <text class="section-text">
            4.1 我们有权根据业务发展需要调整服务内容或终止服务。
          </text>
          <text class="section-text">
            4.2 如您违反本协议约定，我们有权暂停或终止提供服务。
          </text>
        </view>

        <view class="section">
          <text class="section-title">五、其他约定</text>
          <text class="section-text">
            5.1 本协议的解释、效力及纠纷的解决，适用中华人民共和国法律。
          </text>
          <text class="section-text">
            5.2 若您对本协议有任何疑问，可联系客服：
          </text>
          <text class="section-text"> 邮箱：{{ serviceEmail }} </text>
          <text class="section-text"> 微信：{{ customerWechat }} </text>
          <text class="section-text">
            5.3 本协议自您点击同意之日起生效，持续有效，直至您停止使用本服务。
          </text>
        </view>

        <view class="agree-section">
          <view class="agree-item" @click="toggleAgree">
            <view class="agree-box" :class="{ checked: hasAgreed }">
              <text v-if="hasAgreed" class="agree-mark">✓</text>
            </view>
            <text class="agree-text">我已阅读并同意《用户服务协议》</text>
          </view>
        </view>
      </view>
    </scroll-view>
  </view>
</template>

<script setup>
import { ref, computed } from 'vue'
import { onMounted, onUnmounted } from "vue";
import { APP_NAME, CUSTOMER_WECHAT, SERVICE_EMAIL } from "@/config/brand";

const appName = APP_NAME;
const serviceEmail = SERVICE_EMAIL;
const customerWechat = CUSTOMER_WECHAT;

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
.agreement-container {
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

.agreement-content {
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

.section-text {
  display: block;
  font-size: 28rpx;
  line-height: 1.8;
  color: #666;
  margin-bottom: 15rpx;
  text-align: justify;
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