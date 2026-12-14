<template>
  <view class="xbg-tabbar" :style="{ paddingBottom: safeBottom + 'px' }">
    <view
      v-for="item in tabs"
      :key="item.url"
      class="xbg-tab"
      :class="{ on: item.key === active }"
      @click="onTap(item.url)"
    >
      <xbg-icon :name="item.icon" :size="22" :muted="item.key !== active" />
      <text>{{ t(item.label) }}</text>
    </view>
  </view>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { useI18n } from 'vue-i18n'
import XbgIcon from './xbg-icon.vue'
import { switchXbgTab } from '@/utils/xbg'

const props = defineProps<{ active: 'select' | 'create' | 'publish' | 'mine' }>()
const { t } = useI18n()

const tabs = [
  { key: 'select', url: '/pages/select/index', icon: 'inbox', label: 'tab.select' },
  { key: 'create', url: '/pages/create/index', icon: 'pencil', label: 'tab.create' },
  { key: 'publish', url: '/pages/publish/index', icon: 'send', label: 'tab.publish' },
  { key: 'mine', url: '/pages/mine/index', icon: 'user', label: 'tab.mine' }
]

const safeBottom = computed(() => {
  try {
    return Math.max(uni.getSystemInfoSync().safeAreaInsets?.bottom || 0, 16)
  } catch {
    return 16
  }
})

function onTap(url: string) {
  switchXbgTab(url)
}
</script>

<style scoped>
.xbg-tabbar {
  position: fixed;
  left: 0; right: 0; bottom: 0;
  background: #ffffff;
  border-top: 1rpx solid #f0f2f5;
  display: flex;
  padding-top: 12rpx;
  z-index: 50;
}
.xbg-tab {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 6rpx;
  color: #787b86;
  font-size: 22rpx;
  font-weight: 400;
  letter-spacing: 0.2rpx;
  min-height: 88rpx;
}
.xbg-tab.on { color: #131722; font-weight: 500; }
</style>
