<template>
  <pc-layout>
  <view class="xbg-page-fill col">
    <xbg-nav :title="t('publish.preview')" back center />
    <scroll-view scroll-y class="body">
      <view v-if="data" class="pad">
        <view class="xbg-muted14" style="margin-bottom:24rpx;">{{ t('publish.previewLead') }}</view>
        <view class="xbg-kicker">
          {{ data.isPublic ? t('publish.publicLabel') : t('publish.privateLabel') }}
          <text v-if="data.scheduledTime"> · {{ t('publish.methodSchedule') }} {{ formatDateTime(data.scheduledTime) }}</text>
        </view>
        <view class="xbg-h1" style="margin: 8rpx 0 24rpx;">{{ data.title }}</view>
        <view class="xbg-body16 article">{{ data.contentSnapshot || data.body }}</view>
        <view class="xbg-label" style="margin-top:40rpx;">{{ t('publish.targetAccounts') }}</view>
        <view v-for="a in data.platforms || []" :key="a.id" class="xbg-plat">
          <view class="plat-top">
            <text class="plat-name">{{ (a.platformCode || 'X') + ' · ' + (a.platformUsername || '') }}</text>
            <xbg-pill :text="a.statusName || platLabel(a.status)" :tone="platTone(a.status)" :icon="platIcon(a.status)" />
          </view>
        </view>
      </view>
    </scroll-view>
  </view>
  </pc-layout>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import { useI18n } from 'vue-i18n'
import XbgNav from '@/components/xbg/xbg-nav.vue'
import XbgPill from '@/components/xbg/xbg-pill.vue'
import { errMessage, publishApi } from '@/api/xbg'
import type { PublishPreviewVO } from '@/api/xbg'
import { formatDateTime, toast } from '@/utils/xbg'

const { t } = useI18n()
const data = ref<PublishPreviewVO | null>(null)

onLoad(async (q: any) => {
  try {
    data.value = await publishApi.preview(Number(q?.id || q?.jobId || 0))
  } catch (e) {
    toast(errMessage(e))
  }
})

function platLabel(s: number) {
  return ['待发布', '发布中', '成功', '失败', '已取消', '死信'][s] || ''
}
function platTone(s: number) {
  return s === 2 ? 'ok' : s === 3 || s === 5 ? 'bad' : ''
}
function platIcon(s: number) {
  return s === 2 ? 'check-circle' : s === 3 || s === 5 ? 'close-circle' : 'circle'
}
</script>

<style scoped>
.col { display: flex; flex-direction: column; height: 100vh; }
.body { flex: 1; height: 0; background: #FFFFFF; }
.pad { padding: 32rpx; }
.article { white-space: pre-wrap; }
.plat-top { display: flex; align-items: center; justify-content: space-between; }
.plat-name { font-size: 30rpx; font-weight: 600; }
</style>
<style>
page { background: #FFFFFF; }
</style>
