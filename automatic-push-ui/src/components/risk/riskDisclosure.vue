<template>
  <view class="risk-disclosure-modal" v-if="visible && pageActive">
    <view class="modal-mask" @tap="handleMaskClick"></view>
    <view class="modal-content">
      <view class="modal-header">
        <!-- <text class="header-icon">⚠️</text> -->
        <view class="nav-icon strategy-icon">
          <text class="iconfont icon-tixing1 header-icon"></text>
        </view>
        <text class="header-title">{{ title }}</text>
      </view>

      <scroll-view class="modal-body" scroll-y>
        <!-- 非会员版内容 -->
        <view v-if="isAuditMode" class="content-section">
          <view class="section-title">重要声明</view>
          <view class="section-text">
            本应用仅为期货交易学习和模拟演示工具,所有数据、策略、信号均为虚拟模拟,不构成任何投资建议。
          </view>

          <view class="section-title">风险提示</view>
          <view class="section-text">
            1. 本应用提供的所有内容仅供学习参考,不得用于实际交易;<br />
            2. 模拟交易结果不代表实际交易盈亏;<br />
            3. 请勿将模拟数据作为投资决策依据;<br />
            4. 投资有风险,入市需谨慎。
          </view>

          <view class="section-title">免责条款</view>
          <view class="section-text">
            使用本应用即表示您已充分了解并同意:本应用开发者不对任何因使用本应用而产生的损失承担责任。
          </view>
        </view>

        <!-- 正式版内容 -->
        <view v-else class="content-section">
          <view class="section-title">重要声明</view>
          <view class="section-text">
            本应用提供的期货交易策略、信号及分析仅供参考,不构成投资建议。投资者应根据自身情况独立做出投资决策并承担相应风险。
          </view>

          <view class="section-title">风险提示</view>
          <view class="section-text">
            1. 期货交易具有高风险性,可能导致全部或部分本金损失;<br />
            2. 过往业绩不代表未来表现,策略收益存在波动;<br />
            3. 市场存在不可预测性,任何策略均无法保证盈利;<br />
            4. 请充分了解期货交易规则和风险特征;<br />
            5. 仅使用可承受损失的闲置资金进行交易;<br />
            6. 请勿盲目跟单,需结合自身风险承受能力。
          </view>

          <view class="section-title">免责条款</view>
          <view class="section-text">
            1. 本应用不对交易结果承担任何责任;<br />
            2. 因使用本应用产生的任何损失由用户自行承担;<br />
            3. 本应用保留修改、暂停或终止服务的权利;<br />
            4. 用户需遵守相关法律法规,不得从事违法活动。
          </view>

          <view class="section-title">适用人群</view>
          <view class="section-text">
            本应用仅适用于具有期货交易经验、风险承受能力较强的专业投资者。如您不符合条件,请勿使用本应用进行交易。
          </view>
        </view>

        <!-- 协议勾选 -->
        <view class="agreement-section">
          <view class="agreement-checkbox" @tap="toggleAgreed">
            <view class="agree-box" :class="{ checked: agreed }">
              <text v-if="agreed" class="agree-mark">✓</text>
            </view>
            <text class="agreement-text">
              我已阅读并同意
              <text class="link-text" @tap.stop="viewAgreement"
                >《用户协议》</text
              >和<text class="link-text" @tap.stop="viewPrivacy"
                >《隐私政策》</text
              >
            </text>
          </view>
        </view>
      </scroll-view>

      <view class="modal-footer">
        <button
          class="btn-confirm"
          :disabled="!agreed"
          :class="{ disabled: !agreed }"
          @tap="handleConfirm"
        >
          我已了解，继续使用
        </button>
      </view>
    </view>
  </view>
</template>

<script setup lang="ts">
import { ref, computed } from "vue";
import { onHide, onShow } from "@dcloudio/uni-app";

interface Props {
  visible: boolean;
  isAuditMode?: boolean;
}

const props = withDefaults(defineProps<Props>(), {
  visible: false,
  isAuditMode: false,
});

const emit = defineEmits<{
  confirm: [];
  cancel: [];
  close: [];
}>();

const agreed = ref(false);
const pageActive = ref(true);
let ignoreTapUntil = 0;

onHide(() => {
  pageActive.value = false;
});

onShow(() => {
  pageActive.value = true;
  ignoreTapUntil = Date.now() + 500;
});

const title = computed(() => {
  return props.isAuditMode ? "量化策略学习平台使用须知" : "重要声明与风险提示";
});

const toggleAgreed = () => {
  if (!pageActive.value || Date.now() < ignoreTapUntil) return;
  agreed.value = !agreed.value;
};

const handleConfirm = () => {
  if (!agreed.value) {
    uni.showToast({
      title: "请先阅读并同意相关协议",
      icon: "none",
      duration: 2000,
    });
    return;
  }
  emit("confirm");
};

const handleCancel = () => {
  uni.showModal({
    title: "确认退出",
    content: "您确定要退出应用吗?",
    confirmText: "确定退出",
    cancelText: "继续使用",
    success: (res) => {
      if (res.confirm) {
        emit("cancel");
        // #ifdef APP-PLUS || APP-HARMONY
        plus.runtime.quit();
        // #endif
        // #ifdef H5
        window.close();
        // #endif
      }
    },
  });
};

const handleMaskClick = () => {
  // 点击遮罩层不关闭,强制用户做出选择
  uni.showToast({
    title: "请先阅读并同意风险提示",
    icon: "none",
    duration: 2000,
  });
};

const viewAgreement = () => {
  uni.navigateTo({
    url: `/packages/pages/agreement/service_agreement`,
  });
};

const viewPrivacy = () => {
  uni.navigateTo({
    url: `/packages/pages/agreement/privacy_agreement`,
  });
};
</script>

<style lang="scss" scoped>
.risk-disclosure-modal {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  z-index: 9999;
  display: flex;
  align-items: center;
  justify-content: center;
}

.modal-mask {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.7);
  backdrop-filter: blur(4rpx);
}

.modal-content {
  position: relative;
  width: 90%;
  max-width: 600rpx;
  max-height: 80vh;
  background: white;
  border-radius: 24rpx;
  display: flex;
  flex-direction: column;
  animation: slideUp 0.3s ease-out;
  overflow: hidden; // 关键：防止子元素溢出
}

@keyframes slideUp {
  from {
    opacity: 0;
    transform: translateY(100rpx);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.modal-header {
  padding: 40rpx 30rpx 30rpx;
  text-align: center;
  border-bottom: 1rpx solid #f0f0f0;
  flex-shrink: 0; // 关键：防止头部被压缩

  .header-icon {
    font-size: 64rpx;
    display: block;
    margin-bottom: 16rpx;
    color: #f5b21b;
  }

  .header-title {
    font-size: 32rpx;
    font-weight: 700;
    color: #1a1a1a;
  }
}

.modal-body {
  flex: 1;
  padding: 30rpx;
  overflow-y: auto;
  min-height: 0; // 关键：允许 flex 子元素正确收缩
  width: auto !important; // 关键：覆盖 uni-scroll-view 的 width: 100%
}

.content-section {
  .section-title {
    font-size: 28rpx;
    font-weight: 600;
    color: #1a1a1a;
    margin: 24rpx 0 16rpx;
    padding-left: 16rpx;
    border-left: 6rpx solid #f5b21b;

    &:first-child {
      margin-top: 0;
    }
  }

  .section-text {
    font-size: 24rpx;
    line-height: 1.8;
    color: #666;
    text-align: justify;
    padding: 16rpx;
    background: #f8f9fa;
    border-radius: 12rpx;
    margin-bottom: 16rpx;
  }
}

.agreement-section {
  margin-top: 30rpx;
  padding-top: 20rpx;
  border-top: 1rpx solid #f0f0f0;

  .agreement-checkbox {
    display: flex;
    align-items: flex-start;

    .agree-box {
      width: 28rpx;
      height: 28rpx;
      margin-top: 6rpx;
      margin-right: 12rpx;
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
      font-size: 20rpx;
      line-height: 1;
    }

    .agreement-text {
      flex: 1;
      font-size: 24rpx;
      color: #666;
      line-height: 1.6;

      .link-text {
        color: #f5b21b;
        font-weight: 600;
        text-decoration: underline;
      }
    }
  }
}

.modal-footer {
  padding: 20rpx 30rpx 30rpx;
  border-top: 1rpx solid #f0f0f0;
  flex-shrink: 0;
  display: flex;
  flex-direction: column;
  gap: 16rpx;

  .btn-confirm {
    background: linear-gradient(135deg, #f5b21b, #cddc39);
    color: white;
    width: 80%;
    font-size: 24rpx;
    font-weight: 600;
    border-radius: 10rpx;
    height: 60rpx;
    line-height: 60rpx;
    border: none;
    box-shadow: 0 8rpx 24rpx rgba(245, 178, 27, 0.3);

    &.disabled {
      background: #e0e0e0;
      color: #999;
      box-shadow: none;
    }

    &:active:not(.disabled) {
      transform: scale(0.98);
    }
  }
}
</style>