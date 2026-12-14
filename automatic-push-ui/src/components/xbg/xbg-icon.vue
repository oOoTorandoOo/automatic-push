<template>
  <image
    class="xbg-icon"
    :class="sizeClass"
    :src="src"
    :style="boxStyle"
    mode="aspectFit"
  />
</template>

<script setup lang="ts">
import { computed } from 'vue'

const props = withDefaults(defineProps<{
  name: string
  size?: number | string
  muted?: boolean
}>(), { size: 22, muted: false })

const src = computed(() => {
  const n = props.muted ? `${props.name}-muted` : props.name
  return `/static/xbg/icons/${n}.png`
})
const sizeClass = computed(() => '')
const boxStyle = computed(() => {
  const s = typeof props.size === 'number' ? `${props.size * 2}rpx` : props.size
  return { width: s, height: s }
})
</script>

<style scoped>
.xbg-icon { display: block; flex: none; }
</style>
