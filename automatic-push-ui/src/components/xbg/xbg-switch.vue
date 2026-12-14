<template>
  <view class="xbg-toggle-wrap" @click="toggle">
    <view class="xbg-toggle" :class="{ off: !modelValue }">
      <view class="xbg-toggle-knob" />
    </view>
    <text v-if="label" class="lab">{{ label }}</text>
  </view>
</template>

<script setup lang="ts">
const props = defineProps<{ modelValue: boolean; label?: string }>()
const emit = defineEmits<{ 'update:modelValue': [v: boolean] }>()
function toggle() {
  emit('update:modelValue', !props.modelValue)
}
</script>

<style scoped>
.xbg-toggle-wrap { display: flex; align-items: center; gap: 16rpx; }
.lab { font-size: 26rpx; color: #09090B; font-weight: 500; }
</style>
