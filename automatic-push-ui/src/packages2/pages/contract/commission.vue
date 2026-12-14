<template>
  <pc-layout>
    <view class="commission-page" :class="containerClass">
      <u-navbar
        v-if="isH5"
        left-icon="arrow-left"
        @left-click="goBack"
        title="合约手续费"
        :background="{ backgroundColor: '#ffffff' }"
        :border="{ bottom: '1rpx solid #f0f0f0' }"
        class="custom-navbar"
      />
      <view
        v-if="isH5"
        :style="{ height: navbarHeight + 'px', flexShrink: 0 }"
      />

      <view class="search-card">
        <view class="search-row">
          <view class="search-item" @click="showProductSelector">
            <view class="search-input">
              <u-icon name="grid" size="16" color="#f5b21b" />
              <text class="search-text">{{
                selectedProduct.label || "全部品种"
              }}</text>
            </view>
          </view>
          <view class="search-item search-item-input">
            <view class="search-input">
              <u-icon name="search" size="16" color="#f5b21b" />
              <input
                class="name-input"
                type="text"
                confirm-type="search"
                placeholder="合约名称"
                v-model="instrumentName"
                @confirm="handleSearch"
                @input="onNameInput"
              />
              <view
                v-if="instrumentName"
                class="clear-btn"
                @click="clearNameSearch"
              >
                <u-icon name="close-circle" size="14" color="#c0c4cc" />
              </view>
            </view>
          </view>
          <view class="calc-btn" @click="openCalculator()">
            <!-- <u-icon name="integral" size="14" color="#e8a018" /> -->
            <text class="calc-text">计算器</text>
          </view>
        </view>
      </view>

      <scroll-view
        class="page-scroll"
        scroll-y
        :style="{ height: pageScrollHeight + 'px' }"
        :refresher-enabled="true"
        :refresher-triggered="refreshing"
        @refresherrefresh="onRefresh"
        :show-scrollbar="false"
      >
        <view class="tip-bar">
          <text>按最新价估算一手开仓/平仓费用，实际以成交价为准</text>
        </view>

        <view v-if="list.length" class="card-list">
          <view
            v-for="item in list"
            :key="item.instrumentId"
            class="fee-card"
            @click="openCalculator(item)"
          >
            <view class="card-head">
              <view class="head-main">
                <view class="name-row">
                  <text class="contract-name">{{
                    item.instrumentName || item.instrumentId
                  }}</text>
                  <text class="contract-badge">{{ item.instrumentId }}</text>
                </view>
                <view class="meta-row">
                  <text>乘数 {{ getMultiplier(item) }}</text>
                  <text v-if="item.productId">· {{ item.productId }}</text>
                </view>
              </view>
              <view class="head-price">
                <text class="price-label">最新价</text>
                <text class="price-value">{{ formatPrice(item.lastPrice) }}</text>
              </view>
            </view>

            <view class="section-block margin-block">
              <view class="section-label">
                <text class="section-dot margin"></text>
                <text>保证金 / 手</text>
              </view>
              <view class="split-grid">
                <view class="split-item long">
                  <view class="split-top">
                    <text class="split-tag">多头</text>
                    <text class="split-amount">{{
                      formatMoney(item.longMarginMPrice)
                    }}</text>
                  </view>
                  <text class="split-rate">{{
                    formatRateCombo(
                      item.longMarginRatioByMoney,
                      item.longMarginRatioByVolume
                    )
                  }}</text>
                </view>
                <view class="split-item short">
                  <view class="split-top">
                    <text class="split-tag">空头</text>
                    <text class="split-amount">{{
                      formatMoney(item.shortMarginPrice)
                    }}</text>
                  </view>
                  <text class="split-rate">{{
                    formatRateCombo(
                      item.shortMarginRatioByMoney,
                      item.shortMarginRatioByVolume
                    )
                  }}</text>
                </view>
              </view>
            </view>

            <view class="section-block fee-block">
              <view class="section-label">
                <text class="section-dot fee"></text>
                <text>手续费 / 手</text>
              </view>
              <view class="fee-table">
                <view class="fee-line">
                  <text class="fee-key">开仓</text>
                  <text class="fee-amount">{{
                    formatMoney(item.openCommissionPrice)
                  }}</text>
                  <text class="fee-rate">{{
                    formatRateCombo(
                      item.openRatioByMoney,
                      item.openRatioByVolume
                    )
                  }}</text>
                </view>
                <view class="fee-line">
                  <text class="fee-key">平仓</text>
                  <text class="fee-amount">{{
                    formatMoney(item.closeCommissionPrice)
                  }}</text>
                  <text class="fee-rate">{{
                    formatRateCombo(
                      item.closeRatioByMoney,
                      item.closeRatioByVolume
                    )
                  }}</text>
                </view>
                <view class="fee-line">
                  <text class="fee-key">平今</text>
                  <text class="fee-amount">{{
                    formatMoney(item.closeTodayCommissionPrice)
                  }}</text>
                  <text class="fee-rate">{{
                    formatRateCombo(
                      item.closeTodayRatioByMoney,
                      item.closeTodayRatioByVolume
                    )
                  }}</text>
                </view>
              </view>
            </view>
          </view>
        </view>

        <view v-else-if="!loading" class="empty-state">
          <text class="empty-title">暂无手续费数据</text>
          <text class="empty-desc">可切换品种或输入合约名称后再试</text>
        </view>

        <view v-if="loading" class="loading-wrap">
          <u-loading-icon mode="spinner" size="24" />
          <text>加载中...</text>
        </view>
      </scroll-view>

      <!-- 品种选择弹层 - 对齐合约列表页，修复 APP 全屏/无法点选 -->
      <u-popup
        v-model="productSelectorVisible"
        :show="productSelectorVisible"
        @close="closeProductSelector"
        @update:modelValue="onProductPopupChange"
        mode="bottom"
        :mask="true"
        :mask-close-able="true"
        :height="popupHeight"
        :border-radius="24"
        :closeable="true"
        :z-index="10075"
        :safe-area-inset-bottom="true"
        :overlay="true"
        custom-class="product-selector-popup"
      >
        <view class="contract-picker-popup">
          <view class="popup-header">
            <view class="popup-title">选择品种</view>
            <view class="popup-close" @click.stop="closeProductSelector">
              <u-icon name="close" size="20" color="#999" />
            </view>
          </view>

          <view class="search-section">
            <view class="search-box">
              <u-icon name="search" size="16" color="#999" />
              <input
                v-model="productSearchKeyword"
                placeholder="请输入品种名称或代码"
                class="search-input-field"
              />
              <view
                v-if="productSearchKeyword"
                class="clear-btn"
                @click.stop="productSearchKeyword = ''"
              >
                <u-icon name="close-circle" size="16" color="#999" />
              </view>
            </view>
          </view>

          <view class="contract-categories" v-if="productCategories.length > 1">
            <scroll-view
              class="category-tabs-scroll"
              scroll-x="true"
              :show-scrollbar="false"
            >
              <view class="category-tabs">
                <view
                  v-for="(category, index) in productCategories"
                  :key="category.code + index"
                  class="category-tab"
                  :class="{ active: selectedCategoryIndex === index }"
                  @click.stop="selectProductCategory(index)"
                >
                  {{ category.name }}
                </view>
              </view>
            </scroll-view>
          </view>

          <view class="contract-list-section">
            <scroll-view
              class="contract-scroll"
              scroll-y="true"
              :style="{ height: productScrollHeight + 'px' }"
              :show-scrollbar="false"
            >
              <view
                v-for="product in filteredProducts"
                :key="product.key"
                class="contract-item"
                :class="{ selected: selectedProduct.key === product.key }"
                @click.stop="selectProduct(product)"
              >
                <view class="contract-info">
                  <view class="contract-main">
                    <text class="c-name">{{ product.label }}</text>
                    <text class="c-code" v-if="product.productId">{{
                      product.productId
                    }}</text>
                  </view>
                  <text class="c-exchange" v-if="product.exchange">{{
                    product.exchange
                  }}</text>
                </view>
                <view class="contract-action">
                  <u-icon
                    v-if="selectedProduct.key === product.key"
                    name="checkmark"
                    size="18"
                    color="#f5b21b"
                  />
                </view>
              </view>
              <view v-if="filteredProducts.length === 0" class="no-result">
                <text>未找到相关品种</text>
              </view>
            </scroll-view>
          </view>
        </view>
      </u-popup>

      <!-- 计算器 -->
      <u-popup
        v-model="calcVisible"
        :show="calcVisible"
        mode="bottom"
        :mask="true"
        :mask-close-able="true"
        :height="'82%'"
        :border-radius="24"
        :closeable="false"
        :z-index="10080"
        :overlay="true"
        :safe-area-inset-bottom="true"
        @close="closeCalculator"
      >
        <view class="calc-popup">
          <view class="popup-header">
            <view class="popup-title">手续费计算器</view>
            <view class="popup-close" @click="closeCalculator">
              <u-icon name="close" size="20" color="#999" />
            </view>
          </view>

          <scroll-view class="calc-body" scroll-y>
            <view class="calc-field" @click="openCalcCascade">
              <text class="field-label">合约</text>
              <view class="field-value">
                <text :class="{ placeholder: !calcContract }">{{
                  calcContract
                    ? `${calcContract.instrumentName || ""} ${
                        calcContract.instrumentId
                      }`
                    : "分类 / 品种 / 合约"
                }}</text>
                <u-icon name="arrow-right" size="14" color="#868e96" />
              </view>
            </view>

            <view class="lot-grid">
              <view class="lot-item">
                <text class="field-label">开仓手数</text>
                <view class="lot-stepper">
                  <view
                    class="lot-btn"
                    :class="{ disabled: !canDecrease('openLots') }"
                    @click.stop="changeLots('openLots', -1)"
                  >
                    <text>−</text>
                  </view>
                  <input
                    class="lot-input"
                    type="digit"
                    v-model="calcForm.openLots"
                    @blur="normalizeLots('openLots')"
                  />
                  <view
                    class="lot-btn plus"
                    @click.stop="changeLots('openLots', 1)"
                  >
                    <text>+</text>
                  </view>
                </view>
              </view>
              <view class="lot-item">
                <text class="field-label">平仓手数</text>
                <view class="lot-stepper">
                  <view
                    class="lot-btn"
                    :class="{ disabled: !canDecrease('closeLots') }"
                    @click.stop="changeLots('closeLots', -1)"
                  >
                    <text>−</text>
                  </view>
                  <input
                    class="lot-input"
                    type="digit"
                    v-model="calcForm.closeLots"
                    @blur="normalizeLots('closeLots')"
                  />
                  <view
                    class="lot-btn plus"
                    @click.stop="changeLots('closeLots', 1)"
                  >
                    <text>+</text>
                  </view>
                </view>
              </view>
              <view class="lot-item">
                <text class="field-label">平今手数</text>
                <view class="lot-stepper">
                  <view
                    class="lot-btn"
                    :class="{ disabled: !canDecrease('closeTodayLots') }"
                    @click.stop="changeLots('closeTodayLots', -1)"
                  >
                    <text>−</text>
                  </view>
                  <input
                    class="lot-input"
                    type="digit"
                    v-model="calcForm.closeTodayLots"
                    @blur="normalizeLots('closeTodayLots')"
                  />
                  <view
                    class="lot-btn plus"
                    @click.stop="changeLots('closeTodayLots', 1)"
                  >
                    <text>+</text>
                  </view>
                </view>
              </view>
            </view>

            <view class="direction-row">
              <text class="field-label">开仓方向</text>
              <view class="dir-tabs">
                <view
                  class="dir-tab"
                  :class="{ active: calcForm.direction === 'long' }"
                  @click="calcForm.direction = 'long'"
                >
                  做多
                </view>
                <view
                  class="dir-tab short"
                  :class="{ active: calcForm.direction === 'short' }"
                  @click="calcForm.direction = 'short'"
                >
                  做空
                </view>
              </view>
            </view>

            <view class="result-card">
              <view class="result-head">
                <text class="result-title">估算结果</text>
                <text class="result-sub" v-if="calcDetail">
                  最新价 {{ formatPrice(calcDetail.lastPrice) }} · 乘数
                  {{ getMultiplier(calcDetail) }}
                </text>
              </view>

              <view class="result-row emphasis">
                <text>占用保证金</text>
                <text class="result-money">{{
                  formatMoney(calcResult.margin)
                }}</text>
              </view>
              <view class="result-row">
                <text>开仓手续费</text>
                <text>{{ formatMoney(calcResult.openFee) }}</text>
              </view>
              <view class="result-row">
                <text>平仓手续费</text>
                <text>{{ formatMoney(calcResult.closeFee) }}</text>
              </view>
              <view class="result-row">
                <text>平今手续费</text>
                <text>{{ formatMoney(calcResult.closeTodayFee) }}</text>
              </view>
              <view class="result-row total">
                <text>手续费合计</text>
                <text class="result-money">{{
                  formatMoney(calcResult.feeTotal)
                }}</text>
              </view>
              <view class="result-row total cost">
                <text>开仓总成本</text>
                <text class="result-money">{{
                  formatMoney(calcResult.openCost)
                }}</text>
              </view>
            </view>

            <view class="calc-hint">
              <text>保证金 = 一手{{ calcForm.direction === "short" ? "空头" : "多头" }}保证金 × 开仓手数</text>
              <text>手续费 = 一手对应费率 × 各方向手数，结果仅供参考</text>
            </view>
          </scroll-view>
        </view>
      </u-popup>

      <!-- 计算器合约级联选择 -->
      <u-popup
        v-model="cascadeVisible"
        :show="cascadeVisible"
        @close="closeCalcCascade"
        @update:modelValue="onCascadePopupChange"
        mode="bottom"
        :mask="true"
        :mask-close-able="true"
        :height="popupHeight"
        :border-radius="24"
        :closeable="true"
        :z-index="10090"
        :overlay="true"
        :safe-area-inset-bottom="true"
        custom-class="cascade-selector-popup"
      >
        <view class="cascade-popup">
          <view class="popup-header">
            <view class="popup-title">选择合约</view>
            <view class="popup-close" @click="closeCalcCascade">
              <u-icon name="close" size="20" color="#999" />
            </view>
          </view>

          <view class="cascade-steps">
            <view
              class="step-item"
              :class="{ active: cascadeStep === 1, done: cascadeStep > 1 }"
              @click.stop="cascadeStep = 1"
            >
              <text class="step-num">1</text>
              <text class="step-text">{{
                cascadeCategory.name || "分类"
              }}</text>
            </view>
            <view class="step-line"></view>
            <view
              class="step-item"
              :class="{
                active: cascadeStep === 2,
                done: cascadeStep > 2,
                disabled: !cascadeCategory.code,
              }"
              @click.stop="cascadeCategory.code && (cascadeStep = 2)"
            >
              <text class="step-num">2</text>
              <text class="step-text">{{
                cascadeProduct.label || "品种"
              }}</text>
            </view>
            <view class="step-line"></view>
            <view
              class="step-item"
              :class="{ active: cascadeStep === 3, disabled: !cascadeProduct.productId }"
              @click.stop="cascadeProduct.productId && (cascadeStep = 3)"
            >
              <text class="step-num">3</text>
              <text class="step-text">合约</text>
            </view>
          </view>

          <view class="picker-search">
            <view class="search-box">
              <u-icon name="search" size="16" color="#999" />
              <input
                v-model="cascadeKeyword"
                :placeholder="cascadeSearchPlaceholder"
                class="search-input-field"
              />
              <view
                v-if="cascadeKeyword"
                class="clear-btn"
                @click="cascadeKeyword = ''"
              >
                <u-icon name="close-circle" size="16" color="#999" />
              </view>
            </view>
          </view>

          <scroll-view
            class="cascade-scroll"
            scroll-y="true"
            :style="{ height: cascadeScrollHeight + 'px' }"
            :show-scrollbar="false"
          >
            <template v-if="cascadeKeyword">
              <view
                v-for="item in cascadeSearchResults"
                :key="item.value"
                class="contract-item"
                :class="{
                  selected: calcContract?.instrumentId === item.value,
                }"
                @click.stop="pickCascadeContract(item)"
              >
                <view class="contract-info">
                  <view class="contract-main">
                    <text class="c-name">{{ item.label }}</text>
                    <text class="c-code">{{ item.value }}</text>
                  </view>
                  <text class="c-exchange">{{ item.productId }} · {{ item.categoryName }}</text>
                </view>
              </view>
              <view v-if="cascadeSearchResults.length === 0" class="no-result">
                <text>未找到相关合约</text>
              </view>
            </template>

            <template v-else-if="cascadeStep === 1">
              <view
                v-for="category in cascadeCategories"
                :key="category.code"
                class="contract-item"
                :class="{ selected: cascadeCategory.code === category.code }"
                @click.stop="selectCascadeCategory(category)"
              >
                <text class="c-name">{{ category.name }}</text>
                <u-icon name="arrow-right" size="16" color="#c0c4cc" />
              </view>
            </template>

            <template v-else-if="cascadeStep === 2">
              <view
                v-for="product in cascadeProducts"
                :key="product.productId"
                class="contract-item"
                :class="{
                  selected: cascadeProduct.productId === product.productId,
                }"
                @click.stop="selectCascadeProduct(product)"
              >
                <view class="contract-info">
                  <view class="contract-main">
                    <text class="c-name">{{ product.label }}</text>
                    <text class="c-code">{{ product.productId }}</text>
                  </view>
                  <text class="c-exchange" v-if="product.exchange">{{
                    product.exchange
                  }}</text>
                </view>
                <u-icon name="arrow-right" size="16" color="#c0c4cc" />
              </view>
              <view v-if="cascadeProducts.length === 0" class="no-result">
                <text>该分类下暂无品种</text>
              </view>
            </template>

            <template v-else>
              <view
                v-for="item in cascadeContracts"
                :key="item.value"
                class="contract-item"
                :class="{
                  selected: calcContract?.instrumentId === item.value,
                }"
                @click.stop="pickCascadeContract(item)"
              >
                <view class="contract-info">
                  <view class="contract-main">
                    <text class="c-name">{{ item.label }}</text>
                    <text class="c-code">{{ item.value }}</text>
                  </view>
                </view>
                <u-icon
                  v-if="calcContract?.instrumentId === item.value"
                  name="checkmark"
                  size="18"
                  color="#f5b21b"
                />
              </view>
              <view v-if="cascadeContracts.length === 0" class="no-result">
                <text>该品种下暂无合约</text>
              </view>
            </template>
          </scroll-view>
        </view>
      </u-popup>
    </view>
  </pc-layout>
</template>

<script setup lang="ts">
import { computed, nextTick, onMounted, onUnmounted, reactive, ref } from "vue";
import {
  getContractCommission,
  getContractCommissionList,
  getContractSelectAllList,
} from "@/api/contract";
import PCLayout from "@/components/pc-layout/pc-layout.vue";
import { useLayout } from "@/composables/useLayout";

const { containerClass } = useLayout();

interface MarginRateItem {
  instrumentId: string;
  instrumentName?: string;
  productId?: string;
  multiplier?: number;
  multiple?: number;
  lastPrice?: number;
  openCommissionPrice?: number;
  closeCommissionPrice?: number;
  closeTodayCommissionPrice?: number;
  longMarginMPrice?: number;
  shortMarginPrice?: number;
  longMarginRatioByMoney?: number;
  longMarginRatioByVolume?: number;
  shortMarginRatioByMoney?: number;
  shortMarginRatioByVolume?: number;
  openRatioByMoney?: number;
  openRatioByVolume?: number;
  closeRatioByMoney?: number;
  closeRatioByVolume?: number;
  closeTodayRatioByMoney?: number;
  closeTodayRatioByVolume?: number;
}

interface ProductOption {
  key: string;
  label: string;
  productId: string;
  exchange?: string;
  category?: string;
  categoryName?: string;
}

interface AllContractOption {
  label: string;
  value: string;
  productId: string;
  exchange?: string;
  category?: string;
  categoryName?: string;
}

const isH5 = ref(false);
const navbarHeight = ref(44);
const pageScrollHeight = ref(600);
const popupHeight = ref("80%");
const productScrollHeight = ref(360);
const cascadeScrollHeight = ref(360);
const loading = ref(false);
const refreshing = ref(false);
const list = ref<MarginRateItem[]>([]);
const instrumentName = ref("");
let searchTimer: ReturnType<typeof setTimeout> | null = null;

const selectedProduct = ref<ProductOption>({
  key: "all",
  label: "全部品种",
  productId: "",
});

const productSelectorVisible = ref(false);
const productSearchKeyword = ref("");
const selectedCategoryIndex = ref(0);
const productCategories = ref<Array<{ name: string; code: string }>>([
  { name: "全部", code: "全部" },
]);
const productOptions = ref<ProductOption[]>([]);

const allContracts = ref<AllContractOption[]>([]);

const calcVisible = ref(false);
const cascadeVisible = ref(false);
const cascadeStep = ref(1);
const cascadeKeyword = ref("");
const cascadeCategory = ref<{ name: string; code: string }>({
  name: "",
  code: "",
});
const cascadeProduct = ref<ProductOption>({
  key: "",
  label: "",
  productId: "",
});
const calcContract = ref<MarginRateItem | null>(null);
const calcDetail = ref<MarginRateItem | null>(null);
const calcLoading = ref(false);
const calcForm = reactive({
  openLots: "1",
  closeLots: "0",
  closeTodayLots: "0",
  direction: "long" as "long" | "short",
});

const filteredProducts = computed(() => {
  let result = productOptions.value;
  if (selectedCategoryIndex.value > 0) {
    const category = productCategories.value[selectedCategoryIndex.value];
    result = result.filter((item) => item.category === category.code);
  }
  if (productSearchKeyword.value) {
    const keyword = productSearchKeyword.value.toLowerCase();
    result = result.filter(
      (item) =>
        item.label.toLowerCase().includes(keyword) ||
        item.productId.toLowerCase().includes(keyword)
    );
  }
  return result;
});

const cascadeCategories = computed(() =>
  productCategories.value.filter((item) => item.code && item.code !== "全部")
);

const cascadeProducts = computed(() => {
  return productOptions.value.filter((item) => {
    if (!item.productId) return false;
    if (!cascadeCategory.value.code) return true;
    return item.category === cascadeCategory.value.code;
  });
});

const cascadeContracts = computed(() => {
  const productId = cascadeProduct.value.productId;
  if (!productId) return [];
  return allContracts.value.filter((item) => item.productId === productId);
});

const cascadeSearchResults = computed(() => {
  const keyword = cascadeKeyword.value.trim().toLowerCase();
  if (!keyword) return [];
  return allContracts.value.filter((item) => {
    return (
      item.label.toLowerCase().includes(keyword) ||
      item.value.toLowerCase().includes(keyword) ||
      item.productId.toLowerCase().includes(keyword)
    );
  });
});

const cascadeSearchPlaceholder = computed(() => {
  if (cascadeStep.value === 1) return "搜索分类、品种或合约代码";
  if (cascadeStep.value === 2) return "搜索品种名称或代码";
  return "搜索合约名称或代码";
});

const calcResult = computed(() => {
  const detail = calcDetail.value;
  const openLots = toLots(calcForm.openLots);
  const closeLots = toLots(calcForm.closeLots);
  const closeTodayLots = toLots(calcForm.closeTodayLots);
  const unitMargin =
    calcForm.direction === "short"
      ? toNumber(detail?.shortMarginPrice)
      : toNumber(detail?.longMarginMPrice);
  const openFee = toNumber(detail?.openCommissionPrice) * openLots;
  const closeFee = toNumber(detail?.closeCommissionPrice) * closeLots;
  const closeTodayFee =
    toNumber(detail?.closeTodayCommissionPrice) * closeTodayLots;
  const margin = unitMargin * openLots;
  const feeTotal = openFee + closeFee + closeTodayFee;
  return {
    margin,
    openFee,
    closeFee,
    closeTodayFee,
    feeTotal,
    openCost: margin + openFee,
  };
});

const goBack = () => {
  uni.navigateBack();
};

const toNumber = (value: any) => {
  const n = Number(value);
  return Number.isFinite(n) ? n : 0;
};

const toLots = (value: string) => {
  const n = parseInt(value, 10);
  return Number.isFinite(n) && n > 0 ? n : 0;
};

type LotField = "openLots" | "closeLots" | "closeTodayLots";
const LOT_MAX = 9999;

const canDecrease = (field: LotField) => toLots(calcForm[field]) > 0;

const changeLots = (field: LotField, delta: number) => {
  const next = Math.min(LOT_MAX, Math.max(0, toLots(calcForm[field]) + delta));
  calcForm[field] = String(next);
};

const normalizeLots = (field: LotField) => {
  calcForm[field] = String(Math.min(LOT_MAX, Math.max(0, toLots(calcForm[field]))));
};

const formatMoney = (value: any) => {
  const n = Number(value);
  if (!Number.isFinite(n)) return "--";
  return n.toFixed(2);
};

const formatPrice = (value: any) => {
  const n = Number(value);
  if (!Number.isFinite(n)) return "--";
  return n >= 100 ? n.toFixed(0) : n.toFixed(2);
};

const formatRate = (value: any) => {
  const num = Number(value);
  if (!Number.isFinite(num)) return "--";
  const percent = Math.abs(num) > 1 ? num : num * 100;
  return `${percent.toFixed(4).replace(/\.?0+$/, "")}%`;
};

const formatRateCombo = (byMoney: any, byVolume: any) => {
  return `${formatRate(byMoney)} + ${formatMoney(byVolume)}`;
};

const getMultiplier = (item?: MarginRateItem | null) => {
  const n = toNumber(item?.multiplier ?? item?.multiple);
  return n > 0 ? n : "--";
};

const resolveProductId = (item: any) => {
  const candidates = [item.productId, item.productCode, item.code];
  for (const value of candidates) {
    if (value && /^[A-Za-z][A-Za-z0-9]*$/.test(String(value))) {
      return String(value);
    }
  }
  const instrument = String(item.value || item.symbol || item.alias || "");
  const matched = instrument.match(/^([A-Za-z]+)/);
  return matched ? matched[1] : "";
};

const normalizeList = (data: any): MarginRateItem[] => {
  if (Array.isArray(data)) return data;
  if (Array.isArray(data?.records)) return data.records;
  if (Array.isArray(data?.list)) return data.list;
  return [];
};

const handleSearch = () => {
  fetchList();
};

const onNameInput = () => {
  if (searchTimer) clearTimeout(searchTimer);
  searchTimer = setTimeout(() => {
    fetchList();
  }, 400);
};

const clearNameSearch = () => {
  instrumentName.value = "";
  fetchList();
};

const fetchList = async (isRefresh = false) => {
  if (loading.value) return;
  loading.value = true;
  if (isRefresh) refreshing.value = true;
  try {
    const keyword = instrumentName.value.trim();
    const res: any = await getContractCommissionList({
      productId: selectedProduct.value.productId || undefined,
      instrumentName: keyword || undefined,
      instrumentId: keyword || undefined,
      current: 1,
      size: 20,
    });
    if (res?.code === 0) {
      list.value = normalizeList(res.data);
    } else {
      list.value = [];
      if (res?.msg) {
        uni.showToast({ title: res.msg, icon: "none" });
      }
    }
  } catch (error) {
    console.error("获取手续费列表失败:", error);
    list.value = [];
    uni.showToast({ title: "获取手续费失败", icon: "none" });
  } finally {
    loading.value = false;
    refreshing.value = false;
  }
};

const onRefresh = () => {
  fetchList(true);
};

const loadProductOptions = async () => {
  try {
    const response: any = await getContractSelectAllList();
    if (response?.code === 0 && response.data) {
      const categories = response.data.categories || [];
      productCategories.value = [{ name: "全部", code: "全部" }, ...categories];
      const contracts = response.data.contracts || [];
      const mapped: AllContractOption[] = contracts.map((item: any) => ({
        label: item.label || item.symbolName || item.name || item.value || "",
        value: item.value || item.symbol || item.instrumentId || "",
        productId: resolveProductId(item),
        exchange: item.exchange,
        category: item.category,
        categoryName: item.categoryName,
      }));
      allContracts.value = mapped.filter((item) => item.value);

      const productMap = new Map<string, ProductOption>();
      mapped.forEach((item) => {
        if (!item.productId || productMap.has(item.productId)) return;
        productMap.set(item.productId, {
          key: item.productId,
          label: item.label || item.productId,
          productId: item.productId,
          exchange: item.exchange,
          category: item.category,
          categoryName: item.categoryName,
        });
      });
      productOptions.value = [
        { key: "all", label: "全部品种", productId: "", category: "全部" },
        ...productMap.values(),
      ];
    }
  } catch (error) {
    console.error("获取品种列表失败:", error);
  }
};

const showProductSelector = async () => {
  calcPopupHeights();
  if (productOptions.value.length === 0) {
    await loadProductOptions();
  }
  nextTick(() => {
    productSelectorVisible.value = true;
  });
};

const onProductPopupChange = (visible: boolean) => {
  productSelectorVisible.value = visible;
  if (!visible) {
    productSearchKeyword.value = "";
  }
};

const closeProductSelector = () => {
  productSelectorVisible.value = false;
  productSearchKeyword.value = "";
};

const selectProductCategory = (index: number) => {
  selectedCategoryIndex.value = index;
};

const selectProduct = (product: ProductOption) => {
  selectedProduct.value = product;
  productSelectorVisible.value = false;
  productSearchKeyword.value = "";
  fetchList();
};

const openCalculator = async (item?: MarginRateItem) => {
  calcVisible.value = true;
  if (item) {
    calcContract.value = item;
    calcDetail.value = item;
    syncCascadeByInstrument(item);
    await loadCalcDetail(item.instrumentId);
  } else if (!calcContract.value) {
    openCalcCascade();
  }
};

const closeCalculator = () => {
  calcVisible.value = false;
};

const resetCascade = () => {
  cascadeStep.value = 1;
  cascadeKeyword.value = "";
  cascadeCategory.value = { name: "", code: "" };
  cascadeProduct.value = { key: "", label: "", productId: "" };
};

const syncCascadeByInstrument = (item: MarginRateItem) => {
  const matched = allContracts.value.find(
    (contract) => contract.value === item.instrumentId
  );
  if (!matched) return;
  const category = cascadeCategories.value.find(
    (entry) => entry.code === matched.category
  );
  cascadeCategory.value = category || {
    name: matched.categoryName || "",
    code: matched.category || "",
  };
  cascadeProduct.value = {
    key: matched.productId,
    label: matched.label,
    productId: matched.productId,
    exchange: matched.exchange,
    category: matched.category,
    categoryName: matched.categoryName,
  };
  cascadeStep.value = 3;
};

const openCalcCascade = async () => {
  calcPopupHeights();
  if (allContracts.value.length === 0) {
    await loadProductOptions();
  }
  if (!cascadeCategory.value.code) {
    resetCascade();
  }
  nextTick(() => {
    cascadeVisible.value = true;
  });
};

const onCascadePopupChange = (visible: boolean) => {
  cascadeVisible.value = visible;
  if (!visible) {
    cascadeKeyword.value = "";
  }
};

const closeCalcCascade = () => {
  cascadeVisible.value = false;
  cascadeKeyword.value = "";
};

const selectCascadeCategory = (category: { name: string; code: string }) => {
  cascadeCategory.value = category;
  cascadeProduct.value = { key: "", label: "", productId: "" };
  cascadeStep.value = 2;
};

const selectCascadeProduct = (product: ProductOption) => {
  cascadeProduct.value = product;
  cascadeStep.value = 3;
};

const pickCascadeContract = async (item: AllContractOption) => {
  calcContract.value = {
    instrumentId: item.value,
    instrumentName: item.label,
    productId: item.productId,
  };
  closeCalcCascade();
  await loadCalcDetail(item.value);
};

const loadCalcDetail = async (instrumentId: string) => {
  if (!instrumentId || calcLoading.value) return;
  calcLoading.value = true;
  try {
    const res: any = await getContractCommission(instrumentId);
    if (res?.code === 0 && res.data) {
      calcDetail.value = res.data;
      calcContract.value = res.data;
    } else if (res?.msg) {
      uni.showToast({ title: res.msg, icon: "none" });
    }
  } catch (error) {
    console.error("获取合约手续费失败:", error);
    uni.showToast({ title: "获取计算数据失败", icon: "none" });
  } finally {
    calcLoading.value = false;
  }
};

const calcHeights = () => {
  uni.getSystemInfo({
    success: (res) => {
      const navH = isH5.value ? navbarHeight.value : 0;
      pageScrollHeight.value = Math.max(320, res.windowHeight - navH - 88);
    },
  });
};

const calcPopupHeights = () => {
  uni.getSystemInfo({
    success: (res) => {
      const popupH = Math.floor(res.windowHeight * 0.8);
      popupHeight.value = `${popupH}px`;
      // 头部 + 搜索 + 分类/步骤 + 安全区
      productScrollHeight.value = Math.max(200, popupH - 56 - 62 - 58 - 24);
      cascadeScrollHeight.value = Math.max(200, popupH - 56 - 58 - 62 - 24);
    },
  });
};

onMounted(async () => {
  try {
    const platform = uni.getDeviceInfo().platform;
    isH5.value = platform === "web";
  } catch {}
  productSelectorVisible.value = false;
  cascadeVisible.value = false;
  calcHeights();
  calcPopupHeights();
  loadProductOptions();
  fetchList();
});

onUnmounted(() => {
  if (searchTimer) clearTimeout(searchTimer);
});
</script>

<style lang="scss" scoped>
.commission-page {
  min-height: 100vh;
  background: #f5f6fa;
  display: flex;
  flex-direction: column;
}

.search-card {
  background: #fff;
  border-radius: 16rpx;
  padding: 16rpx 16rpx;
  margin: 8rpx;
  box-shadow: 0 4rpx 12rpx rgba(0, 0, 0, 0.06);
  border: 1rpx solid #e8eaed;
  flex-shrink: 0;
}

.search-row {
  display: flex;
  align-items: center;
  gap: 12rpx;
}

.search-item {
  flex: 1;
  min-width: 0;
}

.search-item-input {
  flex: 1.2;
}

.search-input {
  display: flex;
  align-items: center;
  gap: 8rpx;
  background: #f8f9fd;
  border-radius: 12rpx;
  padding: 16rpx 16rpx;
  border: 1rpx solid transparent;
}

.search-text,
.name-input {
  flex: 1;
  min-width: 0;
  font-size: 24rpx;
  color: #131722;
  font-weight: 500;
}

.search-text {
  overflow: hidden;
  white-space: nowrap;
  text-overflow: ellipsis;
}

.name-input {
  background: transparent;
  border: none;
}

.calc-btn {
  flex-shrink: 0;
  height: 68rpx;
  padding: 0 18rpx;
  border-radius: 12rpx;
  border: 1rpx solid #f5b21b;
  background: #fffbf0;
  display: inline-flex;
  align-items: center;
  gap: 6rpx;
}

.calc-text {
  font-size: 24rpx;
  color: #e8a018;
  font-weight: 600;
}

.page-scroll {
  flex: 1;
}

.tip-bar {
  padding: 8rpx 24rpx 4rpx;
  font-size: 20rpx;
  color: #9aa0a6;
}

.card-list {
  padding: 8rpx 12rpx 32rpx;
}

.fee-card {
  position: relative;
  background: #fff;
  border-radius: 20rpx;
  padding: 22rpx 22rpx 16rpx;
  margin-bottom: 16rpx;
  border: 1rpx solid #eef0f3;
  box-shadow: 0 8rpx 24rpx rgba(19, 23, 34, 0.04);
  overflow: hidden;

  &::before {
    content: "";
    position: absolute;
    left: 0;
    top: 0;
    bottom: 0;
    width: 8rpx;
    background: linear-gradient(180deg, #f5b21b 0%, #f7d37a 100%);
  }
}

.card-head {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 16rpx;
  padding-bottom: 16rpx;
  margin-bottom: 12rpx;
  border-bottom: 1rpx solid #f4f5f7;
}

.head-main {
  min-width: 0;
}

.name-row {
  display: flex;
  align-items: center;
  gap: 10rpx;
}

.contract-name {
  font-size: 30rpx;
  font-weight: 700;
  color: #1a1a2e;
}

.contract-badge {
  font-size: 20rpx;
  color: #8a6d1b;
  background: #fff6d9;
  border-radius: 8rpx;
  padding: 2rpx 10rpx;
}

.meta-row {
  margin-top: 8rpx;
  font-size: 20rpx;
  color: #9aa0a6;
}

.head-price {
  text-align: right;
  flex-shrink: 0;
}

.price-label {
  display: block;
  font-size: 20rpx;
  color: #9aa0a6;
}

.price-value {
  display: block;
  margin-top: 4rpx;
  font-size: 34rpx;
  font-weight: 700;
  color: #131722;
  font-variant-numeric: tabular-nums;
}

.section-block {
  padding: 8rpx 0 4rpx;
}

.section-label {
  display: flex;
  align-items: center;
  gap: 8rpx;
  margin-bottom: 10rpx;
  font-size: 22rpx;
  color: #6c757d;
  font-weight: 600;
}

.section-dot {
  width: 10rpx;
  height: 10rpx;
  border-radius: 50%;
}

.section-dot.margin {
  background: #f5b21b;
}

.section-dot.fee {
  background: #5b8def;
}

.split-grid {
  display: flex;
  gap: 12rpx;
}

.split-item {
  flex: 1;
  border-radius: 14rpx;
  padding: 12rpx 14rpx;
}

.split-item.long {
  background: #fff6f5;
}

.split-item.short {
  background: #f3faf6;
}

.split-top {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 8rpx;
}

.split-tag {
  font-size: 20rpx;
  font-weight: 600;
}

.split-item.long .split-tag,
.split-item.long .split-amount {
  color: #e74c3c;
}

.split-item.short .split-tag,
.split-item.short .split-amount {
  color: #27ae60;
}

.split-amount {
  font-size: 28rpx;
  font-weight: 700;
  font-variant-numeric: tabular-nums;
}

.split-rate {
  display: block;
  margin-top: 6rpx;
  font-size: 20rpx;
  color: #8b9299;
}

.fee-table {
  background: #f8f9fd;
  border-radius: 14rpx;
  padding: 4rpx 16rpx;
}

.fee-line {
  display: flex;
  align-items: center;
  gap: 12rpx;
  padding: 12rpx 0;
  border-bottom: 1rpx solid #eef0f3;

  &:last-child {
    border-bottom: none;
  }
}

.fee-key {
  width: 64rpx;
  font-size: 22rpx;
  color: #6c757d;
}

.fee-amount {
  flex: 1;
  font-size: 26rpx;
  font-weight: 700;
  color: #131722;
  font-variant-numeric: tabular-nums;
}

.fee-rate {
  font-size: 20rpx;
  color: #8b9299;
}

.empty-state,
.loading-wrap,
.no-result {
  padding: 80rpx 24rpx;
  text-align: center;
  color: #9aa0a6;
  font-size: 24rpx;
}

.empty-title {
  display: block;
  font-size: 28rpx;
  color: #6c757d;
  font-weight: 600;
}

.empty-desc {
  display: block;
  margin-top: 8rpx;
}

.loading-wrap {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 12rpx;
}

.calc-popup,
.cascade-popup,
.contract-picker-popup {
  display: flex;
  flex-direction: column;
  height: 100%;
  max-height: 100%;
  background: #fff;
  overflow: hidden;
  border-radius: 20rpx 20rpx 0 0;
}

.popup-header {
  flex-shrink: 0;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 24rpx 32rpx;
  border-bottom: 1px solid #e0e3eb;
  background: #ffffff;
  z-index: 10;
}

.popup-title {
  font-size: 32rpx;
  font-weight: 600;
  color: #131722;
}

.popup-close {
  padding: 8rpx;
  border-radius: 8rpx;
  background: #f8f9fd;
}

.search-section,
.picker-search {
  flex-shrink: 0;
  padding: 16rpx 32rpx;
  background: #ffffff;
  z-index: 9;
}

.search-box {
  display: flex;
  align-items: center;
  gap: 12rpx;
  background: #f8f9fd;
  border-radius: 8rpx;
  padding: 16rpx 20rpx;
}

.search-input-field {
  flex: 1;
  font-size: 28rpx;
  color: #131722;
  background: transparent;
  border: none;
  outline: none;
}

.contract-categories {
  flex-shrink: 0;
  padding: 16rpx 0 12rpx;
  background: #ffffff;
}

.category-tabs-scroll {
  width: 100%;
  white-space: nowrap;
}

.category-tabs {
  display: inline-flex;
  gap: 12rpx;
  padding: 0 32rpx;
}

.category-tab {
  flex-shrink: 0;
  padding: 16rpx 24rpx;
  background: #f8f9fd;
  border-radius: 8rpx;
  font-size: 26rpx;
  color: #787b86;
  white-space: nowrap;
}

.category-tab.active {
  background: #f5b21b;
  color: #ffffff;
  font-weight: 600;
}

.contract-list-section {
  flex: 1;
  min-height: 0;
  overflow: hidden;
}

.contract-scroll,
.cascade-scroll {
  height: 100%;
  -webkit-overflow-scrolling: touch;
}

.contract-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 20rpx 32rpx;
  border-bottom: 1px solid #f0f2f5;
}

.contract-item.selected {
  background: rgba(245, 178, 27, 0.04);
}

.contract-item:active {
  background: #f8f9fd;
}

.contract-main {
  display: flex;
  align-items: center;
  gap: 12rpx;
}

.c-name {
  font-size: 28rpx;
  color: #131722;
  font-weight: 500;
}

.c-code,
.c-exchange {
  font-size: 24rpx;
  color: #787b86;
}

.contract-action {
  margin-left: 16rpx;
}

.calc-body {
  flex: 1;
  min-height: 0;
  padding: 8rpx 24rpx 32rpx;
  box-sizing: border-box;
}

.calc-field,
.direction-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 18rpx 0;
}

.field-label {
  font-size: 24rpx;
  color: #6c757d;
}

.field-value {
  display: flex;
  align-items: center;
  gap: 8rpx;
  font-size: 26rpx;
  color: #131722;
  font-weight: 600;
}

.placeholder {
  color: #c0c4cc;
  font-weight: 400;
}

.cascade-steps {
  display: flex;
  align-items: center;
  padding: 16rpx 24rpx 8rpx;
  gap: 8rpx;
}

.step-item {
  display: flex;
  align-items: center;
  gap: 8rpx;
  min-width: 0;
}

.step-item.disabled {
  opacity: 0.45;
}

.step-num {
  width: 36rpx;
  height: 36rpx;
  border-radius: 50%;
  background: #f0f2f5;
  color: #8b9299;
  font-size: 20rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.step-item.active .step-num,
.step-item.done .step-num {
  background: #f5b21b;
  color: #fff;
}

.step-text {
  max-width: 140rpx;
  font-size: 22rpx;
  color: #8b9299;
  overflow: hidden;
  white-space: nowrap;
  text-overflow: ellipsis;
}

.step-item.active .step-text,
.step-item.done .step-text {
  color: #131722;
  font-weight: 600;
}

.step-line {
  flex: 1;
  height: 2rpx;
  background: #eceef2;
}

.lot-grid {
  display: flex;
  gap: 12rpx;
  margin: 8rpx 0 16rpx;
}

.lot-item {
  flex: 1;
}

.lot-stepper {
  margin-top: 10rpx;
  display: flex;
  align-items: center;
  height: 72rpx;
  background: #f8f9fd;
  border-radius: 14rpx;
  overflow: hidden;
  border: 1rpx solid #eef0f3;
}

.lot-btn {
  width: 56rpx;
  height: 72rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 36rpx;
  color: #131722;
  flex-shrink: 0;

  &:active {
    background: #fff6d9;
  }

  &.plus {
    color: #e8a018;
    font-weight: 600;
  }

  &.disabled {
    color: #cfd4da;
    pointer-events: none;
  }
}

.lot-input {
  flex: 1;
  min-width: 0;
  height: 72rpx;
  background: transparent;
  border: none;
  font-size: 28rpx;
  font-weight: 700;
  text-align: center;
  color: #131722;
}

.dir-tabs {
  display: flex;
  gap: 12rpx;
}

.dir-tab {
  padding: 8rpx 22rpx;
  border-radius: 28rpx;
  background: #f5f6fa;
  font-size: 24rpx;
  color: #666;
}

.dir-tab.active {
  background: #fff1f0;
  color: #e74c3c;
  font-weight: 600;
}

.dir-tab.short.active {
  background: #edf9f1;
  color: #27ae60;
}

.result-card {
  margin-top: 12rpx;
  background: #fffbf0;
  border: 1rpx solid #f5e3b3;
  border-radius: 16rpx;
  padding: 20rpx 20rpx 8rpx;
}

.result-head {
  margin-bottom: 8rpx;
}

.result-title {
  font-size: 26rpx;
  font-weight: 700;
  color: #1a1a2e;
}

.result-sub {
  display: block;
  margin-top: 4rpx;
  font-size: 20rpx;
  color: #9aa0a6;
}

.result-row {
  display: flex;
  justify-content: space-between;
  padding: 10rpx 0;
  font-size: 24rpx;
  color: #555;
}

.result-row.emphasis,
.result-row.total {
  font-weight: 700;
  color: #131722;
}

.result-row.cost {
  border-top: 1rpx dashed #f0d48a;
}

.result-money {
  color: #e8a018;
  font-variant-numeric: tabular-nums;
}

.calc-hint {
  margin-top: 16rpx;
  display: flex;
  flex-direction: column;
  gap: 6rpx;
  font-size: 20rpx;
  color: #9aa0a6;
}

:deep(.u-popup) {
  z-index: 10075 !important;
}

:deep(.u-popup__content) {
  position: relative !important;
  z-index: 1 !important;
}

:deep(.u-overlay) {
  z-index: 10070 !important;
}

:deep(.product-selector-popup),
:deep(.cascade-selector-popup) {
  height: 80vh !important;
  max-height: 80vh !important;

  .u-popup__content {
    height: 80vh !important;
    max-height: 80vh !important;
    overflow: hidden !important;
  }
}

// #ifdef H5
@media screen and (min-width: 768px) {
  .commission-page.device-tablet,
  .commission-page.device-desktop {
    max-width: 780px;
    margin: 0 auto;
  }
}
// #endif
</style>
