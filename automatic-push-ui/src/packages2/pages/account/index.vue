<template>
  <pc-layout>
    <view class="account-page" :class="containerClass">
      <u-navbar
        v-if="isH5"
        left-icon="arrow-left"
        @left-click="goBack"
        title="我的账户"
        :background="{ backgroundColor: '#ffffff' }"
        :border="{ bottom: '1rpx solid #f0f0f0' }"
        class="custom-navbar"
      />

      <view class="account-scroll">
        <!-- 账户总览 -->
        <view class="hero-card">
          <view class="hero-top">
            <view class="hero-meta">
              <text class="hero-label">账户余额</text>
              <text class="account-no">{{ account.accountNo || "--" }}</text>
            </view>
            <view class="hero-actions">
              <view class="ghost-btn" @click="goRecords">记录</view>
              <view class="primary-btn" @click="goRecharge">充值</view>
            </view>
          </view>
          <text class="hero-balance">¥{{ formatMoney(account.balance) }}</text>
          <view class="hero-sub">
            <text>总资产 ¥{{ formatMoney(account.totalAssets) }}</text>
            <text class="dot">·</text>
            <text>上次结存 ¥{{ formatMoney(account.preBalance) }}</text>
          </view>
        </view>

        <!-- 资金明细 -->
        <view class="section-card">
          <view class="section-head">
            <text class="section-title">资金明细</text>
          </view>
          <view class="metric-grid">
            <view class="metric-item">
              <text class="metric-label">可用余额</text>
              <text
                class="metric-value"
                :class="amountClass(account.available)"
              >
                {{ formatMoney(account.available) }}
              </text>
            </view>
            <view class="metric-item">
              <text class="metric-label">冻结资金</text>
              <text class="metric-value">{{
                formatMoney(account.credit)
              }}</text>
            </view>
            <view class="metric-item">
              <text class="metric-label">保证金</text>
              <text class="metric-value">{{
                formatMoney(account.margin)
              }}</text>
            </view>
            <view class="metric-item">
              <text class="metric-label">手续费</text>
              <text class="metric-value">{{
                formatMoney(account.commission)
              }}</text>
            </view>

            <view class="metric-item">
              <text class="metric-label">平仓盈亏</text>
              <text
                class="metric-value"
                :class="amountClass(account.closeProfit)"
              >
                {{ formatSigned(account.closeProfit) }}
              </text>
            </view>
            <view class="metric-item">
              <text class="metric-label">持仓盈亏</text>
              <text
                class="metric-value"
                :class="amountClass(account.positionProfit)"
              >
                {{ formatSigned(account.positionProfit) }}
              </text>
            </view>
            <view class="metric-item">
              <text class="metric-label">持仓市值</text>
              <text class="metric-value">{{
                formatMoney(account.positionValue)
              }}</text>
            </view>
            <view class="metric-item">
              <text class="metric-label">账户状态</text>
              <text class="metric-value status-text">{{
                account.isActive === 1 ? "正常" : "停用"
              }}</text>
            </view>
          </view>
        </view>

        <!-- 订单统计 -->
        <view class="section-card">
          <view class="section-head">
            <text class="section-title">订单统计</text>
            <text class="section-link" @click="goOrders">查看订单</text>
          </view>
          <view class="profit-row">
            <view class="profit-item">
              <text class="profit-label">今日盈亏</text>
              <text
                class="profit-value"
                :class="amountClass(stats.todayProfit)"
              >
                {{ formatSigned(stats.todayProfit) }}
              </text>
            </view>
            <view class="profit-item">
              <text class="profit-label">昨日盈亏</text>
              <text
                class="profit-value"
                :class="amountClass(stats.yesterdayProfit)"
              >
                {{ formatSigned(stats.yesterdayProfit) }}
              </text>
            </view>
            <view class="profit-item">
              <text class="profit-label">总盈亏</text>
              <text
                class="profit-value"
                :class="amountClass(stats.totalProfit)"
              >
                {{ formatSigned(stats.totalProfit) }}
              </text>
            </view>
          </view>

          <view class="metric-grid compact">
            <view class="metric-item">
              <text class="metric-label">胜率</text>
              <text class="metric-value highlight">{{
                formatPercent(stats.winRate)
              }}</text>
            </view>
            <view class="metric-item">
              <text class="metric-label">今日订单</text>
              <text class="metric-value">{{ stats.orderCount || 0 }}</text>
            </view>
            <view class="metric-item">
              <text class="metric-label">订单总数</text>
              <text class="metric-value">{{ stats.totalCount || 0 }}</text>
            </view>
            <view class="metric-item">
              <text class="metric-label">最佳策略</text>
              <text class="metric-value ellipsis">{{
                stats.bestStrategyName || "--"
              }}</text>
            </view>
            <view class="metric-item">
              <text class="metric-label">策略盈亏</text>
              <text
                class="metric-value"
                :class="amountClass(stats.bestStrategyProfit)"
              >
                {{ formatSigned(stats.bestStrategyProfit) }}
              </text>
            </view>
            <view class="metric-item">
              <text class="metric-label">最佳合约</text>
              <text class="metric-value ellipsis">{{
                stats.bastSymbolName || stats.bastSymbol || "--"
              }}</text>
            </view>
          </view>
        </view>
      </view>
    </view>
  </pc-layout>
</template>

<script setup lang="ts">
import { ref, onMounted } from "vue";
import { onShow } from "@dcloudio/uni-app";
import { getOrderStats } from "@/api/order";
import PCLayout from "@/components/pc-layout/pc-layout.vue";
import { useLayout } from "@/composables/useLayout";

const { containerClass } = useLayout();

interface UserAccount {
  userId?: string;
  accountNo?: string;
  investorId?: string;
  totalAssets?: number;
  positionValue?: number;
  balance?: number;
  preBalance?: number;
  available?: number;
  credit?: number;
  commission?: number;
  margin?: number;
  closeProfit?: number;
  positionProfit?: number;
  isActive?: number;
  status?: number;
}

interface OrderStats {
  todayProfit?: number;
  yesterdayProfit?: number;
  totalProfit?: number;
  bestStrategyId?: number;
  bestStrategyName?: string;
  bestStrategyProfit?: number;
  bastSymbol?: string;
  bastSymbolName?: string;
  bastSymbolProfit?: number;
  orderCount?: number;
  totalCount?: number;
  winRate?: number;
  userAccount?: UserAccount;
}

const isH5 = ref(false);
const stats = ref<OrderStats>({});
const account = ref<UserAccount>({});

const toNumber = (value: any) => {
  const n = Number(value);
  return Number.isFinite(n) ? n : 0;
};

const formatMoney = (value: any) => toNumber(value).toFixed(2);

const formatSigned = (value: any) => {
  const n = toNumber(value);
  if (n > 0) return `+${n.toFixed(2)}`;
  return n.toFixed(2);
};

const formatPercent = (value: any) => {
  const n = toNumber(value);
  const percent = n <= 1 ? n * 100 : n;
  return `${percent.toFixed(2)}%`;
};

const amountClass = (value: any) => {
  const n = toNumber(value);
  if (n > 0) return "up";
  if (n < 0) return "down";
  return "";
};

const loadStats = async () => {
  try {
    const response = await getOrderStats({});
    if (response?.code === 0 && response.data) {
      stats.value = response.data;
      account.value = response.data.userAccount || {};
    }
  } catch (error) {
    console.error("获取账户统计失败:", error);
    uni.showToast({ title: "账户数据加载失败", icon: "none" });
  }
};

const goBack = () => uni.navigateBack();
const goRecharge = () => {
  uni.navigateTo({ url: "/packages2/pages/account/recharge" });
};
const goRecords = () => {
  uni.navigateTo({ url: "/packages2/pages/account/records" });
};
const goOrders = () => {
  uni.navigateTo({ url: "/pages/order/index" });
};

onMounted(() => {
  const platform = uni.getDeviceInfo().platform;
  isH5.value = platform === "web";
});

onShow(() => {
  loadStats();
});
</script>

<style lang="scss" scoped>
.account-page {
  min-height: 100vh;
  background: #f8f9fd;
  display: flex;
  flex-direction: column;
}

.account-scroll {
  padding: 20rpx 24rpx 48rpx;
  box-sizing: border-box;
}

.hero-card {
  background: linear-gradient(135deg, #1a1a1a 0%, #2d2a24 60%, #3b3426 100%);
  border-radius: 20rpx;
  padding: 32rpx 28rpx 28rpx;
  color: #fff;
  margin-bottom: 20rpx;
}

.hero-top {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 20rpx;
}

.hero-label {
  display: block;
  font-size: 24rpx;
  color: rgba(255, 255, 255, 0.7);
}

.account-no {
  display: block;
  margin-top: 6rpx;
  font-size: 22rpx;
  color: rgba(255, 255, 255, 0.45);
  font-family: "SF Mono", "Courier New", monospace;
}

.hero-actions {
  display: flex;
  gap: 12rpx;
}

.ghost-btn,
.primary-btn {
  padding: 10rpx 22rpx;
  border-radius: 999rpx;
  font-size: 22rpx;
}

.ghost-btn {
  color: #fff;
  border: 1rpx solid rgba(255, 255, 255, 0.25);
}

.primary-btn {
  background: #f5b21b;
  color: #1a1a1a;
  font-weight: 600;
}

.hero-balance {
  display: block;
  font-size: 56rpx;
  font-weight: 700;
  letter-spacing: 1rpx;
}

.hero-sub {
  display: flex;
  align-items: center;
  gap: 10rpx;
  margin-top: 12rpx;
  font-size: 22rpx;
  color: rgba(255, 255, 255, 0.55);

  .dot {
    opacity: 0.5;
  }
}

.section-card {
  background: #fff;
  border-radius: 16rpx;
  padding: 24rpx;
  margin-bottom: 20rpx;
  border: 1rpx solid #f0f2f5;
}

.section-head {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20rpx;
}

.section-title {
  font-size: 28rpx;
  font-weight: 600;
  color: #1a1a1a;
}

.section-link {
  font-size: 22rpx;
  color: #f5b21b;
}

.metric-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 16rpx;

  &.compact {
    margin-top: 20rpx;
  }
}

.metric-item {
  background: #fafbfc;
  border-radius: 12rpx;
  padding: 18rpx 16rpx;
  border: 1rpx solid #f0f2f5;
}

.metric-label {
  display: block;
  font-size: 22rpx;
  color: #6c757d;
  margin-bottom: 8rpx;
}

.metric-value {
  display: block;
  font-size: 28rpx;
  font-weight: 600;
  color: #1a1a1a;

  &.ellipsis {
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
  }

  &.highlight {
    color: #f5b21b;
  }

  &.up {
    color: #ff3b30;
  }

  &.down {
    color: #34c759;
  }
}

.status-text {
  color: #16a34a;
}

.profit-row {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 12rpx;
}

.profit-item {
  text-align: center;
  padding: 16rpx 8rpx;
  background: #fafbfc;
  border-radius: 12rpx;
  border: 1rpx solid #f0f2f5;
}

.profit-label {
  display: block;
  font-size: 20rpx;
  color: #6c757d;
  margin-bottom: 8rpx;
}

.profit-value {
  display: block;
  font-size: 26rpx;
  font-weight: 700;

  &.up {
    color: #ff3b30;
  }

  &.down {
    color: #34c759;
  }
}

// #ifdef H5
@media screen and (min-width: 768px) {
  .account-page.device-tablet,
  .account-page.device-desktop {
    padding: 16px;
  }

  .account-scroll {
    max-width: 860px;
    margin: 0 auto;
  }

  .metric-grid {
    grid-template-columns: repeat(4, 1fr);
  }
}
// #endif
</style>
