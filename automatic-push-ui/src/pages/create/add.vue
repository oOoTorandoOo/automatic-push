<template>
  <pc-layout>
  <view class="xbg-page-fill col">
    <xbg-nav :title="t('create.addTitle')" back center white border>
      <template #right>
        <view class="xbg-nav-btn" @click="back()">
          <xbg-icon name="x" :size="22" />
        </view>
      </template>
    </xbg-nav>
    <scroll-view scroll-y class="body">
      <view class="hint">{{ t('create.addHintApi') }}</view>
      <view class="pad">
        <view class="xbg-field">
          <view class="xbg-label">{{ t('create.addFieldTitle') }}</view>
          <input class="xbg-input" v-model="title" :placeholder="t('create.addFieldTitle')" placeholder-class="ph" />
          <view v-if="errors.title" class="xbg-field-error">{{ errors.title }}</view>
        </view>
        <view class="xbg-field">
          <view class="xbg-label">{{ t('create.bodyLabel') }}</view>
          <textarea class="xbg-textarea" v-model="body" :placeholder="t('create.bodyLabel')" placeholder-class="ph" />
          <view v-if="errors.body" class="xbg-field-error">{{ errors.body }}</view>
        </view>
      </view>
    </scroll-view>
    <view class="xbg-actions-bar">
      <view class="xbg-btn" :class="{ dis: submitting }" @click="submit">{{ t('create.addSubmit') }}</view>
    </view>
  </view>
  </pc-layout>
</template>

<script setup lang="ts">
import { reactive, ref } from 'vue'
import { useI18n } from 'vue-i18n'
import XbgNav from '@/components/xbg/xbg-nav.vue'
import XbgIcon from '@/components/xbg/xbg-icon.vue'
import { draftApi, errMessage } from '@/api/xbg'
import { back, toast } from '@/utils/xbg'

const { t } = useI18n()
const title = ref('')
const body = ref('')
const submitting = ref(false)
const errors = reactive({ title: '', body: '' })

async function submit() {
  errors.title = ''
  errors.body = ''
  if (!title.value.trim()) errors.title = t('common.required')
  if (!body.value.trim()) errors.body = t('common.required')
  if (errors.title || errors.body) return
  submitting.value = true
  try {
    const draft = await draftApi.manual({ title: title.value.trim(), body: body.value.trim() })
    toast(t('create.addOk'))
    setTimeout(() => {
      uni.redirectTo({ url: `/pages/create/compose?id=${draft.id}` })
    }, 300)
  } catch (e) {
    const msg = errMessage(e)
    if (msg.includes('标题')) errors.title = msg
    else errors.body = msg
  } finally {
    submitting.value = false
  }
}
</script>

<style scoped>
.col { display: flex; flex-direction: column; height: 100vh; background: #FFFFFF; }
.body { flex: 1; height: 0; }
.hint { padding: 24rpx 32rpx 0; font-size: 28rpx; line-height: 44rpx; color: #787b86; }
.pad { padding: 24rpx 32rpx 40rpx; }
.ph { color: #94A3B8; font-size: 32rpx; }
</style>
<style>
page { background: #FFFFFF; }
</style>
