<template>
  <view class="xbg-card-top">
    <scroll-view scroll-x class="xbg-chips-wrap" :show-scrollbar="false">
      <view class="xbg-chips">
        <view
          v-for="item in items"
          :key="item.id"
          class="xbg-chip"
          :class="{ on: item.id === modelValue }"
          @click="$emit('update:modelValue', item.id)"
        >
          <text>{{ item.label }}</text>
        </view>
      </view>
    </scroll-view>
  </view>
</template>

<script setup lang="ts">
defineProps<{
  items: { id: string | number; label: string }[]
  modelValue: string | number
}>()
defineEmits<{ 'update:modelValue': [id: string | number] }>()
</script>

<style scoped>
.xbg-card-top { background: #ffffff; padding: 20rpx 40rpx; }
.xbg-chips-wrap { width: 100%; white-space: nowrap; border-bottom: 1rpx solid rgb(227, 225, 225); }
</style>
