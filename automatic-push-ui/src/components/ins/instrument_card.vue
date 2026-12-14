<template>
  <view class="content">
    <!-- 合约基本信息 -->
    <view class="contract-header">
      <view class="contract-info">
        <view
          class="contract-icon"
          :style="getContractIconStyle(contractInfo.symbol)"
        >
          <text class="icon-text">{{
            getContractInitial(contractInfo.symbol)
          }}</text>
        </view>
        <view class="contract-details">
          <text class="contract-name">{{ contractInfo.name }}</text>
          <view class="contract-meta">
            <text class="contract-symbol">{{ contractInfo.symbol }}</text>
            <text class="contract-exchange">{{ contractInfo.exchange }}</text>
          </view>
          <text class="subscribe-time"
            >订阅时间：{{ formatDate(contractInfo.subscribeTime) }}</text
          >
        </view>
      </view>

      <!-- 价格信息 -->
      <view class="price-section">
        <text
          class="current-price"
          :class="getPriceClass(contractInfo.changePercent)"
        >
          {{ formatPrice(contractInfo.currentPrice) }}
        </text>
        <view class="price-changes">
          <text
            class="change-points"
            :class="getPriceClass(contractInfo.changePercent)"
          >
            {{ formatChange(contractInfo.changePoints) }}
          </text>
          <text
            class="change-percent"
            :class="getPriceClass(contractInfo.changePercent)"
          >
            {{ formatPercent(contractInfo.changePercent) }}
          </text>
        </view>
      </view>
    </view>

    <!-- 市场数据田字格 -->
    <view class="market-grid">
      <!-- 第一行 -->
      <view class="grid-row">
        <!-- 成交量 -->
        <view class="grid-item">
          <view class="grid-header">
            <text class="grid-label">成交量</text>
            <u-icon name="bar-chart" size="14" color="#f5b21b" />
          </view>
          <text class="grid-main">{{
            formatVolume(marketData.volume.current)
          }}</text>
          <view class="grid-sub">
            <text class="sub-text"
              >昨日 {{ formatVolume(marketData.volume.yesterday) }}</text
            >
            <text
              class="change-text"
              :class="getVolumeChangeClass(marketData.volume.change)"
            >
              {{ formatVolumeChange(marketData.volume.change) }}
            </text>
          </view>
        </view>

        <!-- 持仓量 -->
        <view class="grid-item">
          <view class="grid-header">
            <text class="grid-label">持仓量</text>
            <u-icon name="pie-chart" size="14" color="#f5576c" />
          </view>
          <text class="grid-main">{{
            formatVolume(marketData.openInterest.current)
          }}</text>
          <view class="grid-sub">
            <text class="sub-text"
              >昨日 {{ formatVolume(marketData.openInterest.yesterday) }}</text
            >
            <text
              class="change-text"
              :class="getVolumeChangeClass(marketData.openInterest.change)"
            >
              {{ formatVolumeChange(marketData.openInterest.change) }}
            </text>
          </view>
        </view>
      </view>

      <!-- 第二行 -->
      <view class="grid-row">
        <!-- 资金流向 -->
        <view class="grid-item">
          <view class="grid-header">
            <text class="grid-label">资金流向</text>
            <u-icon name="trending-up" size="14" color="#00f2fe" />
          </view>
          <text
            class="grid-main"
            :class="getMoneyFlowClass(marketData.moneyFlow.direction)"
          >
            {{ marketData.moneyFlow.direction }}
          </text>
          <view class="grid-sub">
            <text class="sub-text">{{
              formatAmount(marketData.moneyFlow.amount)
            }}</text>
            <text class="sub-text">换手 {{ marketData.turnoverRate }}%</text>
          </view>
        </view>

        <!-- 波动率 -->
        <view class="grid-item">
          <view class="grid-header">
            <text class="grid-label">波动率</text>
            <u-icon name="activity" size="14" color="#38f9d7" />
          </view>
          <text class="grid-main">{{ marketData.volatility }}%</text>
          <view class="grid-sub">
            <text class="sub-text">日振幅 {{ marketData.dayAmplitude }}%</text>
            <text class="sub-text"
              >历史 {{ marketData.historicalVolatility }}%</text
            >
          </view>
        </view>
      </view>
    </view>

    <!-- 技术指标田字格 -->
    <view class="indicators-grid-compact">
      <view class="section-header-compact">
        <text class="section-title">技术指标</text>
        <view class="refresh-btn" @click="refreshIndicators">
          <u-icon name="reload" size="16" color="#787B86" />
        </view>
      </view>

      <!-- 指标网格 -->
      <view class="indicators-container">
        <!-- 第一行 -->
        <view class="indicators-row">
          <view
            v-for="(indicator, key) in Object.entries(
              technicalIndicators
            ).slice(0, 3)"
            :key="key"
            class="indicator-compact"
          >
            <view class="indicator-header-compact">
              <text class="indicator-name-compact">{{
                indicator[1].name
              }}</text>
              <text class="indicator-period-compact">{{
                indicator[1].period
              }}</text>
            </view>
            <text
              class="indicator-value-compact"
              :class="getIndicatorClass(indicator[0], indicator[1].value)"
            >
              {{ formatIndicatorValue(indicator[0], indicator[1].value) }}
            </text>
            <text
              class="indicator-signal-compact"
              :class="getSignalClass(indicator[1].signal)"
            >
              {{ getSignalText(indicator[1].signal) }}
            </text>
          </view>
        </view>

        <!-- 第二行 -->
        <view class="indicators-row">
          <view
            v-for="(indicator, key) in Object.entries(
              technicalIndicators
            ).slice(3, 6)"
            :key="key"
            class="indicator-compact"
          >
            <view class="indicator-header-compact">
              <text class="indicator-name-compact">{{
                indicator[1].name
              }}</text>
              <text class="indicator-period-compact">{{
                indicator[1].period
              }}</text>
            </view>
            <text
              class="indicator-value-compact"
              :class="getIndicatorClass(indicator[0], indicator[1].value)"
            >
              {{ formatIndicatorValue(indicator[0], indicator[1].value) }}
            </text>
            <text
              class="indicator-signal-compact"
              :class="getSignalClass(indicator[1].signal)"
            >
              {{ getSignalText(indicator[1].signal) }}
            </text>
          </view>
        </view>
      </view>
    </view>
  </view>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from "vue";

// 类型定义
interface ContractInfo {
  id: string;
  symbol: string;
  name: string;
  exchange: string;
  currentPrice: number;
  changePoints: number;
  changePercent: number;
  subscribeTime: string;
  isFavorite: boolean;
}

interface MarketData {
  volume: {
    current: number;
    yesterday: number;
    change: number;
    amplitude: number;
  };
  openInterest: {
    current: number;
    yesterday: number;
    change: number;
    amplitude: number;
  };
  moneyFlow: {
    direction: "流入" | "流出" | "平衡";
    amount: number;
  };
  turnoverRate: number;
  volatility: number;
  dayAmplitude: number;
  historicalVolatility: number;
}

interface TechnicalIndicator {
  name: string;
  period: string;
  value: number;
  signal: "BUY" | "SELL" | "HOLD";
}

// 响应式数据
const contractInfo = ref<ContractInfo>({
  id: "1",
  symbol: "CU2312",
  name: "沪铜主力",
  exchange: "SHFE",
  currentPrice: 68450,
  changePoints: 320,
  changePercent: 0.47,
  subscribeTime: "2024-01-15T09:30:00",
  isFavorite: true,
});

const marketData = ref<MarketData>({
  volume: {
    current: 345670,
    yesterday: 312450,
    change: 33220,
    amplitude: 10.6,
  },
  openInterest: {
    current: 234560,
    yesterday: 228900,
    change: 5660,
    amplitude: 2.5,
  },
  moneyFlow: {
    direction: "流入",
    amount: 198700,
  },
  turnoverRate: 14.7,
  volatility: 24.5,
  dayAmplitude: 3.2,
  historicalVolatility: 28.1,
});

const technicalIndicators = ref<Record<string, TechnicalIndicator>>({
  rsi: {
    name: "RSI",
    period: "14日",
    value: 68.5,
    signal: "BUY",
  },
  macd: {
    name: "MACD",
    period: "12,26,9",
    value: 0.125,
    signal: "BUY",
  },
  cci: {
    name: "CCI",
    period: "20日",
    value: 145.2,
    signal: "BUY",
  },
  kdj: {
    name: "KDJ",
    period: "9,3,3",
    value: 75.3,
    signal: "SELL",
  },
  ma5: {
    name: "MA5",
    period: "5日",
    value: 68200,
    signal: "HOLD",
  },
  ma20: {
    name: "MA20",
    period: "20日",
    value: 67800,
    signal: "HOLD",
  },
});

const tradeHistory = ref([
  {
    id: "1",
    type: "BUY",
    price: 68200,
    volume: 2,
    time: "2024-01-15T10:30:00",
    profit: 500,
  },
  {
    id: "2",
    type: "SELL",
    price: 68450,
    volume: 2,
    time: "2024-01-15T14:15:00",
    profit: 500,
  },
  {
    id: "3",
    type: "BUY",
    price: 68100,
    volume: 1,
    time: "2024-01-14T11:20:00",
    profit: -150,
  },
]);

// 弹窗和模态框状态
const showStrategyModal = ref(false);
const showStrategyActionSheet = ref(false);
const isEditMode = ref(false);

// 计算属性和方法
const goBack = () => {
  uni.navigateBack();
};

const toggleFavorite = () => {
  contractInfo.value.isFavorite = !contractInfo.value.isFavorite;
  uni.showToast({
    title: contractInfo.value.isFavorite ? "已收藏" : "已取消收藏",
    icon: "success",
  });
};

const refreshIndicators = () => {
  uni.showToast({
    title: "正在刷新指标...",
    icon: "loading",
  });

  // 模拟刷新数据
  setTimeout(() => {
    uni.showToast({
      title: "指标已更新",
      icon: "success",
    });
  }, 1500);
};

// 工具函数
const getContractInitial = (symbol: string): string => {
  return symbol.charAt(0).toUpperCase();
};

const getContractIconStyle = (symbol: string) => {
  const colors = [
    "linear-gradient(135deg, #f5b21b 0%, #764ba2 100%)",
    "linear-gradient(135deg, #f093fb 0%, #f5576c 100%)",
    "linear-gradient(135deg, #4facfe 0%, #00f2fe 100%)",
    "linear-gradient(135deg, #43e97b 0%, #38f9d7 100%)",
    "linear-gradient(135deg, #fa709a 0%, #fee140 100%)",
  ];

  const hash = symbol
    .split("")
    .reduce((acc, char) => acc + char.charCodeAt(0), 0);
  const colorIndex = hash % colors.length;

  return { backgroundImage: colors[colorIndex] };
};

const getPriceClass = (changePercent: number): string => {
  if (changePercent > 0) return "price-up";
  if (changePercent < 0) return "price-down";
  return "price-neutral";
};

const getVolumeChangeClass = (change: number): string => {
  if (change > 0) return "volume-up";
  if (change < 0) return "volume-down";
  return "volume-neutral";
};

const getMoneyFlowClass = (direction: string): string => {
  switch (direction) {
    case "流入":
      return "flow-in";
    case "流出":
      return "flow-out";
    default:
      return "flow-balance";
  }
};

const getIndicatorClass = (key: string, value: number): string => {
  switch (key) {
    case "rsi":
      if (value > 70) return "rsi-overbought";
      if (value < 30) return "rsi-oversold";
      return "rsi-normal";
    case "macd":
      return value > 0 ? "indicator-positive" : "indicator-negative";
    case "cci":
      if (value > 100) return "cci-overbought";
      if (value < -100) return "cci-oversold";
      return "cci-normal";
    default:
      return "indicator-neutral";
  }
};

const getSignalClass = (signal: string): string => {
  switch (signal) {
    case "BUY":
      return "signal-buy";
    case "SELL":
      return "signal-sell";
    default:
      return "signal-hold";
  }
};

const getSignalText = (signal: string): string => {
  switch (signal) {
    case "BUY":
      return "买入";
    case "SELL":
      return "卖出";
    default:
      return "持有";
  }
};

const getPerformanceClass = (value: number): string => {
  if (value > 0) return "performance-positive";
  if (value < 0) return "performance-negative";
  return "performance-neutral";
};

const getTradeTypeClass = (type: string): string => {
  return type === "BUY" ? "trade-buy" : "trade-sell";
};

const getTradeTypeText = (type: string): string => {
  return type === "BUY" ? "买入" : "卖出";
};

const getProfitClass = (profit: number): string => {
  if (profit > 0) return "profit-positive";
  if (profit < 0) return "profit-negative";
  return "profit-neutral";
};

const formatPrice = (price: number): string => {
  return price.toLocaleString("zh-CN", {
    minimumFractionDigits: 0,
    maximumFractionDigits: 0,
  });
};

const formatChange = (change: number): string => {
  const prefix = change >= 0 ? "+" : "";
  return `${prefix}${change}`;
};

const formatPercent = (percent: number): string => {
  const prefix = percent >= 0 ? "+" : "";
  return `${prefix}${percent.toFixed(2)}%`;
};

const formatVolume = (volume: number): string => {
  if (volume >= 10000) {
    return `${(volume / 10000).toFixed(1)}万`;
  }
  return volume.toString();
};

const formatVolumeChange = (change: number): string => {
  const prefix = change >= 0 ? "+" : "";
  const formattedChange =
    Math.abs(change) >= 10000
      ? `${(change / 10000).toFixed(1)}万`
      : change.toString();
  return `${prefix}${formattedChange}`;
};

const formatAmount = (amount: number): string => {
  const absAmount = Math.abs(amount);
  if (absAmount >= 10000) {
    return `${(amount / 10000).toFixed(1)}万`;
  }
  return amount.toString();
};

const formatDate = (dateString: string): string => {
  const date = new Date(dateString);
  return date.toLocaleDateString("zh-CN", {
    year: "numeric",
    month: "short",
    day: "numeric",
  });
};

const formatDateTime = (dateString: string): string => {
  const date = new Date(dateString);
  return date.toLocaleString("zh-CN", {
    month: "short",
    day: "numeric",
    hour: "2-digit",
    minute: "2-digit",
  });
};

const formatIndicatorValue = (key: string, value: number): string => {
  switch (key) {
    case "rsi":
    case "cci":
    case "kdj":
      return value.toFixed(1);
    case "macd":
      return value.toFixed(3);
    case "ma5":
    case "ma20":
      return value.toFixed(0);
    default:
      return value.toString();
  }
};

// 生命周期
onMounted(() => {
  console.log("合约详情页面初始化");
});
</script>

<style lang="scss" scoped>
.subscription-detail {
  background: #f8f9fa;
  min-height: 100vh;
}

.favorite-btn {
  width: 64rpx;
  height: 64rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #f5f5f7;
  border-radius: 50%;
  margin-right: 16rpx;
  transition: all 0.2s ease;

  &:active {
    transform: scale(0.95);
    background: #e5e5ea;
  }
}

.content {
  flex: 1;
  padding: 0 24rpx 24rpx 24rpx; // 明确设置四个方向的 padding
  box-sizing: border-box; // 确保 padding 计算正确
}

// 合约头部信息
.contract-header {
  background: #ffffff;
  border-radius: 16rpx;
  padding: 32rpx;
  margin: 24rpx 0;
  box-shadow: 0 2rpx 12rpx rgba(0, 0, 0, 0.08);
  display: flex;
  justify-content: space-between;

  align-items: center;
  // 移除过大的 gap，改用合理的间距
  width: 100%;
  box-sizing: border-box;
}

.contract-info {
  display: flex;
  align-items: center;
  flex: 1;
  min-width: 56%; // 防止 flex 子项溢出
}

.contract-icon {
  width: 80rpx;
  height: 80rpx;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 24rpx;
  flex-shrink: 0;
}

.icon-text {
  font-size: 32rpx;
  font-weight: 600;
  color: #ffffff;
}

.contract-details {
  flex: 1;
  min-width: 0; // 防止文本溢出
}

.contract-name {
  font-size: 32rpx;
  font-weight: 600;
  color: #131722;
  line-height: 1.3;
  margin-bottom: 8rpx;
  display: block;
  word-break: break-all; // 防止长文本溢出
}

.contract-meta {
  display: flex;
  align-items: center;
  gap: 16rpx;
  margin-bottom: 8rpx;
  flex-wrap: wrap; // 允许换行
}

.contract-symbol {
  font-size: 24rpx;
  color: #787b86;
  font-weight: 500;
}

.contract-exchange {
  font-size: 20rpx;
  color: #9598a1;
  padding: 4rpx 12rpx;
  background: #f5f5f7;
  border-radius: 8rpx;
  flex-shrink: 0;
}

.subscribe-time {
  font-size: 22rpx;
  color: #9598a1;
}

.price-section {
  text-align: right;
  flex-shrink: 0; // 防止价格区域被压缩
  margin-left: 20rpx; // 合理的左边距
}

.current-price {
  font-size: 36rpx;
  font-weight: 600;
  line-height: 1.2;
  margin-bottom: 8rpx;
  display: block;

  &.price-up {
    color: #f23645;
  }
  &.price-down {
    color: #00bf63;
  }
  &.price-neutral {
    color: #131722;
  }
}

.price-changes {
  display: flex;
  flex-direction: column;
  gap: 4rpx;
}

.change-points,
.change-percent {
  font-size: 24rpx;
  font-weight: 500;

  &.price-up {
    color: #f23645;
  }
  &.price-down {
    color: #00bf63;
  }
  &.price-neutral {
    color: #787b86;
  }
}

// 市场数据田字格样式
.market-grid {
  background: #ffffff;
  border-radius: 16rpx;
  margin: 0 0 24rpx 0; // 确保只有底部边距
  box-shadow: 0 2rpx 12rpx rgba(0, 0, 0, 0.06);
  overflow: hidden;
  width: 100%;
  box-sizing: border-box;
}

.grid-row {
  display: flex;
  border-bottom: 1rpx solid #f1f3f4;

  &:last-child {
    border-bottom: none;
  }
}

.grid-item {
  flex: 1;
  padding: 24rpx 20rpx;
  border-right: 1rpx solid #f1f3f4;
  display: flex;
  flex-direction: column;
  gap: 8rpx;
  box-sizing: border-box;

  &:last-child {
    border-right: none;
  }
}

.grid-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 4rpx;
}

.grid-label {
  font-size: 22rpx;
  color: #787b86;
  font-weight: 500;
}

.grid-main {
  font-size: 28rpx;
  font-weight: 600;
  color: #131722;
  line-height: 1.2;
  margin-bottom: 4rpx;

  &.flow-in {
    color: #f23645;
  }
  &.flow-out {
    color: #00bf63;
  }
  &.flow-balance {
    color: #787b86;
  }
}

.grid-sub {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.sub-text {
  font-size: 18rpx;
  color: #9598a1;
}

.change-text {
  font-size: 18rpx;
  font-weight: 500;

  &.volume-up {
    color: #f23645;
  }
  &.volume-down {
    color: #00bf63;
  }
  &.volume-neutral {
    color: #787b86;
  }
}

// 紧凑版技术指标样式
.indicators-grid-compact {
  background: #ffffff;
  border-radius: 16rpx;
  margin-bottom: 24rpx;
  box-shadow: 0 2rpx 12rpx rgba(0, 0, 0, 0.06);
  width: 100%;
  box-sizing: border-box;
}

.section-header-compact {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 24rpx 20rpx 16rpx;
  border-bottom: 1rpx solid #f1f3f4;
}

.indicators-container {
  padding: 16rpx 0;
}

.indicators-row {
  display: flex;
  border-bottom: 1rpx solid #f8f9fa;

  &:last-child {
    border-bottom: none;
  }
}

.indicator-compact {
  flex: 1;
  padding: 16rpx 20rpx;
  border-right: 1rpx solid #f8f9fa;
  display: flex;
  flex-direction: column;
  align-items: center;
  text-align: center;
  box-sizing: border-box;

  &:last-child {
    border-right: none;
  }
}

.indicator-header-compact {
  display: flex;
  flex-direction: column;
  align-items: center;
  margin-bottom: 8rpx;
}

.indicator-name-compact {
  font-size: 20rpx;
  font-weight: 600;
  color: #131722;
  margin-bottom: 2rpx;
}

.indicator-period-compact {
  font-size: 16rpx;
  color: #9598a1;
}

.indicator-value-compact {
  font-size: 24rpx;
  font-weight: 600;
  margin-bottom: 6rpx;
  line-height: 1.2;

  &.indicator-positive {
    color: #f23645;
  }
  &.indicator-negative {
    color: #00bf63;
  }
  &.indicator-neutral {
    color: #131722;
  }
  &.rsi-overbought {
    color: #f23645;
  }
  &.rsi-oversold {
    color: #00bf63;
  }
  &.rsi-normal {
    color: #131722;
  }
  &.cci-overbought {
    color: #f23645;
  }
  &.cci-oversold {
    color: #00bf63;
  }
  &.cci-normal {
    color: #131722;
  }
}

.indicator-signal-compact {
  font-size: 16rpx;
  font-weight: 500;
  padding: 2rpx 8rpx;
  border-radius: 6rpx;

  &.signal-buy {
    background: rgba(242, 54, 69, 0.1);
    color: #f23645;
  }
  &.signal-sell {
    background: rgba(0, 191, 99, 0.1);
    color: #00bf63;
  }
  &.signal-hold {
    background: rgba(120, 123, 134, 0.1);
    color: #787b86;
  }
}

// 通用区块样式
// .section {
//   background: #ffffff;
//   border-radius: 16rpx;
//   margin-bottom: 24rpx;
//   box-shadow: 0 2rpx 12rpx rgba(0, 0, 0, 0.06);
// }
.section {
  background: #ffffff;
  border-radius: 16rpx;
  margin-bottom: 24rpx;
  box-shadow: 0 2rpx 12rpx rgba(0, 0, 0, 0.06);
  width: 100%;
  box-sizing: border-box;
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 32rpx 32rpx 0;
  margin-bottom: 24rpx;
}

.section-title {
  font-size: 30rpx;
  font-weight: 600;
  color: #131722;
}

.refresh-btn,
.add-strategy-btn {
  display: flex;
  align-items: center;
  gap: 8rpx;
  padding: 8rpx 16rpx;
  background: #f5f5f7;
  border-radius: 12rpx;
  transition: all 0.2s ease;

  &:active {
    background: #e5e5ea;
  }
}

.add-text {
  font-size: 24rpx;
  color: #f5b21b;
  font-weight: 500;
}

.view-all {
  font-size: 24rpx;
  color: #f5b21b;
  font-weight: 500;
}

// 策略配置样式
.configured-strategies {
  padding: 0 32rpx 32rpx;
}

.strategy-card {
  background: #f8f9fa;
  border-radius: 12rpx;
  padding: 24rpx;
  margin-bottom: 16rpx;
  border: 1rpx solid #f1f3f4;
  transition: all 0.2s ease;

  &:active {
    background: #f0f0f0;
  }

  &:last-child {
    margin-bottom: 0;
  }
}

.strategy-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16rpx;
}

.strategy-info {
  display: flex;
  align-items: center;
  gap: 16rpx;
  flex: 1;
}

.strategy-name {
  font-size: 28rpx;
  font-weight: 600;
  color: #131722;
}

.strategy-status {
  padding: 4rpx 12rpx;
  border-radius: 8rpx;
  font-size: 20rpx;
  font-weight: 500;
  background: rgba(120, 123, 134, 0.1);
  color: #787b86;

  &.active {
    background: rgba(41, 98, 255, 0.1);
    color: #f5b21b;
  }
}

.status-text {
  font-size: 20rpx;
}

.strategy-actions {
  display: flex;
  align-items: center;
  gap: 16rpx;
}

.strategy-params {
  display: flex;
  flex-wrap: wrap;
  gap: 16rpx;
  margin-bottom: 16rpx;
}

.param-text {
  font-size: 22rpx;
  color: #787b86;
  background: #ffffff;
  padding: 6rpx 12rpx;
  border-radius: 8rpx;
  border: 1rpx solid #e9ecef;
}

.strategy-performance {
  display: flex;
  gap: 32rpx;
}

.perf-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 4rpx;
}

.perf-label {
  font-size: 20rpx;
  color: #787b86;
}

.perf-value {
  font-size: 24rpx;
  font-weight: 600;

  &.performance-positive {
    color: #f23645;
  }
  &.performance-negative {
    color: #00bf63;
  }
  &.performance-neutral {
    color: #787b86;
  }
}

// 空状态样式
.empty-strategies {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 80rpx 40rpx;
  text-align: center;
}

.empty-text {
  font-size: 28rpx;
  color: #787b86;
  margin: 24rpx 0 8rpx;
}

.empty-desc {
  font-size: 24rpx;
  color: #9598a1;
}

// 止盈止损规则样式
.risk-section {
  .section-header {
    align-items: flex-start;
  }
}

.rule-switch {
  display: flex;
  align-items: center;
  gap: 12rpx;
}

.switch-label {
  font-size: 24rpx;
  color: #787b86;
}

.risk-config {
  padding: 0 32rpx 32rpx;
}

.risk-item {
  margin-bottom: 32rpx;

  &:last-child {
    margin-bottom: 0;
  }
}

.risk-title {
  font-size: 26rpx;
  font-weight: 600;
  color: #131722;
  margin-bottom: 16rpx;
  display: block;
}

.risk-options {
  background: #f8f9fa;
  border-radius: 12rpx;
  padding: 20rpx;
}

.option-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 16rpx;

  &:last-child {
    margin-bottom: 0;
  }
}

.option-label {
  font-size: 24rpx;
  color: #495057;
  font-weight: 500;
}

.picker-display {
  display: flex;
  align-items: center;
  gap: 8rpx;
  padding: 12rpx 16rpx;
  background: #ffffff;
  border: 1rpx solid #e9ecef;
  border-radius: 8rpx;
  font-size: 24rpx;
  color: #131722;
  cursor: pointer;
  min-width: 200rpx;
  justify-content: space-between;
}

.input-group {
  display: flex;
  align-items: center;
  gap: 8rpx;
}

.unit {
  font-size: 24rpx;
  color: #787b86;
  font-weight: 500;
}

.advanced-settings {
  background: #f8f9fa;
  border-radius: 12rpx;
  padding: 20rpx;
  margin-top: 16rpx;
}

.setting-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 16rpx;

  &:last-child {
    margin-bottom: 0;
  }
}

.setting-label {
  font-size: 24rpx;
  color: #495057;
  font-weight: 500;
}

.trailing-config {
  margin-top: 16rpx;
  padding-top: 16rpx;
  border-top: 1rpx solid #e9ecef;
}

.save-section {
  margin-top: 32rpx;
}

// 历史记录样式
.history-list {
  padding: 0 32rpx 32rpx;
}

.history-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20rpx;
  background: #f8f9fa;
  border-radius: 12rpx;
  margin-bottom: 12rpx;
  border: 1rpx solid #f1f3f4;

  &:last-child {
    margin-bottom: 0;
  }
}

.trade-info {
  flex: 1;
}

.trade-header {
  display: flex;
  align-items: center;
  gap: 16rpx;
  margin-bottom: 8rpx;
}

.trade-type {
  font-size: 22rpx;
  font-weight: 600;
  padding: 4rpx 12rpx;
  border-radius: 8rpx;

  &.trade-buy {
    background: rgba(242, 54, 69, 0.1);
    color: #f23645;
  }
  &.trade-sell {
    background: rgba(0, 191, 99, 0.1);
    color: #00bf63;
  }
}

.trade-time {
  font-size: 20rpx;
  color: #9598a1;
}

.trade-details {
  display: flex;
  gap: 24rpx;
}

.trade-price,
.trade-volume {
  font-size: 22rpx;
  color: #787b86;
}

.trade-result {
  text-align: right;
}

.profit {
  font-size: 28rpx;
  font-weight: 600;

  &.profit-positive {
    color: #f23645;
  }
  &.profit-negative {
    color: #00bf63;
  }
  &.profit-neutral {
    color: #787b86;
  }
}

// 策略配置弹窗样式
.strategy-modal {
  background: #ffffff;
  max-height: 90vh;
  display: flex;
  flex-direction: column;
  border-radius: 20rpx 20rpx 0 0;
  overflow: hidden;
}

.modal-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 32rpx;
  border-bottom: 1rpx solid #f0f0f0;
  flex-shrink: 0;
  background: #ffffff;
}

.modal-title {
  font-size: 32rpx;
  font-weight: 600;
  color: #131722;
}

.modal-content {
  flex: 1;
  overflow-y: auto;
  padding: 24rpx 32rpx;
  background: #ffffff;
}

.form-section {
  margin-bottom: 32rpx;

  &:last-child {
    margin-bottom: 0;
  }
}

.form-title {
  font-size: 28rpx;
  font-weight: 600;
  color: #131722;
  margin-bottom: 20rpx;
  display: block;
}

.form-group {
  display: flex;
  flex-direction: column;
  gap: 20rpx;
}

.form-item {
  display: flex;
  flex-direction: column;
  gap: 12rpx;
}

.form-label {
  font-size: 24rpx;
  color: #495057;
  font-weight: 500;
}

// 策略类型选择卡片
.strategy-types {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 16rpx;
}

.strategy-type-card {
  padding: 24rpx 16rpx;
  background: #f8f9fa;
  border: 2rpx solid #f1f3f4;
  border-radius: 12rpx;
  display: flex;
  flex-direction: column;
  align-items: center;
  text-align: center;
  gap: 8rpx;
  cursor: pointer;
  transition: all 0.2s ease;

  &.selected {
    background: rgba(41, 98, 255, 0.05);
    border-color: #f5b21b;
  }

  &:active {
    transform: scale(0.98);
  }
}

.type-name {
  font-size: 24rpx;
  font-weight: 600;
  color: #131722;
}

.type-desc {
  font-size: 20rpx;
  color: #787b86;
  line-height: 1.3;
}

.modal-footer {
  display: flex;
  gap: 16rpx;
  padding: 24rpx 32rpx;
  background: #ffffff;
  border-top: 1rpx solid #f0f0f0;
  flex-shrink: 0;
}

// 响应式处理
@media (max-width: 750px) {
  .content {
    padding: 0 16rpx 24rpx 16rpx; // 移动端减少左右 padding
  }

  //   .contract-header {
  //     flex-direction: column;
  //     gap: 20rpx;
  //     align-items: flex-start;
  //   }

  .price-section {
    text-align: left;
    width: 100%;
    margin-left: 100rpx; // 合理的左边距
  }

  .grid-item {
    padding: 20rpx 50rpx;
  }

  .indicator-compact {
    padding: 12rpx 16rpx;
  }

  .grid-main {
    font-size: 26rpx;
  }

  .indicator-value-compact {
    font-size: 22rpx;
  }

  .strategy-types {
    grid-template-columns: 1fr;
  }
}

// 选择器包装
.picker-wrapper {
  min-width: 200rpx;
}

.picker-display {
  display: flex;
  align-items: center;
  gap: 8rpx;
  padding: 12rpx 16rpx;
  background: #ffffff;
  border: 1rpx solid #e9ecef;
  border-radius: 8rpx;
  font-size: 24rpx;
  color: #131722;
  cursor: pointer;
  min-width: 180rpx;
  justify-content: space-between;
  transition: border-color 0.2s ease;

  &:active {
    border-color: #f5b21b;
  }
}

// 阶段式止盈配置
.staged-profit-config {
  margin-top: 16rpx;
  background: #ffffff;
  border-radius: 12rpx;
  padding: 20rpx;
  border: 1rpx solid #e9ecef;
}

.config-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20rpx;
}

.config-title {
  font-size: 22rpx;
  font-weight: 600;
  color: #131722;
}

.add-stage-btn {
  display: flex;
  align-items: center;
  gap: 6rpx;
  padding: 6rpx 12rpx;
  background: #f5f5f7;
  border-radius: 8rpx;
  transition: all 0.2s ease;

  &:active {
    background: #e5e5ea;
  }
}

.profit-stages {
  display: flex;
  flex-direction: column;
  gap: 16rpx;
}

.profit-stage {
  background: #f8f9fa;
  border-radius: 10rpx;
  padding: 16rpx;
  border: 1rpx solid #f1f3f4;
}

.stage-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12rpx;
}

.stage-title {
  font-size: 20rpx;
  font-weight: 600;
  color: #495057;
}

.stage-inputs {
  display: flex;
  flex-direction: column;
  gap: 12rpx;
}

.stage-input-group {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.stage-label {
  font-size: 20rpx;
  color: #495057;
  font-weight: 500;
}

// 高级设置样式增强
.partial-config,
.time-config {
  margin-top: 12rpx;
  padding-top: 12rpx;
  border-top: 1rpx solid #e9ecef;
}

.setting-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 16rpx;
  padding: 4rpx 0;

  &:last-child {
    margin-bottom: 0;
  }
}

.setting-label {
  font-size: 24rpx;
  color: #495057;
  font-weight: 500;
}

// 输入框组合优化
.input-group {
  display: flex;
  align-items: center;
  gap: 8rpx;

  .u-input {
    flex-shrink: 0;
  }
}

.unit {
  font-size: 22rpx;
  color: #787b86;
  font-weight: 500;
  flex-shrink: 0;
  min-width: 30rpx;
}

// 响应式优化
@media (max-width: 750px) {
  .stage-inputs {
    gap: 8rpx;
  }

  .stage-input-group {
    flex-direction: column;
    align-items: flex-start;
    gap: 6rpx;
  }

  .picker-wrapper {
    min-width: 160rpx;
  }

  .picker-display {
    min-width: 140rpx;
    font-size: 22rpx;
    padding: 10rpx 12rpx;
  }
}
</style>