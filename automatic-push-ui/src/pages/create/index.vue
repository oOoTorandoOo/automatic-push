<template>
  <pc-layout>
  <view class="xbg-page-fill col">
    <xbg-nav :title="t('create.title')" center>
      <template #right>
        <view class="plus" @click="goAdd">
          <xbg-icon name="plus" :size="18" />
          <text>{{ t('create.addMaterial') }}</text>
        </view>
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
          <xbg-chips :items="chipItems" v-model="filter" @update:modelValue="onFilter" />
        </template>
        <view v-for="item in list" :key="item.id" class="xbg-item" @click="openCompose(item.id)">
          <view class="xbg-item-title">{{ item.title || item.sourceTitle }}</view>
          <view class="xbg-item-meta">
            <text>{{ item.sourceTitle || item.sourceUrl }}</text>
            <!-- <xbg-pill :text="stateLabel(item)" :icon="item.status === 0 ? 'circle' : 'check'" /> -->
          </view>
        </view>
        <template #empty>
          <xbg-empty :text="emptyText" :action="t('create.goSelect')" @action="goSelect" />
        </template>
      </z-paging>
    </view>
    <xbg-tabbar active="create" />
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
import XbgIcon from '@/components/xbg/xbg-icon.vue'
import XbgPill from '@/components/xbg/xbg-pill.vue'
import { draftApi, errMessage, batchHasMore } from '@/api/xbg'
import type { DraftVO } from '@/api/xbg'
import { tabbarHeight, toast } from '@/utils/xbg'

const FILTER_KEY = 'xbg_create_filter'
type CreateFilter = 'all' | '0' | '1' | '2' | '3'
const FILTERS: CreateFilter[] = ['all', '0', '1', '2', '3']
const { t } = useI18n()
const pagingRef = ref<any>()
const list = ref<DraftVO[]>([])
const filter = ref<CreateFilter>('all')
const tabH = computed(() => tabbarHeight())
const chipItems = computed(() => [
  { id: 'all', label: t('common.all') },
  { id: '0', label: t('create.filterTodo') },
  { id: '1', label: t('create.filterDone') },
  { id: '2', label: t('create.filterPending') },
  { id: '3', label: t('create.filterPublished') }
])
const emptyText = computed(() => t('create.empty'))

onShow(() => {
  let preset = uni.getStorageSync(FILTER_KEY)
  if (preset === 'todo') preset = '0'
  if (FILTERS.includes(preset)) {
    filter.value = preset
    uni.removeStorageSync(FILTER_KEY)
  }
  pagingRef.value?.reload()
})

function stateLabel(item: DraftVO) {
  if (item.statusName) return item.statusName
  const labels: Record<number, string> = {
    0: t('create.filterTodo'),
    1: t('create.filterDone'),
    2: t('create.filterPending'),
    3: t('create.filterPublished')
  }
  return labels[item.status] || ''
}
function onFilter() { pagingRef.value?.reload() }

async function onQuery(pageNo: number, pageSize: number) {
  try {
    const res = await draftApi.pagePool({
      current: pageNo,
      size: pageSize,
      status: filter.value === 'all' ? undefined : Number(filter.value)
    })
    const records = res?.records || []
    pagingRef.value?.completeByNoMore(records, !batchHasMore(records, pageSize))
  } catch (e) {
    pagingRef.value?.complete(false)
    toast(errMessage(e))
  }
}
function openCompose(id: number) {
  uni.navigateTo({ url: `/pages/create/compose?id=${id}` })
}
function goAdd() { uni.navigateTo({ url: '/pages/create/add' }) }
function goSelect() { uni.redirectTo({ url: '/pages/select/index' }) }
</script>

<style scoped>
.col { display: flex; flex-direction: column; height: 100vh; background: #f5f7fa; }
.body { flex: 1; height: 0; position: relative; }
.plus {
  height: 56rpx;
  display: flex;
  align-items: center;
  gap: 8rpx;
  padding: 0 16rpx;
  border-radius: 999rpx;
  background: #f5f7fa;
  font-size: 24rpx;
  font-weight: 500;
  color: #131722;
}
</style>
<style>
page { background: #f5f7fa; }
</style>
