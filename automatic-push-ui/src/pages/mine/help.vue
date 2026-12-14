<template>
  <pc-layout>
  <view class="xbg-page-fill col">
    <xbg-nav :title="t('mine.help')" back center />
    <scroll-view scroll-y class="body">
      <view class="pad">
        <view class="xbg-body16">{{ t('mine.helpBody') }}</view>
        <view class="xbg-item" style="margin-top:40rpx;padding-left:0;padding-right:0;">
          <view class="xbg-item-title">{{ t('mine.helpLog') }}</view>
          <view class="xbg-item-sum">{{ t('mine.helpLogHint') }}</view>
        </view>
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
