<template>
  <pc-layout>
  <view class="xbg-page-fill col">
    <xbg-nav :title="t('publish.title')" center>
      <template #right>
        <view class="xbg-nav-link" @click="goQueue">{{ t('publish.queue') }}</view>
      </template>
    </xbg-nav>
    <view class="body" :style="{ marginBottom: tabH + 'px' }">
      <z-paging
        ref="pagingRef"
        v-model="list"
        :fixed="false"
        :auto-show-back-to-top="false"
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
        :paging-style="{ background: '#f5f7fa' }"
        @query="onQuery"
      >
        <template #top>
          <xbg-chips :items="chipItems" v-model="tab" @update:modelValue="onFilter" />
        </template>
        <view v-for="item in list" :key="item.id" class="xbg-item" @click="openDetail(item.id)">
          <view class="xbg-item-title">{{ item.title }}</view>
          <view class="xbg-item-meta">
            <xbg-pill
              :text="statusLabel(item)"
              :tone="statusTone(item)"
              :icon="statusIcon(item)"
            />
            <!-- <text v-if="item.platforms?.[0]?.platformUsername">
              {{ (item.platformCode || 'X') + ' · ' + item.platforms[0].platformUsername }}
            </text> -->
          </view>
        </view>
        <template #empty>
          <xbg-empty :text="t('publish.empty')" :action="t('publish.goCreate')" @action="goCreate" />
        </template>
      </z-paging>
    </view>
    <xbg-tabbar active="publish" />
  </view>
  </pc-layout>
</template>

<script setup lang="ts">
import { computed, ref } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import { useI18n } from 'vue-i18n'
import XbgNav from '@/components/xbg/xbg-nav.vue'
import XbgTabbar from '@/components/xbg/xbg-tabbar.vue'
import XbgChips from '@/components/xbg/xbg-chips.vue'
import XbgEmpty from '@/components/xbg/xbg-empty.vue'
import XbgPill from '@/components/xbg/xbg-pill.vue'
import { publishApi, errMessage, batchHasMore } from '@/api/xbg'
import type { PublishJobVO, PublishTab } from '@/api/xbg'
import { tabbarHeight, toast } from '@/utils/xbg'

const { t } = useI18n()
const pagingRef = ref<any>()
const list = ref<PublishJobVO[]>([])
const tab = ref<PublishTab | 'all'>('all')
const tabH = computed(() => tabbarHeight())
const chipItems = computed(() => [
  { id: 'all', label: t('common.all') },
  { id: 'unpublished', label: t('publish.filterUnpublished') },
  { id: 'published', label: t('publish.filterPublished') },
  { id: 'allPlatform', label: t('publish.filterAllPlatforms') }
])

onShow(() => { pagingRef.value?.reload() })

function statusLabel(item: PublishJobVO) {
  if (item.allPlatformSuccess) return t('publish.filterAllPlatforms')
  if (item.status === 2) return t('publish.filterPublished')
  if (item.status === 3 || item.status === 5) return t('publish.filterFailed')
  return item.statusName || t('publish.filterUnpublished')
}
function statusTone(item: PublishJobVO) {
  if (item.status === 3 || item.status === 5) return 'bad'
  if (item.status === 2 || item.allPlatformSuccess) return 'ok'
  return ''
}
function statusIcon(item: PublishJobVO) {
  if (item.status === 3 || item.status === 5) return 'close-circle'
  if (item.status === 2 || item.allPlatformSuccess) return 'check-circle'
  return 'circle'
}
function onFilter() { pagingRef.value?.reload() }

async function onQuery(pageNo: number, pageSize: number) {
  try {
    const res = await publishApi.pageJobs({ current: pageNo, size: pageSize, tab: tab.value })
    const records = res?.records || []
    pagingRef.value?.completeByNoMore(records, !batchHasMore(records, pageSize))
  } catch (e) {
    pagingRef.value?.complete(false)
    toast(errMessage(e))
  }
}
function openDetail(id: number) {
  uni.navigateTo({ url: `/pages/publish/detail?id=${id}` })
}
function goQueue() { uni.navigateTo({ url: '/pages/publish/queue' }) }
function goCreate() { uni.redirectTo({ url: '/pages/create/index' }) }
</script>

<style scoped>
.col { display: flex; flex-direction: column; height: 100vh; background: #f5f7fa; }
.body { flex: 1; height: 0; position: relative; }
</style>
<style>
page { background: #f5f7fa; }
</style>
