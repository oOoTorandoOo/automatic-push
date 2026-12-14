<template>
  <view>
    <view class="xbg-status" :style="{ height: bar + 'px', background: bg }" />
    <view class="xbg-nav xbg-nav-border" :style="{ background: bg }">
      <view class="xbg-nav-side">
        <view v-if="back" class="xbg-nav-btn" @click="onBack">
          <xbg-icon name="caret-left" :size="22" />
        </view>
        <text v-if="title && !center" class="xbg-page-title">{{ title }}</text>
        <slot name="left" />
      </view>
      <text v-if="center && title" class="xbg-nav-mid">{{ title }}</text>
      <view class="xbg-nav-side is-right">
        <slot name="right" />
      </view>
    </view>
  </view>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import XbgIcon from './xbg-icon.vue'
import { back, statusBarHeight } from '@/utils/xbg'

const props = withDefaults(defineProps<{
  title?: string
  back?: boolean
  center?: boolean
  border?: boolean
  white?: boolean
}>(), { back: false, center: false, border: false, white: false })

const bar = computed(() => statusBarHeight())
const bg = computed(() => '#ffffff')

function onBack() {
  back()
}
</script>
