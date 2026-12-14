<template>
  <pc-layout>
  <view class="xbg-page-fill col">
    <xbg-nav :title="t('create.aiConfig')" back center />
    <scroll-view scroll-y class="body">
      <view class="pad">
        <view class="xbg-muted14" style="margin-bottom:24rpx;">{{ t('create.aiConfigHint') }}</view>
        <view v-if="loaded && !configured" class="xbg-muted14" style="margin-bottom:24rpx;">{{ t('create.aiNotConfiguredHint') }}</view>
        <view v-if="recommendedLine" class="xbg-muted14" style="margin-bottom:32rpx;">{{ recommendedLine }}</view>

        <view class="xbg-field">
          <view class="xbg-label">{{ t('create.aiProvider') }}</view>
          <xbg-chips :items="providerItems" v-model="provider" />
        </view>

        <view class="xbg-field">
          <view class="xbg-label">{{ t('create.aiKeyMode') }}</view>
          <view class="seg">
            <view class="opt" :class="{ on: keySource==='platform' }" @click="keySource='platform'">{{ t('create.aiKeyPlatform') }}</view>
            <view class="opt" :class="{ on: keySource==='user' }" @click="keySource='user'">{{ t('create.aiKeyOwn') }}</view>
          </view>
        </view>

        <view v-if="keySource==='user'" class="xbg-field">
          <view class="xbg-label">API key</view>
          <input
            v-if="!keyMasked"
            class="xbg-input"
            :value="apiKey"
            password
            :placeholder="t('create.aiKeyPh')"
            placeholder-class="ph"
            @input="onKeyInput"
          />
          <view v-else class="masked">
            <text>{{ keyMasked }}</text>
            <text class="reset" @click="clearMasked">{{ t('create.aiReenterKey') }}</text>
          </view>
        </view>
      </view>
    </scroll-view>
    <view class="xbg-actions-bar">
      <view class="xbg-btn" :class="{ dis: saving }" @click="onSave">{{ t('common.save') }}</view>
    </view>
  </view>
  </pc-layout>
</template>

<script setup lang="ts">
import { computed, ref } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import { useI18n } from 'vue-i18n'
import XbgNav from '@/components/xbg/xbg-nav.vue'
import XbgChips from '@/components/xbg/xbg-chips.vue'
import { mineApi, bizMessage } from '@/api/xbg'
import type { AiProviderCode } from '@/api/xbg'
import { toast } from '@/utils/xbg'

const { t } = useI18n()
const provider = ref<AiProviderCode | ''>('')
const keySource = ref<'platform' | 'user'>('platform')
const apiKey = ref('')
/** 已存 key 只展示服务端回传的 keyMasked，不回显完整 key。 */
const keyMasked = ref('')
const configured = ref(false)
const recommended = ref('')
const loaded = ref(false)
const saving = ref(false)
const loadError = ref('')

const providerItems = computed(() => [
  { id: 'deepseek', label: 'DeepSeek' },
  { id: 'grok', label: 'Grok' },
  { id: 'openai', label: 'OpenAI' },
  { id: 'gemini', label: 'Gemini' }
])

const recommendedLine = computed(() => {
  if (!recommended.value) return ''
  return t('create.aiRecommended', { provider: recommended.value })
})

onShow(() => { loadConfig() })

async function loadConfig() {
  loadError.value = ''
  try {
    const cfg = await mineApi.aiConfig()
    applyConfig(cfg)
    loaded.value = true
  } catch (e) {
    loaded.value = true
    configured.value = false
    keyMasked.value = ''
    loadError.value = bizMessage(e, t, t('create.aiConfigLoadFailed'))
    toast(loadError.value)
  }
}

function applyConfig(cfg: any) {
  configured.value = !!cfg?.configured
  recommended.value = String(cfg?.recommendedProvider || '')
  if (cfg?.configured) {
    provider.value = (cfg.provider || '') as AiProviderCode | ''
    keySource.value = cfg.keySource === 'user' ? 'user' : 'platform'
    keyMasked.value = cfg.keySource === 'user' ? String(cfg.keyMasked || '') : ''
  } else {
    // 未保存选型：不把推荐值当成已配置，也不预勾 DeepSeek
    provider.value = ''
    keySource.value = 'platform'
    keyMasked.value = ''
  }
  apiKey.value = ''
}

function onKeyInput(e: any) {
  const next = e?.detail?.value ?? e?.target?.value
  if (typeof next === 'string') apiKey.value = next
}

function clearMasked() {
  keyMasked.value = ''
  apiKey.value = ''
}

async function onSave() {
  if (saving.value) return
  if (!provider.value) {
    toast(t('create.aiProviderRequired'))
    return
  }
  const dto: { provider: string; keySource: 'platform' | 'user'; apiKey?: string } = {
    provider: provider.value,
    keySource: keySource.value
  }
  if (keySource.value === 'user') {
    const typed = apiKey.value.trim()
    if (typed) dto.apiKey = typed
  }
  saving.value = true
  try {
    await mineApi.saveAiConfig(dto)
    const fresh = await mineApi.aiConfig()
    applyConfig(fresh)
    toast(t('create.aiSaveOk'))
  } catch (e) {
    toast(bizMessage(e, t))
  } finally {
    saving.value = false
  }
}
</script>

<style scoped>
.col { display: flex; flex-direction: column; height: 100vh; }
.body { flex: 1; height: 0; }
.pad { padding: 32rpx; }
.ph { color: #94A3B8; }
.seg { display: flex; gap: 12rpx; }
.opt {
  flex: 1;
  min-height: 72rpx;
  padding: 8rpx 12rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  text-align: center;
  font-size: 24rpx;
  color: #787b86;
  background: #f5f7fa;
  border-radius: 12rpx;
}
.opt.on { background: #131722; color: #ffffff; }
.masked {
  height: 92rpx;
  border: 1rpx solid #e0e3eb;
  border-radius: 12rpx;
  padding: 0 24rpx;
  display: flex;
  align-items: center;
  justify-content: space-between;
  font-size: 28rpx;
  background: #ffffff;
}
.reset { font-size: 24rpx; color: #787b86; }
</style>
<style>
page { background: #f5f7fa; }
</style>
