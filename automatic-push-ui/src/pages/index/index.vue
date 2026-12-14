<template>
  <pc-layout>
    <view class="trading-index" :class="containerClass" :style="containerStyle">
      <!-- 顶部搜索栏 -->
      <!-- 使用 view 包裹并添加点击事件 -->
      <view class="search-header" @click="handleSearchClick">
        <w-search
          :styles="searchConfig.styles"
          :disabled="true"
          :readonly="true"
        />
      </view>

      <!-- 风险提示弹窗 -->
      <riskDisclosure
        :visible="showRiskModal"
        :isAuditMode="isAuditMode"
        @confirm="handleRiskConfirm"
        @cancel="handleRiskCancel"
      />

      <!-- 图片轮播 -->
      <view
        class="banner-section"
        v-if="state.banners.length > 0 && !isAuditMode"
      >
        <swiper
          class="banner-swiper"
          :indicator-dots="true"
          :autoplay="true"
          :interval="3000"
          :duration="500"
          :circular="true"
          indicator-color="rgba(255, 255, 255, 0.5)"
          indicator-active-color="#f5b21b"
        >
          <swiper-item
            v-for="(banner, index) in state.banners"
            :key="banner.id || index"
            @click="handleBannerClick(banner)"
          >
            <image
              class="banner-image"
              :src="banner.imageUrl"
              mode="aspectFill"
            />
          </swiper-item>
        </swiper>
      </view>

      <!-- 核心功能区域 -->
      <view class="core-section">
        <!-- 快速导航 -->
        <view class="quick-nav card">
          <view class="nav-grid">
            <view
              v-if="!isAuditMode"
              class="nav-item"
              @click="navigateTo('/packages/pages/contract/index')"
            >
              <view class="nav-icon contracts-icon">
                <text class="iconfont icon-heyue1"></text>
              </view>
              <text>热门合约</text>
            </view>
            <view
              v-else
              class="nav-item"
              @click="navigateTo('/packages2/pages/article/ArticleList')"
            >
              <view class="nav-icon contracts-icon">
                <text class="iconfont icon-heyue1"></text>
              </view>
              <text>学习资料</text>
            </view>

            <view class="nav-item" @click="navigateTo('/pages/strategy/index')">
              <view class="nav-icon strategy-icon">
                <text class="iconfont icon-jiaoyicelve1"></text>
              </view>
              <text v-if="!isAuditMode">交易策略</text>
              <text v-else>策略学习</text>
            </view>
            <view
              class="nav-item"
              @click="navigateTo('/packages/pages/signal/index')"
            >
              <view class="nav-icon signals-icon">
                <text class="iconfont icon-chicang1"></text>
              </view>
              <text v-if="!isAuditMode">交易信号</text>
              <text v-else>虚拟信号</text>
              <view class="badge" v-if="state.signalCount > 0">{{
                state.signalCount
              }}</view>
            </view>
            <!-- <view
              class="nav-item"
              @click="navigateTo('/pages/order/index?orderType=system')"
            >
              <view class="nav-icon orders-icon">
                <text class="iconfont icon-dingdan1"></text>
              </view>
              <text v-if="!isAuditMode">实时订单</text>
              <text v-else>模拟订单</text>
            </view> -->
            <view
              class="nav-item"
              @click="navigateTo('/packages2/pages/plan/subscribe')"
            >
              <view class="nav-icon orders-icon">
                <text class="iconfont icon-hangqingbaogao"></text>
              </view>
              <text>行情报告</text>
            </view>

            

            <view
              class="nav-item"
              @click="navigateTo('/packages/pages/contract/hotProducts')"
            >
              <view class="nav-icon orders-icon">
                <text class="iconfont icon-heyuejiaoyi"></text>
              </view>
              <text>合约评分</text>
            </view>

            <view
              class="nav-item"
              @click="navigateTo('/packages/pages/rank/index')"
            >
              <view class="nav-icon orders-icon">
                <text
                  class="iconfont icon-dingdan_huiyuanshengjidingdan"
                ></text>
              </view>
              <text>机构持仓</text>
            </view>
            <view class="nav-item" @click="navigateTo('/packages2/pages/contract/commission')">
              <view class="nav-icon orders-icon">
                <text class="iconfont icon-shouxufeitubiao"></text>
              </view>
              <text>合约手续费</text>
            </view>
            <view class="nav-item" @click="handleReviewClick()">
              <view class="nav-icon orders-icon">
                <text class="iconfont icon-peizhicelve"></text>
              </view>
              <text>交易复盘</text>
            </view>
            

          </view>
        </view>
        <!-- 新闻滚动条 -->
        <view
          class="news-marquee-section"
          v-if="state.newsItems.length > 0 && !isAuditMode"
        >
          <view class="news-marquee-container">
            <view class="news-icon">
              <text class="iconfont icon-zixun"></text>
            </view>
            <swiper
              class="news-swiper"
              :vertical="true"
              :autoplay="true"
              :interval="3000"
              :duration="500"
              :circular="true"
            >
              <swiper-item
                v-for="(news, index) in state.newsItems"
                :key="news.id || index"
                @click="handleNewsClick(news)"
              >
                <view class="news-item">
                  <text class="news-title">{{ news.title }}</text>
                  <text class="news-tag" v-if="news.tag">{{ news.tag }}</text>
                </view>
              </swiper-item>
            </swiper>
          </view>
        </view>

        <!-- 热门合约上下滑动 -->
        <view
          class="market-overview card"
          v-if="!isAuditMode && state.hotContracts.length > 0"
        >
          <view class="section-title">
            <text class="title-text">热门合约</text>
            <text
              class="more-btn"
              @click="navigateTo('/packages/pages/contract/index')"
            >
              更多
            </text>
          </view>
          <view class="market-scroll-container">
            <scroll-view
              class="market-scroll"
              scroll-y="true"
              show-scrollbar="false"
              enhanced
            >
              <view class="market-list-vertical">
                <view
                  class="market-item-vertical"
                  v-for="item in state.hotContracts"
                  :key="item.id"
                  @click="navigateToContract(item)"
                >
                  <!-- <view class="ranking-badge">{{ item.ranking }}</view> -->
                  <view class="market-main">
                    <view class="market-left">
                      <view class="symbol">
                        <text class="symbol_name">{{ item.symbolName }}</text>
                        <text class="symbo_code">{{ item.symbol }}</text>
                      </view>

                      <view class="tags" v-if="item.tags">
                        <text
                          class="tag"
                          v-for="tag in item.tags.split(',')"
                          :key="tag"
                        >
                          {{ tag || "标签" }}
                        </text>
                      </view>
                      <view v-else class="tags">
                        <text class="tag">活跃</text>
                      </view>
                    </view>
                    <view class="market-center">
                      <text class="price" :class="item.changeType">{{
                        item.lastPrice
                      }}</text>
                      <text class="amplitude" v-if="item.priceChangeRate"
                        >{{ formatPrice(item.priceChange) }}
                        {{ formatPrice(item.priceChangeRate) }}%</text
                      >
                      <text class="amplitude" v-else>0.00 0.00%</text>
                    </view>
                    <view class="market-right">
                      <view class="nav-icon signals-icon">
                        <text
                          class="iconfont icon--youshangjiantou-nor"
                          :class="
                            item.changeType === 'up'
                              ? 'icon--youshangjiantou-nor icon-up'
                              : 'icon--youxiajiantou-nor icon-down'
                          "
                        ></text>
                        <text class="change" :class="item.changeType"
                          >{{
                            formatAmplitude(
                              item.changeType,
                              item.volumeChangeRate
                            )
                          }}%</text
                        >
                      </view>

                      <text class="volume" :class="item.changeType">{{
                        formatVolume(item.volume)
                      }}</text>
                    </view>
                  </view>
                  <view class="hot-score-bar" v-if="item.hotScore > 0">
                    <view
                      class="score-fill"
                      :style="`width: ${item.hotScore}%`"
                    ></view>
                    <text class="score-text">热度{{ item.hotScore }}</text>
                  </view>
                  <view v-else class="hot-score-bar">
                    <view
                      class="score-fill"
                      :style="`width: ${formatHotScore(item.priceChangeRate)}%`"
                    ></view>
                    <text class="score-text"
                      >热度{{ formatHotScore(item.priceChangeRate) }}</text
                    >
                  </view>
                </view>
              </view>
            </scroll-view>
          </view>
        </view>
      </view>

      <!-- 交易信号自动滚动显示 - 简化条件渲染 -->
      <view
        class="signals-alert card"
        v-if="!isAuditMode && state.displaySignals.length > 0"
      >
        <!-- 内容保持不变 -->
        <view class="section-title">
          <text class="title-text">最新信号</text>
          <view class="signal-controls">
            <text class="signal-status" :class="{ active: isSignalScrolling }">
              {{ isSignalScrolling ? "滚动中" : "已暂停" }}
            </text>
            <text
              class="more-btn"
              @click="toggleSignalScroll"
              style="margin-right: 20rpx"
            >
              {{ isSignalScrolling ? "暂停" : "开始" }}
            </text>
            <text
              class="more-btn"
              @click="navigateTo('/packages/pages/signal/index')"
            >
              更多
            </text>
          </view>
        </view>
        <!-- ... 滚动内容保持不变 ... -->
        <view class="signals-scroll-container">
          <scroll-view
            ref="signalScrollView"
            class="signals-scroll"
            scroll-y="true"
            show-scrollbar="false"
            enhanced
            :scroll-with-animation="true"
            :scroll-top="signalScrollTop"
            @touchstart="handleSignalTouchStart"
            @touchend="handleSignalTouchEnd"
          >
            <!-- 修复模板中的信号列表key值 -->
            <view class="signals-list">
              <view
                class="signal-item-compact"
                v-for="(signal, index) in state.displaySignals"
                :key="`signal-${signal.id}-${signal.timestamp}-${index}`"
                :class="{ 'new-signal': signal.isNew }"
                @click="navigateToSignalDetail(signal)"
              >
                <view class="signal-main">
                  <view class="signal-left">
                    <view class="signal-symbol">
                      <text class="signal-symbol-name">{{
                        signal.symbolName
                      }}</text>
                      <text class="signal-symbol-code">{{
                        signal.symbol
                      }}</text>
                    </view>
                    <text class="strategy-name">{{ signal.strategyName }}</text>
                  </view>
                  <view class="signal-center">
                    <text class="signal-type" :class="signal.action">{{
                      signal.action
                    }}</text>
                    <text class="signal-price">{{ signal.signalPrice }}</text>
                  </view>
                  <view class="signal-right">
                    <text class="signal-time">{{ signal.time }}</text>
                    <text class="signal-status" :class="signal.status">{{
                      signal.status
                    }}</text>
                  </view>
                </view>
              </view>
            </view>
          </scroll-view>
        </view>

        <!-- 新信号提示 - 只检查数量 -->
        <view
          class="new-signal-tip"
          v-if="newSignalCount > 0"
          @click="scrollToTop"
        >
          <text class="tip-text">有 {{ newSignalCount }} 条新信号</text>
          <text class="tip-arrow">↑</text>
        </view>
      </view>

      <!-- 策略表现 -->
      <view class="strategy-performance card">
        <view class="section-title">
          <text class="title-text">策略表现</text>
          <text class="more-btn" @click="navigateTo('/pages/strategy/index')"
            >更多</text
          >
        </view>

        <!-- 整体表现 -->
        <view class="performance-grid" v-if="!isAuditMode">
          <view class="performance-item">
            <text class="perf-label">今日盈亏</text>
            <text
              class="perf-value"
              :class="state.strategyStats.todayProfit >= 0 ? 'profit' : 'loss'"
            >
              {{ state.strategyStats.todayProfit > 0 ? "+" : ""
              }}{{ state.strategyStats.todayProfit }}
            </text>
          </view>
          <view class="performance-item">
            <text class="perf-label">活跃策略</text>
            <text class="perf-value">{{
              state.strategyStats.totalStrategies || 0
            }}</text>
          </view>
          <view class="performance-item">
            <text class="perf-label">成功率</text>
            <text class="perf-value"
              >{{ state.strategyStats.successRate }}%</text
            >
          </view>
        </view>

        <!-- 策略详情列表 - 改为滑动显示 -->
        <view class="strategy-details">
          <view class="details-header" v-if="!isAuditMode">
            <text class="details-title">热门策略</text>
            <text class="sort-btn" @click="toggleSort">
              {{ sortByProfit ? "按盈亏" : "按成功率" }}
            </text>
          </view>

          <!-- 策略滑动容器 -->
          <view class="strategy-scroll-container">
            <scroll-view
              class="strategy-scroll"
              scroll-y="true"
              show-scrollbar="false"
              enhanced
            >
              <view class="strategy-list-vertical">
                <view
                  class="strategy-item-compact"
                  v-for="strategy in sortedStrategies"
                  :key="strategy.id"
                  @click="navigateToStrategyDetail(strategy)"
                >
                  <!-- 状态指示点 -->
                  <view class="status-dot" :class="strategy.status"></view>

                  <view class="strategy-main">
                    <view class="strategy-left">
                      <text class="strategy-name">{{ strategy.name }}</text>
                    </view>
                    <view class="strategy-center">
                      <text
                        v-if="!isAuditMode"
                        class="profit-value"
                        :class="strategy.profit >= 0 ? 'profit' : 'loss'"
                      >
                        {{ strategy.profit >= 0 ? "+" : ""
                        }}{{ strategy.profit }}
                      </text>
                      <text class="success-rate"
                        >成功率 {{ strategy.successRate }}%</text
                      >
                    </view>
                    <view class="strategy-right">
                      <view class="profit-percent-box">
                        <text
                          class="iconfont icon--youshangjiantou-nor profit-percent"
                          :class="
                            strategy.profitPercent >= 0
                              ? 'icon--youshangjiantou-nor profit'
                              : 'icon--youxiajiantou-nor loss'
                          "
                        ></text>
                        <text
                          class="profit-percent"
                          :class="
                            strategy.profitPercent >= 0 ? 'profit' : 'loss'
                          "
                        >
                          {{ strategy.profitPercent >= 0 ? "+" : ""
                          }}{{ strategy.profitPercent }}%
                        </text>
                      </view>
                      <text class="signal-count"
                        >{{ strategy.signalCount }}信号</text
                      >
                    </view>
                  </view>
                  <view>
                    <text class="strategy-desc">{{
                      strategy.description || `${strategy.runningDays}天`
                    }}</text>
                  </view>

                  <!-- 简化的表现条 -->
                  <view class="mini-performance-bar">
                    <view
                      class="mini-bar-fill"
                      :class="strategy.profit >= 0 ? 'profit-bar' : 'loss-bar'"
                      :style="`width: ${Math.min(
                        Math.abs(strategy.profitPercent) * 10,
                        100
                      )}%`"
                    ></view>
                  </view>
                </view>
              </view>
            </scroll-view>
          </view>
        </view>
      </view>

      <!-- 行情观点与资讯 -->
      <view class="content-section">
        <!-- 行情观点 -->
        <view class="market-views card" v-if="state.marketViews.length > 0">
          <view class="section-title">
            <text class="title-text" v-if="!isAuditMode">行情观点</text>
            <text v-else>学习资料</text>
            <text
              v-if="!isAuditMode"
              class="more-btn"
              @click="navigateTo('/packages2/pages/article/ArticleList?cid=2')"
              >更多</text
            >
            <text
              v-else
              class="more-btn"
              @click="navigateTo('/packages2/pages/article/ArticleList?cid=5')"
              >更多</text
            >
          </view>
          <view class="views-list">
            <view
              class="view-item"
              v-for="view in state.marketViews"
              :key="view.id"
              @click="navigateToAnalysisDetail(view)"
            >
              <view class="view-main">
                <image
                  v-if="view.image"
                  class="view-thumb"
                  :src="view.image"
                  mode="aspectFill"
                ></image>
                <view class="view-content">
                  <text class="view-title">{{ view.title }}</text>
                  <text class="view-summary">{{ view.summary }}</text>
                </view>
              </view>
              <view class="view-meta">
                <!-- <text class="view-author">{{ view.author }}</text>
                <text class="view-time">{{ view.publishTime }}</text> -->
                <view class="related-content">
                  <view class="posts-list-payload-box">
                    <view class="posts-list-payload-item">
                      <text class="payload-text">阅读时间：</text>
                      <text class="payload-value"
                        >{{ view.duration || 0 }}分钟</text
                      >
                    </view>
                    <view class="posts-list-payload-item">
                      <text class="iconfont icon-yuedu1 icon-eye"></text>
                      <text class="payload-value">{{ view.visit || 0 }}</text>
                    </view>
                    <view class="posts-list-payload-item">
                      <text class="iconfont icon-dianzan"></text>
                      <text class="payload-value">{{
                        view.approvals || 0
                      }}</text>
                    </view>
                    <view class="posts-list-payload-item">
                      <text class="iconfont icon-jianyi"></text>
                      <text class="payload-value">{{
                        view.comments || 0
                      }}</text>
                    </view>
                  </view>
                </view>
              </view>
            </view>
          </view>
        </view>

        <!-- 新闻资讯 -->
        <view class="news-section card" v-if="state.article.length > 0">
          <view class="section-title" v-if="!isAuditMode">
            <text class="title-text">专业报告</text>
            <text
              class="more-btn"
              @click="navigateTo('/packages2/pages/article/ArticleList?cid=3')"
              >更多</text
            >
          </view>
          <view class="section-title" v-else>
            <text class="title-text">最新资讯</text>
            <text
              class="more-btn"
              @click="navigateTo('/packages2/pages/article/ArticleList?cid=1')"
              >更多</text
            >
          </view>
          <view class="news-list">
            <news-card
              v-for="item in state.article.slice(0, 5)"
              :key="item.id"
              :news-id="item.id"
              :item="item"
            />
          </view>
        </view>
      </view>

      <tabbar />
    </view>
  </pc-layout>
</template>

<script setup lang="ts">
import { getIndex, getIndexArticles } from "@/api/index";
import { reactive, ref, nextTick, computed } from "vue";
import { onMounted, onUnmounted } from "vue";
import { onHide, onShow, onLaunch, onLoad } from "@dcloudio/uni-app";
import { getNewSignalList } from "@/api/signal";
import { getDataByGroupName } from "@/api/app";
import { isTradingHours } from "@/utils/format";
import { useAppStore } from "@/stores/app";
import { storeToRefs } from "pinia";
import riskDisclosure from "@/components/risk/riskDisclosure.vue";
import PCLayout from "@/components/pc-layout/pc-layout.vue";
import { useLayout } from "@/composables/useLayout";
import { getUserId } from "@/utils/auth";

import { useWebSocket } from "@/composables/useWebSocket";
import type { WebSocketMessage, SubscriptionRequest } from "@/types/websocket";
const { subscribe, unsubscribe, onMessage, offMessage } =
  useWebSocket("index_page");

// PC端布局适配
// const { containerStyle, containerClass } = useLayout();
// 直接解包获取值
const layout = useLayout();
const containerStyle = layout.containerStyle.value;
const containerClass = layout.containerClass.value;

const subscribedContracts = ref<Set<string>>(new Set());

// 获取全局配置
const appStore = useAppStore();
const { isAuditMode } = storeToRefs(appStore);
// 直接使用
console.log("当前会员模式:", isAuditMode.value);

// 热门合约订阅控制
const summaryHandlerRegistered = ref(false);

// 页面状态管理
const isPageActive = ref(true);
let isNavigating = false;
// 添加页面加载状态
const isLoading = ref(true);
const hasError = ref(false);
const hasInitializedHome = ref(false);
const isFetchingData = ref(false);

// 状态保持不变...
const state = reactive({
  pages: [],
  article: [],
  banners: [], // 轮播图数据
  newsItems: [], // 新闻滚动数据
  hotContracts: [],
  allSignals: [],
  displaySignals: [],
  marketViews: [],
  strategies: [],
  strategyStats: {},
  signalCount: 0,
  todayPnl: 0,
  activeStrategies: 0,
  successRate: 0,
  lastSignalTimestamp: 0,
});

// 滚动相关变量保持不变...
const signalScrollTop = ref(0);
const isSignalScrolling = ref(false); // 修复：初始设为false
const isUserTouching = ref(false);
const newSignalCount = ref(0);
const signalScrollView = ref();

// 定时器
let scrollTimer = null;
let apiPollingTimer = null;
let touchEndTimer = null;

// 固定显示的信号数量
const MAX_DISPLAY_SIGNALS = 10;
// 排序控制
const sortByProfit = ref(true);

// 添加风险提示相关状态
const showRiskModal = ref(false);
const RISK_MODAL_KEY = "RISK_DISCLOSURE_ACCEPTED";

// 添加搜索点击处理
const handleSearchClick = () => {
  navigateTo("/packages/pages/search/search");
};

// 处理轮播图点击
const handleBannerClick = (banner: any) => {
  console.log("点击轮播图:", banner);
  if (banner.linkType && banner.linkUrl) {
    if (banner.linkType === "internal") {
      // 内部页面跳转
      navigateTo(banner.linkUrl);
    } else if (banner.linkType === "external") {
      // 外部链接（H5环境）
      // #ifdef H5
      window.open(banner.linkUrl, "_blank");
      // #endif
      // #ifndef H5
      uni.showToast({
        title: "仅支持H5环境",
        icon: "none",
      });
      // #endif
    } else if (banner.linkType === "webview") {
      // webview打开
      uni.navigateTo({
        url: `/pages/webview/webview?url=${encodeURIComponent(
          banner.linkUrl
        )}&title=${encodeURIComponent(banner.title || "详情")}`,
      });
    }
  }
};

const handleReviewClick = () => {
  if (!getUserId()) {
    console.log("用户未登录，跳转到复盘编辑页面");
    // 用户未登录，跳转到复盘编辑页面
    navigateTo("/pages/order/review-edit");
  } else {
    console.log("用户已登录，跳转到复盘工具页面");
    // 用户已登录，跳转到复盘工具页面
    navigateTo("/pages/order/review");
  }
};

// 处理新闻点击
const handleNewsClick = (news: any) => {
  console.log("点击新闻:", news);
  if (news.linkType) {
    if (news.linkType === "internal") {
      navigateTo(news.linkUrl);
    } else if (news.linkType === "article") {
      // 跳转到文章详情
      uni.navigateTo({
        url: `/packages2/pages/article/ArticleDetail?articleId=${news.articleId}`,
      });
    } else if (news.linkType === "webview") {
      uni.navigateTo({
        url: `/pages/webview/webview?url=${encodeURIComponent(
          news.linkUrl
        )}&title=${encodeURIComponent(news.title)}`,
      });
    }
  }
};

// 获取轮播图数据（预留接口）
const fetchBanners = async () => {
  try {
    const response = await getDataByGroupName("routine_home_banner");
    if (response.code === 0 && response.data) {
      state.banners = response.data;
    }
  } catch (error) {
    console.error("获取轮播图失败:", error);
  }
};

// 获取新闻滚动数据（预留接口）
const fetchNewsMarquee = async () => {
  try {
    const response = await getDataByGroupName("routine_home_roll_news");
    if (response.code === 0 && response.data) {
      state.newsItems = response.data;
    }
  } catch (error) {
    console.error("获取新闻滚动数据失败:", error);
  }
};

// 检查是否需要显示风险提示
const checkRiskDisclosure = () => {
  const accepted = uni.getStorageSync(RISK_MODAL_KEY);
  if (!accepted) {
    showRiskModal.value = true;
  }
};

// 处理风险提示确认
const handleRiskConfirm = () => {
  // 保存用户已同意的状态
  uni.setStorageSync(RISK_MODAL_KEY, {
    accepted: true,
    timestamp: Date.now(),
    version: "1.0", // 版本号,如果协议更新可以重新提示
  });
  showRiskModal.value = false;

  uni.showToast({
    title: "欢迎使用",
    icon: "success",
    duration: 1500,
  });

  // 用户同意风险提示后，再初始化首页数据
  initializeHomeData("risk_confirm");
};

// 处理风险提示取消
const handleRiskCancel = () => {
  showRiskModal.value = false;
  // 退出应用逻辑已在组件内处理
};

const searchConfig = {
  content: {
    placeholder: "搜索合约、策略、资讯",
  },
  styles: {
    backgroundColor: "#f8f9fa",
    borderRadius: "25rpx",
  },
};
// 计算排序后的策略列表
const sortedStrategies = computed(() => {
  const strategies = [...state.strategies];
  if (sortByProfit.value) {
    return strategies.sort((a, b) => b.profit - a.profit);
  } else {
    return strategies.sort((a, b) => b.successRate - a.successRate);
  }
});

// 切换排序方式
const toggleSort = () => {
  sortByProfit.value = !sortByProfit.value;
};

// 初始化行情观点数据，需优化，可以在页面滚动到行情模块时加载数据
const initializeMarketViews = async () => {
  console.log("[MarketViews] 开始加载文章数据...");
  // 行情观点 cid=2，独立 try-catch 避免相互影响
  try {
    const queryParams = { cid: 2, page: 1, size: 5 };
    const response = await getIndexArticles(queryParams);
    if (response.code === 0 && Array.isArray(response.data)) {
      state.marketViews = response.data;
      console.log("[MarketViews] cid=2 成功, 数量:", state.marketViews.length);
    } else {
      state.marketViews = [];
      console.warn(
        "[MarketViews] cid=2 无数据, code:",
        response?.code,
        "data:",
        response?.data
      );
    }
  } catch (error) {
    console.error("[MarketViews] cid=2 请求失败:", error);
    state.marketViews = [];
  }

  // 宏观解读 cid=3，独立 try-catch，同时兼容直接数组和分页对象两种响应格式
  try {
    const newsParams = { cid: 3, page: 1, size: 5 };
    const newsResponse = await getIndexArticles(newsParams);
    if (newsResponse.code === 0) {
      if (Array.isArray(newsResponse.data)) {
        state.article = newsResponse.data;
        console.log(
          "[MarketViews] cid=3 成功(数组), 数量:",
          state.article.length
        );
      } else if (
        newsResponse.data?.records &&
        Array.isArray(newsResponse.data.records)
      ) {
        state.article = newsResponse.data.records;
        console.log(
          "[MarketViews] cid=3 成功(分页), 数量:",
          state.article.length
        );
      } else {
        state.article = [];
        console.warn("[MarketViews] cid=3 数据格式未知:", newsResponse.data);
      }
    } else {
      state.article = [];
      console.warn("[MarketViews] cid=3 业务错误, code:", newsResponse?.code);
    }
  } catch (error) {
    console.error("[MarketViews] cid=3 请求失败:", error);
    state.article = [];
  }
};

// 初始化信号数据
const initializeSignals = () => {
  //console.log("初始化信号数据:", state.allSignals.length, "条");

  if (state.allSignals && state.allSignals.length > 0) {
    // 确保每个信号都有正确的时间戳
    state.allSignals.forEach((signal, index) => {
      if (!signal.timestamp) {
        signal.timestamp = Date.now() - index * 1000; // 确保有时间戳且不重复
      }
    });

    updateDisplaySignals(state.allSignals);

    // 设置最后信号时间戳
    state.lastSignalTimestamp = Math.max(
      ...state.allSignals.map((s) => s.timestamp)
    );

    // console.log(
    //   "初始化完成，最新时间戳:",
    //   new Date(state.lastSignalTimestamp).toLocaleTimeString()
    // );
  } else {
    //console.log("没有信号数据，使用空数组");
    state.displaySignals = [];
    state.lastSignalTimestamp = Date.now();
  }
};

// 计算统计数据
const calculateStatistics = () => {
  const strategies = Array.isArray(state.strategies) ? state.strategies : [];
  //   state.signalCount = state.allSignals.filter(
  //     (s) => s.status === "待执行"
  //   ).length;
  state.todayPnl = 1250.8;
  if (strategies.length > 0) {
    state.activeStrategies = strategies.filter(
      (s) => s.status === "active"
    ).length;
  } else {
    state.activeStrategies = 0;
  }

  if (strategies.length > 0) {
    state.successRate = Math.round(
      strategies.reduce((sum, s) => sum + (Number(s?.successRate) || 0), 0) /
        strategies.length
    );
  } else {
    state.successRate = 0;
  }
};

// 初始化默认数据
const initializeDefaultData = () => {
  state.pages = [];
  state.article = [];
  state.hotContracts = [];
  state.strategies = [];

  // 最小化信号数据
  const minimalSignals = [
    {
      id: 1,
      symbol: "RB2410",
      action: "买入",
      time: "10:30",
      strategyName: "趋势跟踪策略",
      price: "3580",
      status: "执行中",
      timestamp: Date.now(),
      isNew: false,
    },
  ];

  state.allSignals = minimalSignals;
  state.displaySignals = [
    ...minimalSignals,
    ...minimalSignals,
    ...minimalSignals,
  ];
  state.marketViews = [];
  state.signalCount = 0;
  state.todayPnl = 0;
  state.activeStrategies = 0;
  state.successRate = 0;
};

// 修复信号相关函数
const updateDisplaySignals = (latestSignals) => {
  //console.log("=== 开始更新显示信号 ===");
  //console.log("输入信号数量:", latestSignals?.length || 0);

  if (!Array.isArray(latestSignals) || latestSignals.length === 0) {
    //console.warn("输入信号数据无效");
    state.displaySignals = [];
    return;
  }

  // 确保数据完整性，去重并排序
  const uniqueSignals = [];
  const seenIds = new Set();

  // 再次确保时间戳存在并排序
  const processedSignals = latestSignals.map((signal, index) => ({
    ...signal,
    timestamp: signal.timestamp || Date.now() - index * 1000,
    id: signal.id || `signal-${Date.now()}-${index}`,
  }));

  // 按时间戳降序排序
  const sortedSignals = processedSignals.sort(
    (a, b) => (b.timestamp || 0) - (a.timestamp || 0)
  );

  // 去重
  for (const signal of sortedSignals) {
    if (signal && signal.id && !seenIds.has(signal.id)) {
      seenIds.add(signal.id);
      uniqueSignals.push(signal);
    }
  }

  // 只保留最新10条信号
  const displaySignals = uniqueSignals.slice(0, MAX_DISPLAY_SIGNALS);

  // 三倍填充用于滚动效果
  state.displaySignals = [
    ...displaySignals,
    ...displaySignals,
    ...displaySignals,
  ];

  //console.log("displaySignals 更新完成，总数量:", state.displaySignals.length);
  //console.log("=== 更新显示信号完成 ===");
};

const startAutoScroll = () => {
  if (!isSignalScrolling.value || isUserTouching.value || !isPageActive.value)
    return;

  scrollTimer = setInterval(() => {
    if (!isSignalScrolling.value || isUserTouching.value || !isPageActive.value)
      return;
    // **修复1：减少每次滚动的像素数量，让滚动更平滑**
    signalScrollTop.value += 1; //修改滚动时间，为2速度更快
    const singleGroupHeight = MAX_DISPLAY_SIGNALS * 70;
    if (signalScrollTop.value > singleGroupHeight) {
      signalScrollTop.value = 0;
    }
  }, 80); // 更慢：每 100ms 执行一次
};

const stopAutoScroll = () => {
  if (scrollTimer) {
    clearInterval(scrollTimer);
    scrollTimer = null;
  }
};

const toggleSignalScroll = () => {
  if (!isPageActive.value) return;

  isSignalScrolling.value = !isSignalScrolling.value;
  if (isSignalScrolling.value) {
    startAutoScroll();
  } else {
    stopAutoScroll();
  }
};

const handleSignalTouchStart = () => {
  isUserTouching.value = true;
  stopAutoScroll();
};

const formatPrice = (price) => {
  return price > 0 ? `+${price}` : price;
};
const formatVolume = (volume) => {
  return volume > 0 ? `+${volume}` : volume;
};

const formatAmplitude = (changeType, amplitude) => {
  if (changeType === "up") {
    return `+${amplitude}`;
  } else if (changeType === "down") {
    return `-${amplitude}`;
  }
  return amplitude;
};

const formatHotScore = (hotScore) => {
  return Math.abs(hotScore) * 10;
};

const handleSignalTouchEnd = () => {
  if (touchEndTimer) {
    clearTimeout(touchEndTimer);
  }

  touchEndTimer = setTimeout(() => {
    isUserTouching.value = false;
    if (isSignalScrolling.value) {
      startAutoScroll();
    }
  }, 3000);
};

const cleanupTimers = () => {
  if (scrollTimer) {
    clearInterval(scrollTimer);
    scrollTimer = null;
  }
  if (apiPollingTimer) {
    clearInterval(apiPollingTimer);
    apiPollingTimer = null;
  }
  if (touchEndTimer) {
    clearTimeout(touchEndTimer);
    touchEndTimer = null;
  }
};

// 修改 scrollToTop 函数，只有用户点击时才更新显示数据
const scrollToTop = () => {
  if (!isPageActive.value) return;

  //console.log("=== 点击查看新信号 ===");
  //console.log("当前 allSignals 数量:", state.allSignals.length);
  //console.log("当前 displaySignals 数量:", state.displaySignals.length);
  //console.log("新信号数量:", newSignalCount.value);

  // 检查是否有数据
  if (!state.allSignals || state.allSignals.length === 0) {
    //console.warn("没有信号数据可更新");
    uni.showToast({
      title: "暂无新信号数据",
      icon: "none",
      duration: 1500,
    });
    return;
  }

  // 打印当前显示的信号ID和最新信号ID进行对比
  const currentDisplayIds = state.displaySignals
    .slice(0, MAX_DISPLAY_SIGNALS)
    .map((s) => s.id);
  const latestSignalIds = state.allSignals
    .slice(0, MAX_DISPLAY_SIGNALS)
    .map((s) => s.id);

  //console.log("当前显示的信号IDs:", currentDisplayIds);
  //console.log("最新信号IDs:", latestSignalIds);

  // **关键修复1：先清空displaySignals触发响应式**
  state.displaySignals = [];

  // **关键修复2：使用nextTick确保清空操作完成**
  nextTick(() => {
    // 处理最新信号数据
    const latestSignals = [...state.allSignals];

    // 确保时间戳和必要字段完整
    const processedSignals = latestSignals.map((signal, index) => {
      const timestamp =
        signal.timestamp ||
        (signal.createTime ? new Date(signal.createTime).getTime() : null) ||
        Date.now() - index * 1000;

      return {
        ...signal,
        timestamp: timestamp,
        id: signal.id || `signal-${timestamp}-${index}`,
        symbol: signal.symbol || signal.contractSymbol || "未知",
        symbolName: signal.symbolName || signal.contractName || "未知",
        action: signal.action || signal.direction || "买入",
        time:
          signal.time || new Date(timestamp).toLocaleTimeString().slice(0, 5),
        strategyName: signal.strategyName || signal.strategy || "默认策略",
        price: signal.price || signal.targetPrice || "0",
        status: signal.status || "待执行",
        isNew: false, // 点击后清除新标记
      };
    });

    // 按时间戳降序排序
    const sortedSignals = processedSignals.sort(
      (a, b) => (b.timestamp || 0) - (a.timestamp || 0)
    );

    // **关键修复3：强制更新状态，使用全新的数组**
    state.allSignals = [...sortedSignals];

    // **关键修复4：构建全新的显示数据数组**
    const displaySignals = sortedSignals.slice(0, MAX_DISPLAY_SIGNALS);

    // **关键修复5：使用全新的数组引用触发响应式**
    const newDisplaySignals = [
      ...displaySignals.map((signal) => ({ ...signal })), // 深拷贝每个信号
      ...displaySignals.map((signal) => ({ ...signal })), // 深拷贝每个信号
      ...displaySignals.map((signal) => ({ ...signal })), // 深拷贝每个信号
    ];

    // **关键修复6：赋值全新数组**
    state.displaySignals = newDisplaySignals;

    // **关键修复7：再次使用nextTick确保DOM更新**
    nextTick(() => {
      // 滚动到顶部
      signalScrollTop.value = 0;

      // 清除新信号提示
      newSignalCount.value = 0;
      state.signalCount = 0;

      // 显示更新成功提示
      uni.showToast({
        title: "已更新为最新信号",
        icon: "success",
        duration: 1500,
      });

      //   console.log("=== 显示数据强制更新完成 ===");
      //   console.log("最终displaySignals长度:", state.displaySignals.length);
      //   console.log(
      //     "前3条最终数据:",
      //     state.displaySignals.slice(0, 3).map((s) => ({
      //       id: s.id,
      //       symbol: s.symbol,
      //       symbolName: s.symbolName,
      //     }))
      //   );
    });
  });
};

// 信号轮询，获取到新数据时不立即更新显示列表
const startApiPolling = () => {
  apiPollingTimer = setInterval(async () => {
    if (!isPageActive.value) return;
    //如果是非会员模式，不轮询信号
    if (isAuditMode.value) return;
    try {
      const apiSignals = await getLatestSignals();
      //console.log("=== API 轮询获取信号 ===");
      //console.log("API返回信号数量:", apiSignals.length);

      if (apiSignals.length > 0) {
        // 处理API信号数据
        const processedApiSignals = apiSignals.map((signal, index) => {
          const timestamp =
            signal.timestamp ||
            (signal.createTime
              ? new Date(signal.createTime).getTime()
              : null) ||
            Date.now();

          return {
            ...signal,
            id: signal.id || `api-${timestamp}-${index}`,
            timestamp: timestamp,
            symbol: signal.symbol || signal.contractSymbol || "未知",
            symbolName: signal.symbolName || signal.contractName || "未知",
            action: signal.action || signal.direction || "买入",
            time:
              signal.time ||
              new Date(timestamp).toLocaleTimeString().slice(0, 5),
            strategyName: signal.strategyName || signal.strategy || "默认策略",
            price: signal.price || signal.targetPrice || "0",
            status: signal.status || "待执行",
            isNew: true,
          };
        });

        //console.log("处理后的API信号前2条:", processedApiSignals.slice(0, 2));

        // **使用ID比较找出真正的新信号**
        const currentSignalIds = new Set(state.allSignals.map((s) => s.id));
        const realNewSignals = processedApiSignals.filter((signal) => {
          const isNewId = !currentSignalIds.has(signal.id);
          const isNewTime = signal.timestamp > state.lastSignalTimestamp;
          //   console.log(
          //     `信号 ${signal.id}: 新ID=${isNewId}, 新时间=${isNewTime}`
          //   );
          return isNewId || isNewTime;
        });

        if (realNewSignals.length > 0) {
          //   console.log(
          //     `发现 ${realNewSignals.length} 条真正的新信号:`,
          //     realNewSignals.map((s) => s.id)
          //   );

          // **关键：将新信号添加到 allSignals 前面，保持最新数据在前**
          const updatedAllSignals = [...realNewSignals, ...state.allSignals];

          // 去重处理（以ID为准）
          const uniqueSignals = [];
          const seenIds = new Set();

          for (const signal of updatedAllSignals) {
            if (
              signal &&
              signal.id &&
              !seenIds.has(signal.id) &&
              uniqueSignals.length < 50
            ) {
              seenIds.add(signal.id);
              uniqueSignals.push(signal);
            }
          }

          // 按时间戳降序排序
          uniqueSignals.sort((a, b) => (b.timestamp || 0) - (a.timestamp || 0));

          // **更新 allSignals，但不更新 displaySignals**
          state.allSignals = uniqueSignals;

          //   console.log(
          //     "更新后的 allSignals 前3条ID:",
          //     state.allSignals.slice(0, 3).map((s) => s.id)
          //   );

          // 累加新信号计数
          if (newSignalCount.value === 0) {
            newSignalCount.value = realNewSignals.length;
            state.signalCount = realNewSignals.length;
          } else {
            newSignalCount.value += realNewSignals.length;
            state.signalCount += realNewSignals.length;
          }

          // 更新最后信号时间戳
          const maxNewTimestamp = Math.max(
            ...realNewSignals.map((s) => s.timestamp || 0)
          );
          if (maxNewTimestamp > state.lastSignalTimestamp) {
            state.lastSignalTimestamp = maxNewTimestamp;
          }

          // 显示新信号提示
          uni.showToast({
            title: `收到 ${realNewSignals.length} 条新信号`,
            icon: "none",
            duration: 2000,
          });

          //console.log(`当前新信号总数: ${newSignalCount.value}`);
          //console.log("=== API 轮询完成 ===");
        } else {
          //console.log("没有新信号，保持当前状态");
        }
      }
    } catch (error) {
      console.error("轮询API失败:", error);
    }
  }, 10000);
};

// 导航函数
const navigateToContract = (contract) => {
  uni.navigateTo({
    url: `/packages/pages/contract/detail?symbol=${contract.symbol}`,
  });
};

const navigateToStrategyDetail = (strategy) => {
  uni.navigateTo({
    url: `/pages/strategy/detail?id=${strategy.id}`,
  });
};

const navigateToSignalDetail = (signal) => {
  uni.navigateTo({
    url: `/packages/pages/signal/detail?id=${signal.id}`,
  });
};

const navigateToAnalysisDetail = (view) => {
  uni.navigateTo({
    url: `/packages2/pages/article/ArticleDetail?articleId=${view.id}`,
  });
};

const switchTab = (url) => {
  uni.switchTab({
    url: url,
  });
};

const navigateTo = (url) => {
  if (isNavigating) {
    return;
  }
  isNavigating = true;
  uni.navigateTo({
    url,
    complete: () => {
      // 动画结束后重置状态，通常 300ms 足够
      setTimeout(() => {
        isNavigating = false;
      }, 300);
    },
  });
};

// 信号相关API保持不变...
const getLatestSignals = async () => {
  try {
    await new Promise((resolve) => setTimeout(resolve, 100));
    const queryParams = {
      //   page: 1,
      //   size: 5,
      //   hitCount: 3,
      interval: 1,
    };
    const response = await getNewSignalList(queryParams);
    if (response.code === 0 && Array.isArray(response.data)) {
      return response.data;
    } else {
      return [];
    }
  } catch (error) {
    // //console.error("获取最新信号失败:", error);
    return [];
  }
};

const startHomeRuntimeFeatures = () => {
  nextTick(() => {
    if (state.displaySignals.length > 0 && !hasError.value) {
      isSignalScrolling.value = true;
      setTimeout(() => {
        startAutoScroll();
        if (isTradingHours()) {
          startApiPolling();
        }
      }, 1000);
    }
  });
};

const initializeHomeData = async (reason = "unknown") => {
  if (isFetchingData.value) {
    return;
  }
  if (hasInitializedHome.value) {
    return;
  }

  isFetchingData.value = true;
  try {
    console.log("[首页] 初始化加载数据，触发原因:", reason);
    await getData();
    hasInitializedHome.value = true;
    hasError.value = false;
    startHomeRuntimeFeatures();
  } catch (error) {
    hasError.value = true;
    console.error("[首页] initializeHomeData 失败:", error);
  } finally {
    isFetchingData.value = false;
  }
};

// 修复getData函数 - 添加更好的错误处理
const getData = async () => {
  try {
    //console.log("开始获取数据...");
    isLoading.value = true;
    hasError.value = false;

    // 并行获取轮播和新闻数据
    await Promise.all([fetchBanners(), fetchNewsMarquee()]);

    let apiData = null;

    // 安全地调用API
    try {
      const response = await getIndex();
      if (response.code === 0) {
        apiData = response.data;
      }
      //console.log("API响应数据:", apiData);
    } catch (apiError) {
      //console.warn("API调用失败，使用默认数据:", apiError);
      apiData = null;
    }

    // 安全地处理API响应数据
    if (apiData) {
      // 安全地解析pages数据
      if (apiData.pages?.pageData) {
        try {
          state.pages = JSON.parse(apiData.pages.pageData);
        } catch (parseError) {
          //console.warn("解析页面数据失败:", parseError);
          state.pages = [];
        }
      } else {
        state.pages = [];
      }
      //热门合约数据
      //   state.hotContracts = apiData.hotContracts;

      state.hotContracts = Array.isArray(apiData.hotContracts)
        ? apiData.hotContracts.filter((contract) => contract && contract.symbol)
        : [];

      if (state.hotContracts.length > 0) {
        const contractSymbols = state.hotContracts.map(
          (contract) => contract.symbol
        );
        subscribedContracts.value = new Set(contractSymbols);
        resubscribeAll();

        //console.log("订阅的合约:", Array.from(subscribedContracts.value));
      }

      // 热门策略数据
      state.strategies = Array.isArray(apiData.strategies)
        ? apiData.strategies
        : [];
      // 信号数据
      state.allSignals = Array.isArray(apiData.signals) ? apiData.signals : [];

      state.strategyStats = apiData.strategyStats || {};

      // 安全地处理文章数据
      //   state.marketViews = apiData.marketArticle;
      //   state.article = Array.isArray(apiData.article) ? apiData.article : [];
    } else {
      // API调用失败时使用默认数据
      state.pages = [];
      state.article = [];
      state.hotContracts = [];
      state.strategies = [];
      state.marketViews = [];
    }

    // 初始化信号数据
    initializeSignals();

    // 初始化行情观点数据，需优化，可以在页面滚动到行情模块时加载数据
    // 鸿蒙 NEXT：必须 await，确保数据在首次渲染前就绪；
    // JS-Worker → ArkTS 跨层异步通信下，响应式二次渲染不可靠
    await initializeMarketViews();

    // 计算统计数据
    calculateStatistics();

    //console.log("数据获取完成");
  } catch (error) {
    console.error("首页 getData 执行失败:", error);
    hasError.value = true;

    // 防止非关键模块报错导致宏观解读被误清空
    const cachedArticle = Array.isArray(state.article)
      ? [...state.article]
      : [];
    const cachedMarketViews = Array.isArray(state.marketViews)
      ? [...state.marketViews]
      : [];

    // 即使出错也要初始化基本数据
    initializeDefaultData();

    // 若文章/观点已加载成功，优先恢复，避免首页底部模块消失
    if (cachedArticle.length > 0) {
      state.article = cachedArticle;
    }
    if (cachedMarketViews.length > 0) {
      state.marketViews = cachedMarketViews;
    }
  } finally {
    isLoading.value = false;
  }
};

// 订阅热门合约行情数据
const subscribeToContracts = (contracts: string[]) => {
  if (!contracts || contracts.length === 0) {
    //console.warn("订阅合约列表为空");
    return;
  }

  //   if (isTradingHours()) {
  //console.log("订阅热门合约:", contracts);

  const subscription: SubscriptionRequest = {
    topic: "SUMMARY",
    contracts: contracts,
    timeframe: "1m",
    indicators: [],
  };

  subscribe(subscription);

  if (!summaryHandlerRegistered.value) {
    onMessage("SUMMARY", handleSummaryUpdate);
    summaryHandlerRegistered.value = true;
    //console.log("已注册 SUMMARY 消息处理器");
  }
  //   }
};

// 取消订阅热门合约行情数据
const unsubscribeFromContracts = (contracts: string[]) => {
  if (!contracts || contracts.length === 0) {
    //console.warn("取消订阅合约列表为空");
    return;
  }

  //   //console.log("取消订阅合约:", contracts);

  const subscription: SubscriptionRequest = {
    topic: "SUMMARY",
    contracts: contracts,
    timeframe: "1m",
    indicators: [],
  };

  unsubscribe(subscription);

  if (summaryHandlerRegistered.value) {
    offMessage("SUMMARY", handleSummaryUpdate);
    summaryHandlerRegistered.value = false;
    //console.log("已注销 SUMMARY 消息处理器");
  }
};

const handleSummaryUpdate = (message: WebSocketMessage) => {
  try {
    // //console.log("[首页] 收到SUMMARY更新:", JSON.stringify(message));

    const data = message.data || message;
    const code = data.contract;

    if (!code) {
      //console.warn("[首页] 消息中没有合约代码");
      return;
    }

    if (!state.hotContracts || state.hotContracts.length === 0) {
      //console.warn("[首页] hotContracts 为空");
      return;
    }

    const index = state.hotContracts.findIndex(
      (contract) => contract.symbol === code
    );

    if (index !== -1) {
      const contract = state.hotContracts[index];

      // 只更新有值的字段
      if (data.lastPrice !== null && data.lastPrice !== 0) {
        contract.price = data.lastPrice;
      }
      if (data.change !== null && data.change !== undefined) {
        contract.change = data.change;
      }
      if (data.changePercent !== undefined && data.changePercent !== null) {
        contract.changePercent = data.changePercent;
      }
      if (data.volume !== null && data.volume !== 0) {
        contract.volume = data.volume;
      }
      if (data.highPrice !== null && data.highPrice !== 0) {
        contract.highPrice = data.highPrice;
      }
      if (data.lowPrice !== null && data.lowPrice !== 0) {
        contract.lowPrice = data.lowPrice;
      }
      if (data.openInterest !== null && data.openInterest !== 0) {
        contract.openInterest = data.openInterest;
      }

      // 触发响应式更新
      state.hotContracts.splice(index, 1, { ...contract });
    } else {
      //console.warn(`[首页] 未找到合约 ${code}`);
    }
  } catch (error) {
    //console.error("[首页] 处理 SUMMARY 更新失败:", error);
  }
};

// 封装订阅/取消订阅逻辑
const unsubscribeAll = () => {
  if (subscribedContracts.value.size > 0) {
    unsubscribeFromContracts(Array.from(subscribedContracts.value));
    // subscribedContracts.value.clear();
  }
};

const resubscribeAll = () => {
  if (subscribedContracts.value.size > 0) {
    subscribeToContracts(Array.from(subscribedContracts.value));
    subscribedContracts.value = new Set(subscribedContracts.value);
  }
};

// 页面栈管理
const currentPageLength = ref(0);
// 修复页面生命周期
onMounted(async () => {
  //console.log("首页挂载");

  // 记录当前页面栈长度
  const pages = getCurrentPages();
  currentPageLength.value = pages.length;

  checkRiskDisclosure();

  // 已同意风险提示：直接初始化；未同意：等待 handleRiskConfirm
  if (!showRiskModal.value) {
    await initializeHomeData("mounted_accepted");
  }

  //建立websocket连接，订阅行情数据
});

onUnmounted(() => {
  //console.log("首页卸载");
  // 清理订阅
  unsubscribeAll();

  isPageActive.value = false;
  cleanupTimers();
});

onHide(() => {
  // ✅ 关键修复：页面隐藏时立即停止 API 轮询，避免在其他页面弹出提示
  console.log("【首页】页面隐藏，停止信号轮询和滚动");

  // 立即标记页面为非激活状态
  isPageActive.value = false;

  // 立即清理所有定时器（包括 API 轮询）
  cleanupTimers();

  // 停止信号滚动
  isSignalScrolling.value = false;

  // 延迟判断是否需要取消订阅（避免误判）
  setTimeout(() => {
    const newPageLength = getCurrentPages().length;

    // 判断是否真实跳转到其他页面
    if (newPageLength > currentPageLength.value) {
      console.log("【首页】真实页面跳转，取消 WebSocket 订阅");

      // 取消 WebSocket 订阅
      unsubscribeAll();

      // 清除新信号标记
      isUserTouching.value = false;
      state.displaySignals.forEach((signal) => {
        if (signal) signal.isNew = false;
      });
      state.allSignals.forEach((signal) => {
        if (signal) signal.isNew = false;
      });
    } else {
      console.log("【首页】伪隐藏（弹窗/loading等），保持订阅但停止轮询");
    }
  }, 300);
});

// ✅ 统一的 onShow 处理
onShow(() => {
  setTimeout(() => {
    const pages = getCurrentPages();
    const newPageLength = pages.length;

    if (!summaryHandlerRegistered.value && subscribedContracts.value.size > 0) {
      //console.log("检测到未订阅状态，重新订阅");
      resubscribeAll();
    }

    // 重启功能
    isPageActive.value = true;
    if (state.displaySignals.length > 0) {
      //   //console.log("重新启动信号滚动功能");
      isSignalScrolling.value = true;
      startAutoScroll();
      if (isTradingHours()) {
        startApiPolling();
      }
    }

    // 用户同意风险提示后，从后台回前台时做一次兜底初始化
    if (!showRiskModal.value && !hasInitializedHome.value) {
      initializeHomeData("onShow_accepted");
    }
  }, 300);
});

onLoad(() => {
  // #ifdef MP-WEIXIN
  console.log("首页 onLoad 检查 APP模式:", appStore.isAuditModeLoaded);
  // 如果 App.vue 的 onLaunch 没执行,在这里兜底
  if (!appStore.isAuditModeLoaded) {
    // console.log("首页兜底初始化 非会员");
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
});
</script>

<style lang="scss">
/* 1. 强制页面根节点占满全屏 */
// page {
//   height: 100%;
//   background-color: #f5f6fa;
// }

.trading-index {
  background-color: #f5f6fa;
  min-height: 100vh;

  /* 3. 关键：为 fixed 定位的 tabbar 和安全区留出底部空间 */
  /* 这里的 120rpx 是你 tabbar 的高度 */
  padding-bottom: calc(120rpx + constant(safe-area-inset-bottom));
  padding-bottom: calc(120rpx + env(safe-area-inset-bottom));
}

.search-header {
  //   padding: 20rpx 20rpx 10rpx 20rpx;
  background: white;
  margin-bottom: 20rpx;
  cursor: pointer;
  position: relative;
  z-index: 10;

  // 禁用内部输入框的原生交互，完全由外层控制
  ::v-deep input {
    pointer-events: none;
    cursor: pointer;
  }
}

// 图片轮播样式
.banner-section {
  //   margin: 0 0 20rpx 0;
  background: #fff;

  .banner-swiper {
    width: 100%;
    height: 320rpx;

    swiper-item {
      width: 100%;
      height: 100%;
    }

    .banner-image {
      width: 100%;
      height: 100%;
      display: block;
    }
  }
}

// 新闻滚动条样式
.news-marquee-section {
  background: #fff;
  padding: 10rpx 30rpx;
  margin: 20rpx;
  border-radius: 10rpx;

  .news-marquee-container {
    display: flex;
    align-items: center;
    gap: 16rpx;
    height: 60rpx;
    overflow: hidden;

    .news-icon {
      flex-shrink: 0;
      width: 40rpx;
      height: 40rpx;
      display: flex;
      align-items: center;
      justify-content: center;
      background: linear-gradient(135deg, #f5b21b 0%, #f39c12 100%);
      border-radius: 12rpx;

      .iconfont {
        font-size: 32rpx;
        color: #fff;
      }
    }

    .news-swiper {
      flex: 1;
      height: 40rpx;

      swiper-item {
        height: 40rpx;
      }

      .news-item {
        display: flex;
        align-items: center;
        justify-content: space-between;
        height: 40rpx;
        padding-right: 20rpx;

        .news-title {
          flex: 1;
          font-size: 26rpx;
          color: #333;
          line-height: 60rpx;
          overflow: hidden;
          text-overflow: ellipsis;
          white-space: nowrap;
        }

        .news-tag {
          flex-shrink: 0;
          margin-left: 16rpx;
          padding: 4rpx 12rpx;
          font-size: 20rpx;
          color: #f5b21b;
          background: #fff7e6;
          border-radius: 8rpx;
          font-weight: 600;
        }
      }
    }
  }
}

.card {
  background: white;
  margin: 20rpx;
  border-radius: 16rpx;
  padding: 30rpx;
  box-shadow: 0 4rpx 12rpx rgba(0, 0, 0, 0.05);
}

.section-title {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 30rpx;

  .title-text {
    font-size: 30rpx;
    font-weight: 600;
    color: #1a1a1a;
    position: relative;

    &::before {
      content: "";
      position: absolute;
      left: -20rpx;
      top: 50%;
      transform: translateY(-50%);
      width: 8rpx;
      height: 32rpx;
      background: linear-gradient(135deg, #cddc39, #f5b21b);
      border-radius: 4rpx;
    }
  }

  .more-btn {
    color: #999999;
    font-size: 24rpx;
    font-weight: 500;
  }
}

.core-section {
  //   margin-top: -20rpx;
  position: relative;
  z-index: 1;
}

// 热门合约上下滑动样式
// 热门合约优化样式
.market-overview {
  .market-scroll-container {
    height: 420rpx; // 增加高度以适应内容
    overflow: hidden;
  }

  .market-scroll {
    height: 100%;
  }

  .market-list-vertical {
    padding-bottom: 20rpx;
  }

  .market-item-vertical {
    background: linear-gradient(135deg, #f8f9ff, #e8f4ff);
    border-radius: 16rpx;
    padding: 14rpx 20rpx 10rpx 20rpx; // 调整padding，给排名徽章留空间
    margin-bottom: 16rpx;
    border: 1rpx solid #e1e8ed;
    position: relative;
    cursor: pointer;
    transition: all 0.3s ease;
    box-shadow: 0 2rpx 8rpx rgba(102, 126, 234, 0.08);

    &:active {
      transform: scale(0.98);
      background: linear-gradient(135deg, #e8f4ff, #d4e8ff);
      box-shadow: 0 4rpx 16rpx rgba(102, 126, 234, 0.15);
    }

    &:last-child {
      margin-bottom: 0;
    }

    // 排名徽章优化
    .ranking-badge {
      position: absolute;
      top: -6rpx;
      left: -6rpx;
      width: 36rpx;
      height: 36rpx;
      background: linear-gradient(135deg, #cddc39, #f5b21b);
      border-radius: 50%;
      color: white;
      font-size: 18rpx;
      font-weight: 700;
      display: flex;
      align-items: center;
      justify-content: center;
      box-shadow: 0 4rpx 12rpx rgba(102, 126, 234, 0.4);
      z-index: 2;
    }

    // 主要内容区域
    .market-main {
      display: flex;
      justify-content: space-between;
      align-items: flex-start;
      margin-bottom: 16rpx;

      .market-left {
        flex: 1.2;
        min-width: 0;

        .symbol {
          font-size: 30rpx;
          font-weight: 700;
          color: #1a1a1a;
          display: block;
          margin-bottom: 8rpx;
          line-height: 1.2;
        }
        .symbo_code {
          font-size: 22rpx;
          font-weight: 500;
          color: #666666;
          margin: 0 20rpx;
        }

        .tags {
          display: flex;
          flex-wrap: wrap;
          gap: 6rpx;

          .tag {
            background: rgba(102, 126, 234, 0.12);
            color: #f5b21b;
            font-size: 18rpx;
            font-weight: 500;
            padding: 4rpx 8rpx;
            border-radius: 10rpx;
            white-space: nowrap;
            border: 1rpx solid rgba(102, 126, 234, 0.2);
          }
        }
      }

      .market-center {
        flex: 1;
        text-align: center;
        display: flex;
        flex-direction: column;
        align-items: center;

        .price {
          font-size: 36rpx;
          font-weight: 700;
          margin-bottom: 4rpx;
          line-height: 1.2;

          &.up {
            color: #ff4757;
          }

          &.down {
            color: #2ed573;
          }
        }

        .amplitude {
          font-size: 20rpx;
          color: #999;
          font-weight: 500;
        }
      }

      .market-right {
        flex: 1;
        text-align: right;
        display: flex;
        flex-direction: column;
        align-items: flex-end;

        .icon-up {
          font-size: 35rpx;
          font-weight: 600;
          color: #ff4658;
        }
        .icon-down {
          font-size: 35rpx;
          font-weight: 600;
          color: #2fd573;
        }

        .change {
          font-size: 30rpx;
          font-weight: 600;
          margin-bottom: 4rpx;
          line-height: 1.2;

          &.up {
            color: #ff4757;

            &::before {
              //   content: "↗";
              margin-right: 4rpx;
            }
          }

          &.down {
            color: #2ed573;

            &::before {
              //   content: "↘";
              margin-right: 6rpx;
            }
          }
        }

        .volume {
          font-size: 20rpx;
          color: #999;
          font-weight: 500;
        }
      }
    }

    // 热度条优化
    .hot-score-bar {
      position: relative;
      height: 8rpx;
      background: rgba(240, 240, 240, 0.8);
      border-radius: 6rpx;
      overflow: hidden;
      margin-top: 4rpx;

      .score-fill {
        height: 100%;
        background: linear-gradient(90deg, #cddc39, #f5b21b 100%);
        border-radius: 6rpx;
        transition: all 0.6s ease;
        box-shadow: 0 2rpx 4rpx rgba(102, 126, 234, 0.3);
      }

      .score-text {
        position: absolute;
        right: 8rpx;
        top: -26rpx;
        font-size: 18rpx;
        color: #f5b21b;
        font-weight: 600;
        background: rgba(255, 255, 255, 0.9);
        padding: 2rpx 6rpx;
        border-radius: 6rpx;
        backdrop-filter: blur(4rpx);
      }
    }

    // 根据排名添加特殊样式
    &:nth-child(1) .ranking-badge {
      background: linear-gradient(135deg, #ffd700, #ffb347);
      box-shadow: 0 4rpx 12rpx rgba(255, 215, 0, 0.5);
    }

    &:nth-child(2) .ranking-badge {
      background: linear-gradient(135deg, #c0c0c0, #a8a8a8);
      box-shadow: 0 4rpx 12rpx rgba(192, 192, 192, 0.5);
    }

    &:nth-child(3) .ranking-badge {
      background: linear-gradient(135deg, #cd7f32, #b8860b);
      box-shadow: 0 4rpx 12rpx rgba(205, 127, 50, 0.5);
    }
  }
}

// 快速导航样式
.quick-nav {
  .nav-grid {
    display: grid;
    grid-template-columns: repeat(4, 1fr);
    gap: 50rpx 30rpx;

    .nav-item {
      display: flex;
      flex-direction: column;
      align-items: center;
      position: relative;
      cursor: pointer;
      transition: all 0.3s ease;

      &:active {
        transform: scale(0.95);
      }

      .nav-icon {
        width: 60rpx;
        height: 60rpx;
        border-radius: 50rpx;
        margin-bottom: 16rpx;
        display: flex;
        align-items: center;
        justify-content: center;
        position: relative;
        // box-shadow: 0 4rpx 12rpx rgba(0, 0, 0, 0.1);
        box-shadow: 2px 0.35rem 0.375rem 2px rgba(0, 0, 0, 0.1);
        transition: all 0.3s ease;

        &:active {
          transform: scale(0.9);
        }

        .icon-text {
          font-size: 36rpx;
          line-height: 1;
        }
      }

      text {
        font-size: 24rpx;
        color: #666;
        font-weight: 500;
        text-align: center;
      }
    }
  }
}

.badge {
  position: absolute;
  top: -7rpx;
  right: 14rpx;
  background: linear-gradient(135deg, #ff4757, #ff3742);
  color: white;
  font-size: 20rpx;
  font-weight: 600;
  padding: 4rpx 8rpx;
  border-radius: 20rpx;
  min-width: 32rpx;
  text-align: center;
  box-shadow: 0 2rpx 8rpx rgba(255, 71, 87, 0.4);
  animation: pulse 2s infinite;
}
// @media screen and (min-width: 450px) {
.quick-nav {
  .nav-grid {
    .nav-item {
      .nav-icon {
        .iconfont {
          font-size: 64rpx;
          //   color: #03a9f4;
          color: #f5b21b;
        }
      }
    }
  }
}
// }

@keyframes pulse {
  0% {
    transform: scale(1);
    box-shadow: 0 2rpx 8rpx rgba(255, 71, 87, 0.4);
  }
  50% {
    transform: scale(1.05);
    box-shadow: 0 4rpx 16rpx rgba(255, 71, 87, 0.6);
  }
  100% {
    transform: scale(1);
    box-shadow: 0 2rpx 8rpx rgba(255, 71, 87, 0.4);
  }
}

// 交易信号优化样式
.signals-alert {
  position: relative;

  .section-title {
    .signal-controls {
      display: flex;
      align-items: center;
      gap: 16rpx;

      .signal-status {
        font-size: 24rpx;
        padding: 4rpx 12rpx;
        border-radius: 12rpx;
        background: #f0f0f0;
        color: #666;

        &.active {
          background: #e8f5e8;
          color: #52c41a;
        }
      }
    }
  }

  .signals-scroll-container {
    height: 400rpx;
    overflow: hidden;
    position: relative;
  }

  .signals-scroll {
    height: 100%;
  }

  .signals-list {
    .signal-item-compact {
      background: #f8f9ff;
      padding: 16rpx 20rpx;
      border-radius: 8rpx;
      margin-bottom: 12rpx;
      border-left: 4rpx solid #f5b21b;
      cursor: pointer;
      transition: all 0.3s ease;
      position: relative;

      &.new-signal {
        background: linear-gradient(135deg, #fff7e6, #fffbe6);
        border-left-color: #faad14;
        box-shadow: 0 4rpx 12rpx rgba(250, 173, 20, 0.2);
        animation: newSignalPulse 2s ease-in-out;

        &::before {
          content: "NEW";
          position: absolute;
          top: 8rpx;
          right: 8rpx;
          background: #faad14;
          color: white;
          font-size: 18rpx;
          padding: 2rpx 8rpx;
          border-radius: 8rpx;
          font-weight: 600;
        }
      }

      &:active {
        background: #e8f4ff;
        transform: translateX(4rpx);
      }

      &:last-child {
        margin-bottom: 0;
      }

      .signal-main {
        display: flex;
        justify-content: space-between;
        align-items: center;

        .signal-left {
          flex: 1.3;

          .signal-symbol {
            font-weight: 600;
            color: #1a1a1a;
            font-size: 28rpx;
            display: block;
            margin-bottom: 4rpx;
          }
          .signal-symbol-code {
            font-size: 22rpx;
            font-weight: 500;
            color: #666666;
            margin: 0 5px;
          }
          .strategy-name {
            color: #666;
            font-size: 22rpx;
          }
        }

        .signal-center {
          flex: 1;
          text-align: center;

          .signal-type {
            padding: 4rpx 12rpx;
            border-radius: 12rpx;
            font-size: 22rpx;
            font-weight: 500;
            display: block;
            margin-bottom: 4rpx;

            &.buy {
              background: #ff4757;
              color: white;
            }

            &.sell {
              background: #2ed573;
              color: white;
            }
          }

          .signal-price {
            font-weight: 600;
            color: #1a1a1a;
            font-size: 24rpx;
          }
        }

        .signal-right {
          flex: 1;
          text-align: right;

          .signal-time {
            color: #999;
            font-size: 22rpx;
            display: block;
            margin-bottom: 4rpx;
          }

          .signal-status {
            font-size: 20rpx;
            padding: 2rpx 8rpx;
            border-radius: 8rpx;

            &.active {
              background: #ffeaa7;
              color: #d63031;
            }

            &.finished {
              background: #d1f2eb;
              color: #00b894;
            }

            &.paused {
              background: #e3f2fd;
              color: #0984e3;
            }
          }
        }
      }
    }
  }

  // 新信号提示
  .new-signal-tip {
    position: absolute;
    bottom: 20rpx;
    right: 20rpx;
    background: linear-gradient(135deg, #faad14, #fa8c16);
    color: white;
    padding: 12rpx 20rpx;
    border-radius: 24rpx;
    font-size: 24rpx;
    font-weight: 600;
    display: flex;
    align-items: center;
    gap: 8rpx;
    box-shadow: 0 4rpx 16rpx rgba(250, 173, 20, 0.4);
    cursor: pointer;
    animation: bounce 2s infinite;
    z-index: 10;

    .tip-arrow {
      font-size: 20rpx;
      animation: arrowUp 1s ease-in-out infinite;
    }

    &:active {
      transform: scale(0.95);
    }
  }
}

// 策略表现样式
.strategy-performance {
  .performance-grid {
    display: grid;
    grid-template-columns: repeat(3, 1fr);
    gap: 30rpx;
    margin-bottom: 30rpx; // 减少间距

    .performance-item {
      text-align: center;
      padding: 20rpx;
      border-radius: 12rpx;
      background: linear-gradient(135deg, #f8f9ff, #e8f4ff);
      transition: all 0.3s ease;

      &:active {
        transform: scale(0.95);
        box-shadow: 0 8rpx 24rpx rgba(102, 126, 234, 0.2);
      }

      .perf-label {
        display: block;
        font-size: 24rpx;
        color: #666;
        margin-bottom: 12rpx;
        font-weight: 500;
      }

      .perf-value {
        display: block;
        font-size: 36rpx;
        font-weight: 700;
        color: #1a1a1a;

        &.profit {
          color: #ff4757;
        }

        &.loss {
          color: #2ed573;
        }
      }
    }
  }

  // 策略详情样式 - 紧凑版
  .strategy-details {
    .details-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      margin-bottom: 20rpx;

      .details-title {
        font-size: 28rpx;
        font-weight: 600;
        color: #1a1a1a;
      }

      .sort-btn {
        font-size: 22rpx;
        color: #999999;
        padding: 6rpx 12rpx;
        background: rgba(102, 126, 234, 0.1);
        border-radius: 12rpx;
        transition: all 0.3s ease;

        &:active {
          background: rgba(102, 126, 234, 0.2);
          transform: scale(0.95);
        }
      }
    }

    // 策略滑动容器 - 仿照热门合约
    .strategy-scroll-container {
      height: 430rpx; // 固定高度，与热门合约一致
      overflow: hidden;
    }

    .strategy-scroll {
      height: 100%;
    }

    .strategy-list-vertical {
      padding-bottom: 20rpx;
    }

    .strategy-item-compact {
      background: linear-gradient(135deg, #f8f9ff, #e8f4ff);
      border-radius: 12rpx;
      padding: 16rpx 20rpx;
      margin-bottom: 12rpx;
      border: 1rpx solid rgba(102, 126, 234, 0.1);
      transition: all 0.3s ease;
      cursor: pointer;
      position: relative;

      &:active {
        transform: scale(0.98);
        background: linear-gradient(135deg, #e8f4ff, #d4e8ff);
        box-shadow: 0 4rpx 16rpx rgba(102, 126, 234, 0.15);
      }

      &:last-child {
        margin-bottom: 0;
      }

      // 状态指示点
      .status-dot {
        position: absolute;
        top: 12rpx;
        left: 12rpx;
        width: 8rpx;
        height: 8rpx;
        border-radius: 50%;

        &.active {
          background: #52c41a;
          box-shadow: 0 0 6rpx rgba(82, 196, 26, 0.6);
          animation: pulse-mini 2s infinite;
        }

        &.paused {
          background: #faad14;
        }

        &.stopped {
          background: #ff4d4f;
        }
      }

      // 主要内容区域 - 紧凑布局
      .strategy-main {
        display: flex;
        justify-content: space-between;
        align-items: center;
        margin-left: 20rpx; // 给状态点留空间
        // margin-bottom: 12rpx;

        .strategy-left {
          flex: 1.2;
          min-width: 0;

          .strategy-name {
            font-size: 26rpx;
            font-weight: 600;
            color: #1a1a1a;
            display: block;
            margin-bottom: 4rpx;
            overflow: hidden;
            text-overflow: ellipsis;
            white-space: nowrap;
          }
        }

        .strategy-center {
          flex: 1;
          text-align: center;
          display: flex;
          flex-direction: column;
          align-items: center;

          .profit-value {
            font-size: 28rpx;
            font-weight: 700;
            margin-bottom: 2rpx;

            &.profit {
              color: #ff4757;
            }

            &.loss {
              color: #2ed573;
            }
          }

          .success-rate {
            font-size: 18rpx;
            color: #666;
          }
        }

        .strategy-right {
          flex: 1;
          text-align: right;
          display: flex;
          flex-direction: column;
          align-items: flex-end;

          .profit-percent-box {
            display: flex;
            justify-content: center;
            align-items: center;
            margin-bottom: 4rpx;
          }

          .profit-percent {
            font-size: 24rpx;
            font-weight: 600;
            margin-bottom: 2rpx;

            &.profit {
              color: #ff4757;

              &::before {
                margin-right: 2rpx;
                font-size: 20rpx;
              }
            }

            &.loss {
              color: #2ed573;

              &::before {
                margin-right: 2rpx;
                font-size: 20rpx;
              }
            }
          }

          .signal-count {
            font-size: 18rpx;
            color: #666;
          }
        }
      }

      .strategy-desc {
        font-size: 20rpx;
        color: #999;
        overflow: hidden;
        text-overflow: ellipsis;
        white-space: nowrap;
      }

      // 简化的表现条
      .mini-performance-bar {
        position: relative;
        height: 4rpx;
        background: rgba(240, 240, 240, 0.8);
        border-radius: 2rpx;
        overflow: hidden;
        margin-left: 20rpx; // 与内容对齐

        .mini-bar-fill {
          height: 100%;
          border-radius: 2rpx;
          transition: width 0.6s ease;

          &.profit-bar {
            background: linear-gradient(90deg, #ff4757, #ff6b7d);
          }

          &.loss-bar {
            background: linear-gradient(90deg, #2ed573, #55efc4);
          }
        }
      }
    }
  }
}

// 迷你脉动动画
@keyframes pulse-mini {
  0% {
    box-shadow: 0 0 6rpx rgba(82, 196, 26, 0.6);
  }
  50% {
    box-shadow: 0 0 10rpx rgba(82, 196, 26, 0.9);
  }
  100% {
    box-shadow: 0 0 6rpx rgba(82, 196, 26, 0.6);
  }
}

// 动画效果
@keyframes newSignalPulse {
  0% {
    box-shadow: 0 4rpx 12rpx rgba(250, 173, 20, 0.2);
  }
  50% {
    box-shadow: 0 8rpx 24rpx rgba(250, 173, 20, 0.4);
  }
  100% {
    box-shadow: 0 4rpx 12rpx rgba(250, 173, 20, 0.2);
  }
}

@keyframes bounce {
  0%,
  20%,
  50%,
  80%,
  100% {
    transform: translateY(0);
  }
  40% {
    transform: translateY(-10rpx);
  }
  60% {
    transform: translateY(-5rpx);
  }
}

@keyframes arrowUp {
  0%,
  100% {
    transform: translateY(0);
  }
  50% {
    transform: translateY(-4rpx);
  }
}

// 响应式优化
@media (max-width: 750px) {
  .market-item-vertical {
    .market-main {
      .market-left {
        .symbol {
          font-size: 28rpx;
        }

        .tags .tag {
          font-size: 16rpx;
          padding: 2rpx 6rpx;
        }
      }

      .market-center .price {
        font-size: 32rpx;
      }

      .market-right .change {
        font-size: 24rpx;
      }
    }
  }

  .strategy-performance {
    .strategy-details {
      .strategy-scroll-container {
        height: 430rpx; // 小屏幕稍微减少高度
      }

      .strategy-list-vertical {
        .strategy-item-compact {
          padding: 14rpx 16rpx;

          .strategy-main {
            margin-left: 16rpx;

            .strategy-left {
              .strategy-name {
                font-size: 24rpx;
              }

              .strategy-desc {
                font-size: 18rpx;
              }
            }

            .strategy-center {
              .profit-value {
                font-size: 26rpx;
              }

              .success-rate {
                font-size: 16rpx;
              }
            }

            .strategy-right {
              .profit-percent {
                font-size: 22rpx;
              }

              .signal-count {
                font-size: 16rpx;
              }
            }
          }

          .mini-performance-bar {
            margin-left: 16rpx;
          }
        }
      }
    }
  }
}

// 内容区域样式
.content-section {
  margin-top: 20rpx;
}

// 行情观点样式
.market-views {
  .views-list {
    .view-item {
      display: flex;
      flex-direction: column;
      margin-bottom: 24rpx;
      padding: 20rpx;
      border-radius: 12rpx;
      cursor: pointer;
      transition: all 0.3s ease;
      border: 1rpx solid rgba(0, 0, 0, 0.05);
      background: linear-gradient(135deg, #f8f9ff, #e8f4ff);

      &:active {
        background: linear-gradient(135deg, #e8f4ff, #d4e8ff);
        transform: scale(0.98);
        box-shadow: 0 8rpx 24rpx rgba(102, 126, 234, 0.1);
      }

      &:last-child {
        margin-bottom: 0;
      }

      .view-main {
        display: flex;
        align-items: flex-start;
        width: 100%;
      }

      .view-thumb {
        width: 120rpx;
        height: 120rpx;
        border-radius: 12rpx;
        margin-right: 20rpx;
        flex-shrink: 0;
        background: linear-gradient(135deg, #f5f6fa, #e8f4ff);
        box-shadow: 0 4rpx 16rpx rgba(0, 0, 0, 0.1);
        object-fit: cover;

        // 图片加载失败时的样式
        &::after {
          content: "图片";
          display: flex;
          align-items: center;
          justify-content: center;
          width: 100%;
          height: 100%;
          font-size: 24rpx;
          color: #999;
          background: linear-gradient(135deg, #f0f0f0, #e0e0e0);
          border-radius: 12rpx;
        }
      }
      .view-meta {
        display: flex;
        justify-content: space-between;
        align-items: center;
        margin-top: auto;

        .view-author {
          font-size: 22rpx;
          color: #999;
          display: flex;
          align-items: center;
          gap: 6rpx;

          &::before {
            content: "👤";
            font-size: 18rpx;
          }
        }

        .view-time {
          font-size: 22rpx;
          color: #999;
          display: flex;
          align-items: center;
          gap: 6rpx;

          &::before {
            content: "🕐";
            font-size: 18rpx;
          }
        }

        .view-stats {
          display: flex;
          gap: 16rpx;
          margin-left: auto;

          .view-count,
          .like-count {
            font-size: 20rpx;
            color: #999;
            display: flex;
            align-items: center;
            gap: 4rpx;
          }

          .view-count::before {
            content: "👁";
            font-size: 16rpx;
          }

          .like-count::before {
            content: "👍";
            font-size: 16rpx;
          }
        }

        .posts-list-payload-box {
          display: flex;
          flex-wrap: wrap;
          align-items: center;
          font-size: 26rpx;
          color: #6b6b6b;
          padding-top: 10rpx;
          gap: 30rpx;
          font-family: -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto,
            sans-serif;
        }

        .posts-list-payload-item {
          display: flex;
          align-items: center;
          gap: 8rpx;
        }

        .posts-list-payload-item .icon-eye {
          font-size: 16rpx;
        }
        .payload-text {
          color: #6c757d;
          font-size: 22rpx;
        }

        .payload-value {
          color: #6c757d;
          font-size: 22rpx;
        }
      }

      .view-content {
        flex: 1;
        display: flex;
        flex-direction: column;
        justify-content: space-between;
        min-height: 120rpx;

        .view-title {
          font-size: 28rpx;
          font-weight: 600;
          color: #1a1a1a;
          line-height: 1.4;
          display: -webkit-box;
          -webkit-box-orient: vertical;
          -webkit-line-clamp: 2;
          overflow: hidden;
          margin-bottom: 12rpx;
          text-overflow: ellipsis;
        }

        .view-summary {
          font-size: 24rpx;
          color: #666;
          //   line-height: 1.5;
          display: -webkit-box;
          -webkit-box-orient: vertical;
          -webkit-line-clamp: 2;
          overflow: hidden;
          margin-bottom: 16rpx;
          text-overflow: ellipsis;
          flex: 1;
        }
      }
    }
  }
}

// 新闻资讯样式
.news-section {
  .news-list {
    // 这里会继承 news-card 组件的样式
    display: flex;
    flex-direction: column;
    gap: 16rpx;
  }
}

// 如果您想要无图片版本的行情观点，可以添加这个样式
.market-views .views-list .view-item.no-image {
  border-left: 6rpx solid #f5b21b;

  .view-content {
    padding-left: 0;
  }
}

// 响应式优化 - 行情观点部分
@media (max-width: 750px) {
  .market-views {
    .views-list {
      .view-item {
        padding: 16rpx;

        .view-thumb {
          width: 120rpx;
          height: 120rpx;
          margin-right: 16rpx;
        }

        .view-content {
          .view-title {
            font-size: 26rpx;
            -webkit-line-clamp: 2;
          }

          .view-summary {
            font-size: 22rpx;
            // -webkit-line-clamp: 1;
          }

          .view-meta {
            flex-wrap: wrap;
            gap: 8rpx;

            .view-author,
            .view-time {
              font-size: 20rpx;
            }

            .view-stats {
              gap: 12rpx;

              .view-count,
              .like-count {
                font-size: 18rpx;
              }
            }
          }
        }
      }
    }
  }
}

// 加载状态样式（可选）
.market-views {
  .loading {
    display: flex;
    justify-content: center;
    align-items: center;
    height: 200rpx;
    font-size: 28rpx;
    color: #999;
  }

  .empty {
    display: flex;
    flex-direction: column;
    justify-content: center;
    align-items: center;
    height: 200rpx;
    color: #999;

    .empty-icon {
      font-size: 48rpx;
      margin-bottom: 16rpx;
    }

    .empty-text {
      font-size: 28rpx;
    }
  }
}

/* ==================== PC端适配样式 ==================== */
// #ifdef H5

@media screen and (min-width: 768px) {
  .trading-index {
    &.device-tablet,
    &.device-desktop {
      background-color: transparent;

      .card {
        margin: 16px;
        border-radius: 12px;
        padding: 24px;
      }

      .search-header {
        // padding: 16px 16px 10px 16px;
        margin-bottom: 16px;
      }

      // 热门合约区域优化
      .market-overview {
        .market-scroll-container {
          max-height: 500px;
        }
      }

      // 快速导航网格调整
    }
  }
  //   .badge {
  //     position: absolute;
  //     top: -7rpx;
  //     right: 30rpx;
  //   }
}

@media screen and (min-width: 960px) {
  .trading-index {
    &.device-desktop {
      // 桌面端特殊优化
      .core-section {
        display: grid;
        // grid-template-columns: 1fr 1fr;
        gap: 20px;

        .market-overview,
        .quick-nav {
          margin: 0;
        }
      }

      // 信号列表优化
      .signals-alert {
        .market-scroll {
          max-height: 400px;
        }
      }

      // 策略列表采用网格布局
      .strategy-section {
        .strategy-list {
          display: grid;
          grid-template-columns: repeat(2, 1fr);
          gap: 16px;
        }
      }
    }
  }

  .badge {
    position: absolute;
    top: -7rpx;
    right: 70rpx;
  }
}

@media screen and (min-width: 1300px) {
  .badge {
    position: absolute;
    top: -7rpx;
    right: 120rpx;
  }
}
@media screen and (min-width: 1900px) {
  .badge {
    position: absolute;
    top: -7rpx;
    right: 170rpx;
  }
}
// #endif
</style>
