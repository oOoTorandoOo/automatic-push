<template>
  <pc-layout>
  <view class="xbg-page-fill col">
    <xbg-nav :title="t('mine.bindings')" back center />
    <view class="hint xbg-muted14">{{ t('mine.bindingsReadonly') }}</view>
    <scroll-view scroll-y class="body" :refresher-enabled="true" :refresher-triggered="refreshing" @refresherrefresh="load">
      <view v-if="!list.length && !loading" class="empty-wrap">
        <xbg-empty :text="t('mine.bindingsEmpty')" />
      </view>
      <view v-for="item in list" :key="item.id" class="xbg-item">
        <view class="row">
          <view>
            <view class="xbg-item-title">{{ (item.platformCode || 'X') + ' · ' + (item.platformUsername || item.displayName || '') }}</view>
            <view class="xbg-item-meta">
              <text v-if="item.statusName">{{ item.statusName }}</text>
              <text v-else-if="item.status === 1">{{ t('mine.bound') }}</text>
              <text v-else>{{ t('mine.unbound') }}</text>
            </view>
          </view>
        </view>
        <view class="ops">
          <view class="ghost" @click="hint">{{ t('mine.reauth') }}</view>
          <view class="ghost" @click="hint">{{ t('mine.unbind') }}</view>
        </view>
      </view>
    </scroll-view>
    <view class="foot">
      <view class="xbg-btn" @click="hint">{{ t('mine.bindNew') }}</view>
    </view>
  </view>
  </pc-layout>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import { useI18n } from 'vue-i18n'
import XbgNav from '@/components/xbg/xbg-nav.vue'
import XbgEmpty from '@/components/xbg/xbg-empty.vue'
import { errMessage, mineApi } from '@/api/xbg'
import { toast } from '@/utils/xbg'

const { t } = useI18n()
const list = ref<any[]>([])
const loading = ref(false)
const refreshing = ref(false)

onShow(() => { load() })

async function load() {
  loading.value = true
  refreshing.value = true
  try {
    list.value = (await mineApi.bindings()) || []
  } catch (e) {
    toast(errMessage(e))
  } finally {
    loading.value = false
    refreshing.value = false
  }
}

function hint() {
  toast(t('mine.bindingsNoMutate'))
}
</script>

<style scoped>
.col { display: flex; flex-direction: column; height: 100vh; }
.hint { padding: 16rpx 28rpx; background: #ffffff; border-bottom: 1rpx solid #f0f2f5; color: #787b86; }
.body { flex: 1; height: 0; background: #f5f7fa; }
.empty-wrap { padding-top: 80rpx; }
.row { display: flex; justify-content: space-between; }
.ops { display: flex; gap: 16rpx; margin-top: 16rpx; }
.ghost {
  flex: 1; height: 72rpx; border-radius: 12rpx; background: #f5f7fa; color: #131722; display: flex; align-items: center; justify-content: center;
  font-size: 24rpx; font-weight: 500;
}
.foot { padding: 16rpx 28rpx calc(16rpx + env(safe-area-inset-bottom)); background: #ffffff; border-top: 1rpx solid #f0f2f5; }
</style>
<style>
page { background: #f5f7fa; }
</style>
