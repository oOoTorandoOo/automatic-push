<template>
  <pc-layout>
    <view class="recharge-page" :class="containerClass">
      <u-navbar
        v-if="isH5"
        left-icon="arrow-left"
        @left-click="goBack"
        title="账户充值"
        :background="{ backgroundColor: '#ffffff' }"
        :border="{ bottom: '1rpx solid #f0f0f0' }"
        class="custom-navbar"
      />

      <view class="recharge-body">
        <view class="balance-card">
          <text class="balance-label">当前账户余额</text>
          <text class="balance-value">¥ {{ currentBalance }}</text>
        </view>

        <view class="section-card">
          <text class="section-title">选择充值金额</text>
          <view class="amount-grid">
            <view
              v-for="item in presetAmounts"
              :key="item"
              class="amount-item"
              :class="{ active: selectedAmount === item && !isCustom }"
              @click="selectAmount(item)"
            >
              <text class="amount-num">{{ item }}</text>
              <text class="amount-unit">元</text>
            </view>
          </view>

          <view class="custom-box">
            <text class="custom-label">自定义金额</text>
            <view class="custom-input">
              <text class="input-prefix">¥</text>
              <input
                class="input-field"
                type="digit"
                :value="customAmount"
                placeholder="请输入充值金额"
                @input="onCustomInput"
                @focus="onCustomFocus"
              />
            </view>
          </view>
        </view>

        <view class="tips-card">
          <text class="tips-title">充值说明</text>
          <text class="tips-text">充值 1 元 等于 1 万元，系统默认投资金额为 10 万元。</text>
          <text class="tips-text">账户亏损后可通过充值增加账户总金额。</text>
          <text class="tips-text">充值成功后资金将计入账户余额。</text>
        </view>
      </view>

      <view class="bottom-bar">
        <view class="pay-info">
          <text class="pay-label">应付金额</text>
          <text class="pay-amount">¥ {{ payAmount.toFixed(2) }}</text>
        </view>
        <view
          class="submit-btn"
          :class="{ disabled: !canSubmit || submitting }"
          @click="submitRecharge"
        >
          {{ submitting ? "跳转中..." : "确认充值" }}
        </view>
      </view>
    </view>
  </pc-layout>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from "vue";
import { getOrderStats } from "@/api/order";
import { CASHIER_ORDER_PARAMS_KEY } from "@/api/pay";
import PCLayout from "@/components/pc-layout/pc-layout.vue";
import { useLayout } from "@/composables/useLayout";

const { containerClass } = useLayout();

const isH5 = ref(false);
const presetAmounts = [10, 20, 50, 100];
const selectedAmount = ref(50);
const customAmount = ref("");
const isCustom = ref(false);
const submitting = ref(false);
const currentBalance = ref("0.00");

const payAmount = computed(() => {
  if (isCustom.value) {
    const n = Number(customAmount.value);
    return Number.isFinite(n) && n > 0 ? n : 0;
  }
  return selectedAmount.value;
});

const canSubmit = computed(() => payAmount.value >= 1);

const selectAmount = (amount: number) => {
  selectedAmount.value = amount;
  isCustom.value = false;
  customAmount.value = "";
};

const onCustomFocus = () => {
  isCustom.value = true;
};

const onCustomInput = (e: any) => {
  isCustom.value = true;
  customAmount.value = String(e?.detail?.value ?? "").replace(/[^\d.]/g, "");
};

const loadBalance = async () => {
  try {
    const response = await getOrderStats({});
    const balance = response?.data?.userAccount?.balance;
    if (balance != null) {
      currentBalance.value = Number(balance).toFixed(2);
    }
  } catch (error) {
    console.error("获取账户余额失败:", error);
  }
};

const submitRecharge = () => {
  if (!canSubmit.value || submitting.value) return;

  submitting.value = true;
  const amount = Number(payAmount.value.toFixed(2));
  const cashierParams = {
    tierId: 9,
    tierName: "账户充值",
    period: "",
    amount,
    originalAmount: amount,
    discount: 1,
    orderType: "ACCOUNT_RECHARGE",
    description: `用户账户充值`,
    extra: {
      category: 9,
    },
    needOpenId: true,
    apiPrefix: "/plan",
  };

  uni.setStorageSync(CASHIER_ORDER_PARAMS_KEY, JSON.stringify(cashierParams));
  uni.navigateTo({ url: "/packages2/pages/payment/cashier" });
  submitting.value = false;
};

const goBack = () => uni.navigateBack();

onMounted(() => {
  const platform = uni.getDeviceInfo().platform;
  isH5.value = platform === "web";
  loadBalance();
});
</script>

<style lang="scss" scoped>
.recharge-page {
  min-height: 100vh;
  background: #f8f9fd;
  display: flex;
  flex-direction: column;
}

.recharge-body {
  flex: 1;
  padding: 20rpx 24rpx 180rpx;
}

.balance-card {
  background: #fff;
  border-radius: 16rpx;
  padding: 28rpx;
  margin-bottom: 20rpx;
  border: 1rpx solid #f0f2f5;
}

.balance-label {
  display: block;
  font-size: 24rpx;
  color: #6c757d;
}

.balance-value {
  display: block;
  margin-top: 8rpx;
  font-size: 44rpx;
  font-weight: 700;
  color: #1a1a1a;
}

.section-card,
.tips-card {
  background: #fff;
  border-radius: 16rpx;
  padding: 28rpx;
  margin-bottom: 20rpx;
  border: 1rpx solid #f0f2f5;
}

.section-title,
.tips-title {
  display: block;
  font-size: 28rpx;
  font-weight: 600;
  color: #1a1a1a;
  margin-bottom: 20rpx;
}

.amount-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 16rpx;
}

.amount-item {
  height: 108rpx;
  border-radius: 12rpx;
  background: #fafbfc;
  border: 1rpx solid #eef0f3;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;

  &.active {
    background: rgba(245, 178, 27, 0.12);
    border-color: #f5b21b;
  }
}

.amount-num {
  font-size: 32rpx;
  font-weight: 700;
  color: #1a1a1a;
}

.amount-unit {
  font-size: 20rpx;
  color: #9aa0a6;
}

.custom-box {
  margin-top: 24rpx;
}

.custom-label {
  display: block;
  font-size: 24rpx;
  color: #6c757d;
  margin-bottom: 12rpx;
}

.custom-input {
  display: flex;
  align-items: center;
  height: 88rpx;
  padding: 0 24rpx;
  border-radius: 12rpx;
  background: #fafbfc;
  border: 1rpx solid #eef0f3;
}

.input-prefix {
  font-size: 32rpx;
  font-weight: 700;
  color: #1a1a1a;
  margin-right: 12rpx;
}

.input-field {
  flex: 1;
  height: 88rpx;
  font-size: 30rpx;
  color: #1a1a1a;
}

.tips-text {
  display: block;
  font-size: 22rpx;
  color: #9aa0a6;
  line-height: 1.7;
}

.bottom-bar {
  position: fixed;
  left: 0;
  right: 0;
  bottom: 0;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 20rpx;
  padding: 16rpx 24rpx calc(16rpx + env(safe-area-inset-bottom));
  background: #fff;
  border: 1rpx solid #f0f2f5;
}

.pay-label {
  display: block;
  font-size: 20rpx;
  color: #9aa0a6;
}

.pay-amount {
  display: block;
  font-size: 36rpx;
  font-weight: 700;
  color: #f5b21b;
}

.submit-btn {
  min-width: 240rpx;
  height: 80rpx;
  line-height: 80rpx;
  text-align: center;
  border-radius: 40rpx;
  background: #f5b21b;
  color:rgb(255, 255, 255);
  font-size: 28rpx;
  font-weight: 600;

  &.disabled {
    opacity: 0.45;
  }
}

// #ifdef H5
@media screen and (min-width: 768px) {
  .recharge-page.device-tablet,
  .recharge-page.device-desktop {
    padding: 16px;
  }

  .recharge-body {
    max-width: 720px;
    margin: 0 auto;
  }

  .bottom-bar {
    max-width: 720px;
    margin: 0 auto;
    left: auto;
    right: auto;
    width: 100%;
  }
}
// #endif
</style>
