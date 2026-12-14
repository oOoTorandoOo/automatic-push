<template>
  <view class="xbg-footer-hint" @click="onClick">
    <xbg-icon v-if="status === 'loading' || status === 'refresh'" name="refresh" :size="16" />
    <text v-if="status === 'loading'">{{ t('common.loadingMore') }}</text>
    <text v-else-if="status === 'refresh'">{{ t('common.refreshing') }}</text>
    <text v-else-if="status === 'noMore'">{{ t('common.noMore') }}</text>
    <text v-else-if="status === 'error'">{{ t('common.loadFailed') }}</text>
  </view>
</template>

<script setup lang="ts">
import { useI18n } from 'vue-i18n'
import XbgIcon from './xbg-icon.vue'
const props = defineProps<{ status: 'loading' | 'refresh' | 'noMore' | 'error' | 'idle' }>()
const emit = defineEmits<{ retry: [] }>()
const { t } = useI18n()
function onClick() {
  if (props.status === 'error') emit('retry')
}
</script>
