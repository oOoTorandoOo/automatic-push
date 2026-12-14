<template>
  <pc-layout>
  <view class="xbg-page-fill col">
    <xbg-nav :title="t('mine.settings')" back center />
    <scroll-view scroll-y class="body">
      <view class="pad">
        <view class="xbg-muted14" style="margin-bottom:24rpx;">{{ t('mine.settingsLocalOnly') }}</view>
        <view class="xbg-field">
          <view class="xbg-label">{{ t('mine.locale') }}</view>
          <view class="seg">
            <view class="opt" :class="{ on: locale==='zh-Hans' }" @click="locale='zh-Hans'">{{ t('mine.langZh') }}</view>
            <view class="opt" :class="{ on: locale==='en' }" @click="locale='en'">{{ t('mine.langEn') }}</view>
          </view>
        </view>
        <view class="xbg-field">
          <view class="xbg-label">{{ t('mine.timezone') }}</view>
          <input class="xbg-input" v-model="timezone" />
        </view>
      </view>
    </scroll-view>
    <view class="xbg-actions-bar">
      <view class="xbg-btn" @click="onSave">{{ t('common.save') }}</view>
    </view>
  </view>
  </pc-layout>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import { useI18n } from 'vue-i18n'
import XbgNav from '@/components/xbg/xbg-nav.vue'
import { errMessage, mineApi } from '@/api/xbg'
import { applyLocale, getStoredLocale } from '@/locale'
import { toast } from '@/utils/xbg'

const TZ_KEY = 'xbg_timezone'
const { t } = useI18n()
const locale = ref('zh-Hans')
const timezone = ref('Asia/Shanghai')

onLoad(async () => {
  locale.value = getStoredLocale()
  const localTz = uni.getStorageSync(TZ_KEY)
  timezone.value = localTz || 'Asia/Shanghai'
  try {
    const p = await mineApi.profile()
    if (p?.timezone && !localTz) timezone.value = p.timezone
  } catch (e) {
    console.warn(errMessage(e))
  }
})

function onSave() {
  applyLocale(locale.value)
  uni.setStorageSync(TZ_KEY, timezone.value || 'Asia/Shanghai')
  toast(t('mine.settingsLocalOnly'))
}
</script>

<style scoped>
.col { display: flex; flex-direction: column; height: 100vh; }
.body { flex: 1; height: 0; }
.pad { padding: 32rpx; }
.seg { display: flex; gap: 12rpx; }
.opt { flex: 1; height: 72rpx; display: flex; align-items: center; justify-content: center; font-size: 26rpx; color: #787b86; background: #f5f7fa; border-radius: 12rpx; }
.opt.on { background: #131722; color: #ffffff; }
</style>
<style>page { background: #f5f7fa; }</style>
