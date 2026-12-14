<template>
  <pc-layout>
  <view class="xbg-page-fill col">
    <xbg-nav :title="t('mine.plans')" back center />
    <scroll-view scroll-y class="body">
      <view class="pad">
        <!-- 当前订阅 / 试用状态 -->
        <view class="status-card" v-if="sub">
          <view class="status-top">
            <view class="xbg-kicker">{{ t('mine.currentPlan') }}</view>
            <xbg-pill v-if="isTrialSub" :text="t('mine.plansTrialBadge')" tone="warn" />
            <xbg-pill v-else-if="isActiveSub" :text="t('mine.plansActiveBadge')" tone="ok" icon="check" />
          </view>
          <view class="status-name">{{ sub.planName || t('mine.memberCreator') }}</view>
          <view class="xbg-muted14" v-if="sub.endTime">{{ t('mine.memberUntil', { date: formatInTz(sub.endTime, tz) }) }}</view>
          <view class="xbg-muted14" v-if="subStatusText">{{ subStatusText }}</view>
        </view>

        <view class="status-card" v-if="quota">
          <view class="xbg-label">{{ t('mine.quota') }}</view>
          <view class="qrow">
            <text>{{ t('mine.publishQuota') }}</text>
            <text>{{ quota.publishUsed ?? 0 }} / {{ quota.publishLimit ?? 0 }}</text>
          </view>
          <view class="xbg-bar"><view class="xbg-bar-i" :style="{ width: pct(quota.publishUsed, quota.publishLimit) }" /></view>
          <view class="qrow" style="margin-top:24rpx;">
            <text>{{ t('mine.aiQuota') }}</text>
            <text>{{ quota.aiUsed ?? 0 }} / {{ quota.aiLimit ?? 0 }}</text>
          </view>
          <view class="xbg-bar"><view class="xbg-bar-i" :style="{ width: pct(quota.aiUsed, quota.aiLimit) }" /></view>
        </view>

        <!-- 周期切换：仅月/年，不含试用 -->
        <view class="period-wrap">
          <view class="period-seg">
            <view class="period-opt" :class="{ on: period === 'month' }" @click="period = 'month'">{{ t('mine.month') }}</view>
            <view class="period-opt" :class="{ on: period === 'year' }" @click="period = 'year'">{{ t('mine.year') }}</view>
          </view>
          <view v-if="period === 'year'" class="year-note">{{ yearNoteText }}</view>
        </view>

        <view v-if="catalogError" class="xbg-muted14" style="margin-bottom:16rpx;">{{ catalogError }}</view>
        <view v-if="catalogLoaded && !tierCards.length && !catalogError" class="xbg-muted14" style="margin-bottom:16rpx;">{{ t('mine.plansEmpty') }}</view>

        <view class="tier-grid">
          <view v-for="card in tierCards" :key="card.key" class="tier-card" :class="{ current: card.isCurrent }">
            <view class="tier-head">
              <view class="tier-name">{{ card.title }}</view>
              <xbg-pill v-if="card.isCurrent" :text="t('mine.plansCurrentBadge')" tone="ok" icon="check" />
            </view>
            <view v-if="card.tagline" class="tier-tagline">{{ card.tagline }}</view>
            <view class="tier-price">
              <text class="price-num">{{ card.priceLabel }}</text>
              <text class="price-unit">{{ card.periodLabel }}</text>
            </view>
            <view class="feat" v-for="(f, idx) in card.features" :key="idx">
              <text class="tick">✓</text>
              <text class="feat-t">{{ f }}</text>
            </view>
            <view class="xbg-btn tier-btn" @click="onSubscribe(card)">{{ subscribeLabel(card) }}</view>
          </view>
        </view>

        <view class="xbg-tiny billing">{{ t('mine.billingNote') }}</view>
        <view class="xbg-tiny billing">{{ t('mine.plansPayHint') }}</view>
      </view>
    </scroll-view>
  </view>
  </pc-layout>
</template>

<script setup lang="ts">
import { computed, ref } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import { useI18n } from 'vue-i18n'
import XbgNav from '@/components/xbg/xbg-nav.vue'
import XbgPill from '@/components/xbg/xbg-pill.vue'
import { errMessage, mineApi, plansApi } from '@/api/xbg'
import type { MineQuotaVO, MineSubscriptionVO, PlanContent, PlanVO } from '@/api/xbg'
import { appleIAPVerify, CASHIER_ORDER_PARAMS_KEY, navigateToPaySuccess } from '@/api/pay'
import { usePayment } from '@/composables/usePayment'
import { formatInTz, toast } from '@/utils/xbg'

type PeriodMode = 'month' | 'year'

type TierCard = {
  key: string
  plan: PlanVO
  tier: string
  title: string
  tagline: string
  priceLabel: string
  periodLabel: string
  features: string[]
  isCurrent: boolean
  yearPayMonths?: number
}

const { t } = useI18n()
const payment = usePayment()
const sub = ref<MineSubscriptionVO | null>(null)
const quota = ref<MineQuotaVO | null>(null)
const plans = ref<PlanVO[]>([])
const period = ref<PeriodMode>('month')
const catalogLoaded = ref(false)
const catalogError = ref('')
const tz = 'Asia/Shanghai'

const TIER_ORDER = ['creator', 'pro', 'studio']

onShow(() => { load() })

async function load() {
  catalogError.value = ''
  try {
    const [s, q] = await Promise.all([
      mineApi.subscription().catch(() => null),
      mineApi.quota().catch(() => null)
    ])
    sub.value = s
    quota.value = q
  } catch (e) {
    toast(errMessage(e))
  }
  try {
    const list = await plansApi.list()
    plans.value = Array.isArray(list) ? list : []
    catalogError.value = ''
  } catch (e) {
    plans.value = []
    catalogError.value = errMessage(e, t('mine.plansLoadFailed'))
  } finally {
    catalogLoaded.value = true
  }
}

const isTrialSub = computed(() => {
  if (!sub.value) return false
  if (sub.value.planType === 0) return true
  const code = (sub.value.planCode || '').toLowerCase()
  return code === 'trial' || code.includes('trial')
})

const isActiveSub = computed(() => {
  if (!sub.value) return false
  return sub.value.status === 0 || sub.value.status === 1
})

const subStatusText = computed(() => {
  const s = sub.value?.status
  if (s == null) return ''
  const map: Record<number, string> = {
    0: t('mine.plansStatusTrial'),
    1: t('mine.plansStatusActive'),
    2: t('mine.plansStatusExpired'),
    3: t('mine.plansStatusCanceled'),
    4: t('mine.plansStatusPaused')
  }
  return map[s] || String(s)
})

const yearNoteText = computed(() => {
  const months = tierCards.value.find((c) => c.yearPayMonths)?.yearPayMonths || 10
  return t('mine.yearNote', { months, bonus: Math.max(0, 12 - Number(months)) })
})

const PAID_PLAN_TYPE: Record<number, string> = {
  1: 'creator',
  2: 'pro',
  3: 'studio'
}

const tierCards = computed<TierCard[]>(() => {
  const wantPeriod = period.value === 'month' ? 1 : 2
  const paid = plans.value
    .filter((p) => PAID_PLAN_TYPE[Number(p.planType)] && Number(p.periodType) === wantPeriod)
    .slice()
    .sort((a, b) => (Number(a.sortOrder) || 0) - (Number(b.sortOrder) || 0))

  const byTier = new Map<string, PlanVO>()
  for (const p of paid) {
    const content = parseContent(p.content)
    const tier = PAID_PLAN_TYPE[Number(p.planType)] || String(content.tier || inferTier(p.planCode) || '').toLowerCase()
    if (!tier || tier === 'trial') continue
    if (!byTier.has(tier)) byTier.set(tier, p)
  }

  const orderedTiers = [
    ...TIER_ORDER.filter((x) => byTier.has(x)),
    ...[...byTier.keys()].filter((x) => !TIER_ORDER.includes(x))
  ]

  return orderedTiers.map((tier) => {
    const plan = byTier.get(tier)!
    const content = parseContent(plan.content)
    const features = buildFeatures(plan, content)
    return {
      key: String(plan.id || plan.planCode || tier),
      plan,
      tier,
      title: tierTitle(tier, plan.planName),
      tagline: content.tagline || '',
      priceLabel: formatPrice(payableAmount(plan), plan.currency),
      periodLabel: period.value === 'year' ? t('mine.plansPerYear') : t('mine.plansPerMonth'),
      features,
      isCurrent: isCurrentPlan(plan),
      yearPayMonths: content.yearPayMonths
    }
  })
})

/**
 * content 双形态：已解析对象直接用；字符串先安全 parse。
 * 解析失败、空值或非对象（如 JSON 数组）则忽略派生字段，售价/配额仍用列值。
 */
function parseContent(raw: PlanVO['content']): PlanContent {
  if (raw == null || raw === '') return {}
  let value: unknown = raw
  if (typeof value === 'string') {
    const text = value.trim()
    if (!text) return {}
    try {
      value = JSON.parse(text)
    } catch {
      return {}
    }
  }
  if (value && typeof value === 'object' && !Array.isArray(value)) {
    return value as PlanContent
  }
  return {}
}

function inferTier(planCode?: string) {
  const code = (planCode || '').toLowerCase()
  if (code.startsWith('creator')) return 'creator'
  if (code.startsWith('pro')) return 'pro'
  if (code.startsWith('studio')) return 'studio'
  if (code.startsWith('trial')) return 'trial'
  return ''
}

function tierTitle(tier: string, planName?: string) {
  const key = `mine.tier_${tier}`
  const mapped = t(key)
  if (mapped && mapped !== key) return mapped
  if (planName) return planName.replace(/月卡|年卡/g, '').trim() || planName
  return planName || tier
}

function formatPrice(amount?: number | string, currency?: string) {
  if (amount == null || amount === '') return '—'
  const n = typeof amount === 'number' ? amount : Number(amount)
  if (Number.isNaN(n)) return String(amount)
  const cur = (currency || 'CNY').toUpperCase()
  const prefix = cur === 'CNY' || cur === 'RMB' ? '¥' : `${cur} `
  if (Number.isInteger(n)) return `${prefix}${n}`
  return `${prefix}${n.toFixed(2).replace(/\.00$/, '')}`
}

function buildFeatures(plan: PlanVO, content: PlanContent) {
  const list: string[] = []
  // 售价与配额以列值为准
  if (plan.quotaPublishMonth != null || plan.quotaAiMonth != null) {
    list.push(t('mine.plansFeatQuota', {
      publish: plan.quotaPublishMonth ?? 0,
      ai: plan.quotaAiMonth ?? 0,
      scope: content.quotaScope === 'period' ? t('mine.plansScopePeriod') : t('mine.plansScopeMonth')
    }))
  }
  if (plan.quotaAccount != null) {
    list.push(t('mine.plansFeatAccounts', { n: plan.quotaAccount }))
  }
  if (plan.quotaSource != null) {
    list.push(t('mine.plansFeatSources', { n: plan.quotaSource }))
  }
  const feats = Array.isArray(content.features) ? content.features : []
  for (const f of feats) {
    const text = String(f || '').trim()
    if (text) list.push(text)
  }
  return list
}

function isCurrentPlan(plan: PlanVO) {
  if (!sub.value) return false
  if (sub.value.planId != null && plan.id != null && Number(sub.value.planId) === Number(plan.id)) return true
  const a = (sub.value.planCode || '').toLowerCase()
  const b = (plan.planCode || '').toLowerCase()
  return !!a && !!b && a === b
}

function subscribeLabel(card: TierCard) {
  if (card.isCurrent) return t('mine.plansCurrentBadge')
  return t('mine.plansSubscribe')
}

function payableAmount(plan: PlanVO) {
  const discount = toNumber(plan.discountPrice)
  if (discount != null && discount > 0) return discount
  return toNumber(plan.priceAmount) || 0
}

function toNumber(value?: number | string) {
  if (value == null || value === '') return null
  const n = typeof value === 'number' ? value : Number(value)
  return Number.isNaN(n) ? null : n
}

function periodCode(plan: PlanVO) {
  return Number(plan.periodType) === 2 ? 'yearly' : 'monthly'
}

function onSubscribe(card: TierCard) {
  if (card.isCurrent || payment.isPaymentProcessing.value) return
  const amount = payableAmount(card.plan)
  if (amount <= 0) {
    toast(t('mine.plansPayNotReady'))
    return
  }
  // #ifdef APP-PLUS
  if (payment.isIOSNativeApp()) {
    startApplePay(card, amount)
    return
  }
  // #endif
  openCashier(card, amount)
}

function openCashier(card: TierCard, amount: number) {
  const plan = card.plan
  const params = {
    planId: plan.id,
    planCode: plan.planCode,
    planName: card.title,
    planType: plan.planType,
    period: periodCode(plan),
    amount,
    originalAmount: toNumber(plan.priceAmount) || amount,
    discount: 1,
    orderType: 'MEMBERSHIP_SUBSCRIBE',
    description: `${card.title}${period.value === 'year' ? '年付' : '月付'}`,
    returnUrl: '/pages/mine/plans',
    returnLabel: t('mine.plans'),
    needOpenId: true,
    apiPrefix: '/plan'
  }
  uni.setStorageSync(CASHIER_ORDER_PARAMS_KEY, JSON.stringify(params))
  uni.navigateTo({ url: '/packages2/pages/payment/cashier' })
}

async function startApplePay(card: TierCard, amount: number) {
  const productId = (card.plan.ipaCode || '').trim()
  if (!productId) {
    toast(t('mine.plansAppleMissing'))
    return
  }
  const plan = card.plan
  payment.isPaymentProcessing.value = true
  try {
    await payment.handleAppleIAPPayment(
      productId,
      appleIAPVerify,
      {
        category: 1,
        planId: plan.id,
        planCode: plan.planCode,
        planName: card.title,
        planType: plan.planType,
        period: periodCode(plan),
        amount,
        originalAmount: toNumber(plan.priceAmount) || amount,
        orderType: 'MEMBERSHIP_SUBSCRIBE',
        description: `${card.title}${period.value === 'year' ? '年付' : '月付'}`
      },
      {
        onSuccess: (orderId) => {
          navigateToPaySuccess('MEMBERSHIP_SUBSCRIBE', {
            orderId,
            returnUrl: '/pages/mine/plans',
            returnLabel: t('mine.plans')
          })
        },
        onFail: (error) => {
          const message = error?.message || error?.errMsg || t('mine.plansPayNotReady')
          if (String(message).toLowerCase().includes('cancel')) return
          toast(String(message))
        },
        onCancel: () => toast(t('mine.plansPayCanceled'))
      }
    )
  } catch {
    // 失败提示已在 onFail 中给出
  } finally {
    payment.isPaymentProcessing.value = false
  }
}

function pct(used?: number, total?: number) {
  if (!total) return '0%'
  return Math.min(100, Math.round(((used || 0) / total) * 100)) + '%'
}
</script>

<style scoped>
.col { display: flex; flex-direction: column; height: 100vh; }
.body { flex: 1; height: 0; background: #FAFAFA; margin-bottom: auto;}
.pad { padding: 32rpx; padding-bottom: 64rpx; }

.status-card {
  background: #FFFFFF;
  border: 1rpx solid #E4E4E7;
  padding: 28rpx;
  margin-bottom: 24rpx;
}
.status-top { display: flex; align-items: center; gap: 12rpx; margin-bottom: 8rpx; }
.status-name { font-size: 36rpx; font-weight: 600; color: #09090B; margin-bottom: 8rpx; }
.qrow { display: flex; justify-content: space-between; font-size: 28rpx; margin: 16rpx 0 8rpx; color: #18181B; }

.period-wrap { margin: 8rpx 0 28rpx; }
.period-seg {
  display: flex;
  background: #FFFFFF;
  border: 1rpx solid #E4E4E7;
  padding: 6rpx;
  border-radius: 999rpx;
  max-width: 480rpx;
  margin: 0 auto;
}
.period-opt {
  flex: 1;
  min-height: 64rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 26rpx;
  color: #475569;
  border-radius: 999rpx;
}
.period-opt.on { background: #18181B; color: #FFFFFF; }
.year-note { text-align: center; margin-top: 16rpx; font-size: 24rpx; color: #71717A; }

.tier-grid { display: flex; flex-direction: column; gap: 24rpx; }
.tier-card {
  background: #FFFFFF;
  border: 1rpx solid #E4E4E7;
  padding: 32rpx;
}
.tier-card.current { border-color: #09090B; }
.tier-head { display: flex; align-items: center; justify-content: space-between; gap: 12rpx; margin-bottom: 8rpx; }
.tier-name { font-size: 34rpx; font-weight: 600; color: #09090B; }
.tier-tagline { font-size: 26rpx; color: #71717A; margin-bottom: 20rpx; }
.tier-price { display: flex; align-items: baseline; gap: 12rpx; margin-bottom: 28rpx; }
.price-num { font-size: 56rpx; font-weight: 700; color: #09090B; line-height: 1.1; }
.price-unit { font-size: 24rpx; color: #71717A; }
.feat { display: flex; gap: 12rpx; margin-bottom: 14rpx; }
.tick { color: #09090B; font-size: 26rpx; line-height: 1.4; }
.feat-t { flex: 1; font-size: 26rpx; color: #18181B; line-height: 1.45; }
.tier-btn { margin-top: 28rpx; }
.billing { margin-top: 16rpx; color: #A1A1AA; }

@media (min-width: 900px) {
  .tier-grid { flex-direction: row; align-items: stretch; }
  .tier-card { flex: 1; min-width: 0; }
}
</style>
<style>
page { background: #FAFAFA; }
</style>
