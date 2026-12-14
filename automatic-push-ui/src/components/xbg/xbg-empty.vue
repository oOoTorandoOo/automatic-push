<template>
  <view class="xbg-empty">
    <text class="msg">{{ text }}</text>
    <view v-if="action" class="xbg-btn" style="margin-top: 32rpx;" @click="$emit('action')">{{ action }}</view>
  </view>
</template>

<script setup lang="ts">
defineProps<{ text: string; action?: string }>()
defineEmits<{ action: [] }>()
</script>

<style scoped>
.msg { display: block; }
</style>
