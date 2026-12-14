<template>
  <pc-layout>
    <view class="cashier-page" :class="containerClass">
      <!-- 导航栏 -->
      <u-navbar
        v-if="isH5"
        left-icon="arrow-left"
        @left-click="goBack"
        title="收银台"
        :background="{ backgroundColor: '#ffffff' }"
        :border="{ bottom: '1rpx solid #f0f0f0' }"
        class="custom-navbar"
      />

      <!-- 加载状态 -->
      <view class="loading-state" v-if="!orderParams">
        <u-loading mode="circle" size="40"></u-loading>
        <text class="loading-text">加载订单信息...</text>
      </view>

      <!-- 订单信息无效 -->
      <view class="error-state" v-else-if="!isOrderValid">
        <text class="iconfont icon-chahao error-icon"></text>
        <text class="error-title">订单信息无效</text>
        <text class="error-desc">请返回重新下单</text>
        <button class="retry-btn" @click="goBack">返回</button>
      </view>

      <!-- 正常收银台内容 -->
      <view class="cashier-content" v-else>
        <!-- 订单摘要 -->
        <view class="order-summary">
          <view class="summary-header">
            <!-- <text class="summary-icon iconfont icon-huiyuanshengji1"></text> -->
            <text class="summary-title">订单信息</text>
          </view>
          <view class="summary-body">
            <view class="summary-row">
              <text class="label">商品名称</text>
              <text class="value">{{ orderTitle }}</text>
            </view>
            <view class="summary-row">
              <text class="label">商品描述</text>
              <text class="value">{{ orderParams.description }}</text>
            </view>
            <view class="summary-row" v-if="periodLabel">
              <text class="label">订阅周期</text>
              <text class="value">{{ periodLabel }}</text>
            </view>
            <view class="summary-divider"></view>
            <view class="summary-row total-row">
              <text class="label">应付金额</text>
              <view class="total-price">
                <text class="price-symbol">¥</text>
                <text class="price-value">{{ orderParams.amount }}</text>
              </view>
            </view>
          </view>
        </view>

        <!-- 支付方式选择 -->
        <view class="payment-section">
          <view class="section-title">选择支付方式</view>

          <!-- 无可用支付方式 -->
          <view class="no-payment" v-if="availablePayTypes.length === 0">
            <text class="iconfont icon-chahao"></text>
            <text>暂无可用的支付方式</text>
          </view>

          <!-- 微信支付 -->
          <view
            v-if="showWechatPay"
            class="payment-option"
            :class="{ active: selectedPayType === 'WECHAT' }"
            @click="selectPayType('WECHAT')"
          >
            <view class="option-left">
              <view class="wechat-pay-icon iconfont icon-weixinzhifu">
                <!-- <text class="icon-text">微</text> -->
              </view>
              <view class="option-info">
                <text class="option-name">微信支付</text>
                <text class="option-desc">推荐安装微信客户端的用户使用</text>
              </view>
            </view>
            <view class="option-right">
              <view
                class="radio-btn"
                :class="{ checked: selectedPayType === 'WECHAT' }"
              >
                <text
                  class="iconfont icon-gouxuan"
                  v-if="selectedPayType === 'WECHAT'"
                ></text>
              </view>
            </view>
          </view>

          <!-- 支付宝 -->
          <view
            v-if="showAlipay"
            class="payment-option"
            :class="{ active: selectedPayType === 'ALIPAY' }"
            @click="selectPayType('ALIPAY')"
          >
            <view class="option-left">
              <view class="alipay-pay-icon iconfont icon-zhifubaozhifu">
                <!-- <text class="icon-text">支</text> -->
              </view>
              <view class="option-info">
                <text class="option-name">支付宝</text>
                <text class="option-desc">推荐安装支付宝客户端的用户使用</text>
              </view>
            </view>
            <view class="option-right">
              <view
                class="radio-btn"
                :class="{ checked: selectedPayType === 'ALIPAY' }"
              >
                <text
                  class="iconfont icon-gouxuan"
                  v-if="selectedPayType === 'ALIPAY'"
                ></text>
              </view>
            </view>
          </view>
        </view>

        <!-- 支付须知 -->
        <view class="payment-notice">
          <!-- <text class="notice-icon iconfont icon-huiyuanshengji1"></text> -->
          <text class="notice-text">支付即表示同意</text>
          <text class="notice-link" @click="goToTerms">《服务条款》</text>
          <text class="notice-text">和</text>
          <text class="notice-link" @click="goToPrivacy">《隐私政策》</text>
        </view>

        <!-- 确认支付按钮 -->
        <view class="pay-action">
          <button
            class="pay-btn"
            :class="{
              disabled: isProcessing || availablePayTypes.length === 0,
            }"
            :disabled="isProcessing || availablePayTypes.length === 0"
            @click="handleConfirmPay"
          >
            <u-loading
              mode="circle"
              v-if="isProcessing"
            ></u-loading>
            <text v-else>确认支付 ¥{{ orderParams.amount }}</text>
          </button>
        </view>
      </view>
    </view>
  </pc-layout>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, onUnmounted, watch } from "vue";
import { onShow } from "@dcloudio/uni-app";
import { useLayout } from "@/composables/useLayout";
import { usePayment, type PaymentType } from "@/composables/usePayment";
import { unifiedorder, CASHIER_ORDER_PARAMS_KEY, navigateToPaySuccess } from "@/api/pay";
import type { CashierOrderParams } from "@/api/pay";
import { getVariableConfig } from "@/api/app";

const { containerClass } = useLayout();
const payment = usePayment();

// 判断是否为 H5 环境
const isH5 = computed(() => {
  // #ifdef H5
  return true;
  // #endif
  // #ifndef H5
  return false;
  // #endif
});

// State
const selectedPayType = ref<PaymentType>("WECHAT");
const isProcessing = ref(false);
const orderParams = ref<CashierOrderParams | null>(null);
const wechatAppPaySwitch = ref<string>(""); // 微信APP支付开关状态

// 微信APP支付是否已开通
const wechatAppPayEnabled = computed(() => wechatAppPaySwitch.value === "ON");

// 是否为微信环境（小程序或微信浏览器）
const isWechatEnv = computed(() => {
  // #ifdef MP-WEIXIN
  return true;
  // #endif
  // #ifdef H5
  return payment.isWechatBrowser();
  // #endif
  return false;
});

// 是否为 APP 环境
const isAppEnv = computed(() => {
  // #ifdef APP-PLUS
  return true;
  // #endif
  // #ifdef APP-HARMONY
  return true;
  // #endif
  return false;
});

// 是否显示微信支付：APP 端依赖后端开关，非 APP 端始终显示
const showWechatPay = computed(() => {
//   if (isAppEnv.value) {
//     return wechatAppPayEnabled.value;
//   }
  return true;
});

// 是否显示支付宝：微信环境下隐藏
const showAlipay = computed(() => !isWechatEnv.value);

// 可用的支付方式列表
const availablePayTypes = computed<PaymentType[]>(() => {
  const types: PaymentType[] = [];
  if (showWechatPay.value) types.push("WECHAT");
  if (showAlipay.value) types.push("ALIPAY");
  return types;
});

const orderTitle = computed(() => {
  const p = orderParams.value as (CashierOrderParams & { tierName?: string }) | null;
  return p?.planName || p?.tierName || "";
});

// 会员订阅必须带套餐编码，后端按 planCode 计价
const isOrderValid = computed(() => {
  if (!orderParams.value) return false;
  const p = orderParams.value;
  if (!(Number(p.amount) > 0 && p.orderType)) return false;
  if (p.orderType === "MEMBERSHIP_SUBSCRIBE") return !!p.planCode;
  return true;
});

// 周期文本
const periodLabel = computed(() => {
  if (!orderParams.value) return "";
  const map: Record<string, string> = {
    monthly: "月付",
    quarterly: "季付",
    yearly: "年付",
  };
  return map[orderParams.value.period] || orderParams.value.period;
});

// 选择支付方式
const selectPayType = (type: PaymentType) => {
  if (isProcessing.value) return;
  selectedPayType.value = type;
};

// 自动选择默认支付方式
const autoSelectPayType = () => {
  const types = availablePayTypes.value;
  if (types.length === 1) {
    selectedPayType.value = types[0];
  } else if (types.length > 1 && !types.includes(selectedPayType.value)) {
    selectedPayType.value = types[0];
  }
};

// 确认支付
const handleConfirmPay = async () => {
  if (isProcessing.value || !orderParams.value) return;

  const params = orderParams.value;
  const payType = selectedPayType.value;
  console.log(
    "确认支付，支付方式:",
    payType,
    "订单参数:",
    JSON.stringify(params)
  );

  // 构建统一的订单参数
  const unifiedOrderParams: any = {
    planId: params.planId,
    planCode: params.planCode,
    planName: params.planName,
    planType: params.planType,
    period: params.period,
    amount: params.amount,
    originalAmount: params.originalAmount,
    discount: params.discount,
    clientType: payment.getPaymentEnvironment(),
    payType: payType,
    payCode: payment.getPayTypeCode(payType),
    orderType: params.orderType,
    description: params.description,
  };

  // 合并额外参数（如 productCodes、expireDate 等）
  if (params.extra) {
    Object.assign(unifiedOrderParams, params.extra);
  }

  await payment.createOrderAndPay(
    unifiedorder,
    unifiedOrderParams,
    {
      onSuccess: (orderId) => handlePaymentSuccess(orderId),
      onFail: (error) => handlePaymentFail(error),
      onCancel: () => {
        uni.showToast({ title: "已取消支付", icon: "none" });
      },
    },
    params.needOpenId ?? true,
    params.apiPrefix ?? "/plan",
    payType
  );
};

// 支付成功处理：统一进入支付成功页，由成功页按场景返回对应业务模块
const handlePaymentSuccess = (orderId?: string) => {
  const params = orderParams.value;
  navigateToPaySuccess(params?.orderType, {
    orderId,
    returnUrl: params?.returnUrl,
    returnLabel: params?.returnLabel,
    desc: params?.successDesc,
  });
};

// 将 SDK 原始错误信息映射为用户友好提示
const getFriendlyErrorMsg = (error: any): string => {
  const raw = error?.errMsg || error?.message || "";
  const code = error?.code;

  // 支付宝错误码
  if (raw.includes("支付宝") || selectedPayType.value === "ALIPAY") {
    if (raw.includes("62001") || raw.includes("cancel") || code === -2)
      return "您已取消支付";
    if (raw.includes("62009")) return "支付服务异常，请稍后重试";
    if (raw.includes("6001")) return "您已取消支付";
    if (raw.includes("4000")) return "订单支付失败，请重新下单";
    return "支付宝支付失败，请稍后重试";
  }

  // 微信错误
  if (raw.includes("cancel")) return "您已取消支付";
  return "微信支付失败，请稍后重试";
};

// 支付失败处理
const handlePaymentFail = (error: any) => {
  const friendlyMsg = getFriendlyErrorMsg(error);

  // 取消类提示：轻量 toast
  if (friendlyMsg.includes("取消")) {
    uni.showToast({ title: friendlyMsg, icon: "none" });
    return;
  }

  // H5 微信支付失败：引导用户去小程序支付
  if (
    payment.getPaymentEnvironment() === "h5" &&
    payment.isWechatBrowser() &&
    selectedPayType.value === "WECHAT"
  ) {
    uni.showModal({
      title: "支付失败",
      content: "当前环境微信支付受限，请前往微信小程序完成支付。",
      showCancel: false,
    });
    return;
  }

  uni.showModal({
    title: "支付失败",
    content: friendlyMsg,
    showCancel: true,
    confirmText: "重试",
    success: (res) => {
      if (res.confirm) {
        handleConfirmPay();
      }
    },
  });
};

// 返回
const goBack = () => {
  uni.navigateBack();
};

// 跳转协议页面
const goToTerms = () => {
  uni.navigateTo({ url: "/packages/pages/agreement/terms" });
};

const goToPrivacy = () => {
  uni.navigateTo({ url: "/packages/pages/agreement/privacy_agreement" });
};

// 从 storage 加载订单参数
const loadOrderParams = () => {
  try {
    const stored = uni.getStorageSync(CASHIER_ORDER_PARAMS_KEY);
    if (stored) {
      orderParams.value = JSON.parse(stored);
      //   console.log("收银台加载订单参数:", orderParams.value);
    }
  } catch (error) {
    console.error("解析订单参数失败:", error);
  }
};

onMounted(async () => {
  loadOrderParams();

  // APP 端：获取微信APP支付开关状态
  // #ifdef APP-PLUS || APP-HARMONY
  try {
    const res = await getVariableConfig("WECHAT_APP_PAY_SWITCH");
    if (res.code === 0 && res.data) {
      wechatAppPaySwitch.value =
        typeof res.data === "string" ? res.data : String(res.data);
      console.log("微信APP支付开关状态:", wechatAppPaySwitch.value);
    }
  } catch (e) {
    console.error("获取微信APP支付开关失败:", e);
  }
  // #endif

  // 自动选择可用的支付方式
  autoSelectPayType();

  // #ifdef H5
  payment.initWechatAuth("/plan");
  // #endif
});

onUnmounted(() => {
  // 页面正常退出时不清除，支付成功时才清除（失败后可以回来重试）
});

// 当可用支付方式变化时自动选择
watch(availablePayTypes, () => {
  autoSelectPayType();
});
</script>

<style lang="scss" scoped>
/* 自定义导航栏样式 - 覆盖返回图标大小 */
.custom-navbar {
  :deep([class*="icon"]) {
    font-size: 20px !important;
  }
}

.cashier-page {
  min-height: 100vh;
  background: #f5f6f8;
  padding-bottom: env(safe-area-inset-bottom);

  .loading-state,
  .error-state {
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    padding-top: 200rpx;

    .loading-text {
      margin-top: 24rpx;
      font-size: 28rpx;
      color: #999;
    }

    .error-icon {
      font-size: 80rpx;
      color: #ccc;
      margin-bottom: 24rpx;
    }

    .error-title {
      font-size: 32rpx;
      color: #333;
      font-weight: 600;
      margin-bottom: 12rpx;
    }

    .error-desc {
      font-size: 26rpx;
      color: #999;
      margin-bottom: 40rpx;
    }

    .retry-btn {
      width: 240rpx;
      height: 72rpx;
      line-height: 72rpx;
      text-align: center;
      background: #f5b21b;
      color: #fff;
      border-radius: 36rpx;
      font-size: 28rpx;
      border: none;
    }
  }

  .cashier-content {
    padding: 24rpx;

    // 订单摘要
    .order-summary {
      background: #fff;
      border-radius: 16rpx;
      padding: 32rpx;
      margin-bottom: 24rpx;

      .summary-header {
        display: flex;
        align-items: center;
        margin-bottom: 24rpx;

        .summary-icon {
          font-size: 36rpx;
          color: #f5b21b;
          margin-right: 12rpx;
        }

        .summary-title {
          font-size: 32rpx;
          font-weight: 600;
          color: #1a1a1a;
        }
      }

      .summary-body {
        .summary-row {
          display: flex;
          justify-content: space-between;
          align-items: center;
          padding: 12rpx 0;

          .label {
            font-size: 26rpx;
            color: #999;
          }

          .value {
            font-size: 26rpx;
            color: #333;
            max-width: 420rpx;
            text-align: right;
          }
        }

        .summary-divider {
          height: 1rpx;
          background: #f0f0f0;
          margin: 16rpx 0;
        }

        .total-row {
          .label {
            font-size: 30rpx;
            color: #333;
            font-weight: 500;
          }

          .total-price {
            .price-symbol {
              font-size: 28rpx;
              color: #e74c3c;
              font-weight: 600;
            }

            .price-value {
              font-size: 44rpx;
              color: #e74c3c;
              font-weight: 700;
            }
          }
        }
      }
    }

    // 支付方式选择
    .payment-section {
      background: #fff;
      border-radius: 16rpx;
      padding: 32rpx;
      margin-bottom: 24rpx;

      .section-title {
        font-size: 30rpx;
        font-weight: 600;
        color: #1a1a1a;
        margin-bottom: 24rpx;
      }

      .no-payment {
        display: flex;
        flex-direction: column;
        align-items: center;
        justify-content: center;
        padding: 60rpx 0;
        color: #999;
        font-size: 28rpx;

        .iconfont {
          font-size: 48rpx;
          margin-bottom: 16rpx;
          color: #ccc;
        }
      }

      .payment-option {
        display: flex;
        align-items: center;
        justify-content: space-between;
        padding: 28rpx 20rpx;
        border: 2rpx solid #eee;
        border-radius: 12rpx;
        margin-bottom: 20rpx;
        transition: all 0.2s ease;

        &:last-child {
          margin-bottom: 0;
        }

        &.active {
          border-color: #131722;
          background: #ffffff;
        }

        .option-left {
          display: flex;
          align-items: center;
          flex: 1;

          .wechat-pay-icon {
            width: 70rpx;
            height: 70rpx;
            font-size: 60rpx;
            color: #f5b21b;
            border-radius: 50%;
            display: flex;
            align-items: center;
            justify-content: center;
            margin-right: 20rpx;
            flex-shrink: 0;

            .icon-text {
              font-size: 32rpx;
              font-weight: 700;
              color: #fff;
            }
          }
          .alipay-pay-icon {
            width: 70rpx;
            height: 70rpx;
            font-size: 60rpx;
            color: #1876ff;
            border-radius: 50%;
            display: flex;
            align-items: center;
            justify-content: center;
            margin-right: 20rpx;
            flex-shrink: 0;

            .icon-text {
              font-size: 32rpx;
              font-weight: 700;
              color: #fff;
            }
            .alipay-icon {
              background: linear-gradient(135deg, #1677ff, #0958d9);
            }
          }

          .wechat-icon {
            background: linear-gradient(135deg, #07c160, #06ad56);
          }

          .alipay-icon {
            background: linear-gradient(135deg, #1677ff, #0958d9);
          }

          .option-info {
            .option-name {
              font-size: 30rpx;
              font-weight: 500;
              color: #1a1a1a;
              display: block;
            }

            .option-desc {
              font-size: 24rpx;
              color: #999;
              margin-top: 4rpx;
            }
          }
        }

        .option-right {
          .radio-btn {
            width: 40rpx;
            height: 40rpx;
            border-radius: 50%;
            border: 3rpx solid #ddd;
            display: flex;
            align-items: center;
            justify-content: center;
            transition: all 0.2s ease;
            flex-shrink: 0;

            &.checked {
              //   border-color: #f5b21b;
              //   background: #f5b21b;

              .iconfont {
                font-size: 50rpx;
                color: #131722;
              }
            }
          }
        }
      }
    }

    // 支付须知
    .payment-notice {
      display: flex;
      align-items: center;
      justify-content: center;
      flex-wrap: wrap;
      padding: 0 32rpx;
      margin-bottom: 32rpx;

      .notice-icon {
        font-size: 24rpx;
        color: #ccc;
        margin-right: 8rpx;
      }

      .notice-text {
        font-size: 24rpx;
        color: #999;
      }

      .notice-link {
        font-size: 24rpx;
        color: #1677ff;
      }
    }

    // 支付按钮
    .pay-action {
      padding: 0 32rpx;

      .pay-btn {
        width: 100%;
        height: 80rpx;
        line-height: 80rpx;
        text-align: center;
        background: #131722;
        color: #fff;
        border-radius: 16rpx;
        font-size: 32rpx;
        font-weight: 600;
        border: none;
        display: flex;
        align-items: center;
        justify-content: center;
        gap: 12rpx;
        box-shadow: 0 8rpx 24rpx rgba(245, 178, 27, 0.35);
        transition: all 0.2s ease;

        &.disabled {
          background: #ccc;
          box-shadow: none;
          opacity: 0.7;
        }

        &:active:not(.disabled) {
          transform: scale(0.98);
          opacity: 0.9;
        }
      }
    }
  }
}

// #ifdef H5
@media screen and (min-width: 768px) {
  .cashier-page {
    .cashier-content {
      max-width: 600px;
      margin: 0 auto;
    }
  }
}
// #endif
</style>
