<template>
  <pc-layout>
  <view class="xbg-page-fill col">
    <xbg-nav :title="t('mine.sourceEdit')" back center />
    <view class="pad">
      <view class="xbg-muted14">{{ t('mine.sourcesNoCrud') }}</view>
    </view>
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
.pad { padding: 32rpx; }
</style>
<style>
page { background: #FFFFFF; }
</style>
