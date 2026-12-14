<template>
    <view class="">
        <u-parse :html="agreementContent"></u-parse>
    </view>
</template>

<script setup lang="ts">
import { ref } from 'vue'

const agreementContent = ref('协议内容TODO') // 协议内容
</script>

<style lang="scss" scoped></style>
