<template>
  <pc-layout>
    <view class="order-page" :class="containerClass">
      <!-- 导航栏 -->
      <u-navbar
        v-if="isH5"
        left-icon="arrow-left"
        @left-click="goBack"
        title="订单首页"
        :background="{ backgroundColor: '#ffffff' }"
        :border="{ bottom: '1rpx solid #f0f0f0' }"
        class="custom-navbar"
      />

      <!-- 搜索条件 -->
      <view class="search-container" v-if="!isAuditMode">
        <view class="search-row">
          <!-- 日期选择 -->
          <view class="search-item-date">
            <view class="search-input" @click="showDatePicker">
              <u-icon name="calendar" size="16" color="#6c757d" />
              <text class="search-text">{{
                searchForm.dateText || "选择日期"
              }}</text>
            </view>
          </view>
          <!-- 合约选择 -->
          <!-- <view class="search-item-date">
            <view class="search-input" @click="handleContractClick">
              <u-icon name="list" size="16" color="#6c757d" />
              <text class="search-text">{{
                searchForm.contractText || "选择合约"
              }}</text>
            </view>
          </view> -->

          <!-- ✅ 新增：策略选择 -->
          <view class="search-item-date">
            <view class="search-input" @click="handleStrategyClick">
              <u-icon name="coupon" size="16" color="#6c757d" />
              <text class="search-text">{{
                searchForm.strategyText || "选择策略"
              }}</text>
            </view>
          </view>

          <!-- 时段选择 -->
          <!-- <view class="search-item">
          <view class="search-input" @click="handleSessionClick">
            <u-icon name="clock" size="16" color="#6c757d" />
            <text class="search-text">{{
              searchForm.sessionText || "选择时段"
            }}</text>
          </view>
        </view> -->

          <!-- 排序选择 -->
          <view class="search-item-sort">
            <view class="search-input" @click="handleSortClick">
              <!-- <u-icon name="sort" size="16" color="#6c757d" /> -->
              <text class="search-text">{{
                searchForm.sortText || "排序"
              }}</text>
            </view>
          </view>
          <view class="search-item-review">
            <view class="search-review-input" @click="goReviewList">
              <text class="search-review-text">复盘</text>
            </view>
          </view>
        </view>
      </view>

      <!-- 订单统计预览 -->
      <view class="stats-preview">
        <view class="stats-grid" v-if="!isAuditMode">
          <view class="stat-card">
            <view class="stat-icon"
              ><text class="iconfont icon-zhengxiangshouyi stat-icon"></text
            ></view>
            <view class="stat-content">
              <text class="stat-value">¥ {{ stats.todayProfit || 0 }}</text>
              <text class="stat-label">今日收益</text>
            </view>
          </view>
          <view class="stat-card">
            <view class="stat-icon"
              ><text class="iconfont icon-zhengxiangshouyi stat-icon"></text
            ></view>
            <view class="stat-content">
              <text class="stat-value">¥ {{ stats.totalProfit || 0 }}</text>
              <text class="stat-label">{{
                orderType === "system" ? "月总收益" : "总收入"
              }}</text>
            </view>
          </view>

          <view class="stat-card">
            <view class="stat-icon"
              ><text class="iconfont icon-wodedingdan2 stat-icon"></text
            ></view>
            <view class="stat-content">
              <text class="stat-value">{{ stats.orderCount || 0 }}</text>
              <text class="stat-label">今日订单</text>
            </view>
          </view>
          <view class="stat-card">
            <view class="stat-icon"
              ><text class="iconfont icon-wodedingdan2 stat-icon"></text
            ></view>
            <view class="stat-content">
              <text class="stat-value">{{ stats.totalCount || 0 }}</text>
              <text class="stat-label">{{
                orderType === "system" ? "月总订单" : "订单总数"
              }}</text>
            </view>
          </view>

          <!-- <view class="stat-card">
            <view class="stat-icon"
              ><text class="iconfont icon-heyuejiaoyi stat-icon"></text
            ></view>
            <view class="stat-content">
              <text class="stat-value">{{ stats.bastSymbol || "--" }}</text>
              <text class="stat-label">最佳合约</text>
            </view>
          </view>
          <view class="stat-card">
            <view class="stat-icon"
              ><text class="iconfont icon-shouyi stat-icon"></text
            ></view>
            <view class="stat-content">
              <text class="stat-value">{{
                stats.bestStrategyName
                  ? stats.bestStrategyName.length > 6
                    ? stats.bestStrategyName.slice(0, 6) + "..."
                    : stats.bestStrategyName
                  : "--"
              }}</text>
              <text class="stat-label">最佳策略</text>
            </view>
          </view> -->
          
        </view>
      </view>

      <!-- 订单列表 -->
      <scroll-view
        class="order-list-container"
        scroll-y
        @scrolltolower="handleScrollToLower"
        :scroll-top="scrollTop"
        :enable-flex="true"
        :show-scrollbar="false"
        :lower-threshold="50"
      >
        <view class="order-list" v-if="sortedOrderList.length > 0">
          <view
            v-for="(item, index) in sortedOrderList"
            :key="item.id"
            class="order-card"
            :class="{
              'new-order': item.isNew,
              'closed-order': item.isClose === 1,
            }"
            @click="handleRowClick(item)"
          >
            <!-- 卡片头部 -->
            <view class="card-header">
              <view class="header-left">
                <view
                  class="contract-info"
                  v-if="!isAuditMode"
                  @click.stop="gotoContractDetail(item.contractSymbol)"
                >
                  <text class="contract-name">{{ item.contractName }}</text>
                  <text class="contract-symbol">{{ item.contractSymbol }}</text>
                </view>
                <view class="direction-tag" v-if="!isAuditMode">
                  <view
                    class="open-position-btn"
                    :class="{
                      buy: item.direction === 1,
                      sell: item.direction === 2,
                    }"
                  >
                    {{ item.direction === 1 ? "买入" : "卖出" }}
                  </view>
                </view>
              </view>
              <view class="header-right">
                <!-- 策略点击可跳转到策略详情 -->
                <text
                  class="strategy-name"
                  @click="gotoStrategyDetail(item.strategyId, item.isCustom)"
                  >{{ item.strategyName }}</text
                >
                <text class="trade-time">{{
                  formatSignalTime(item.tradingTime)
                }}</text>
              </view>
            </view>

            <!-- 卡片主体 -->
            <view class="card-body">
              <!-- 第一行：价格信息 -->
              <view class="info-row">
                <view class="info-group">
                  <text class="info-label">盈亏(元)</text>
                  <text
                    class="info-value"
                    :class="getProfitClass(item.realizedPnl)"
                  >
                    {{ calculateCloseProfit(item) }}
                  </text>
                </view>
                <view class="info-group">
                  <text class="info-label">开仓价</text>
                  <text class="info-value price">{{ item.openPrice }}</text>
                </view>
                <view class="info-group">
                  <text class="info-label">当前价</text>
                  <text class="info-value price">{{ item.currentPrice }}</text>
                </view>

                <view class="info-group">
                  <text class="info-label">盈亏比</text>
                  <text
                    class="info-value"
                    :class="getPriceChangeClass(item.priceChangeRate)"
                  >
                    {{
                      item.isClose === 0
                        ? calculatePriceChangeRate(
                            item.openPrice,
                            item.currentPrice,
                            item.direction
                          )
                        : calculatePriceChangeRate(
                            item.openPrice,
                            item.closePrice,
                            item.direction
                          )
                    }}%
                  </text>
                </view>
                <view class="info-group">
                  <text class="info-label">平仓价</text>
                  <text class="info-value price">{{
                    item.closePrice || 0
                  }}</text>
                </view>

                <!-- <view class="info-group">
                  <text class="info-label">止损价</text>
                  <text class="info-value price">{{
                    item.stopLoss || 0.0
                  }}</text>
                </view>
                <view class="info-group">
                  <text class="info-label">止盈价</text>
                  <text class="info-value price">{{
                    item.takeProfit || 0.0
                  }}</text>
                </view>
                <view class="info-group">
                  <text class="info-label">保证金</text>
                  <text class="info-value">{{ item.margin || 0.0 }}</text>
                </view> -->

                <view class="info-group">
                  <text class="info-label">手续费</text>
                  <text class="info-value">{{ item.commission || 0.0 }}</text>
                </view>
                <view class="info-group">
                  <text class="info-label">开/平手数</text>
                  <text class="info-value"
                    >{{ item.volume }} / {{ item.closeVolume }}</text
                  >
                </view>
                <view class="info-group">
                  <text class="info-label">保证金</text>
                  <text class="info-value">{{ item.margin || 0.0 }}</text>
                </view>
                <view class="info-group">
                  <text class="info-label">平仓时间</text>
                  <text class="info-value">{{
                    formatSignalTime(item.closeTime)
                  }}</text>
                </view>
              </view>
            </view>

            <!-- 卡片底部状态 -->
            <view class="card-footer">
              <view
                class="position-btn"
                :class="{
                  position: item.isClose === 1,
                  closed: item.isClose === 0,
                }"
              >
                {{ item.isClose === 1 ? "已平仓" : "持仓中" }}
              </view>
              <!-- <view class="status-info">
                <u-tag
                  :text="item.isClose === 1 ? '已平仓' : '持仓中'"
                  :type="item.isClose === 1 ? 'info' : 'warning'"
                  size="mini"
                />
                <text
                  v-if="item.isClose === 1"
                  class="close-profit"
                  :class="getProfitClass(item.closeProfit)"
                >
                  盈亏(点): {{ item.closeProfit }}
                </text>
              </view> -->
              <view class="action-info">
                <text class="duration-text"
                  >持仓时长：{{
                    calculateHoldingDuration(item.tradingTime, item.closeTime)
                  }}</text
                >
                <view
                  class="position-btn"
                  @click.stop="handleReview(item)"
                  :class="{
                    position: item.isReview === 1,
                    closed: item.isReview !== 1,
                  }"
                >
                  {{ item.isReview === 1 ? "已复盘" : "复盘" }}
                </view>
                <view
                  v-if="item.isClose !== 1 && orderType !== 'system'"
                  class="position-btn"
                  :class="{
                    position: isClosing(item.id),
                    closed: !isClosing(item.id),
                  }"
                  @click.stop="handleManualClose(item)"
                >
                  {{ isClosing(item.id) ? "平仓中" : "平仓" }}
                </view>
              </view>
            </view>
          </view>
        </view>
        <!-- <view
          v-else-if="sortedOrderList.length === 0 && loadStatus === 'idle'"
          class="no-orders"
        >
          <text class="no-orders-text">暂无订单数据</text>
        </view> -->

        <view v-if="!pageInfo.hasMore && loadStatus === 'idle'" class="no-more">
          <text class="no-orders-text">没有更多数据了</text>
        </view>

        <!-- 加载提示 -->
        <view v-if="loadStatus === 'loading'" class="loading-tip">
          <u-loading size="24" />
          <text class="loading-text">加载中...</text>
        </view>
      </scroll-view>

      <u-calendar
        v-model="calendarVisible"
        :show="calendarVisible"
        :default-date="calendarDefaultDate"
        @confirm="onDateConfirm"
        @change="onDateChange"
        @close="onCalendarClose"
        @update:modelValue="calendarVisible = $event"
        mode="date"
        :min-date="calendarMinDate"
        :max-date="calendarMaxDate"
        :month-num="13"
        color="#f5b21b"
        :round="20"
        :close-on-click-overlay="true"
        :show-confirm="true"
        :show-title="true"
        :show-subtitle="true"
        title="选择日期"
        confirm-text="确认"
        :safe-area-inset-bottom="true"
        :z-index="10075"
      ></u-calendar>

      <!-- 合约选择弹窗 - 修复兼容性 -->
      <u-popup
        v-model="showContractPicker"
        :show="showContractPicker"
        @close="handleContractCancel"
        @update:modelValue="showContractPicker = $event"
        mode="bottom"
        :mask="true"
        :mask-close-able="true"
        height="70%"
        :border-radius="20"
        :z-index="10075"
      >
        <view class="contract-picker-popup">
          <view class="popup-header">
            <view class="popup-title">选择合约</view>
            <view class="popup-close" @click="handleContractCancel">
              <u-icon name="close" size="20" color="#999" />
            </view>
          </view>
          <view class="search-section">
            <view class="search-box">
              <u-icon name="search" size="16" color="#999" />
              <input
                v-model="contractSearchKeyword"
                placeholder="请输入合约名称或代码"
                class="search-input-field"
                @input="handleContractSearch"
              />
              <view
                v-if="contractSearchKeyword"
                class="clear-btn"
                @click="clearContractSearch"
              >
                <u-icon name="close-circle-fill" size="16" color="#ccc" />
              </view>
            </view>
          </view>
          <view class="contract-categories" v-if="!contractSearchKeyword">
            <view class="category-tabs">
              <view
                v-for="(category, index) in contractCategories"
                :key="index"
                class="category-tab"
                :class="{ active: selectedCategoryIndex === index }"
                @click="handleCategoryChange(index)"
              >
                {{ category.symbolName }}
              </view>
            </view>
          </view>
          <view class="contract-list-section">
            <scroll-view
              scroll-y
              class="contract-scroll"
              :style="{ height: contractListHeight + 'rpx' }"
            >
              <view
                v-for="(item, index) in filteredContracts"
                :key="item.value"
                class="contract-item"
                :class="{ selected: item.value === searchForm.contractValue }"
                @click="handleSelectContract(item)"
              >
                <view class="contract-info">
                  <view class="contract-main">
                    <text class="contract-name">{{ item.label }}</text>
                    <text class="contract-code">{{ item.code }}</text>
                  </view>
                  <view class="contract-detail">
                    <text class="contract-exchange">{{ item.exchange }}</text>
                    <text class="contract-price" v-if="item.price"
                      >¥{{ item.price }}</text
                    >
                  </view>
                </view>
                <view
                  class="contract-action"
                  v-if="item.value === searchForm.contractValue"
                >
                  <u-icon
                    name="checkmark-circle-fill"
                    size="20"
                    color="#f5b21b"
                  />
                </view>
              </view>
              <view v-if="filteredContracts.length === 0" class="no-result">
                <!-- <u-icon name="inbox" size="40" color="#ccc" /> -->
                <text class="no-result-text">暂无匹配的合约</text>
              </view>
            </scroll-view>
          </view>
          <view class="popup-actions">
            <view class="action-btn cancel-btn" @click="handleContractCancel">
              取消
            </view>
            <view class="action-btn confirm-btn" @click="handleContractConfirm">
              确定
            </view>
          </view>
        </view>
      </u-popup>

      <!-- 时段选择弹窗 - 修复兼容性 -->
      <u-popup
        v-if="1 == 2"
        v-model="showSessionPicker"
        :show="showSessionPicker"
        @close="handleSessionCancel"
        @update:modelValue="showSessionPicker = $event"
        mode="bottom"
        :mask="true"
        :mask-close-able="true"
        height="50%"
        :border-radius="20"
        :z-index="10075"
      >
        <view class="session-picker-popup">
          <view class="popup-header">
            <view class="popup-title">选择时段</view>
            <view class="popup-close" @click="handleSessionCancel">
              <u-icon name="close" size="20" color="#999" />
            </view>
          </view>
          <view class="session-list-section">
            <scroll-view
              scroll-y
              class="session-scroll"
              :style="{ height: sessionListHeight + 'rpx' }"
              enhanced
              :show-scrollbar="true"
              :scroll-with-animation="true"
            >
              <view
                v-for="(item, index) in sessionOptions"
                :key="item.value"
                class="session-item"
                :class="{ selected: item.value === searchForm.sessionValue }"
                @click="handleSelectSession(item)"
              >
                <view class="session-info">
                  <view class="session-main">
                    <text class="session-name">{{ item.label }}</text>
                    <text class="session-time">{{ item.time }}</text>
                  </view>
                  <text class="session-desc">{{ item.description }}</text>
                </view>
                <view
                  class="session-action"
                  v-if="item.value === searchForm.sessionValue"
                >
                  <u-icon
                    name="checkmark-circle-fill"
                    size="20"
                    color="#f5b21b"
                  />
                </view>
              </view>
              <view class="session-list-footer"></view>
            </scroll-view>
          </view>
          <view class="popup-actions">
            <view class="action-btn cancel-btn" @click="handleSessionCancel">
              取消
            </view>
            <view class="action-btn confirm-btn" @click="handleSessionConfirm">
              确定
            </view>
          </view>
        </view>
      </u-popup>

      <!-- ✅ 新增：策略选择弹窗 -->
      <u-popup
        v-model="showStrategyPicker"
        :show="showStrategyPicker"
        @update:modelValue="showStrategyPicker = $event"
        @close="handleStrategyCancel"
        mode="bottom"
        :mask="true"
        :mask-close-able="true"
        height="60%"
        border-radius="20"
      >
        <view class="contract-picker-popup">
          <view class="popup-header">
            <view class="popup-title">选择策略</view>
            <view class="popup-close" @click="handleStrategyCancel">
              <u-icon name="close" size="20" color="#999" />
            </view>
          </view>

          <!-- 搜索框 -->
          <view class="search-section">
            <view class="search-box">
              <u-icon name="search" size="16" color="#999" />
              <input
                v-model="strategySearchKeyword"
                placeholder="请输入策略名称"
                class="search-input-field"
                @input="handleStrategySearch"
              />
              <view
                v-if="strategySearchKeyword"
                class="clear-btn"
                @click="clearStrategySearch"
              >
                <u-icon name="close-circle-fill" size="16" color="#ccc" />
              </view>
            </view>
          </view>

          <!-- 策略列表 -->
          <view class="contract-list-section">
            <scroll-view
              scroll-y
              class="contract-scroll"
              :style="{ height: strategyListHeight + 'px' }"
            >
              <view
                v-for="(item, index) in filteredStrategies"
                :key="index"
                class="contract-item"
                :class="{
                  selected:
                    String(item.value) === String(searchForm.strategyValue),
                }"
                @click="handleSelectStrategy(item)"
              >
                <view class="contract-info">
                  <view class="contract-main">
                    <text class="contract-name">{{ item.label }}</text>
                    <text class="contract-code">{{ String(item.value) }}</text>
                  </view>
                  <view class="contract-detail">
                    <text class="contract-exchange">{{ item.tags || "" }}</text>
                  </view>
                </view>

                <view
                  class="contract-action"
                  v-if="String(item.value) === String(searchForm.strategyValue)"
                >
                  <u-icon
                    name="checkmark-circle-fill"
                    size="20"
                    color="#f5b21b"
                  />
                </view>
              </view>

              <view v-if="filteredStrategies.length === 0" class="no-result">
                <!-- <u-icon name="inbox" size="40" color="#ccc" /> -->
                <text class="no-result-text">暂无匹配的策略</text>
              </view>
            </scroll-view>
          </view>

          <!-- 底部按钮 -->
          <view class="popup-actions">
            <view class="action-btn cancel-btn" @click="handleStrategyCancel"
              >取消</view
            >
            <view class="action-btn confirm-btn" @click="handleStrategyConfirm"
              >确定</view
            >
          </view>
        </view>
      </u-popup>

      <!-- 排序选择弹窗 - 修复兼容性 -->
      <u-popup
        v-model="showSortPicker"
        :show="showSortPicker"
        @close="handleSortCancel"
        @update:modelValue="showSortPicker = $event"
        mode="bottom"
        :mask="true"
        :mask-close-able="true"
        height="40%"
        :border-radius="20"
        :z-index="10075"
      >
        <view class="sort-picker-popup">
          <view class="popup-header">
            <view class="popup-title">选择排序</view>
            <view class="popup-close" @click="handleSortCancel">
              <u-icon name="close" size="20" color="#999" />
            </view>
          </view>
          <view class="sort-list-section">
            <view
              v-for="(item, index) in sortOptions"
              :key="item.value"
              class="sort-item"
              :class="{ selected: item.value === searchForm.sortValue }"
              @click="handleSelectSort(item)"
            >
              <text class="sort-name">{{ item.label }}</text>
              <view
                v-if="item.value === searchForm.sortValue"
                class="sort-action"
              >
                <u-icon
                  name="checkmark-circle-fill"
                  size="20"
                  color="#f5b21b"
                />
              </view>
            </view>
          </view>
          <view class="popup-actions">
            <view class="action-btn cancel-btn" @click="handleSortCancel">
              取消
            </view>
            <view class="action-btn confirm-btn" @click="handleSortConfirm">
              确定
            </view>
          </view>
        </view>
      </u-popup>
    </view>
  </pc-layout>
</template>

<script setup lang="ts">
import { ref, onMounted, onUnmounted, nextTick, computed } from "vue";
import {
  getOrderList,
  getSystemOrderList,
  getOrderStats,
  getSystemOrderStats,
  getCloseOrder,
} from "@/api/order";
import { getContractSelectList } from "@/api/contract";
import { getReviewByOrderId } from "@/api/review";
import { getStrategyList, getUserStrategyList } from "@/api/strategy";
import { useAppStore } from "@/stores/app";
import { storeToRefs } from "pinia";

import PCLayout from "@/components/pc-layout/pc-layout.vue";
import { useLayout } from "@/composables/useLayout";

const { containerClass } = useLayout();

// 获取全局配置
const appStore = useAppStore();
const { isAuditMode } = storeToRefs(appStore);

// 定义类型接口
interface OrderItem {
  id: number;
  contractName: string;
  contractSymbol: string;
  strategyName: string;
  realizedPnl: number; // 已实现盈亏
  openPrice: number; // 开仓价
  currentPrice: number; // 当前价
  priceChange: number; // 价格变化
  priceChangeRate: number; // 价格变化率
  stopLoss: number; // 止损价
  takeProfit: number; // 止盈价
  volume: number; // 开仓手数
  direction: number; // 买卖方向
  tradingTime: string; // 交易时间
  isClose: number; // 是否已平仓 ('0': 未平仓, '1': 已平仓)
  closePrice: number; // 平仓价
  closeVolume: number; // 平仓手数
  closeTime: string; // 平仓时间
  closeProfit: number; // 平仓盈亏
  commission: number; // 手续费
  margin: number; // 保证金
  holdingDuration?: string; // 持仓时长
  isNew?: boolean; // 是否新订单
  volumeMultiple: number; // 合约乘数
}

// 合约选项接口
interface ContractOption {
  label: string;
  value: string;
  code: string;
  exchange: string;
  category: string;
  categoryName: string;
  isHot?: boolean;
}
interface SessionOption {
  label: string;
  value: string;
  time: string;
  description: string;
}

// 获取当前日期的字符串格式
const getCurrentDateString = () => {
  const now = new Date();
  const year = now.getFullYear();
  const month = String(now.getMonth() + 1).padStart(2, "0");
  const day = String(now.getDate()).padStart(2, "0");
  return `${year}-${month}-${day}`;
};

// 搜索表单
const searchForm = ref({
  //   date: getCurrentDateString(),
  //   dateText: getCurrentDateString(),
  date: "",
  dateText: "",
  contractIndex: [0],
  contractText: "全部合约",
  contractValue: "",
  sessionIndex: [0],
  sessionText: "全时段",
  sessionValue: "",
  sortValue: "time_desc",
  sortText: "时间倒序",
  // ✅ 新增：策略筛选字段
  strategyText: "全部策略",
  strategyValue: "",
});

// 选择器显示状态 - 确保初始值为 false
const showContractPicker = ref(false);
const showSessionPicker = ref(false);
const showSortPicker = ref(false);
// ✅ 新增：策略弹窗状态
const showStrategyPicker = ref(false);
const loading = ref(false);
const loadStatus = ref<"idle" | "loading" | "error">("idle");
const scrollTop = ref(0);
const closingOrderIds = ref<number[]>([]);
// 订单列表数据
const orderList = ref<OrderItem[]>([]);
const orderType = ref("");
const contractListHeight = ref(500);
const sessionListHeight = ref(200); // 新增时段列表高度
const maxDate = ref("");
const minDate = ref("");
const calendarVisible = ref(false);
const calendarMinDate = ref("");
const calendarMaxDate = ref("");
const calendarDefaultDate = ref("");
const pendingCalendarDate = ref("");
const contractSearchKeyword = ref("");
const selectedCategoryIndex = ref(0);
const contractOptionsLoading = ref(false);
const contractOptionsNoMore = ref(false);
const contractOptionsPage = ref(1);

// 时段选项数据
const sessionOptions = ref<SessionOption[]>([
  {
    label: "全时段",
    value: "",
    time: "全天",
    description: "包含早盘、午盘、夜盘所有交易时段",
  },
  {
    label: "早盘",
    value: "1",
    time: "09:00-11:30",
    description: "股指期货、商品期货主要交易时段",
  },
  {
    label: "午盘",
    value: "2",
    time: "13:30-15:00",
    description: "股指期货、部分商品期货交易时段",
  },
  {
    label: "夜盘",
    value: "3",
    time: "21:00-02:30",
    description: "贵金属、能源化工等品种夜间交易",
  },
]);

// 合约数据
const contractOptions = ref<ContractOption[]>([
  {
    label: "全部合约",
    value: "",
    code: "ALL",
    exchange: "",
    category: "全部",
    categoryName: "全部",
  },
]);

// 热门合约
const hotContracts = computed(() =>
  contractOptions.value.filter((item) => item.isHot && item.value !== "")
);

// 合约分类
const contractCategories = ref<
  Array<{ name: string; code: string; value?: string }>
>([]);

// 排序选项
const sortOptions = ref([
  { label: "时间倒序", value: "time_desc" },
  { label: "时间正序", value: "time_asc" },
  { label: "收益倒序", value: "profit_desc" },
  { label: "收益正序", value: "profit_asc" },
]);

// 统计数据
const stats = ref({});

// 分页数据
const pageInfo = ref({
  pageNo: 1,
  pageSize: 10,
  hasMore: true,
});

// 排序后的信号列表
const sortedOrderList = computed(() => {
  try {
    let list = [...orderList.value];
    // switch (searchForm.value.sortValue) {
    //   case "time_desc":
    //     list.sort(
    //       (a, b) =>
    //         new Date(b.tradingTime).getTime() -
    //         new Date(a.tradingTime).getTime()
    //     );
    //     break;
    //   case "time_asc":
    //     list.sort(
    //       (a, b) =>
    //         new Date(a.tradingTime).getTime() -
    //         new Date(b.tradingTime).getTime()
    //     );
    //     break;
    //   case "profit_desc":
    //     list.sort(
    //       (a, b) => parseFloat(b.realizedPnl) - parseFloat(a.realizedPnl)
    //     );
    //     break;
    //   case "profit_asc":
    //     list.sort(
    //       (a, b) => parseFloat(a.realizedPnl) - parseFloat(b.realizedPnl)
    //     );
    //     break;
    //   case "strategy":
    //     list.sort((a, b) => a.strategyName.localeCompare(b.strategyName));
    //     break;
    //   default:
    //     break;
    // }
    return list;
  } catch (error) {
    console.error("排序计算错误:", error);
    return orderList.value;
  }
});

// 过滤后的合约列表
const filteredContracts = computed(() => {
  let contracts = contractOptions.value;

  // 如果有搜索关键词，按关键词过滤
  if (contractSearchKeyword.value) {
    const keyword = contractSearchKeyword.value.toLowerCase();
    contracts = contracts.filter(
      (item) =>
        item.label.toLowerCase().includes(keyword) ||
        item.code.toLowerCase().includes(keyword) ||
        item.value.toLowerCase().includes(keyword)
    );
  } else {
    // 按分类过滤 - 添加安全检查
    if (contractCategories.value && contractCategories.value.length > 0) {
      const selectedCategory =
        contractCategories.value[selectedCategoryIndex.value];
      if (selectedCategory && selectedCategory.value !== "全部") {
        contracts = contracts.filter(
          (item) => item.category === selectedCategory.value
        );
      }
    }
  }

  return contracts;
});

// 添加返回按钮处理方法
const goBack = () => {
  uni.navigateBack({
    delta: 1,
  });
};

// 初始化日期范围
const initDateRange = () => {
  const today = new Date();
  const oneYearAgo = new Date();
  oneYearAgo.setFullYear(today.getFullYear() - 1);

  maxDate.value = formatDate(today);
  minDate.value = formatDate(oneYearAgo);
};

const getCurrentDate = () => formatDate(new Date());

const getMinDate = () => {
  const date = new Date();
  date.setFullYear(date.getFullYear() - 1);
  return formatDate(date);
};

const gotoContractDetail = (contractSymbol: string) => {
  uni.navigateTo({
    url: `/packages/pages/contract/detail?symbol=${contractSymbol}`,
  });
};
const gotoStrategyDetail = (strategyId: number, isCustom: number) => {
  if (!strategyId) {
    console.warn("策略ID无效，无法跳转");
    return;
  }
  if (isCustom === 0) {
    uni.navigateTo({
      url: `/pages/strategy/detail?id=${strategyId}`,
    });
  } else {
    uni.navigateTo({
      url: `/pages/strategy/strategy-builder?id=${strategyId}`,
    });
  }
};
const showDatePicker = () => {
  calendarMinDate.value = getMinDate();
  calendarMaxDate.value = getCurrentDate();
  calendarDefaultDate.value = searchForm.value.date || calendarMaxDate.value;
  pendingCalendarDate.value = "";

  nextTick(() => {
    calendarVisible.value = true;
  });
};

const formatCalendarDateValue = (dateValue: any): string => {
  if (!dateValue) return "";

  if (typeof dateValue === "string") {
    if (/^\d{4}-\d{2}-\d{2}$/.test(dateValue)) return dateValue;

    const date = new Date(dateValue.replace(/-/g, "/"));
    return Number.isNaN(date.getTime()) ? "" : formatDate(date);
  }

  if (typeof dateValue === "number") {
    const date = new Date(dateValue);
    return Number.isNaN(date.getTime()) ? "" : formatDate(date);
  }

  if (dateValue instanceof Date) {
    return Number.isNaN(dateValue.getTime()) ? "" : formatDate(dateValue);
  }

  if (Array.isArray(dateValue)) {
    if (dateValue.length === 3) {
      const year = Number(dateValue[0]);
      const month = Number(dateValue[1]);
      const day = Number(dateValue[2]);

      if (!Number.isNaN(year) && !Number.isNaN(month) && !Number.isNaN(day)) {
        return `${String(year).padStart(4, "0")}-${String(month).padStart(
          2,
          "0"
        )}-${String(day).padStart(2, "0")}`;
      }
    }

    if (dateValue.length === 1) {
      return formatCalendarDateValue(dateValue[0]);
    }
  }

  if (typeof dateValue === "object") {
    const calendarEvent = dateValue as Record<string, any>;

    const year = Number(calendarEvent.year);
    const month = Number(calendarEvent.month);
    const day = Number(calendarEvent.day);
    if (!Number.isNaN(year) && !Number.isNaN(month) && !Number.isNaN(day)) {
      return `${String(year).padStart(4, "0")}-${String(month).padStart(
        2,
        "0"
      )}-${String(day).padStart(2, "0")}`;
    }

    const candidates = [
      calendarEvent.result,
      calendarEvent.value,
      calendarEvent.detail?.value,
      calendarEvent.date,
      calendarEvent.fullDate,
      calendarEvent.fulldate,
      calendarEvent.selected,
    ];

    for (const item of candidates) {
      const formatted = formatCalendarDateValue(item);
      if (formatted) return formatted;
    }
  }

  return "";
};

const commitCalendarDate = (formattedDate: string) => {
  if (!formattedDate) return;

  searchForm.value.date = formattedDate;
  searchForm.value.dateText = formattedDate;
};

const onDateChange = (event: any) => {
  const formattedDate = formatCalendarDateValue(event);
  if (!formattedDate) return;

  pendingCalendarDate.value = formattedDate;
  commitCalendarDate(formattedDate);
  handleSearch();
};

const onDateConfirm = async (event: any) => {
  const formattedDate =
    formatCalendarDateValue(event) ||
    pendingCalendarDate.value ||
    searchForm.value.date ||
    calendarDefaultDate.value;

  commitCalendarDate(formattedDate);
  calendarVisible.value = false;
  pendingCalendarDate.value = "";
  await nextTick();
  loadStatus.value = "idle";
  await handleSearch();
};

const onCalendarClose = () => {
  calendarVisible.value = false;
  pendingCalendarDate.value = "";
};

// 修复合约点击处理
const handleContractClick = () => {
  //   console.log("点击合约选择");

  // 重置搜索状态
  contractSearchKeyword.value = "";
  selectedCategoryIndex.value = 0;

  // 加载合约列表
  loadContractOptions();

  // 使用 nextTick 确保在下一个 tick 打开弹窗
  nextTick(() => {
    showContractPicker.value = true;
    // console.log("合约弹窗状态:", showContractPicker.value);

    // 计算合约列表高度
    calculateContractListHeight();
  });
};

// 修复时段点击处理
const handleSessionClick = () => {
  //   console.log("点击时段选择");

  // 使用 nextTick 确保在下一个 tick 打开弹窗
  nextTick(() => {
    showSessionPicker.value = true;
    // console.log("时段弹窗状态:", showSessionPicker.value);

    // 计算时段列表高度
    calculateSessionListHeight();
  });
};

// 修复排序点击处理
const handleSortClick = () => {
  //   console.log("点击排序选择");

  // 使用 nextTick 确保在下一个 tick 打开弹窗
  nextTick(() => {
    showSortPicker.value = true;
    // console.log("排序弹窗状态:", showSortPicker.value);
  });
};

// 合约选择取消
const handleContractCancel = () => {
  //   console.log("取消合约选择");
  showContractPicker.value = false;
  contractSearchKeyword.value = "";
  selectedCategoryIndex.value = 0;
};

// 合约选择确认
const handleContractConfirm = () => {
  //   console.log("确认选择合约:", searchForm.value.contractText);
  showContractPicker.value = false;
  handleSearch();

  //   uni.showToast({
  //     title: "合约已设置",
  //     icon: "success",
  //     duration: 1500,
  //   });
};

// 时段选择取消
const handleSessionCancel = () => {
  //   console.log("取消时段选择");
  showSessionPicker.value = false;
};

// 时段选择确认
const handleSessionConfirm = () => {
  //   console.log("确认选择时段:", searchForm.value.sessionText);
  showSessionPicker.value = false;
  handleSearch();

  //   uni.showToast({
  //     title: "时段已设置",
  //     icon: "success",
  //     duration: 1500,
  //   });
};

// 排序选择取消
const handleSortCancel = () => {
  //   console.log("取消排序选择");
  showSortPicker.value = false;
};

// 排序选择确认
const handleSortConfirm = () => {
  //   console.log("确认选择排序:", searchForm.value.sortText);
  showSortPicker.value = false;
  handleSearch();
};

// 选择合约
const handleSelectContract = (contract: ContractOption) => {
  if (!contract) {
    console.warn("选择的合约为空");
    return;
  }

  //   console.log("选择合约:", contract);
  searchForm.value.contractValue = contract.value || "";
  searchForm.value.contractText = contract.label || "未知合约";

  // 显示选中效果
  //   uni.vibrateShort?.().catch(() => {
  //     // 忽略震动失败
  //   });
};

// 选择时段
const handleSelectSession = (session: SessionOption) => {
  //   console.log("选择时段:", session);
  searchForm.value.sessionValue = session.value;
  searchForm.value.sessionText = session.label;

  // 显示选中效果
  //   uni.vibrateShort?.().catch(() => {
  //     // 忽略震动失败
  //   });
};

// 选择排序
const handleSelectSort = (sort: any) => {
  //   console.log("选择排序:", sort);
  searchForm.value.sortValue = sort.value;
  searchForm.value.sortText = sort.label;

  // 显示选中效果
  //   uni.vibrateShort?.().catch(() => {
  //     // 忽略震动失败
  //   });
};

// ===== 策略选择相关 =====
type StrategyOption = {
  label: string;
  value: number | "";
  tags?: string;
};

type UserStrategyDTO = {
  id: number;
  name: string;
  tags?: string;
  [k: string]: any;
};

const strategyOptions = ref<StrategyOption[]>([
  { label: "全部策略", value: "" },
]);
const strategySearchKeyword = ref("");
const strategyListHeight = ref(320);

const filteredStrategies = computed(() => {
  const kw = String(strategySearchKeyword.value || "")
    .trim()
    .toLowerCase();
  const base = strategyOptions.value || [];
  if (!kw) return base;
  return base.filter((s) =>
    String(s.label || "")
      .toLowerCase()
      .includes(kw)
  );
});

const loadUserStrategies = async () => {
  try {
    let res;
    if (orderType.value === "system") {
      res = await getStrategyList({});
    } else {
      res = await getUserStrategyList({page:1, size:50, type: 1 });
    }
    const list: UserStrategyDTO[] = Array.isArray(res)
      ? res
      : Array.isArray(res?.data)
      ? res.data
      : Array.isArray(res?.data?.list)
      ? res.data.list
      : Array.isArray(res?.data?.records)
      ? res.data.records
      : Array.isArray(res?.list)
      ? res.list
      : [];

    const mapped: StrategyOption[] = list.map((it) => ({
      label: it.name,
      value: it.id,
      tags: it.tags,
    }));

    strategyOptions.value = [{ label: "全部策略", value: "" }, ...mapped];
  } catch (e) {
    console.error("获取策略列表失败:", e);
    strategyOptions.value = [{ label: "全部策略", value: "" }];
  }
};

const handleStrategyClick = async () => {
  strategySearchKeyword.value = "";
  showStrategyPicker.value = true;

  if (strategyOptions.value.length <= 1) {
    await loadUserStrategies();
  }

  nextTick(() => {
    calculateStrategyListHeight();
  });
};

const handleStrategySearch = () => {
  // v-model 已驱动 filteredStrategies
};

const clearStrategySearch = () => {
  strategySearchKeyword.value = "";
};

const handleSelectStrategy = (opt: StrategyOption) => {
  searchForm.value.strategyValue = opt.value === "" ? "" : String(opt.value);
  searchForm.value.strategyText = opt.label;
};

const handleStrategyConfirm = () => {
  showStrategyPicker.value = false;
  handleSearch();
};

const handleStrategyCancel = () => {
  showStrategyPicker.value = false;
  strategySearchKeyword.value = "";
};

const calculateStrategyListHeight = () => {
  uni.getSystemInfo({
    success: (res) => {
      const windowHeight = res.windowHeight;
      strategyListHeight.value = windowHeight * 0.5;
    },
  });
};

// API调用函数
// 修复 API 调用函数
const loadContractOptions = async () => {
  if (contractOptionsLoading.value || contractOptionsNoMore.value) return;

  contractOptionsLoading.value = true;

  try {
    const response = await getContractSelectList();
    // console.log("合约数据响应:", response);

    if (response && response.code === 0 && response.data) {
      // 安全地设置分类数据
      const categories = response.data.categories || [];
      contractCategories.value = [
        { name: "全部", code: "全部", value: "全部" },
        ...categories,
      ];

      // 安全地设置合约数据
      const contracts = response.data.contracts || [];
      const newData = [
        {
          label: "全部合约",
          value: "",
          code: "ALL",
          exchange: "",
          category: "全部",
          categoryName: "全部",
        },
        ...contracts,
      ];

      if (contractOptionsPage.value === 1) {
        contractOptions.value = newData;
      } else {
        contractOptions.value.push(...newData);
      }

      // 检查是否还有更多数据
      if (contracts.length < 50) {
        contractOptionsNoMore.value = true;
      }

      contractOptionsPage.value++;

      //   console.log("合约数据加载完成:", {
      //     categories: contractCategories.value,
      //     contracts: contractOptions.value.length,
      //   });
    } else {
      console.warn("合约数据格式不正确:", response);
      // 设置默认数据防止错误
      if (!contractCategories.value || contractCategories.value.length === 0) {
        contractCategories.value = [
          { name: "全部", code: "全部", value: "全部" },
        ];
      }
      if (!contractOptions.value || contractOptions.value.length === 0) {
        contractOptions.value = [
          {
            label: "全部合约",
            value: "",
            code: "ALL",
            exchange: "",
            category: "全部",
            categoryName: "全部",
          },
        ];
      }
    }
  } catch (error) {
    console.error("获取合约列表失败:", error);

    // 设置默认数据防止页面崩溃
    if (!contractCategories.value || contractCategories.value.length === 0) {
      contractCategories.value = [
        { name: "全部", code: "全部", value: "全部" },
      ];
    }
    if (!contractOptions.value || contractOptions.value.length === 0) {
      contractOptions.value = [
        {
          label: "全部合约",
          value: "",
          code: "ALL",
          exchange: "",
          category: "全部",
          categoryName: "全部",
        },
      ];
    }
  } finally {
    contractOptionsLoading.value = false;
  }
};

const loadMoreContracts = () => {
  if (!contractOptionsLoading.value && !contractOptionsNoMore.value) {
    loadContractOptions();
  }
};

// 修复 WebSocket 相关变量定义
let websocket: any = null;
let reconnectTimer: any = null;
let reconnectCount = 0;
const maxReconnectCount = 5;
const isConnected = ref(false);

// 添加缺失的其他变量
const tableHeight = ref(0);
const scrollLeft = ref(0);
const showScrollHint = ref(false);
let isScrolling = false;

// 修复计算表格高度方法中的变量引用
const calculateTableHeight = () => {
  uni.getSystemInfo({
    success: (res) => {
      const windowHeight = res.windowHeight;
      const navBarHeight = 44;
      const searchHeight = 100;
      const headerHeight = 50;
      const statusHeight = 40;
      const padding = 20;

      // 更新 order-list-container 的高度计算
      const calculatedHeight =
        windowHeight -
        navBarHeight -
        searchHeight -
        headerHeight -
        statusHeight -
        padding;
      //   console.log("计算表格高度:", calculatedHeight);
    },
  });
};

// 获取订单列表
async function loadOrderList(
  page: number = 1,
  pageSize: number = 10,
  isRefresh: boolean = false
) {
  if (loadStatus.value === "loading") return;

  try {
    loadStatus.value = "loading";

    const params = {
      page: page,
      size: pageSize,
      symbol: searchForm.value.contractValue,
      session: searchForm.value.sessionValue,
      strategyId: searchForm.value.strategyValue,
      orderBy: searchForm.value.sortValue,
      searchDay: searchForm.value.date,
    };

    /**
     * 判断是查系统订单，还是用户自己的订单，这个两个接口不一样
     * 系统订单不需要权限验证，更加 url参数来区分，type=system 为系统订单，则调用getSystemOrderList接口
     */
    let response = null;
    if (orderType.value === "system") {
      // 系统订单
      Object.assign(params, { type: "system" });
      // console.log("请求系统订单，参数:", params);
      response = await getSystemOrderList(params);
      //console.log("系统订单数据响应:", response);
    } else {
      // 用户订单
      // console.log("请求参数:", params);
      response = await getOrderList(params);
      //console.log("订单数据响应:", response);
    }

    if (response && response.data) {
      // 确保 response.data 是数组
      const orderData = Array.isArray(response.data) ? response.data : [];

      const newOrders = orderData.map((item: any) => ({
        ...item,
        isNew: page === 1, // 第一页的数据标记为新数据
      }));

      if (isRefresh || page === 1) {
        // 刷新或第一页，直接替换
        orderList.value = newOrders;
        pageInfo.value.pageNo = 1;
      } else {
        // 追加数据
        orderList.value.push(...newOrders);
      }

      pageInfo.value.pageNo = page;
      pageInfo.value.hasMore = newOrders.length === pageSize;

      //console.log("订单数据加载完成:", orderList.value.length);
    } else {
      console.warn("订单数据格式不正确:", response);
      if (isRefresh || page === 1) {
        orderList.value = [];
      } else {
        // 没有更多数据
        pageInfo.value.hasMore = false;
      }
    }
  } catch (error) {
    console.error("获取订单列表失败:", error);
    loadStatus.value = "error";

    // 显示错误提示
    // uni.showToast({
    //   title: "加载失败，请重试",
    //   icon: "none",
    //   duration: 2000,
    // });
  } finally {
    loadStatus.value = "idle";
  }
}

// 获取订单统计信息
async function loadOrderStats() {
  try {
    const params = {
      searchDay: searchForm.value.date,
      symbol: searchForm.value.contractValue,
      strategyId: searchForm.value.strategyValue,
    };

    let response;
    if (orderType.value === "system") {
      response = await getSystemOrderStats(params);
    } else {
      response = await getOrderStats(params);
    }

    if (response.code === 0 && response.data) {
      stats.value = response.data;
    } else {
      console.warn("订单统计失败:", response.msg);
    }
  } catch (error) {
    console.error("获取订单统计信息失败:", error);
  }
}

// 滚动到底部处理
const handleScrollToLower = async () => {
  if (loadStatus.value === "loading") return;

  //   console.log("滚动到底部，加载下一页");
  const nextPage = pageInfo.value.pageNo + 1;
  await loadOrderList(nextPage, pageInfo.value.pageSize, false);
};

// 搜索处理
const handleSearch = async () => {
  //显示加载状态
  try {
    uni.showLoading({
      title: "加载中...",
      mask: true,
    });
    //统计也需要刷新
    await loadOrderStats();
    await loadOrderList(1, pageInfo.value.pageSize, true);
  } finally {
    uni.hideLoading();
  }
};

// 刷新数据
const refreshData = async () => {
  await loadOrderList(1, pageInfo.value.pageSize, true);
};

//计算价格差价
const calculatePriceChange = (
  openPrice: number,
  currentPrice: number,
  direction: number
) => {
  const priceDiff =
    direction === 1 ? currentPrice - openPrice : openPrice - currentPrice;
  if (priceDiff === undefined || priceDiff === null) return "--";

  const sign = priceDiff >= 0 ? "+" : "";
  return `${sign}${priceDiff.toFixed(2)}`;
};

//计算差额
const calculatePriceDifference = (
  openPrice: number,
  currentPrice: number,
  direction: number
) => {
  let priceDiff;
  if (direction === 1) {
    priceDiff = currentPrice - openPrice;
  } else {
    priceDiff = openPrice - currentPrice;
  }
  return priceDiff;
};

//计算价格振幅
const calculatePriceChangeRate = (
  openPrice: number,
  currentPrice: number,
  direction: number
) => {
  if (openPrice === 0) return 0.0;
  let priceDiff = calculatePriceDifference(openPrice, currentPrice, direction);
  const rate = (priceDiff / openPrice) * 100;
  return parseFloat(rate.toFixed(2));
};

//计算盈亏
const calculateProfit = (
  openPrice: number,
  currentPrice: number,
  direction: number,
  volume: number,
  volumeMultiple: number
) => {
  if (openPrice === 0) return 0.0;
  let priceDiff = calculatePriceDifference(openPrice, currentPrice, direction);
  const profit = priceDiff * volume * volumeMultiple;
  return parseFloat(profit.toFixed(2));
};

// 价格变化样式类
const getPriceChangeClass = (changeRate: number) => {
  if (changeRate > 0) return "price-up";
  if (changeRate < 0) return "price-down";
  return "";
};

// 盈亏样式类
const getProfitClass = (profit: number | string) => {
  const profitNum = typeof profit === "string" ? parseFloat(profit) : profit;
  if (isNaN(profitNum)) return "";
  if (profitNum > 0) return "profit-positive";
  if (profitNum < 0) return "profit-negative";
  return "";
};

// 计算平仓收益
const calculateCloseProfit = (item: OrderItem) => {
//   console.log(item.contractName + ":", JSON.stringify(item));
  if (item.isClose === 1) {
    return item.realizedPnl;
  } else {
    return (
      calculateProfit(
        item.openPrice,
        item.currentPrice,
        item.direction,
        item.volume,
        item.volumeMultiple
      ) ?? 0
    );
  }
};

const isClosing = (orderId: number) => closingOrderIds.value.includes(orderId);

const handleManualClose = async (item: OrderItem) => {
  if (!item?.id || item.isClose === 1 || isClosing(item.id)) return;
  const confirmed = await new Promise<boolean>((resolve) => {
    uni.showModal({
      title: "确认平仓",
      content: "确定要平仓该笔订单吗？",
      confirmText: "确定平仓",
      cancelText: "取消",
      success: (res) => resolve(!!res?.confirm),
      fail: () => resolve(false),
    });
  });
  if (!confirmed) return;
  closingOrderIds.value.push(item.id);
  try {
    const res: any = await getCloseOrder(item.id);
    const data = res?.data ?? res;
    const profitValue = data.realizedPnl;

    const target = orderList.value.find((order) => order.id === item.id);
    if (target) {
      target.isClose = 1;
      if (data?.closeProfit) target.closeProfit = data.closeProfit;
      if (data?.closeTime) target.closeTime = data.closeTime;
      if (data?.closePrice) target.closePrice = data.closePrice;
      if (data?.closeVolume) target.closeVolume = data.closeVolume;
      if (data?.commission) target.commission = data.commission;
    }

    // const profitText =
    //   profitValue !== undefined && profitValue !== null && profitValue !== ""
    //     ? profitValue
    //     : target?.closeProfit ?? 0;

    uni.showModal({
      title: "平仓成功",
      content: `该笔订单平仓收益：${profitValue}\n(平仓收益包括模拟滑点金额)`,
      showCancel: false,
    });
  } catch (error) {
    console.error("手动平仓失败:", error);
    // uni.showToast({
    //   title: "平仓失败，请稍后重试",
    //   icon: "none",
    //   duration: 2000,
    // });
  } finally {
    closingOrderIds.value = closingOrderIds.value.filter(
      (id) => id !== item.id
    );
  }
};

//计算持仓时长
const calculateHoldingDuration = (
  openTimeStr: string,
  closeTimeStr: string
) => {
  if (!openTimeStr) return "--";
  try {
    const openTime = new Date(openTimeStr);
    const closeTime = closeTimeStr ? new Date(closeTimeStr) : new Date();
    const diffMs = closeTime.getTime() - openTime.getTime();

    const diffDays = Math.floor(diffMs / (1000 * 60 * 60 * 24));
    const diffHours = Math.floor((diffMs / (1000 * 60 * 60)) % 24);
    const diffMinutes = Math.floor((diffMs / (1000 * 60)) % 60);

    let durationStr = "";
    if (diffDays > 0) durationStr += `${diffDays}天 `;
    if (diffHours > 0) durationStr += `${diffHours}小时 `;
    if (diffMinutes > 0) durationStr += `${diffMinutes}分钟`;

    return durationStr.trim() || "0分钟";
  } catch {
    return "--";
  }
};

// 格式化时间显示
const formatSignalTime = (timeStr: string) => {
  if (!timeStr) return "--";
  try {
    const date = new Date(timeStr);
    const month = String(date.getMonth() + 1).padStart(2, "0");
    const day = String(date.getDate()).padStart(2, "0");
    const hours = String(date.getHours()).padStart(2, "0");
    const minutes = String(date.getMinutes()).padStart(2, "0");
    return `${month}-${day} ${hours}:${minutes}`;
  } catch {
    return timeStr;
  }
};

// 行点击事件
const goReviewList = () => {
  uni.navigateTo({ url: "/pages/order/review" });
};

const handleReview = async (item: OrderItem) => {
  if (!item?.id) return;
  try {
    const res: any = await getReviewByOrderId(item.id);
    const data = res?.data;
    if (data?.id) {
      uni.navigateTo({ url: `/pages/order/review-detail?id=${data.id}` });
    } else {
      const instrumentId = encodeURIComponent(
        item.contractSymbol || item.instrumentId || ""
      );
      uni.navigateTo({
        url: `/pages/order/review-edit?orderId=${
          item.id
        }&instrumentId=${instrumentId}&direction=${item.direction || ""}`,
      });
    }
  } catch (e) {
    // console.error("打开复盘失败", e);
    const instrumentId = encodeURIComponent(
      item.contractSymbol || item.instrumentId || ""
    );
    uni.navigateTo({
      url: `/pages/order/review-edit?orderId=${
        item.id
      }&instrumentId=${instrumentId}&direction=${item.direction || ""}`,
    });
  }
};

const handleRowClick = (item: OrderItem) => {
  //   console.log("点击订单:", item);
  // 这里可以添加跳转到订单详情页的逻辑
};

// 合约搜索处理
const handleContractSearch = () => {
  //   console.log("搜索合约:", contractSearchKeyword.value);
};

// 清除搜索
const clearContractSearch = () => {
  contractSearchKeyword.value = "";
};

// 分类切换
const handleCategoryChange = (index: number) => {
  // 添加边界检查
  if (
    contractCategories.value &&
    index >= 0 &&
    index < contractCategories.value.length
  ) {
    selectedCategoryIndex.value = index;
    // console.log(
    //   "切换分类:",
    //   contractCategories.value[index]?.name || "未知分类"
    // );
  } else {
    console.warn(
      "分类索引超出范围:",
      index,
      "总分类数:",
      contractCategories.value?.length || 0
    );
    selectedCategoryIndex.value = 0;
  }
};

// 计算合约列表高度
const calculateContractListHeight = () => {
  uni.getSystemInfo({
    success: (res) => {
      const windowHeight = res.windowHeight;
      const headerHeight = 60;
      const searchHeight = 80;
      const categoryHeight = contractSearchKeyword.value ? 0 : 50;
      const hotContractsHeight =
        contractSearchKeyword.value || selectedCategoryIndex.value > 0
          ? 0
          : 500;
      const actionsHeight = 80;
      const padding = 40;

      contractListHeight.value =
        windowHeight * 0.7 -
        headerHeight -
        searchHeight -
        categoryHeight -
        hotContractsHeight -
        actionsHeight -
        padding;
    },
  });
};

// 计算时段列表高度
const calculateSessionListHeight = () => {
  uni.getSystemInfo({
    success: (res) => {
      const windowHeight = res.windowHeight;
      const popupHeight = windowHeight * 0.4; // 40%高度
      const headerHeight = 60; // 弹窗头部高度
      const actionsHeight = 80; // 底部按钮高度
      const padding = 20; // 内边距

      sessionListHeight.value =
        popupHeight - headerHeight - actionsHeight - padding;

      console.log("计算时段列表高度:", {
        windowHeight,
        popupHeight,
        sessionListHeight: sessionListHeight.value,
      });
    },
  });
};

// 格式化日期
const formatDate = (date: Date): string => {
  const year = date.getFullYear();
  const month = String(date.getMonth() + 1).padStart(2, "0");
  const day = String(date.getDate()).padStart(2, "0");
  return `${year}-${month}-${day}`;
};

// 状态类型
const getStatusType = (status: string) => {
  const statusMap: Record<string, string> = {
    未平仓: "primary",
    已平仓: "success",
    止损出场: "error",
    止盈出场: "warning",
  };
  return statusMap[status] || "primary";
};

// 更新信号价格
const updateSignalPrice = (signalId: string, currentPrice: string) => {
  const signal = orderList.value.find((item) => item.id === signalId);
  if (signal) {
    signal.currentPrice = currentPrice;
  }
};

const isApp = ref(false);
const isH5 = ref(false);
const isWeChat = ref(false);

onMounted(async () => {
  try {
    console.log("页面挂载开始");
    const platform = uni.getDeviceInfo().platform;
    isApp.value = platform === "android" || platform === "ios";
    isH5.value = platform === "web";
    isWeChat.value = platform === "wechat";
    console.log("当前平台:", platform);

    // #ifdef MP-WEIXIN
    if (!appStore.isAuditModeLoaded) {
      //   console.log("首页兜底初始化 非会员");
      appStore
        .initAuditMode()
        .then(() => {
          // console.log("首页初始化完成:", appStore.isAuditMode);
        })
        .catch((err) => {
          console.error("首页初始化 非会员失败:", err);
        });
    }
    // #endif

    // 初始化日期范围
    initDateRange();

    //从 url中获取参数，获取订单类型，如果 orderType=system 则为系统订单
    const pages = getCurrentPages();
    const currentPage = pages[pages.length - 1];

    let options = null;
    if (currentPage.options) {
      options = currentPage.options;
    } else if (currentPage.$page && currentPage.$page.options) {
      options = currentPage.$page.options;
    }
    // orderType.value = (currentPage as any).$route.query.orderType || "";
    // const options = currentPage.options || {};
    const type = options.orderType; // 默认系统订单
    console.log("订单类型参数:", type);
    orderType.value = type;

    //加载订单统计信息
    loadOrderStats();

    // 确保弹窗状态为关闭
    showContractPicker.value = false;
    showSessionPicker.value = false;
    showSortPicker.value = false;

    // 初始化默认数据
    if (!contractCategories.value || contractCategories.value.length === 0) {
      contractCategories.value = [
        { name: "全部", code: "全部", value: "全部" },
      ];
    }
    if (!contractOptions.value || contractOptions.value.length === 0) {
      contractOptions.value = [
        {
          label: "全部合约",
          value: "",
          code: "ALL",
          exchange: "",
          category: "全部",
          categoryName: "全部",
        },
      ];
    }

    // 加载初始数据
    await loadOrderList(1, pageInfo.value.pageSize, true);

    console.log("页面挂载完成");
  } catch (error) {
    console.error("页面挂载错误:", error);

    // 确保页面不会因为初始化失败而崩溃
    uni.showToast({
      title: "页面初始化失败",
      icon: "none",
      duration: 2000,
    });
  }
});
</script>

<style lang="scss" scoped>
.order-page {
  background: #f8f9fa;
  min-height: 100vh;

  padding-bottom: calc(30rpx + constant(safe-area-inset-bottom));
  padding-bottom: calc(30rpx + env(safe-area-inset-bottom));

  // #ifdef H5
  @media screen and (min-width: 768px) {
    &.device-tablet,
    &.device-desktop {
      padding: 16px;
    }
  }
  // #endif
}
/* 自定义导航栏样式 - 覆盖返回图标大小 */
.custom-navbar {
  :deep([class*="icon"]) {
    font-size: 20px !important;
  }
}

// 搜索容器
.search-container {
  padding: 24rpx;
  background: #ffffff;
  border-bottom: 1rpx solid #e9ecef;
}

.search-row {
  display: flex;
  align-items: center;
  gap: 12rpx;
  // 移除 flex-wrap，确保水平分布
}

.search-item-date,
.search-item,
.search-item-sort {
  flex: 1;
  min-width: 100rpx;
}

.search-input {
  display: flex;
  align-items: center;
  gap: 6rpx;
  padding: 12rpx 16rpx;
  background: #f8f9fa;
  border: 1rpx solid #dee2e6;
  border-radius: 8rpx;
  font-size: 22rpx;
  cursor: pointer;
  transition: all 0.2s ease;

  &:hover {
    border-color: #f5b21b;
    background-color: #f0f2ff;
  }

  &:active {
    transform: scale(0.98);
  }
}

.search-text {
  color: #495057;
  font-size: 28rpx;
  user-select: none;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.search-btn {
  width: 70rpx;
  height: 56rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #f5b21b;
  border-radius: 8rpx;
  cursor: pointer;
  transition: background-color 0.2s ease;
  flex-shrink: 0;

  &:active {
    background: #5a6fd8;
    transform: scale(0.95);
  }
}

// 统计预览
.stats-preview {
  padding: 20rpx;
  background: #ffffff;
  margin: 0 20rpx 20rpx;
  border-radius: 12rpx;
  box-shadow: 0 2rpx 8rpx rgba(0, 0, 0, 0.1);
}

.stats-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 12rpx;
}

.stat-card {
  display: flex;
  align-items: center;
  gap: 10rpx;
  padding: 12rpx;
  background: #f8f9fa;
  border-radius: 8rpx;
  border: 1rpx solid #e9ecef;
}

.stat-icon {
  font-size: 40rpx;
  font-weight: normal;
  top: 0px;
  color: rgb(245 178 27);
  padding: 0 10rpx;
}

.stat-content {
  flex: 1;
  min-width: 0;
}

.stat-value {
  display: block;
  font-size: 26rpx;
  font-weight: 600;
  color: #212529;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.stat-label {
  display: block;
  font-size: 22rpx;
  color: #6c757d;
  margin-top: 2rpx;
}

// 订单列表容器
.order-list-container {
  height: calc(100vh - 220rpx);
  padding: 0 20rpx;
  box-sizing: border-box;
}

.no-orders {
  text-align: center;
  color: #6c757d;
  font-size: 24rpx;
  margin-top: 40rpx;
}

.no-more {
  text-align: center;
  color: #6c757d;
  font-size: 24rpx;
  margin: 20rpx;
}

.order-list {
  padding-bottom: 14rpx;
  width: 100%;
}

// 订单卡片 - 优化布局
.order-card {
  background: #ffffff;
  border-radius: 12rpx;
  box-shadow: 0 2rpx 8rpx rgba(0, 0, 0, 0.1);
  border: 1rpx solid #e9ecef;
  margin-bottom: 16rpx;
  transition: all 0.2s ease;
  cursor: pointer;
  width: 100%;
  box-sizing: border-box;

  &:hover {
    box-shadow: 0 4rpx 16rpx rgba(0, 0, 0, 0.15);
    transform: translateY(-2rpx);
  }

  &:active {
    transform: scale(0.998);
  }

  &.new-order {
    // border-color: #28a745;
    box-shadow: 0 2rpx 8rpx rgba(40, 167, 69, 0.2);
  }

  &.closed-order {
    // background: #f8f9fa;
    border-color: #adb5bd;
  }
}

.card-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 30rpx 16rpx 14rpx 16rpx;
  border-bottom: 1rpx solid #f0f0f0;
  //   background: #fafbfc;
}

.header-left {
  display: flex;
  //align-items: center;
  gap: 20rpx;
  //   flex: 1;
  min-width: 0;
  padding: 0 20rpx;
}

.contract-info {
  display: flex;
  flex-direction: column;
  flex: 1;
  min-width: 0;
}

.contract-name {
  font-size: 26rpx;
  font-weight: 600;
  color: #212529;
  line-height: 1.2;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.contract-symbol {
  font-size: 22rpx;
  color: #6c757d;
  margin-top: 2rpx;
}

.direction-tag {
  flex-shrink: 0;
}

.header-right {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  flex-shrink: 0;
  //   max-width: 120rpx;
}

.strategy-name {
  font-size: 24rpx;
  font-weight: 500;
  color: #495057;
  line-height: 1.2;
  text-align: right;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  max-width: 100%;
}

.trade-time {
  font-size: 22rpx;
  color: #6c757d;
  margin-top: 4rpx;
  white-space: nowrap;
}

.card-body {
  padding: 12rpx 16rpx;
}

.info-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 10rpx;
  gap: 8rpx;

  display: grid;
  grid-template-columns: repeat(3, 1fr);
  // gap: 0.5rem;

  &:last-child {
    margin-bottom: 0;
  }
}

.info-group {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 10rpx;
  box-sizing: border-box;

  background: #f8f9fa;
  border-radius: 0.375rem;
  border: 1px solid #e9ecef;
}

.info-label {
  font-size: 26rpx;
  color: #6c757d;
  margin-bottom: 4rpx;
  white-space: nowrap;
  text-align: center;
}

.info-value {
  font-size: 22rpx;
  color: #212529;
  font-weight: 500;
  text-align: center;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  width: 100%;

  &.price {
    font-family: "Courier New", monospace;
    font-weight: 600;
  }
}

.price-up {
  color: #dc3545 !important;
}

.price-down {
  color: #28a745 !important;
}

.profit-positive {
  color: #dc3545 !important;
}

.profit-negative {
  color: #28a745 !important;
}

.card-footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 10rpx 16rpx;
  //   background: #f8f9fa;
  border-radius: 0 0 12rpx 12rpx;
}

.status-info {
  display: flex;
  align-items: center;
  gap: 8rpx;
  flex: 1;
  min-width: 0;
}

.close-profit {
  font-size: 22rpx;
  font-weight: 500;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.action-info {
  display: flex;
  align-items: center;
  flex-shrink: 0;
  gap: 12rpx;
}

.duration-text {
  font-size: 22rpx;
  color: #6c757d;
  white-space: nowrap;
}

.open-position-btn {
  padding: 4rpx 12rpx;
  background: #f5b21b;
  color: #ffffff;
  font-size: 20rpx;
  border-radius: 8rpx;
  cursor: pointer;
  transition: all 0.2s ease;

  //买入
  &.buy {
    background: #28a745;
  }
  //卖出
  &.sell {
    background: #dc3545;
  }
}

.position-btn {
  min-width: 96rpx;
  text-align: center;
  font-size: 22rpx;
  color: #ffffff;
  background: #a6a9ac;
  border-radius: 8rpx;
  padding: 6rpx 12rpx;
  margin-right: 12rpx;
  //持仓中
  &.position {
    background: #cacbcc;
  }

  //已平仓
  &.closed {
    background: #f5b21b;
  }
}

.review-btn {
  min-width: 96rpx;
  text-align: center;
  font-size: 22rpx;
  color: #ffffff;
  background: #f5b21b;
  border-radius: 8rpx;
  padding: 6rpx 12rpx;
  margin-right: 12rpx;
}

.close-btn {
  padding: 6rpx 12rpx;
  background: #f5b21b;
  color: #ffffff;
  font-size: 22rpx;
  border-radius: 8rpx;
  cursor: pointer;
  transition: all 0.2s ease;

  //买入
  &.buy {
    background: #28a745;
  }

  //卖出
  &.sell {
    background: #dc3545;
  }

  &:active {
    background: #5a6fd8;
    transform: scale(0.98);
  }

  &.disabled {
    opacity: 0.6;
    pointer-events: none;
  }
}

// 加载提示
.loading-tip {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 12rpx;
  padding: 40rpx 0;
}

.loading-text {
  font-size: 24rpx;
  color: #6c757d;
}

// 弹窗样式保持不变...
.date-picker-popup {
  padding: 0;
  background: #ffffff;
  border-radius: 20rpx 20rpx 0 0;
}

.popup-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 24rpx 32rpx;
  border-bottom: 1rpx solid #f0f0f0;
}

.popup-title {
  font-size: 32rpx;
  font-weight: 600;
  color: #212529;
}

.popup-close {
  cursor: pointer;
  transition: opacity 0.2s ease;

  &:active {
    opacity: 0.6;
  }
}

.quick-date-section {
  padding: 32rpx;
  border-bottom: 1rpx solid #f0f0f0;
}

.section-title {
  font-size: 28rpx;
  font-weight: 600;
  color: #212529;
  margin-bottom: 24rpx;
}

.quick-date-list {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 16rpx;
}

.quick-date-item {
  padding: 20rpx 24rpx;
  background: #f8f9fa;
  border: 1rpx solid #e9ecef;
  border-radius: 8rpx;
  text-align: center;
  font-size: 26rpx;
  color: #495057;
  cursor: pointer;
  transition: all 0.2s ease;

  &:active {
    background: #f5b21b;
    color: #ffffff;
    transform: scale(0.95);
  }
}

.custom-date-section {
  padding: 32rpx;
}

.date-input-wrapper {
  margin-top: 16rpx;
}

.date-input {
  width: 100%;
  padding: 16rpx 20rpx;
  border: 1rpx solid #dee2e6;
  border-radius: 8rpx;
  font-size: 26rpx;
  background: #ffffff;
  color: #495057;
  box-sizing: border-box;
}

.popup-actions {
  display: flex;
  gap: 16rpx;
  padding: 24rpx 32rpx;
  border-top: 1rpx solid #f0f0f0;
}

.action-btn {
  flex: 1;
  padding: 20rpx 24rpx;
  border-radius: 8rpx;
  text-align: center;
  font-size: 28rpx;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.2s ease;

  &.cancel-btn {
    background: #f8f9fa;
    color: #6c757d;
    border: 1rpx solid #dee2e6;

    &:active {
      background: #e9ecef;
    }
  }

  &.confirm-btn {
    background: #f5b21b;
    color: #ffffff;

    &:active {
      background: #5a6fd8;
      transform: scale(0.95);
    }
  }
}

// 合约选择弹窗
.contract-picker-popup {
  padding: 0;
  background: #ffffff;
  border-radius: 20rpx 20rpx 0 0;
}

.search-section {
  padding: 24rpx 32rpx;
  border-bottom: 1rpx solid #f0f0f0;
}

.search-box {
  display: flex;
  align-items: center;
  gap: 12rpx;
  padding: 16rpx 20rpx;
  background: #f8f9fa;
  border: 1rpx solid #dee2e6;
  border-radius: 8rpx;
}

.search-input-field {
  flex: 1;
  font-size: 26rpx;
  color: #495057;
  background: transparent;
  border: none;
  outline: none;
}

.clear-btn {
  cursor: pointer;
  transition: opacity 0.2s ease;

  &:active {
    opacity: 0.6;
  }
}

.contract-categories {
  padding: 0 32rpx;
  border-bottom: 1rpx solid #f0f0f0;
}

.category-tabs {
  display: flex;
  gap: 24rpx;
  padding: 16rpx 0;
  overflow-x: auto;
}

.category-tab {
  padding: 12rpx 24rpx;
  font-size: 26rpx;
  color: #6c757d;
  cursor: pointer;
  transition: all 0.2s ease;
  white-space: nowrap;
  flex-shrink: 0;

  &.active {
    color: #f5b21b;
    font-weight: 600;
    background: rgba(102, 126, 234, 0.1);
    border-radius: 6rpx;
  }

  &:active {
    opacity: 0.7;
  }
}

.contract-list-section {
  padding: 0 32rpx;
}

.contract-scroll {
  max-height: 650rpx;
}

.contract-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 20rpx 0;
  border-bottom: 1rpx solid #f0f0f0;
  cursor: pointer;
  transition: background-color 0.2s ease;

  &:last-child {
    border-bottom: none;
  }

  &.selected {
    background: rgba(102, 126, 234, 0.1);
    padding: 20rpx 16rpx;
    margin: 0 -16rpx;
    border-radius: 8rpx;
  }

  &:active {
    background: rgba(102, 126, 234, 0.05);
  }
}

.contract-info {
  flex: 1;
  min-width: 0;
}

.contract-main {
  display: flex;
  align-items: center;
  gap: 12rpx;
  margin-bottom: 8rpx;
}

.contract-name {
  font-size: 28rpx;
  font-weight: 600;
  color: #212529;
}

.contract-code {
  font-size: 24rpx;
  color: #6c757d;
}

.contract-detail {
  display: flex;
  align-items: center;
  gap: 16rpx;
}

.contract-exchange {
  font-size: 22rpx;
  color: #6c757d;
}

.contract-price {
  font-size: 24rpx;
  font-weight: 600;
  color: #28a745;
}

.contract-action {
  margin-left: 16rpx;
  flex-shrink: 0;
}

.no-result {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 40rpx 0;
}

.no-result-text {
  font-size: 26rpx;
  color: #6c757d;
  margin-top: 16rpx;
}

// 时段选择弹窗
.session-picker-popup {
  padding: 0;
  background: #ffffff;
  border-radius: 20rpx 20rpx 0 0;
}

.session-list-section {
  padding: 32rpx;
}

.session-scroll {
  max-height: 400rpx;
}

.session-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 24rpx 0;
  border-bottom: 1rpx solid #f0f0f0;
  cursor: pointer;
  transition: all 0.2s ease;

  &:last-child {
    border-bottom: none;
  }

  &.selected {
    background: rgba(102, 126, 234, 0.1);
    padding: 24rpx 16rpx;
    margin: 0 -16rpx;
    border-radius: 8rpx;
  }

  &:active {
    background: rgba(102, 126, 234, 0.05);
  }
}

.session-info {
  flex: 1;
  min-width: 0;
}

.session-main {
  display: flex;
  align-items: center;
  gap: 12rpx;
  margin-bottom: 8rpx;
}

.session-name {
  font-size: 28rpx;
  font-weight: 600;
  color: #212529;
}

.session-time {
  font-size: 24rpx;
  color: #6c757d;
}

.session-desc {
  font-size: 22rpx;
  color: #6c757d;
}

.session-action {
  margin-left: 16rpx;
  flex-shrink: 0;
}

.session-list-footer {
  height: 20rpx;
}

// 排序选择弹窗
.sort-picker-popup {
  padding: 0;
  background: #ffffff;
  border-radius: 20rpx 20rpx 0 0;
}

.sort-list-section {
  padding: 32rpx;
}

.sort-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 24rpx 0;
  border-bottom: 1rpx solid #f0f0f0;
  cursor: pointer;
  transition: all 0.2s ease;

  &:last-child {
    border-bottom: none;
  }

  &.selected {
    background: rgba(102, 126, 234, 0.1);
    padding: 24rpx 16rpx;
    margin: 0 -16rpx;
    border-radius: 8rpx;
  }

  &:active {
    background: rgba(102, 126, 234, 0.05);
  }
}

.sort-name {
  font-size: 28rpx;
  color: #333333;
}

.sort-action {
  margin-left: 16rpx;
  flex-shrink: 0;
}

// 响应式设计
@media (max-width: 768px) {
  .stats-grid {
    grid-template-columns: repeat(2, 1fr);
  }

  .search-row {
    gap: 8rpx;
  }

  .search-item-date,
  .search-item,
  .search-item-sort {
    min-width: 80rpx;
  }

  .search-input {
    padding: 20rpx 24rpx;
    gap: 4rpx;
  }

  .search-text {
    font-size: 24rpx;
  }

  .search-item-review {
    min-width: 50rpx;
  }
  .search-review-input {
    padding: 20rpx 24rpx;
    gap: 4rpx;
    background: #f5b21b;
    border-radius: 8rpx;
    text-align: center;
  }

  .search-review-text {
    font-size: 24rpx;
    color: #ffffff;
  }

  .search-btn {
    width: 60rpx;
    height: 48rpx;
  }

  .quick-date-list {
    grid-template-columns: 1fr;
  }

  .category-tabs {
    flex-wrap: nowrap;
    overflow-x: auto;
  }

  .order-list-container {
    height: calc(100vh - 250rpx);
    padding: 0 16rpx;
  }

  .stats-preview {
    margin: 0 16rpx 16rpx;
    padding: 16rpx;
  }

  .card-header {
    padding: 20rpx 16rpx 10rpx 16rpx;
  }

  .card-body {
    padding: 10rpx 14rpx;
  }

  .info-group {
    padding: 10rpx;
    background: #f8f9fa;
    border-radius: 0.375rem;
    border: 1px solid #e9ecef;
  }

  .info-label {
    font-size: 22rpx;
  }

  .info-value {
    font-size: 22rpx;
  }
}

@media (min-width: 769px) {
  .order-page {
    max-width: 1200px;
    margin: 0 auto;
  }

  .stats-preview {
    margin: 0 0 24rpx;
  }

  .order-list-container {
    height: calc(100vh - 180rpx);
    padding: 0 0 24rpx;
  }

  .stats-grid {
    grid-template-columns: repeat(2, 1fr);
  }

  .search-row {
    gap: 16rpx;
  }

  .search-item-date,
  .search-item,
  .search-item-sort {
    min-width: 120rpx;
  }
}
</style>