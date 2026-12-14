<template>
  <pc-layout>
  <view class="xbg-page-fill col">
    <xbg-nav :title="t('mine.messages')" back center />
    <view class="pad">
      <xbg-empty :text="t('mine.messagesMissing')" />
    </view>
  </view>
  </pc-layout>
</template>

<script setup lang="ts">
import { useI18n } from 'vue-i18n'
import XbgNav from '@/components/xbg/xbg-nav.vue'
import XbgEmpty from '@/components/xbg/xbg-empty.vue'
const { t } = useI18n()
</script>

<style scoped>
.col { display: flex; flex-direction: column; height: 100vh; }
.pad { padding-top: 120rpx; }
</style>
<style>
page { background: #f5f7fa; }
</style>
