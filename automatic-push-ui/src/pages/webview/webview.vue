<template>
    <web-view :src="url" />
</template>

<script setup lang="ts">
import { onLoad } from '@dcloudio/uni-app'
import { ref, watch } from 'vue'

const props = defineProps<{ src?: string }>()
const url = ref(props.src || '')

watch(() => props.src, (value) => {
    if (value) url.value = value
})

onLoad((options) => {
    if (props.src) return
    url.value = decodeURIComponent(options?.url || '')
    if (options?.title) {
        uni.setNavigationBarTitle({ title: decodeURIComponent(options.title) })
    }
})
</script>

<style></style>
