<template>
  <pc-layout>
    <view class="membership-page" :class="containerClass">
      <!-- 顶部导航 -->
      <view class="nav-bar" v-if="isH5">
        <text class="iconfont icon-jiantou back-btn" @click="goBack"></text>
        <text class="nav-title">选择订阅方案</text>
        <view style="width: 48rpx"></view>
      </view>

      <!-- 头部介绍 -->
      <view class="page-header">
        <text class="header-title">升级为会员</text>
        <text class="header-desc">解锁专业工具，尊享更多权益</text>
        <!-- <text class="header-desc"> 立即订阅，享受专业支持 </text> -->

        <!-- 限时优惠提示：仅 isDiscount 为 true 时展示 -->
        <view class="promotion-container" v-if="isDiscount">
          <view class="promotion-banner">
            <text class="iconfont icon-huiyuanshengji1"></text>
            <text class="promotion-text">限时平权计划，新老用户皆可享受</text>
          </view>
          <view class="promotion-desc">
            <text class="promotion-tips">标准会员、专业会员按各自套餐价格计算</text>
            <text class="promotion-tips">切换会员类型后，价格会随之变化</text>
          </view>
        </view>
      </view>

      <!-- 订阅周期选择 -->
      <view class="period-selector">
        <block v-for="(period, index) in periods" :key="index">
          <view
            class="period-item"
            :class="{ active: selectedPeriod === period.value }"
            @click="selectPeriod(period.value)"
          >
            <text class="period-name">{{ period.label }}</text>
            <view class="period-badge" v-if="period.discount">
              <text>{{ period.discount }}</text>
            </view>
          </view>
        </block>
      </view>

      <!-- 会员套餐 Tab 切换（移动端）-->
      <view class="tiers-tabs" :class="containerClass">
        <view class="tabs-header">
          <block v-for="tier in filteredTiers" :key="tier.id">
            <view
              class="tab-item"
              :class="{
                active: selectedTier && selectedTier.id === tier.id,
                recommended: isRecommendedTier(tier),
              }"
              @click="selectTier(tier)"
              v-if="tier.id !== 0"
            >
              <text class="tab-name">{{ tier.name }}</text>
              <view class="tab-badge" v-if="isRecommendedTier(tier)">
                <text>推荐</text>
              </view>
            </view>
          </block>
        </view>

        <!-- 套餐内容卡片 -->
        <view class="tiers-content">
          <block v-for="tier in filteredTiers" :key="'content-' + tier.id">
            <view
              class="tier-card"
              v-if="
                tier.id !== 0 && selectedTier && selectedTier.id === tier.id
              "
              :class="{
                recommended: isRecommendedTier(tier),
                current: isCurrentTier(tier),
              }"
            >
              <!-- 价格信息 -->
              <view class="tier-price-section">
                <!-- 原价 -->
                <view class="original-price" v-if="isDiscount">
                  <text class="price-amount"
                    >¥{{ getPriceByPeriod(tier) }}</text
                  >
                </view>

                <!-- 优惠后价格 -->
                <view class="current-price">
                  <text class="price-symbol">¥</text>
                  <text class="price-amount">{{
                    getActiveDiscountedPrice(isActive, tier)
                  }}</text>
                  <text class="price-period">/{{ getPeriodText() }}</text>
                </view>

                <!-- 优惠标签 -->
                <!-- <view class="discount-badge" v-if="isDiscount">
                  <text>{{
                    tier.id === 2
                      ? getDiscountText(isActive, "骨折")
                      : getDiscountText()
                  }}</text>
                </view> -->

                <!-- 节省金额 -->
                <view class="save-amount" v-if="isDiscount">
                  <text>立省 ¥{{ getSavingAmount(tier) }}</text>
                </view>
              </view>

              <!-- 核心权益 -->
              <view class="tier-features">
                <view class="feature-item">
                  <text class="iconfont icon-icon-check"></text>
                  <text class="feature-text">专属客服支持</text>
                </view>
                <view class="feature-item">
                  <text class="iconfont icon-icon-check"></text>
                  <text class="feature-text">解锁报告阅读权限</text>
                </view>
                <view class="feature-item">
                  <!-- <text class="iconfont icon-huiyuanshengji1"></text> -->
                  <text class="iconfont icon-icon-check"></text>
                  <text class="feature-text"
                    >{{
                      tier.limits.strategiesBuildCount === -1
                        ? "无限策略创建"
                        : tier.limits.strategiesBuildCount + "个策略创建"
                    }}（创建属于自己的交易策略）</text
                  >
                </view>
                <view class="feature-item">
                  <!-- <text class="iconfont icon-huiyuanshengji1"></text> -->
                  <text class="iconfont icon-icon-check"></text>
                  <text class="feature-text"
                    >{{
                      tier.limits.strategiesCount === -1
                        ? "无限策略订阅"
                        : tier.limits.strategiesCount + "个策略订阅"
                    }}（订阅系统策略，推送信号提醒）</text
                  >
                </view>
                <view class="feature-item">
                  <!-- <text class="iconfont icon-ic_jieqingshouxufeibeifen"></text> -->
                  <text class="iconfont icon-icon-check"></text>
                  <text class="feature-text"
                    >{{
                      tier.limits.signalsPerDay === -1
                        ? "无限信号推送"
                        : tier.limits.signalsPerDay + "条信号/日推送"
                    }}（包括自定义策略和订阅策略）</text
                  >
                </view>

                <view class="feature-item" v-if="tier.id == 2">
                  <text class="iconfont icon-icon-check"></text>
                  <text class="feature-text"
                    >策略定制咨询（协助您创建自己的交易策略）</text
                  >
                </view>
              </view>
            </view>
          </block>
        </view>
      </view>

      <!-- 订阅按钮 -->
      <view class="subscribe-action">
        <button
          class="subscribe-btn"
          :disabled="!selectedTier || selectedTier.id === 0"
          @click="handleSubscribe(selectedTier)"
        >
          <block v-if="!selectedTier || selectedTier.id === 0">
            <text>请选择套餐</text>
          </block>
          <block v-else-if="isCurrentTier(selectedTier)">
            <text>续费 {{ selectedTier.name }}</text>
          </block>
          <block v-else-if="isUpgradeTier(selectedTier)">
            <text>升级到 {{ selectedTier.name }}</text>
          </block>
          <block v-else>
            <text>订阅 {{ selectedTier.name }}</text>
          </block>
        </button>

        <!-- 优惠提示 -->
        <!-- <view
          class="subscribe-notice"
          v-if="selectedTier && selectedTier.id > 0 && isDiscount"
        >
          <text class="discount-tip">
            <text
              class="iconfont icon-ic_jieqingshouxufeibeifen discont-icon"
            ></text>
            <text>立省 ¥{{ getSavingAmount(selectedTier) }}</text>
          </text>
        </view> -->

        <view class="subscribe-notice">
          <text>订阅即表示同意</text>
          <text class="link" @click="goToPage('terms')">服务条款</text>
          <text>和</text>
          <text class="link" @click="goToPage('privacy')">隐私政策</text>
        </view>
      </view>

      <!-- 功能对比 - 垂直分布显示 -->
      <view class="comparison-section">
        <view class="section-header" @click="toggleFeatures">
          <text class="section-title">查看详细功能对比</text>
          <text
            class="iconfont icon-jiantou"
            :class="{ expanded: showFeatures }"
          ></text>
        </view>

        <view class="comparison-content" v-if="showFeatures">
          <!-- 使用限制表格 -->
          <view class="feature-category">
            <view class="category-header">
              <text class="category-title">{{ usageLimits.name }}</text>
            </view>

            <view class="comparison-table">
              <!-- 表头 -->
              <view class="table-header">
                <view class="header-cell feature-header">
                  <text>功能</text>
                </view>
                <block v-for="tier in filteredTiers" :key="'h-' + tier.id">
                  <view class="header-cell tier-header">
                    <text class="tier-badge">{{ tier.name }}</text>
                  </view>
                </block>
              </view>

              <!-- 限制内容 -->
              <view class="table-section">
                <block
                  v-for="(feature, fIndex) in usageLimits.items"
                  :key="'limit-' + fIndex"
                >
                  <view class="table-row">
                    <view class="table-cell feature-cell">
                      <text class="feature-name">{{ feature.name }}</text>
                    </view>
                    <block v-for="tier in filteredTiers" :key="'l-' + tier.id">
                      <view class="table-cell value-cell">
                        <text class="value-text">{{
                          feature.getValue(tier)
                        }}</text>
                      </view>
                    </block>
                  </view>
                </block>
              </view>
            </view>
          </view>

          <!-- 功能服务模块 -->
          <block
            v-for="(tab, tabIndex) in featureTabs"
            :key="'tab-' + tabIndex"
          >
            <view class="feature-category">
              <view class="category-header">
                <text class="category-title">{{ tab.name }}</text>
              </view>

              <view class="comparison-table">
                <!-- 表头 -->
                <view class="table-header">
                  <view class="header-cell feature-header">
                    <text>功能</text>
                  </view>
                  <block v-for="tier in filteredTiers" :key="'th-' + tier.id">
                    <view class="header-cell tier-header">
                      <text class="tier-badge">{{ tier.name }}</text>
                    </view>
                  </block>
                </view>

                <!-- 功能内容 -->
                <view class="table-section">
                  <block
                    v-for="(feature, fIndex) in tab.items"
                    :key="'f-' + tabIndex + '-' + fIndex"
                  >
                    <view class="table-row">
                      <view class="table-cell feature-cell">
                        <text class="feature-name">{{ feature.name }}</text>
                      </view>
                      <block
                        v-for="tier in filteredTiers"
                        :key="'fc-' + tier.id"
                      >
                        <view class="table-cell value-cell">
                          <text
                            class="iconfont"
                            :class="
                              isFeatureEnabled(feature, tier)
                                ? 'icon-icon-check check-icon'
                                : 'icon-chahao cross-icon'
                            "
                          ></text>
                        </view>
                      </block>
                    </view>
                  </block>
                </view>
              </view>
            </view>
          </block>
        </view>
      </view>

      <!-- 常见问题 -->
      <view class="faq-section">
        <text class="section-title">常见问题</text>
        <block v-for="(faq, index) in faqs" :key="'faq-' + index">
          <view class="faq-item" @click="toggleFaq(index)">
            <view class="faq-question">
              <text class="question-text">{{ faq.question }}</text>
              <text
                class="iconfont icon-jiantou"
                :class="{ expanded: faq.expanded }"
              ></text>
            </view>
            <view class="faq-answer" v-if="faq.expanded">
              <text class="answer-text">{{ faq.answer }}</text>
            </view>
          </view>
        </block>
      </view>
    </view>
  </pc-layout>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, watch } from "vue";
import { MEMBERSHIP_TIERS, type MembershipTier } from "@/types/membership";
import {
  unifiedorder,
  appleIAPVerify,
  CASHIER_ORDER_PARAMS_KEY,
  navigateToPaySuccess,
} from "@/api/pay";
import { getVariableConfig } from "@/api/app";
import { onShow } from "@dcloudio/uni-app";
import { useLayout } from "@/composables/useLayout";
import { usePayment } from "@/composables/usePayment";

const { containerClass } = useLayout();

const membershipTiers = ref(MEMBERSHIP_TIERS);
const currentMembership = ref<MembershipTier | null>(null);
const userInfo = ref<any>({});
const selectedPeriod = ref<"monthly" | "quarterly" | "yearly">("monthly");
const selectedTier = ref<MembershipTier | null>(null);
const showFeatures = ref(true);
const payment = usePayment();
const STANDARD_TIER_ID = 1;
const PRO_TIER_ID = 2;
const periods = ref();
//是否需要折扣
const isDiscount = ref(false);

// 价格配置（新格式）
const pricingConfig = ref<any>({
  basePlan: { monthly: 0, quarterly: 0, yearly: 0 },
  proPlan: { monthly: 0, quarterly: 0, yearly: 0 },
  // 可选：控制页面交互（后端配置）
  // allowStandardTier: true  -> 标准会员可选
  // defaultTierId: 1|2       -> 默认选中的套餐
  allowStandardTier: false,
  defaultTierId: PRO_TIER_ID,
  discounts: {
    enabled: false,
    newUser: 1,
    monthly: 1,
    quarterly: 1,
    yearly: 1,
    endTime: "",
  },
});

// 是否允许选择标准会员（通过配置开关控制；兼容两种字段路径）
const allowStandardTierSelection = computed(() => {
  const raw =
    pricingConfig.value?.allowStandardTier ??
    pricingConfig.value?.ui?.allowStandardTier;
  return raw === true;
});

const resolvedDefaultTierId = computed<number>(() => {
  const id =
    pricingConfig.value?.defaultTierId ??
    pricingConfig.value?.ui?.defaultTierId;
  return id === STANDARD_TIER_ID || id === PRO_TIER_ID ? id : PRO_TIER_ID;
});

// 是否在优惠期内
const isActive = computed(() => {
  if (!pricingConfig.value?.discounts?.enabled) return false;
  const now = new Date();
  const endTime = pricingConfig.value.discounts.endTime;
  if (!endTime) return false;
  const end = new Date(endTime);
  return now <= end;
});

// 是否有优惠（新用户优惠）
const hasPromotion = computed(() => {
  return (
    pricingConfig.value?.discounts?.enabled &&
    pricingConfig.value?.discounts?.newUser < 1
  );
});

// 只显示三个等级
const filteredTiers = computed(() => {
  return membershipTiers.value.filter((tier) => tier.id <= 2);
});


// 使用限制数据
const usageLimits = ref({
  name: "使用限制",
  items: [
    {
      name: "策略订阅数量",
      getValue: (tier: MembershipTier) => {
        if (!tier || !tier.limits) return "-";
        return tier.limits.strategiesCount === -1
          ? "无限制"
          : String(tier.limits.strategiesCount) + "个";
      },
    },
    {
      name: "每日信号推送",
      getValue: (tier: MembershipTier) => {
        if (!tier || !tier.limits) return "-";
        return tier.limits.signalsPerDay === -1
          ? "无限制"
          : String(tier.limits.signalsPerDay) + "条";
      },
    },
    {
      name: "关注合约数量",
      getValue: (tier: MembershipTier) => {
        if (!tier || !tier.limits) return "-";
        return tier.limits.contractsCount === -1
          ? "无限制"
          : String(tier.limits.contractsCount) + "个";
      },
    },
    {
      name: "月度分析报告",
      getValue: (tier: MembershipTier) => {
        if (!tier || !tier.limits) return "-";
        return tier.limits.analysisReportsPerMonth === -1
          ? "无限制"
          : String(tier.limits.analysisReportsPerMonth) + "篇";
      },
    },
    {
      name: "自定义策略",
      getValue: (tier: MembershipTier) => {
        if (!tier || !tier.limits) return "-";
        return tier.limits.strategiesBuildCount === -1
          ? "无限制"
          : String(tier.limits.strategiesBuildCount) + "个";
      },
    },
  ],
});

// 功能模块数据
const featureTabs = ref([
  {
    name: "策略服务",
    items: [
      {
        name: "基础策略订阅",
        enabled: { VIP0: true, VIP1: true, VIP2: true },
      },
      {
        name: "实时交易信号",
        enabled: { VIP0: true, VIP1: true, VIP2: true },
      },
      {
        name: "策略实盘测试",
        enabled: { VIP0: false, VIP1: true, VIP2: true },
      },
      {
        name: "自定义策略",
        enabled: { VIP0: false, VIP1: true, VIP2: true },
      },
      {
        name: "策略组合优化",
        enabled: { VIP0: false, VIP1: false, VIP2: true },
      },
    ],
  },
  {
    name: "行情服务",
    items: [
      {
        name: "基础行情数据",
        enabled: { VIP0: true, VIP1: true, VIP2: true },
      },
      {
        name: "合约涨跌榜单",
        enabled: { VIP0: true, VIP1: true, VIP2: true },
      },
      {
        name: "每日市场简报",
        enabled: { VIP0: true, VIP1: true, VIP2: true },
      },
      {
        name: "专业深度研报",
        enabled: { VIP0: false, VIP1: true, VIP2: true },
      },
      //   {
      //     name: "实时Level2行情",
      //     enabled: { VIP0: false, VIP1: false, VIP2: true },
      //   },
      {
        name: "宏观经济分析",
        enabled: { VIP0: false, VIP1: false, VIP2: true },
      },
    ],
  },
  {
    name: "交易信号",
    items: [
      {
        name: "基础信号展示",
        enabled: { VIP0: true, VIP1: true, VIP2: true },
      },
      {
        name: "信号收益分析",
        enabled: { VIP0: true, VIP1: true, VIP2: true },
      },
      {
        name: "信号提醒",
        enabled: { VIP0: false, VIP1: true, VIP2: true },
      },
      {
        name: "专属信号推送",
        enabled: { VIP0: false, VIP1: true, VIP2: true },
      },
      {
        name: "高级信号筛选",
        enabled: { VIP0: false, VIP1: false, VIP2: true },
      },
    ],
  },
  {
    name: "专属服务",
    items: [
      {
        name: "在线客服支持",
        enabled: { VIP0: true, VIP1: true, VIP2: true },
      },
      {
        name: "优先客服响应",
        enabled: { VIP0: false, VIP1: true, VIP2: true },
      },
      {
        name: "线上交流活动",
        enabled: { VIP0: false, VIP1: true, VIP2: true },
      },
      {
        name: "策略定制咨询",
        enabled: { VIP0: false, VIP1: true, VIP2: true },
      },
      {
        name: "专属客服经理",
        enabled: { VIP0: false, VIP1: false, VIP2: true },
      },
      {
        name: "新功能优先体验",
        enabled: { VIP0: false, VIP1: false, VIP2: true },
      },
    ],
  },
]);

const faqs = ref([
  {
    question: "会员权益何时生效?",
    answer: "支付成功后立即生效，您可以立即享受会员的所有权益。",
    expanded: false,
  },
  {
    question: "可以随时取消订阅吗?",
    answer: "可以随时取消，取消后当前周期结束前仍可使用会员权益。",
    expanded: false,
  },
  //   {
  //     question: "升级会员如何计费?",
  //     answer: "升级时会按剩余天数折算差价，您只需补齐差额即可。",
  //     expanded: false,
  //   },
  {
    question: "支持哪些支付方式?",
    answer: "支持苹果内购、微信支付、支付宝等主流支付方式。",
    expanded: false,
  },
  {
    question: "免费版和付费版有什么区别?",
    answer:
      "免费版提供基础功能体验，付费版解锁更多专业工具、深度分析和专属服务。",
    expanded: false,
  },
  //   {
  //     question: "优惠活动什么时候结束?",
  //     answer: "当前新用户优惠活动截止至：加载中，逾期恢复原价。",
  //     expanded: false,
  //   },
]);

// 辅助函数：获取层级标识
const getTierLevel = (tier: MembershipTier | null): string => {
  if (!tier) return "VIP0";
  if (tier.level) {
    return tier.level;
  }
  return `VIP${tier.id}`;
};

// 辅助函数：检查功能是否启用
const isFeatureEnabled = (feature: any, tier: MembershipTier): boolean => {
  if (!tier || !feature || !feature.enabled) return false;
  const tierLevel = getTierLevel(tier);
  return feature.enabled[tierLevel] === true;
};

// 辅助函数：判断是否为推荐套餐
const isRecommendedTier = (tier: MembershipTier): boolean => {
  if (!tier) return false;
  return tier.id === 2 || getTierLevel(tier) === "VIP2";
};

// 辅助函数：判断是否为当前套餐
const isCurrentTier = (tier: MembershipTier): boolean => {
  if (!tier || !currentMembership.value) return false;
  return getTierLevel(currentMembership.value) === getTierLevel(tier);
};

// 辅助函数：判断是否为升级套餐
const isUpgradeTier = (tier: MembershipTier): boolean => {
  if (!tier || !currentMembership.value) return false;
  return tier.id > currentMembership.value.id;
};

const ensureDefaultSelectedTier = () => {
  const preferredId = resolvedDefaultTierId.value;
  const preferredTier = membershipTiers.value.find(
    (tier) => tier.id === preferredId
  );
  const fallbackTier = membershipTiers.value.find(
    (tier) => tier.id === PRO_TIER_ID
  );

  // 如果配置默认是标准，但当前不允许选择标准，则回退到专业
  if (
    preferredTier?.id === STANDARD_TIER_ID &&
    !allowStandardTierSelection.value
  ) {
    if (fallbackTier) selectedTier.value = fallbackTier;
    return;
  }

  if (preferredTier) {
    selectedTier.value = preferredTier;
    return;
  }

  if (fallbackTier) {
    selectedTier.value = fallbackTier;
  }
};

watch(
  () => [
    isActive.value,
    allowStandardTierSelection.value,
    resolvedDefaultTierId.value,
  ],
  () => {
    // 配置或活动状态变化时，校正默认选中
    ensureDefaultSelectedTier();
  },
  { immediate: true }
);

// 选择周期
const selectPeriod = (value: "monthly" | "quarterly" | "yearly") => {
//   console.log("选择周期:", value);
  selectedPeriod.value = value;
};

// 选择套餐
const selectTier = (tier: MembershipTier) => {
  //   console.log("选择套餐:", tier);
  if (tier.id === 0) return;
  selectedTier.value = tier;
};

// 获取原价（从新配置格式中获取）
const getPriceByPeriod = (tierOrId: MembershipTier | number) => {
  const planId = typeof tierOrId === "number" ? tierOrId : tierOrId?.id;
  if (!planId) return 0;

  // 根据套餐ID选择对应的价格配置
  const planKey = planId === 1 ? "basePlan" : planId === 2 ? "proPlan" : null;
  if (!planKey || !pricingConfig.value[planKey]) return 0;

  const raw = pricingConfig.value[planKey]?.[selectedPeriod.value];
  const value = typeof raw === "string" ? Number(raw) : raw;
  return Number.isFinite(value) ? value : 0;
};

// 获取优惠后价格
const getDiscountedPrice = (tier: MembershipTier) => {
  const originalPrice = getPriceByPeriod(tier);

  if (!isDiscount.value || !pricingConfig.value?.discounts?.enabled) {
    return originalPrice;
  }

  // 计算折扣：新用户折扣 * 周期折扣
  let discount = 1;

  // 新用户折扣
  if (hasPromotion.value) {
    discount *= pricingConfig.value.discounts.newUser;
  } else {
    // 周期折扣（季付、年付）
    if (selectedPeriod.value === "monthly" &&
      pricingConfig.value.discounts.monthly
    ) {
      discount *= pricingConfig.value.discounts.monthly;
    } else if (
      selectedPeriod.value === "quarterly" &&
      pricingConfig.value.discounts.quarterly
    ) {
      discount *= pricingConfig.value.discounts.quarterly;
    } else if (
      selectedPeriod.value === "yearly" &&
      pricingConfig.value.discounts.yearly
    ) {
      discount *= pricingConfig.value.discounts.yearly;
    }
  }
  //   console.log(
  //     `计算折扣价格: 原价=${originalPrice}, 折扣=${discount}, 最终价=${Math.floor(
  //       originalPrice * discount
  //     )}`
  //   );

  return Math.floor(originalPrice * discount);
};

const getDiscountText = (isActive: boolean = false, content: string = "") => {
  if (isActive && content) return content;

  // 计算综合折扣
  if (!isDiscount.value || !pricingConfig.value?.discounts?.enabled) return "";

  let totalDiscount = 1;
  if (hasPromotion.value) {
    totalDiscount *= pricingConfig.value.discounts.newUser;
  } else {
    if (selectedPeriod.value === "monthly" &&
      pricingConfig.value.discounts.monthly
    ) {
      totalDiscount *= pricingConfig.value.discounts.monthly;
    } else if (
      selectedPeriod.value === "quarterly" &&
      pricingConfig.value.discounts.quarterly
    ) {
      totalDiscount *= pricingConfig.value.discounts.quarterly;
    } else if (
      selectedPeriod.value === "yearly" &&
      pricingConfig.value.discounts.yearly
    ) {
      totalDiscount *= pricingConfig.value.discounts.yearly;
    }
  }

  return Math.floor(totalDiscount * 10) + "折";
};

// 按当前选中的会员类型取价：标准会员用 basePlan，专业会员用 proPlan
const getActiveDiscountedPrice = (_isActive: boolean, tier: MembershipTier) => {
  return getDiscountedPrice(tier);
};

// 获取优惠百分比
const getDiscountPercentage = () => {
  if (!isDiscount.value || !pricingConfig.value?.discounts?.enabled) return 10;

  let totalDiscount = 1;
  if (hasPromotion.value) {
    totalDiscount *= pricingConfig.value.discounts.newUser;
  }
  if (selectedPeriod.value === "monthly" &&
    pricingConfig.value.discounts.monthly
  ) {
    totalDiscount *= pricingConfig.value.discounts.monthly;
  } else if (
    selectedPeriod.value === "quarterly" &&
    pricingConfig.value.discounts.quarterly
  ) {
    totalDiscount *= pricingConfig.value.discounts.quarterly;
  } else if (
    selectedPeriod.value === "yearly" &&
    pricingConfig.value.discounts.yearly
  ) {
    totalDiscount *= pricingConfig.value.discounts.yearly;
  }

  return Math.floor(totalDiscount * 10);
};

// 获取节省金额
const getSavingAmount = (tier: MembershipTier) => {
  const originalPrice = getPriceByPeriod(tier);
  const discountedPrice = getActiveDiscountedPrice(isActive.value, tier);
  return originalPrice - discountedPrice;
};

const getPeriodText = () => {
  const map = {
    monthly: "月",
    quarterly: "季",
    yearly: "年",
  };
  return map[selectedPeriod.value];
};

// 切换功能对比显示
const toggleFeatures = () => {
  console.log("切换功能对比:", !showFeatures.value);
  showFeatures.value = !showFeatures.value;
};

// 切换FAQ
const toggleFaq = (index: number) => {
  // console.log("切换FAQ:", index, faqs.value[index]);
  if (faqs.value && faqs.value[index]) {
    faqs.value[index].expanded = !faqs.value[index].expanded;
  }
};

const handleSubscribe = async (tier: MembershipTier | null) => {
  if (!tier || tier.id === 0 || payment.isPaymentProcessing.value) return;

  const price = getActiveDiscountedPrice(isActive.value, tier);
  const saving = isDiscount.value ? getSavingAmount(tier) : 0;

  let content = `确定订阅${tier.name}(${getPeriodText()}付)吗？\n`;
  content += `支付金额：¥${price}`;
  if (saving > 0) {
    content += `\n优惠省：¥${saving}`;
  }

  uni.showModal({
    title: "确认订阅",
    content,
    success: async (res) => {
      if (res.confirm) {
        // #ifdef APP-PLUS
        // iOS 原生 App：使用苹果内购（IAP），直接处理不走收银台
        if (payment.isIOSNativeApp()) {
          await processIAPPayment(tier, price);
          return;
        }
        // #endif
        // 其他平台：跳转到收银台选择支付方式
        navigateToCashier(tier, price);
      }
    },
  });
};

// 跳转到收银台
const navigateToCashier = (tier: MembershipTier, price: number) => {
  let discountRate = 1;
  if (isDiscount.value && pricingConfig.value?.discounts?.enabled) {
    if (hasPromotion.value) {
      discountRate *= pricingConfig.value.discounts.newUser;
    }
    if (
      selectedPeriod.value === "monthly" &&
      pricingConfig.value.discounts.monthly
    ) {
      discountRate *= pricingConfig.value.discounts.monthly;
    } else if (
      selectedPeriod.value === "quarterly" &&
      pricingConfig.value.discounts.quarterly
    ) {
      discountRate *= pricingConfig.value.discounts.quarterly;
    } else if (
      selectedPeriod.value === "yearly" &&
      pricingConfig.value.discounts.yearly
    ) {
      discountRate *= pricingConfig.value.discounts.yearly;
    }
  }
    console.log("discountRate:", discountRate);
  console.log("price:", price);
  console.log("getPriceByPeriod(tier):", getPriceByPeriod(tier));

  const cashierParams = {
    planId: tier.id,
    planName: tier.name,
    period: selectedPeriod.value,
    amount: price,
    originalAmount: getPriceByPeriod(tier),
    discount: discountRate,
    orderType: "MEMBERSHIP_SUBSCRIBE",
    description: `会员订阅-${tier.name}-${getPeriodText()}付`,
    needOpenId: true,
    apiPrefix: "/plan",
  };

  uni.setStorageSync(CASHIER_ORDER_PARAMS_KEY, JSON.stringify(cashierParams));
  uni.navigateTo({ url: "/packages2/pages/payment/cashier" });
};

// 苹果内购产品 ID 映射，分为标准版和专业版，每个版本对应三个周期
const APPLE_IAP_PRODUCT_IDS: Record<
  "monthly" | "quarterly" | "yearly",
  { standard: string; pro: string }
> = {
  monthly: {
    standard: "com.signalhive.svip_monthly",
    pro: "com.signalhive.vvip_monthly",
  },
  quarterly: {
    standard: "com.signalhive.svip_quarterly",
    pro: "com.signalhive.vvip_quarterly",
  },
  yearly: {
    standard: "com.signalhive.svip_yearly",
    pro: "com.signalhive.vvip_yearly",
  },
};

// 苹果内购处理（仅 iOS 原生 App）
const processIAPPayment = async (tier: MembershipTier, amount: number) => {
  if (payment.isPaymentProcessing.value) {
    uni.showToast({ title: "支付处理中，请稍候", icon: "none" });
    return;
  }

  let discountRate = 1;
  if (isDiscount.value && pricingConfig.value?.discounts?.enabled) {
    if (hasPromotion.value) {
      discountRate *= pricingConfig.value.discounts.newUser;
    }
    if (selectedPeriod.value === "monthly" &&
      pricingConfig.value.discounts.monthly
    ) {
      discountRate *= pricingConfig.value.discounts.monthly;
    } else if (
      selectedPeriod.value === "quarterly" &&
      pricingConfig.value.discounts.quarterly
    ) {
      discountRate *= pricingConfig.value.discounts.quarterly;
    } else if (
      selectedPeriod.value === "yearly" &&
      pricingConfig.value.discounts.yearly
    ) {
      discountRate *= pricingConfig.value.discounts.yearly;
    }
  }
  console.log("discountRate:", discountRate);

  const baseOrderParams: any = {
    planId: tier.id,
    planName: tier.name,
    period: selectedPeriod.value,
    amount,
    originalAmount: getPriceByPeriod(tier),
    discount: discountRate,
    orderType: "MEMBERSHIP_SUBSCRIBE",
    description: `会员订阅-${tier.name}-${getPeriodText()}付`,
  };

  let productId = "";
  if (tier.id === 1) {
    productId = APPLE_IAP_PRODUCT_IDS[selectedPeriod.value].standard;
  } else if (tier.id === 2) {
    productId = APPLE_IAP_PRODUCT_IDS[selectedPeriod.value].pro;
  }
  console.log("使用苹果内购，产品ID:", productId);
  if (!productId) {
    uni.showToast({ title: "暂不支持该订阅周期", icon: "none" });
    return;
  }
  try {
    payment.isPaymentProcessing.value = true;
    await payment.handleAppleIAPPayment(
      productId,
      appleIAPVerify,
      baseOrderParams,
      {
        onSuccess: (orderId) => handlePaymentSuccess(orderId),
        onFail: (error) => handlePaymentFail(error),
        onCancel: () => uni.showToast({ title: "已取消支付", icon: "none" }),
      }
    );
  } catch (_) {
    // 错误已在 handleAppleIAPPayment 内处理
  } finally {
    payment.isPaymentProcessing.value = false;
  }
};

const handlePaymentSuccess = (orderId?: string) => {
  navigateToPaySuccess("MEMBERSHIP_SUBSCRIBE", { orderId });
};

const handlePaymentFail = (error: any) => {
  const errMsg = error.errMsg || error.message || "支付失败";

  if (errMsg.includes("cancel")) {
    uni.showToast({
      title: "已取消支付",
      icon: "none",
      duration: 2000,
    });
    return;
  }

  // H5 微信支付失败：引导用户去小程序支付
  //   if (payment.getPaymentEnvironment() === "h5" && payment.isWechatBrowser()) {
  //     uni.showModal({
  //       title: "支付失败",
  //       content: "H5 微信支付失败，请前往微信小程序【小白鸽】完成支付。",
  //       showCancel: false,
  //     });
  //     return;
  //   }

  uni.showModal({
    title: "支付失败",
    content: errMsg,
    showCancel: true,
    confirmText: "重试",
    success: (res) => {
      if (res.confirm && selectedTier.value) {
        handleSubscribe(selectedTier.value);
      }
    },
  });
};

const goBack = () => {
  uni.navigateBack();
};

const goToPage = (page: string) => {
  const pageMap = {
    terms: "/packages/pages/agreement/terms",
    privacy: "/packages/pages/agreement/privacy_agreement",
  };

  const url = pageMap[page as keyof typeof pageMap];
  if (url) {
    uni.navigateTo({ url });
  }
};

// 初始化
onMounted(() => {
  //设置初始值
  if (membershipTiers.value && membershipTiers.value.length > 0) {
    currentMembership.value = membershipTiers.value[0];
  }
});

onShow(async () => {
  await getVariableConfig("SUBSCRIPTION_PRICING_CONFIG_1").then((res) => {
    if (res.code === 0 && res.data) {
      try {
        pricingConfig.value = JSON.parse(res.data);
        // console.log("会员价格配置:", pricingConfig.value);
        const discounts = pricingConfig.value?.discounts;
        const discountEndAt = discounts?.endTime
          ? new Date(discounts.endTime).getTime()
          : 0;
        isDiscount.value =
          discounts?.enabled === true && discountEndAt > Date.now();
        // console.log("isDiscount:", isDiscount.value);

        if(isDiscount.value) {
          periods.value = [
            { label: "月付", value: "monthly" as const, discount: `省${((1-pricingConfig.value.discounts.monthly)*100).toFixed(0)}%` },
            { label: "季付", value: "quarterly" as const, discount: `省${((1-pricingConfig.value.discounts.quarterly)*100).toFixed(0)}%` },
            { label: "年付", value: "yearly" as const, discount: `省${((1-pricingConfig.value.discounts.yearly)*100).toFixed(0)}%` },
          ];
        } else {
          periods.value = [
            { label: "月付", value: "monthly" as const, discount: "" },
            { label: "季付", value: "quarterly" as const, discount: "省10%" },
            { label: "年付", value: "yearly" as const, discount: "省20%" },
          ];
        }
        // 更新 FAQ 中的结束时间显示
        const endTime = pricingConfig.value?.discounts?.endTime || "待定";
        const faq = faqs.value.find(
          (f) => f.question && f.question.includes("优惠活动什么时候结束")
        );
        if (faq) {
          faq.answer = `当前新用户优惠活动截止至 ${endTime}，逾期恢复原价。`;
        }

        ensureDefaultSelectedTier();
      } catch (error) {
        console.error("解析价格配置失败:", error);
      }
    }
  });
});
</script>

<style lang="scss" scoped>
// 金融主题色
$primary-gold: #f5b21b;
$primary-gold-light: #ffd966;
$primary-gold-dark: #e09600;
$bg-white: #ffffff;
$bg-gray: #fafafa;
$text-primary: #1a1a1a;
$text-secondary: #666666;
$text-tertiary: #999999;
$border-color: #e8e8e8;
$shadow-light: 0 2px 8px rgba(0, 0, 0, 0.04);
$shadow-medium: 0 4px 16px rgba(0, 0, 0, 0.08);

.membership-page {
  min-height: 100vh;
  background: $bg-white;
  padding-bottom: 40rpx;

  // #ifdef H5
  @media screen and (min-width: 768px) {
    &.device-tablet,
    &.device-desktop {
      padding: 0 16px 40rpx;
      max-width: 1200px;
      margin: 0 auto;
    }
  }
  // #endif
}

.nav-bar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 20rpx 30rpx;
  background: $bg-white;
  border-bottom: 1rpx solid $border-color;
  position: sticky;
  top: 0;
  z-index: 100;

  .back-btn {
    font-size: 36rpx;
    color: $text-primary;
    transform: rotate(180deg);
    width: 48rpx;
  }

  .nav-title {
    font-size: 32rpx;
    font-weight: 600;
    color: $text-primary;
  }
}

.page-header {
  padding: 60rpx 30rpx 40rpx;
  text-align: center;
  background: linear-gradient(180deg, $bg-gray 0%, $bg-white 100%);

  .header-title {
    font-size: 42rpx;
    font-weight: 700;
    color: $text-primary;
    display: block;
    margin-bottom: 30rpx;
    letter-spacing: 1rpx;
  }

  .header-desc {
    font-size: 28rpx;
    color: $text-secondary;
    line-height: 1.5;
    margin-bottom: 30rpx;
    display: block;
  }

  .promotion-container {
    display: flex;
    flex-direction: column;
    padding: 10rpx 0;
    gap: 20rpx;

    .promotion-desc {
      font-size: 24rpx;
      color: $text-tertiary;
      display: flex;
      flex-direction: column;
      gap: 8rpx;
    }
  }

  .promotion-banner {
    display: flex;
    justify-content: center;
    align-items: center;
    gap: 12rpx;
    background: linear-gradient(135deg, #f4b21b 0%, #f4b21b 100%);
    color: white;
    padding: 16rpx 32rpx;
    border-radius: 40rpx;
    font-size: 26rpx;
    font-weight: 600;
    box-shadow: $shadow-medium;

    .iconfont {
      font-size: 32rpx;
    }

    .promotion-text {
      line-height: 1.4;
    }
  }
}

.period-selector {
  padding: 0 30rpx 30rpx;
  display: flex;
  gap: 16rpx;
  background: $bg-white;

  .period-item {
    flex: 1;
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    padding: 24rpx 16rpx;
    background: $bg-white;
    border: 2rpx solid $border-color;
    border-radius: 12rpx;
    transition: all 0.3s ease;
    position: relative;

    &.active {
      border-color: $primary-gold;
      background: linear-gradient(
        135deg,
        rgba(245, 178, 27, 0.05) 0%,
        rgba(245, 178, 27, 0.1) 100%
      );
      box-shadow: $shadow-light;
    }

    .period-name {
      font-size: 28rpx;
      font-weight: 600;
      color: $text-primary;
      margin-bottom: 8rpx;
    }

    .period-badge {
      font-size: 22rpx;
      color: #8b8b8b;
      background: rgba(245, 178, 27, 0.1);
      padding: 4rpx 12rpx;
      border-radius: 20rpx;
      font-weight: 500;
    }
  }
}

.tiers-tabs {
  padding: 0 30rpx 30rpx;

  // 移动端样式
  &.device-mobile {
    .tabs-header {
      display: flex;
      gap: 16rpx;
      margin-bottom: 30rpx;
      overflow-x: auto;
      -webkit-overflow-scrolling: touch;

      &::-webkit-scrollbar {
        display: none;
      }

      .tab-item {
        flex: 1;
        min-width: 200rpx;
        padding: 24rpx 32rpx;
        background: $bg-white;
        border: 2rpx solid $border-color;
        border-radius: 12rpx;
        text-align: center;
        transition: all 0.3s ease;
        position: relative;

        &.active {
          border-color: $primary-gold;
          background: linear-gradient(
            135deg,
            rgba(245, 178, 27, 0.05) 0%,
            rgba(245, 178, 27, 0.1) 100%
          );
          box-shadow: $shadow-light;

          .tab-name {
            color: $primary-gold;
            font-weight: 700;
          }
        }

        &.recommended {
          border-color: $primary-gold;
          box-shadow: $shadow-medium;
        }

        .tab-name {
          font-size: 30rpx;
          font-weight: 600;
          color: $text-primary;
          transition: all 0.3s ease;
        }

        .tab-badge {
          position: absolute;
          top: -4rpx;
          right: -8rpx;
          background: $primary-gold;
          color: white;
          font-size: 18rpx;
          padding: 2rpx 8rpx;
          border-radius: 8rpx;
          font-weight: 600;
          z-index: 1;
          display: inline-flex;
          align-items: center;
        }
      }
    }
  }

  // PC端样式 - 横向展示所有套餐
  // #ifdef H5
  @media screen and (min-width: 768px) {
    &.device-tablet,
    &.device-desktop {
      .tabs-header {
        display: none;
      }

      .tiers-content {
        display: flex !important;
        gap: 20px;

        .tier-card {
          display: flex !important;
          flex: 1;
          justify-content: space-around;
          //   max-width: 400px;
        }
      }
    }
  }
  // #endif

  .tiers-content {
    .tier-card {
      background: $bg-white;
      border: 2rpx solid $border-color;
      border-radius: 16rpx;
      padding: 40rpx 32rpx;
      box-shadow: $shadow-light;
      transition: all 0.3s ease;

      &.recommended {
        // border-color: $primary-gold;
        box-shadow: 0 4px 16px rgba(0, 0, 0, 0.08);
      }

      &.current {
        opacity: 0.6;
      }

      .tier-price-section {
        text-align: center;
        padding-bottom: 30rpx;
        border-bottom: 1rpx solid $border-color;
        margin-bottom: 30rpx;

        .original-price {
          text-decoration: line-through;
          opacity: 0.5;
          margin-bottom: 8rpx;

          .price-amount {
            font-size: 28rpx;
            color: #1a1a1a;
          }
        }

        .current-price {
          display: flex;
          align-items: baseline;
          justify-content: center;
          gap: 4rpx;
          margin-bottom: 16rpx;

          .price-symbol {
            font-size: 32rpx;
            color: #1a1a1a;
            font-weight: 600;
          }

          .price-amount {
            font-size: 72rpx;
            font-weight: 800;
            color: #1a1a1a;
            line-height: 1;
          }

          .price-period {
            font-size: 28rpx;
            color: $text-secondary;
          }
        }

        .discount-badge {
          display: inline-block;
          background: linear-gradient(135deg, #8b8b8b 0%, #8b8b8b 100%);
          color: white;
          font-size: 22rpx;
          font-weight: 700;
          padding: 2rpx 16rpx;
          border-radius: 20rpx;
          margin-bottom: 8rpx;
        }

        .save-amount {
          font-size: 24rpx;
          color: #ff5722;
          font-weight: 600;
        }
      }

      .tier-features {
        display: flex;
        flex-direction: column;
        gap: 16rpx;

        .feature-item {
          display: flex;
          align-items: center;
          gap: 12rpx;
          padding: 10rpx 0;

          .iconfont {
            font-size: 30rpx;
            color: $primary-gold;
            flex-shrink: 0;
          }

          .feature-text {
            font-size: 26rpx;
            color: $text-secondary;
            font-weight: 500;
            line-height: 1.4;
          }
        }
      }
    }
  }
}

.subscribe-action {
  padding: 0 30rpx 30rpx;
  position: sticky;
  bottom: 0;
  background: $bg-white;
  padding-top: 20rpx;
  border-top: 1rpx solid $border-color;
  box-shadow: 0 -4rpx 16rpx rgba(0, 0, 0, 0.04);

  .subscribe-btn {
    width: 100%;
    height: 96rpx;
    background: linear-gradient(135deg, #f4b21b 0%, #f4b21b 100%);
    border-radius: 48rpx;
    color: white;
    font-size: 32rpx;
    font-weight: 700;
    border: none;
    margin-bottom: 16rpx;
    line-height: 96rpx;
    padding: 0;
    box-shadow: $shadow-medium;
    transition: all 0.3s ease;

    &:active {
      transform: translateY(2rpx);
      box-shadow: $shadow-light;
    }

    &::after {
      border: none;
    }

    &[disabled] {
      background: #e8e8e8;
      color: $text-tertiary;
      box-shadow: none;
    }

    text {
      line-height: 96rpx;
    }
  }

  .subscribe-notice {
    display: block;
    text-align: center;
    font-size: 24rpx;
    color: $text-tertiary;
    line-height: 1.8;

    .link {
      color: $primary-gold;
    }

    .discount-tip {
      color: #ff5722;
      font-weight: 600;
      font-size: 26rpx;
      display: block;
      margin-bottom: 8rpx;

      .discont-icon {
        color: $primary-gold;
        padding: 0 10rpx;
      }
    }
  }
}

.comparison-section {
  margin: 40rpx 30rpx;
  background: $bg-gray;
  border-radius: 16rpx;
  padding: 30rpx;

  .section-header {
    display: flex;
    align-items: center;
    justify-content: space-between;
    padding-bottom: 20rpx;

    .section-title {
      font-size: 32rpx;
      font-weight: 700;
      color: $text-primary;
    }

    .iconfont {
      font-size: 28rpx;
      color: $primary-gold;
      transition: transform 0.3s;

      &.expanded {
        transform: rotate(90deg);
      }
    }
  }

  .comparison-content {
    margin-top: 20rpx;
  }

  .feature-category {
    margin-bottom: 30rpx;

    &:last-child {
      margin-bottom: 0;
    }

    .category-header {
      padding: 20rpx 0;
      border-bottom: 2rpx solid $primary-gold;
      margin-bottom: 20rpx;

      .category-title {
        font-size: 30rpx;
        font-weight: 700;
        color: $text-primary;
      }
    }
  }

  .comparison-table {
    border: 1rpx solid $border-color;
    border-radius: 12rpx;
    overflow: hidden;
    background: $bg-white;

    .table-header {
      display: flex;
      background: $bg-gray;
      border-bottom: 2rpx solid $border-color;

      .header-cell {
        flex: 1;
        padding: 20rpx 16rpx;
        text-align: center;
        font-size: 26rpx;
        font-weight: 700;
        color: $text-primary;

        &.feature-header {
          flex: 1.5;
          text-align: left;
        }

        &.tier-header {
          display: flex;
          align-items: center;
          justify-content: center;

          .tier-badge {
            padding: 6rpx 6rpx;
            border-radius: 20rpx;
            font-size: 24rpx;
            font-weight: 600;
          }
        }
      }
    }

    .table-section {
      .table-row {
        display: flex;
        border-bottom: 1rpx solid $border-color;

        &:last-child {
          border-bottom: none;
        }

        .table-cell {
          flex: 1;
          padding: 24rpx 16rpx;
          display: flex;
          align-items: center;
          justify-content: center;

          &.feature-cell {
            flex: 1.5;
            flex-direction: column;
            align-items: flex-start;
            justify-content: center;

            .feature-name {
              font-size: 26rpx;
              color: $text-secondary;
              font-weight: 500;
              line-height: 1.4;
            }
          }

          &.value-cell {
            .value-text {
              font-size: 24rpx;
              color: $text-secondary;
              font-weight: 500;
            }

            .iconfont {
              font-size: 36rpx;

              &.check-icon {
                color: $primary-gold;
              }

              &.cross-icon {
                color: #e8e8e8;
              }
            }
          }
        }
      }
    }
  }
}

.faq-section {
  margin: 40rpx 30rpx;
  background: $bg-gray;
  border-radius: 16rpx;
  padding: 30rpx;

  .section-title {
    font-size: 32rpx;
    font-weight: 700;
    color: $text-primary;
    display: block;
    margin-bottom: 30rpx;
  }

  .faq-item {
    background: $bg-white;
    border-radius: 12rpx;
    padding: 30rpx;
    margin-bottom: 16rpx;
    box-shadow: $shadow-light;

    &:last-child {
      margin-bottom: 0;
    }

    .faq-question {
      display: flex;
      justify-content: space-between;
      align-items: center;

      .question-text {
        flex: 1;
        font-size: 28rpx;
        color: $text-primary;
        font-weight: 600;
        line-height: 1.5;
      }

      .iconfont {
        font-size: 24rpx;
        color: $primary-gold;
        margin-left: 16rpx;
        transition: transform 0.3s;

        &.expanded {
          transform: rotate(90deg);
        }
      }
    }

    .faq-answer {
      margin-top: 16rpx;
      padding-top: 16rpx;
      border-top: 1rpx solid $border-color;

      .answer-text {
        font-size: 26rpx;
        color: $text-secondary;
        line-height: 1.6;
        display: block;
      }
    }
  }
}
</style>
