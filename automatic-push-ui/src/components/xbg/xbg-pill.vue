<template>
  <view class="xbg-pill" :class="tone">
    <xbg-icon v-if="icon" :name="icon" :size="11" />
    <text>{{ text }}</text>
  </view>
</template>

<script setup lang="ts">
import XbgIcon from './xbg-icon.vue'
defineProps<{ text: string; tone?: 'ok' | 'bad' | 'warn' | ''; icon?: string }>()
</script>
