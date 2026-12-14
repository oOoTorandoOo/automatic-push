<!-- components/ContractList.vue -->
<template>
  <view class="contract-list">
    <view class="header">
      <text class="title">合约列表</text>
      <text class="count">{{ contractList.length }} 个合约</text>
    </view>

    <scroll-view class="list" scroll-y>
      <view
        v-for="contract in contractList"
        :key="contract.code"
        class="contract-item"
      >
        <view class="contract-main" @click="selectContract(contract)">
          <view class="contract-info">
            <text class="code">{{ contract.code }}</text>
            <text class="name">{{ contract.name }}</text>
          </view>

          <view class="price-info">
            <text class="price" :class="getPriceClass(contract)">
              {{ formatPrice(contract.price) }}
            </text>
            <text class="change" :class="getChangeClass(contract)">
              {{ formatChange(contract.change, contract.changePercent) }}
            </text>
          </view>

          <view class="indicators">
            <view
              v-for="indicator in props.visibleIndicators"
              :key="indicator.key"
              class="indicator-item"
            >
              <text class="indicator-label">{{ indicator.name }}:</text>
              <text class="indicator-value">
                {{ formatIndicatorValue(contract.indicators?.[indicator.key]) }}
              </text>
            </view>
          </view>
        </view>

        <!-- 测试订阅按钮 -->
        <view class="test-actions">
          <button
            v-if="!subscribedContracts.has(contract.code)"
            class="subscribe-btn"
            size="mini"
            type="primary"
            @click.stop="testSubscribe(contract.code)"
          >
            订阅
          </button>
          <button
            v-else
            class="unsubscribe-btn"
            size="mini"
            type="warn"
            @click.stop="testUnsubscribe(contract.code)"
          >
            取消订阅
          </button>
          <text
            class="subscribe-status"
            v-if="subscribedContracts.has(contract.code)"
          >
            ✓ 已订阅
          </text>
        </view>
      </view>
    </scroll-view>
  </view>
</template>

<script setup lang="ts">
import { ref, onMounted, onUnmounted, computed } from "vue";
import { useWebSocket } from "@/composables/useWebSocket";
import type { WebSocketMessage, SubscriptionRequest } from "@/types/websocket";
import marketWebSocket from "@/utils/websocket";

// 定义合约接口
interface Contract {
  code: string;
  name: string;
  price?: number;
  change?: number;
  changePercent?: number;
  volume?: number;
  indicators?: Record<string, any>;
  highPrice?: number;
  lowPrice?: number;
  openInterest?: number;
}

interface IndicatorData {
  value?: number | object;
  description?: string;
}

interface ContractData extends Contract {}

const props = withDefaults(
  defineProps<{
    contracts?: Contract[];
    visibleIndicators?: Array<{ key: string; name: string }>;
  }>(),
  {
    contracts: () => [],
    visibleIndicators: () => [],
  }
);

const emit = defineEmits<{
  contractSelect: [contract: Contract];
}>();

const { subscribe, unsubscribe, onMessage, offMessage } =
  useWebSocket("contract_list_demo");

const contractData = ref<Record<string, Contract>>({});
const contractList = computed(() => Object.values(contractData.value));
const subscribedContracts = ref<Set<string>>(new Set());

// 初始化合约数据
// 初始化合约数据
const initContracts = (): void => {
  const contracts = props.contracts ?? [];

  // 如果没有传入合约数据，使用测试数据
  if (contracts.length === 0) {
    const testContracts: Contract[] = [
      {
        code: "p2601",
        name: "棕榈油",
        price: 3850.5,
        change: 12.8,
        changePercent: 0.33,
        volume: 125000,
        indicators: {
          MA5: 3845.2,
          MA10: 3838.6,
          MACD: 5.8,
          RSI: 58.5,
        },
      },
      {
        code: "m2601",
        name: "豆粕",
        price: 5620.2,
        change: -8.5,
        changePercent: -0.15,
        volume: 98000,
        indicators: {
          MA5: 5625.8,
          MA10: 5630.1,
          MACD: -2.3,
          RSI: 45.2,
        },
      },
      {
        code: "RM2601",
        name: "菜粕",
        price: 2340.8,
        change: 5.2,
        changePercent: 0.22,
        volume: 76000,
        indicators: {
          MA5: 2338.5,
          MA10: 2335.9,
          MACD: 3.1,
          RSI: 52.8,
        },
      },
      {
        code: "jm2606",
        name: "焦煤",
        price: 6850.5,
        change: -15.3,
        changePercent: -0.22,
        volume: 112000,
        indicators: {
          MA5: 6860.2,
          MA10: 6875.8,
          MACD: -4.5,
          RSI: 42.1,
        },
      },
      {
        code: "ag2607",
        name: "白银",
        price: 102.35,
        change: 0.08,
        changePercent: 0.08,
        volume: 45000,
        indicators: {
          MA5: 102.28,
          MA10: 102.15,
          MACD: 0.05,
          RSI: 55.3,
        },
      },
    ];

    testContracts.forEach((contract) => {
      contractData.value[contract.code] = { ...contract };
    });
  } else {
    contracts.forEach((contract) => {
      contractData.value[contract.code] = { ...contract };
    });
  }
};

// 测试订阅单个合约
const testSubscribe = (contractCode: string): void => {
  console.log(`[测试] 订阅合约: ${contractCode}`);
  const indicators = (props.visibleIndicators ?? []).map((i) => i.key);

  //topic: 'KLINE' | 'INDICATOR' | 'SUMMARY' | 'ALL';
  const subscription: SubscriptionRequest = {
    topic: "SUMMARY",
    contracts: [contractCode],
    timeframe: "1m",
    indicators: indicators,
  };

  subscribe(subscription);
  subscribedContracts.value.add(contractCode);

  uni.showToast({
    title: `已订阅 ${contractCode}`,
    icon: "success",
    duration: 1500,
  });
};

// 测试取消订阅单个合约
const testUnsubscribe = (contractCode: string): void => {
  //   console.log(`[测试] 取消订阅合约: ${contractCode}`);

  const subscription: SubscriptionRequest = {
    topic: "SUMMARY",
    contracts: [contractCode],
    timeframe: "1m",
    indicators: (props.visibleIndicators ?? []).map((i) => i.key),
  };
  unsubscribe(subscription);
  subscribedContracts.value.delete(contractCode);

  uni.showToast({
    title: `已取消订阅 ${contractCode}`,
    icon: "success",
    duration: 1500,
  });
};

// 处理价格更新
const handlePriceUpdate = (message: WebSocketMessage): void => {
  console.log("[合约列表] 收到价格更新:", message);
  const { contract, data } = message;
  if (contract && contractData.value[contract]) {
    contractData.value[contract] = {
      ...contractData.value[contract],
      price: data.price,
      change: data.change,
      changePercent: data.changePercent,
      volume: data.volume,
    };
  }
};

// 处理指标更新
const handleIndicatorUpdate = (message: WebSocketMessage): void => {
  console.log("[合约列表] 收到指标更新:", message);
  const { contract, data } = message;
  if (contract && contractData.value[contract]) {
    if (!contractData.value[contract].indicators) {
      contractData.value[contract].indicators = {};
    }
    contractData.value[contract].indicators![data.indicator] = data.value;
  }
};

// 获取合约的实时数据
const getContractData = (contractCode: string): Partial<Contract> => {
  return contractData.value[contractCode] || {};
};

// 格式化价格
const formatPrice = (price?: number): string => {
  return price !== undefined ? price.toFixed(2) : "--";
};

// 格式化涨跌幅
const formatChange = (change?: number, percent?: number): string => {
  if (change === undefined || percent === undefined) return "--";
  const sign = change >= 0 ? "+" : "";
  return `${sign}${change.toFixed(2)} (${sign}${percent.toFixed(2)}%)`;
};

const selectContract = (contract: Contract): void => {
  emit("contractSelect", contract);
};

const formatPercent = (percent: number | null | undefined): string => {
  if (!Number.isFinite(percent)) return "--";
  const value = Number(percent);
  const prefix = value > 0 ? "+" : "";
  return `${prefix}${value.toFixed(2)}%`;
};

const formatVolume = (volume: number | null | undefined): string => {
  if (!Number.isFinite(volume)) return "--";
  const value = Number(volume);
  if (value >= 1_000_000) return `${(value / 1_000_000).toFixed(2)}M`;
  if (value >= 1_000) return `${(value / 1_000).toFixed(2)}K`;
  return value.toFixed(0);
};

const formatIndicatorValue = (indicator: any): string => {
  if (!indicator) return "--";
  if (Number.isFinite(indicator.value)) {
    return Number(indicator.value).toFixed(4);
  }
  if (indicator.value && typeof indicator.value === "object") {
    return indicator.description || "--";
  }
  if (Number.isFinite(indicator)) {
    return Number(indicator).toFixed(4);
  }
  return "--";
};

const getPriceClass = (contract: Contract): string => {
  if (!contract.change) return "";
  return contract.change > 0 ? "up" : contract.change < 0 ? "down" : "";
};

const getChangeClass = (contract: Contract): string => {
  return contract.change && contract.change > 0
    ? "change change-up"
    : contract.change && contract.change < 0
    ? "change change-down"
    : "change";
};

const getIndicatorClass = (indicator: { key: string }): string => {
  return `indicator indicator-${indicator.key}`;
};

const handleSummaryUpdate = (message: WebSocketMessage) => {
  console.log("[合约列表] 收到SUMMARY更新:", JSON.stringify(message));

  // 兼容不同的消息格式
  const data = message.data || message;
  const code = data.contract;

  console.log("[合约列表] 解析后的合约代码:", code);
  console.log("[合约列表] 当前contractData:", contractData.value);

  if (code && contractData.value[code]) {
    console.log("[合约列表] 更新合约数据:", code, data);
    contractData.value[code] = {
      ...contractData.value[code],
      price: data.lastPrice,
      change: data.change,
      changePercent: data.changePercent,
      volume: data.volume,
      highPrice: data.highPrice,
      lowPrice: data.lowPrice,
      openInterest: data.openInterest,
    };
  } else {
    console.warn(
      "[合约列表] 未找到合约或合约代码为空:",
      code,
      contractData.value
    );
  }
};

onMounted(() => {
  initContracts();
  console.log("[合约列表] 初始化后的contractData:", contractData.value);
  onMessage("SUMMARY", handleSummaryUpdate);
});

onUnmounted(() => {
  offMessage("SUMMARY", handleSummaryUpdate);
  offMessage("PRICE_UPDATE", handlePriceUpdate);
  offMessage("INDICATOR_UPDATE", handleIndicatorUpdate);

  // 清理所有订阅
  subscribedContracts.value.forEach((code) => {
    unsubscribe("SUMMARY", [code], "1m");
  });
  subscribedContracts.value.clear();
});
</script>

<style scoped lang="scss">
.contract-list {
  display: flex;
  flex-direction: column;
  height: 100%;
  background: #f5f5f5;

  .header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 20rpx 30rpx;
    background: #fff;
    border-bottom: 1px solid #eee;

    .title {
      font-size: 32rpx;
      font-weight: bold;
      color: #333;
    }

    .count {
      font-size: 28rpx;
      color: #999;
    }
  }

  .list {
    flex: 1;
    padding: 20rpx;
  }

  .contract-item {
    display: flex;
    align-items: center;
    background: #fff;
    border-radius: 12rpx;
    padding: 24rpx;
    margin-bottom: 20rpx;
    box-shadow: 0 2rpx 8rpx rgba(0, 0, 0, 0.05);

    .contract-main {
      flex: 1;
      display: flex;
      flex-direction: column;
      gap: 16rpx;
    }

    .contract-info {
      display: flex;
      align-items: baseline;
      gap: 16rpx;

      .code {
        font-size: 32rpx;
        font-weight: bold;
        color: #333;
      }

      .name {
        font-size: 26rpx;
        color: #666;
      }
    }

    .price-info {
      display: flex;
      align-items: baseline;
      gap: 20rpx;

      .price {
        font-size: 36rpx;
        font-weight: bold;
        color: #333;

        &.up {
          color: #f5222d;
        }

        &.down {
          color: #52c41a;
        }
      }

      .change {
        font-size: 26rpx;
        color: #999;

        &.change-up {
          color: #f5222d;
        }

        &.change-down {
          color: #52c41a;
        }
      }
    }

    .indicators {
      display: flex;
      flex-wrap: wrap;
      gap: 20rpx;

      .indicator-item {
        display: flex;
        align-items: center;
        gap: 8rpx;
        font-size: 24rpx;

        .indicator-label {
          color: #999;
        }

        .indicator-value {
          color: #333;
          font-weight: 500;
        }
      }
    }

    .test-actions {
      display: flex;
      flex-direction: column;
      align-items: center;
      gap: 10rpx;
      margin-left: 20rpx;

      .subscribe-btn,
      .unsubscribe-btn {
        min-width: 120rpx;
        padding: 0 20rpx;
      }

      .subscribe-status {
        font-size: 22rpx;
        color: #52c41a;
      }
    }
  }
}
</style>