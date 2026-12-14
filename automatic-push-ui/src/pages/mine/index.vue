<template>
  <pc-layout>
  <view class="xbg-page-fill col">
    <xbg-nav :title="t('mine.title')" center />
    <scroll-view scroll-y class="body" :style="{ marginBottom: tabH + 'px' }" @scrolltolower="noop">
      <view v-if="profile" class="me">
        <view class="hero" @click="go('/pages/mine/plans')">
          <view class="profile">
            <view class="avatar">{{ avatarText }}</view>
            <view class="grow">
              <text class="name">{{ profile.nickname }}</text>
              <view class="name-row">
                <text class="plan">{{ planLabel }}</text>
                <text v-if="expireText" class="expire">{{ expireText }}</text>
              </view>
            </view>
          </view>
          <view class="stats">
            <view class="stat">
              <text class="stat-num">{{ profile.quota?.publishUsed ?? 0 }}/{{ profile.quota?.publishLimit ?? 0 }}</text>
              <text class="stat-lab">{{ t('mine.sendQuota') }}</text>
            </view>
            <view class="stat">
              <text class="stat-num">{{ profile.quota?.aiUsed ?? 0 }}/{{ profile.quota?.aiLimit ?? 0 }}</text>
              <text class="stat-lab">{{ t('mine.aiQuota') }}</text>
            </view>
            <view class="stat">
              <text class="stat-num">{{ profile.points ?? 0 }}</text>
              <text class="stat-lab">{{ t('mine.points') }}</text>
            </view>
          </view>
        </view>

        <view class="xbg-section-lab">{{ t('mine.groupContent') }}</view>
        <view class="mod">
          <view class="xbg-cell" @click="go('/pages/mine/sources')">
            <xbg-icon name="list" :size="18" />
            <view class="grow">
              <view>{{ t('mine.mySources') }}</view>
              <!-- <view class="xbg-cell-sub">{{ t('mine.mySourcesSub') }}</view> -->
            </view>
            <xbg-icon name="caret-right" :size="16" />
          </view>
          <view class="xbg-cell" @click="goPool">
            <xbg-icon name="pencil" :size="18" />
            <view class="grow">
              <view>{{ t('mine.myPool') }}</view>
              <!-- <view class="xbg-cell-sub">{{ t('mine.myPoolSub') }}</view> -->
            </view>
            <xbg-icon name="caret-right" :size="16" />
          </view>
          <view class="xbg-cell" @click="goPublished">
            <xbg-icon name="send" :size="18" />
            <view class="grow">
              <view>{{ t('mine.myPublished') }}</view>
              <!-- <view class="xbg-cell-sub">{{ t('mine.myPublishedSub') }}</view> -->
            </view>
            <xbg-icon name="caret-right" :size="16" />
          </view>
          <view class="xbg-cell last" @click="go('/pages/mine/bindings')">
            <xbg-icon name="link" :size="18" />
            <view class="grow">
              <view>{{ t('mine.myBindings') }}</view>
              <!-- <view class="xbg-cell-sub">{{ t('mine.myBindingsSub') }}</view> -->
            </view>
            <xbg-icon name="caret-right" :size="16" />
          </view>
        </view>

        <view class="xbg-section-lab">{{ t('mine.groupSettings') }}</view>
        <view class="tools">
          <view class="tool" @click="go('/pages/mine/settings')">
            <xbg-icon name="sliders" :size="22" />
            <text class="tool-text">{{ t('mine.settings') }}</text>
          </view>
          <view class="tool" @click="go('/pages/mine/messages')">
            <xbg-icon name="bell" :size="22" />
            <text class="tool-text">{{ t('mine.toolMessages') }}</text>
          </view>
          <view class="tool" @click="goFeedback">
            <xbg-icon name="chat" :size="22" />
            <text class="tool-text">{{ t('mine.toolFeedback') }}</text>
          </view>
          <view class="tool" @click="goService">
            <xbg-icon name="question" :size="22" />
            <text class="tool-text">{{ t('mine.toolService') }}</text>
          </view>
        </view>

        <view class="footer-info">
          <text class="footer-text" @click="goFeedback">{{ t('mine.footerFeedback') }}</text>
          <text class="footer-divider">•</text>
          <text class="footer-text" @click="goAbout">{{ t('mine.footerAbout') }}</text>
        </view>
      </view>
    </scroll-view>
    <xbg-tabbar active="mine" />
  </view>
  </pc-layout>
</template>

<script setup lang="ts">
import { computed, ref } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import { useI18n } from 'vue-i18n'
import XbgNav from '@/components/xbg/xbg-nav.vue'
import XbgTabbar from '@/components/xbg/xbg-tabbar.vue'
import XbgIcon from '@/components/xbg/xbg-icon.vue'
import { errMessage, mineApi } from '@/api/xbg'
import type { MineProfileVO } from '@/api/xbg'
import { contactCustomerService } from '@/utils/customerService'
import { formatInTz, tabbarHeight, toast } from '@/utils/xbg'

const { t } = useI18n()
const profile = ref<MineProfileVO | null>(null)
const tabH = computed(() => tabbarHeight())
const avatarText = computed(() => (profile.value?.nickname || '小').slice(0, 1))
const expireText = computed(() => {
  const d = formatInTz(profile.value?.subscription?.endTime || profile.value?.memberExpireTime, profile.value?.timezone || 'Asia/Shanghai')
  return d ? t('mine.memberUntil', { date: d }) : ''
})
const planLabel = computed(() => profile.value?.subscription?.planName || t('mine.freeCreator'))

onShow(() => { load() })
async function load() {
  try { profile.value = await mineApi.profile() }
  catch (e) { toast(errMessage(e)) }
}
function go(url: string) { uni.navigateTo({ url }) }
function goPool() {
  uni.setStorageSync('xbg_create_filter', '0')
  uni.redirectTo({ url: '/pages/create/index' })
}
function goPublished() {
  uni.redirectTo({ url: '/pages/publish/index' })
}
function goFeedback() {
  uni.navigateTo({ url: '/packages/pages/feedback/index' })
}
function goAbout() {
  uni.navigateTo({ url: '/packages2/pages/user/about' })
}
function goService() {
  contactCustomerService()
}
function noop() {}
</script>

<style scoped>
.col { display: flex; flex-direction: column; height: 100vh; background: #f5f7fa; }
.body { flex: 1; height: 0; }
.hero {
  margin: 24rpx 28rpx 8rpx;
  padding: 32rpx 28rpx 28rpx;
  background: #ffffff;
  border-radius: 16rpx;
}
.profile { display: flex; gap: 24rpx; align-items: center; }
.avatar {
  width: 96rpx;
  height: 96rpx;
  border-radius: 50%;
  background: #131722;
  color: #ffffff;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 36rpx;
  font-weight: 600;
}
.name { font-size: 34rpx; font-weight: 600; color: #131722; }
.name-row { display: flex; align-items: center; gap: 12rpx; margin-top: 8rpx; flex-wrap: wrap; }
.plan {
  padding: 4rpx 12rpx;
  border-radius: 8rpx;
  background: #e8e8e8;
  color: #131722;
  font-size: 22rpx;
}
.expire { font-size: 22rpx; color: #787b86; }
.stats {
  display: flex;
  margin-top: 28rpx;
  padding-top: 24rpx;
  border-top: 1rpx solid #f0f2f5;
}
.stat { flex: 1; display: flex; flex-direction: column; align-items: center; gap: 8rpx; }
.stat-num { font-size: 30rpx; font-weight: 600; color: #131722; }
.stat-lab { font-size: 22rpx; color: #787b86; }
.mod { background: #ffffff; padding: 0 28rpx; margin: 0 28rpx; border-radius: 16rpx; }
.xbg-cell.last { border-bottom: 0; }
.grow { flex: 1; }
.tools {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16rpx;
  margin: 0 28rpx;
}
.tool {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 12rpx;
  padding: 28rpx 8rpx;
  border-radius: 12rpx;
  background: #ffffff;
}
.tool-text { font-size: 26rpx; color: #131722; }
.footer-info {
  display: flex;
  justify-content: center;
  align-items: center;
  margin: 40rpx 0 24rpx;
}
.footer-text { font-size: 24rpx; color: #787b86; margin: 0 20rpx; }
.footer-divider { color: #e0e3eb; font-size: 26rpx; }
</style>
<style>
page { background: #f5f7fa; }
</style>
