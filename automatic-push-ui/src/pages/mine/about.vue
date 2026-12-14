<template>
  <pc-layout>
  <view class="xbg-page-fill col">
    <xbg-nav :title="t('mine.about')" back center />
    <scroll-view scroll-y class="body">
      <view class="pad">
        <view class="xbg-h1" style="margin-bottom:16rpx;">{{ t('appName') }}</view>
        <view class="xbg-body16">{{ t('mine.aboutBody') }}</view>
      </view>
    </scroll-view>
  </view>
  </pc-layout>
</template>

<script setup lang="ts">
import { useI18n } from 'vue-i18n'
import XbgNav from '@/components/xbg/xbg-nav.vue'
const { t } = useI18n()
</script>

<style scoped>
.col { display: flex; flex-direction: column; height: 100vh; }
.body { flex: 1; height: 0; }
.pad { padding: 32rpx; }
</style>
<style>page { background: #f5f7fa; }</style>
