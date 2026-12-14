<template>
  <pc-layout>
    <view class="records-page" :class="containerClass">
      <u-navbar
        v-if="isH5"
        left-icon="arrow-left"
        @left-click="goBack"
        title="充值记录"
        :background="{ backgroundColor: '#ffffff' }"
        :border="{ bottom: '1rpx solid #f0f0f0' }"
        class="custom-navbar"
      />

      <view class="records-scroll">
        <view v-if="recordList.length > 0" class="record-list">
          <view
            v-for="item in recordList"
            :key="item.orderNo"
            class="record-card"
          >
            <view class="record-main">
              <text class="record-title">{{
                item.goodsName || item.subject || "账户充值"
              }}</text>
              <text class="record-time">{{ displayTime(item) }}</text>
              <text class="record-no">单号 {{ item.orderNo }}</text>
              <text class="record-channel">{{
                channelText(item.channelCode)
              }}</text>
            </view>
            <view class="record-side">
              <text class="record-amount">+{{ formatMoney(item.amount) }}</text>
              <text class="record-status" :class="statusClass(item.status)">
                {{ statusText(item.status) }}
              </text>
            </view>
          </view>
        </view>

        <view v-else class="empty-state">
          <text class="empty-title">暂无充值记录</text>
          <text class="empty-desc">充值成功后将在这里展示</text>
        </view>
      </view>
    </view>
  </pc-layout>
</template>

<script setup lang="ts">
import { onMounted, ref } from "vue";
import { getRechargeRecords } from "@/api/account";
import PCLayout from "@/components/pc-layout/pc-layout.vue";
import { useLayout } from "@/composables/useLayout";

const { containerClass } = useLayout();

/** 支付状态: 1-支付中, 2-支付成功, 9-支付失败 */
interface RechargeRecord {
  orderNo: string;
  userId?: string;
  goodsName?: string;
  amount: number;
  status: number;
  paySuccTime?: string;
  createdTime?: string;
  category?: number;
  channelCode?: string;
  subject?: string;
}

const isH5 = ref(false);
const recordList = ref<RechargeRecord[]>([]);

const formatMoney = (value: any) => {
  const n = Number(value);
  return Number.isFinite(n) ? n.toFixed(2) : "0.00";
};

const statusText = (status: number) => {
  if (status === 2) return "支付成功";
  if (status === 9) return "支付失败";
  return "支付中";
};

const statusClass = (status: number) => {
  if (status === 2) return "success";
  if (status === 9) return "fail";
  return "pending";
};

const channelText = (code?: string) => {
  const map: Record<string, string> = {
    WECHAT: "微信支付",
    ALIPAY: "支付宝",
  };
  return map[String(code || "").toUpperCase()] || code || "";
};

const displayTime = (item: RechargeRecord) => {
  if (item.status === 2 && item.paySuccTime) return item.paySuccTime;
  return item.createdTime || item.paySuccTime || "--";
};

const normalizeList = (raw: any): RechargeRecord[] => {
  const list = Array.isArray(raw)
    ? raw
    : Array.isArray(raw?.list)
    ? raw.list
    : [];
  return list.map((item: any) => ({
    orderNo: String(item.orderNo || ""),
    userId: item.userId,
    goodsName: item.goodsName,
    amount: Number(item.amount ?? 0),
    status: Number(item.status ?? 1),
    paySuccTime: item.paySuccTime,
    createdTime: item.createdTime,
    category: item.category,
    channelCode: item.channelCode,
    subject: item.subject,
  }));
};

const loadRecords = async () => {
  try {
    const response = await getRechargeRecords({
      page: 1,
      size: 20,
      category: 9,
    });
    if (response?.code === 0 && response.data) {
      recordList.value = normalizeList(response.data);
      return;
    }
    recordList.value = [];
  } catch (error) {
    console.error("获取充值记录失败:", error);
    recordList.value = [];
    uni.showToast({ title: "充值记录加载失败", icon: "none" });
  }
};

const goBack = () => uni.navigateBack();

onMounted(() => {
  const platform = uni.getDeviceInfo().platform;
  isH5.value = platform === "web";
  loadRecords();
});
</script>

<style lang="scss" scoped>
.records-page {
  min-height: 100vh;
  background: #f8f9fd;
}

.records-scroll {
  padding: 20rpx 24rpx 40rpx;
  box-sizing: border-box;
}

.record-card {
  display: flex;
  justify-content: space-between;
  gap: 16rpx;
  background: #fff;
  border-radius: 16rpx;
  padding: 24rpx;
  margin-bottom: 16rpx;
  border: 1rpx solid #f0f2f5;
}

.record-title {
  display: block;
  font-size: 28rpx;
  font-weight: 600;
  color: #1a1a1a;
}

.record-time,
.record-no,
.record-channel {
  display: block;
  margin-top: 6rpx;
  font-size: 22rpx;
  color: #9aa0a6;
}

.record-side {
  text-align: right;
  flex-shrink: 0;
}

.record-amount {
  display: block;
  font-size: 30rpx;
  font-weight: 700;
  color: #ff3b30;
}

.record-status {
  display: inline-block;
  margin-top: 10rpx;
  font-size: 20rpx;
  padding: 4rpx 12rpx;
  border-radius: 999rpx;

  &.success {
    color: #16a34a;
    background: rgba(22, 163, 74, 0.08);
  }

  &.pending {
    color: #f5b21b;
    background: rgba(245, 178, 27, 0.12);
  }

  &.fail {
    color: #dc2626;
    background: rgba(220, 38, 38, 0.08);
  }
}

.empty-state {
  padding: 160rpx 40rpx;
  text-align: center;
}

.empty-title {
  display: block;
  font-size: 30rpx;
  color: #6c757d;
  font-weight: 600;
}

.empty-desc {
  display: block;
  margin-top: 8rpx;
  font-size: 24rpx;
  color: #9aa0a6;
}

// #ifdef H5
@media screen and (min-width: 768px) {
  .records-page.device-tablet,
  .records-page.device-desktop {
    padding: 16px;
  }

  .records-scroll {
    max-width: 720px;
    margin: 0 auto;
  }
}
// #endif
</style>
