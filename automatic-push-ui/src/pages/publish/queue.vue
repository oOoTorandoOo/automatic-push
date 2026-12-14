<template>
  <pc-layout>
  <view class="xbg-page-fill col">
    <xbg-nav :title="t('publish.queue')" back center />
    <view class="body">
      <z-paging
        ref="pagingRef"
        v-model="list"
        :fixed="false"
        :lower-threshold="120"
        :show-loading-more-no-more-view="list.length > 0"
        :loading-more-loading-text="t('common.loadingMore')"
        :loading-more-no-more-text="t('common.noMore')"
        :loading-more-fail-text="t('common.loadFailed')"
        :refresher-default-text="t('common.refreshing')"
        :refresher-pulling-text="t('common.refreshing')"
        :refresher-refreshing-text="t('common.refreshing')"
        :refresher-complete-text="''"
        refresher-theme-style="black"
        loading-more-theme-style="black"
        bg-color="#f5f7fa"
        @query="onQuery"
      >
        <view v-for="item in list" :key="item.id" class="xbg-item" @click="open(item.id)">
          <view class="xbg-item-title">{{ item.title }}</view>
          <view class="xbg-item-meta">
            <xbg-pill :text="item.statusName || jobLabel(item.status)" :tone="item.status===2?'ok':(item.status===3||item.status===5?'bad':'')" />
            <text>{{ item.publishType === 2 ? t('publish.methodSchedule') : t('publish.methodNow') }}</text>
            <text v-if="item.scheduledTime">{{ formatDateTime(item.scheduledTime) }}</text>
          </view>
        </view>
        <template #empty>
          <xbg-empty :text="t('publish.queueEmpty')" />
        </template>
      </z-paging>
    </view>
  </view>
  </pc-layout>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { useI18n } from 'vue-i18n'
import XbgNav from '@/components/xbg/xbg-nav.vue'
import XbgEmpty from '@/components/xbg/xbg-empty.vue'
import XbgPill from '@/components/xbg/xbg-pill.vue'
import { batchHasMore, errMessage, publishApi } from '@/api/xbg'
import { formatDateTime, toast } from '@/utils/xbg'

const { t } = useI18n()
const pagingRef = ref<any>()
const list = ref<any[]>([])

async function onQuery(pageNo: number, pageSize: number) {
  try {
    const res = await publishApi.pageJobs({ current: pageNo, size: pageSize, tab: 'all' })
    const records = res?.records || []
    pagingRef.value?.completeByNoMore(records, !batchHasMore(records, pageSize))
  } catch (e) {
    pagingRef.value?.complete(false)
    toast(errMessage(e))
  }
}
function jobLabel(s: number) {
  return ['待发布', '发布中', '成功', '失败', '已取消', '死信'][s] || ''
}
function open(id: number) {
  uni.navigateTo({ url: `/pages/publish/detail?id=${id}` })
}
</script>

<style scoped>
.col { display: flex; flex-direction: column; height: 100vh; }
.body { flex: 1; height: 0; }
</style>
<style>
page { background: #f5f7fa; }
</style>
