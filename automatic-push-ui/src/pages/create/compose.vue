<template>
  <pc-layout>
  <view class="xbg-page-fill col">
    <xbg-nav :title="t('create.title')" back center>
      <template #right>
        <view
          v-if="draftId"
          class="xbg-nav-link"
          :class="{ 'is-off': deleting }"
          @click="askDelete"
          >{{ t('common.delete') }}</view
        >
      </template>
    </xbg-nav>
    <scroll-view scroll-y class="body">
      <view class="pad">
        <view class="xbg-src-card">
          <view class="xbg-kicker">{{ t('create.sourceCard') }}</view>
          <view class="src-title">{{
            draft?.sourceTitle || draft?.title
          }}</view>
          <view
            v-if="draft?.sourceUrl"
            class="xbg-muted14"
            style="margin-top: 8rpx"
          >
            {{ t('create.sourceAttr') }} {{ draft.sourceUrl }} ·
            {{ t('create.sourceOnly') }}
          </view>
        </view>

        <view class="xbg-field" style="margin-top: 24rpx">
          <view class="xbg-label">{{ t('create.promptStyle') }}</view>
          <xbg-chips :items="styleItems" v-model="promptStyle" />
        </view>
        <view class="xbg-field">
          <view class="xbg-label">{{ t('create.customPrompt') }}</view>
          <textarea
            class="xbg-textarea"
            :value="customPrompt"
            :placeholder="t('create.customPromptPh')"
            placeholder-class="ph"
            @input="onPromptInput"
          />
        </view>
        <view class="xbg-field">
          <view class="xbg-label">{{ t('create.aiProvider') }}</view>
          <picker
            mode="selector"
            :range="providerLabels"
            :value="providerIndex"
            @change="onProviderChange"
          >
            <view class="xbg-input picker-val">{{ providerLabel }}</view>
          </picker>
          <view
            v-if="selectedProvider"
            class="xbg-tiny"
            style="margin-top: 8rpx"
          >
            {{
              t('create.aiDefaultModel', {
                model: selectedProvider.modelId || '—',
              })
            }}
            ·
            {{
              selectedProvider.userKeyConfigured
                ? t('create.aiUsingOwnKey', {
                    mask:
                      selectedProvider.keyMasked || t('create.aiKeyConfigured'),
                  })
                : t('create.aiUsingPlatform')
            }}
          </view>
        </view>
        <view class="gen-row">
          <view
            class="xbg-btn ghost gen"
            :class="{ busy: generating }"
            @click="onGenerate"
          >
            <view v-if="generating" class="gen-spin" />
            <text>{{
              generating ? t('create.generating') : t('create.generate')
            }}</text>
          </view>
          <view class="cfg-link" @click="openBind">{{
            t('create.aiBind')
          }}</view>
        </view>
        <view
          v-if="generateHint"
          class="xbg-field-error"
          style="margin-top: 12rpx"
          >{{ generateHint }}</view
        >

        <view class="block">
          <view class="xbg-field">
            <view class="xbg-label">{{ t('create.titleLabel') }}</view>
            <input
              ref="titleInput"
              class="xbg-input"
              :key="titleKey"
              :value="title"
              :placeholder="t('create.titleLabel')"
              placeholder-class="ph"
              @input="onTitleInput"
              @blur="onTitleInput"
            />
          </view>
          <view class="xbg-field">
            <view class="xbg-label">{{ t('create.bodyLabel') }}</view>
            <!-- #ifdef H5 -->
            <RichEditor
              ref="bodyInput"
              v-model="body"
              class="page-rich-editor"
              :placeholder="t('create.draftPlaceholder')"
              :uploadImage="uploadEditorImage"
              minHeight="240px"
            />
            <!-- #endif -->
            <!-- #ifndef H5 -->
            <textarea
              ref="bodyInput"
              class="xbg-textarea lg"
              :value="body"
              :placeholder="t('create.draftPlaceholder')"
              placeholder-class="ph"
              @input="onBodyInput"
              @blur="onBodyInput"
            />
            <!-- #endif -->
          </view>
          <view class="xbg-tiny">{{ t('create.polishHint') }}</view>
        </view>
      </view>
    </scroll-view>

    <view class="xbg-actions-bar foot">
      <view v-if="quotaLine" class="xbg-tiny" style="margin-bottom: 16rpx">{{
        quotaLine
      }}</view>
      <view class="xbg-btn-row">
        <view
          class="xbg-btn ghost"
          :class="{ dis: !draftId || saving }"
          @click="onSave"
          >{{ t('common.save') }}</view
        >
        <view
          class="xbg-btn"
          :class="{ dis: !canConfirm }"
          @click="askConfirm"
          >{{ t('common.confirm') }}</view
        >
      </view>
    </view>

    <view
      v-if="showConfirm"
      class="xbg-modal-wrap"
      @click.self="showConfirm = false"
    >
      <view class="xbg-modal">
        <view class="xbg-modal-title">{{ t('create.confirmTitle') }}</view>
        <view class="xbg-muted14">{{ t('create.confirmBody') }}</view>
        <view class="xbg-btn-row" style="margin-top: 32rpx">
          <view class="xbg-btn ghost" @click="showConfirm = false">{{
            t('common.cancel')
          }}</view>
          <view
            class="xbg-btn"
            :class="{ dis: confirming }"
            @click="onConfirm"
            >{{ t('common.confirm') }}</view
          >
        </view>
      </view>
    </view>

    <view v-if="showDelete" class="xbg-modal-wrap" @click.self="closeDelete">
      <view class="xbg-modal">
        <view class="xbg-modal-title">{{ t('common.delete') }}</view>
        <view class="xbg-muted14">{{ t('create.deleteConfirm') }}</view>
        <view class="xbg-btn-row" style="margin-top: 32rpx">
          <view class="xbg-btn ghost" @click="closeDelete">{{
            t('common.cancel')
          }}</view>
          <view class="xbg-btn" :class="{ dis: deleting }" @click="onDelete">{{
            t('common.confirm')
          }}</view>
        </view>
      </view>
    </view>

    <view v-if="showBind" class="bind-root">
      <view class="bind-mask" @click="closeBindMask"></view>
      <view class="bind-panel" @click.stop>
        <view class="xbg-modal-title">{{ t('create.aiBind') }}</view>
        <view class="xbg-muted14">{{
          t('create.aiBindHint', { provider: providerLabel })
        }}</view>
        <input
          class="xbg-input"
          style="margin-top: 24rpx"
          password
          :value="bindKey"
          :placeholder="t('create.aiKeyPh')"
          placeholder-class="ph"
          @click.stop
          @input="onBindInput"
        />
        <view class="xbg-btn-row" style="margin-top: 32rpx">
          <view class="xbg-btn ghost" @click.stop="showBind = false">{{
            t('common.cancel')
          }}</view>
          <view
            class="xbg-btn"
            :class="{ dis: binding }"
            @click.stop="onBind"
            >{{ t('common.save') }}</view
          >
        </view>
      </view>
    </view>
  </view>
  </pc-layout>
</template>

<script setup lang="ts">
import { computed, ref } from 'vue';
import { onLoad, onShow } from '@dcloudio/uni-app';
import { useI18n } from 'vue-i18n';
import XbgNav from '@/components/xbg/xbg-nav.vue';
import XbgChips from '@/components/xbg/xbg-chips.vue';
import {
  aiApi,
  draftApi,
  mineApi,
  errMessage,
  bizMessage,
  errorCodeOf,
} from '@/api/xbg';
import type {
  AiModelOption,
  DraftGenerateDTO,
  DraftVO,
  MineQuotaVO,
  PromptStyle,
} from '@/api/xbg';
import { toast } from '@/utils/xbg';
import { uploadEditorImage } from '@/utils/editor-image';
// #ifdef H5
import RichEditor from '@/components/RichEditor/RichEditor.vue';
// #endif

const { t } = useI18n();
const draftId = ref(0);
const draft = ref<DraftVO | null>(null);
const quota = ref<MineQuotaVO | null>(null);
const title = ref('');
const titleKey = ref(0);
const titleInput = ref<any>(null);
const body = ref('');
const bodyInput = ref<any>(null);
const generating = ref(false);
const generateHint = ref('');
const promptStyle = ref<PromptStyle>('news');
const customPrompt = ref('');
const providers = ref<AiModelOption[]>([]);
const providerIndex = ref(0);
const showBind = ref(false);
const bindKey = ref('');
const binding = ref(false);
const bindOpenedAt = ref(0);
const styleItems = computed(() => [
  { id: 'humor', label: t('create.styleHumor') },
  { id: 'news', label: t('create.styleNews') },
  { id: 'discuss', label: t('create.styleDiscuss') },
  { id: 'roast', label: t('create.styleRoast') },
  { id: 'custom', label: t('create.styleCustom') },
]);
const saving = ref(false);
const confirming = ref(false);
const deleting = ref(false);
const showConfirm = ref(false);
const showDelete = ref(false);
const canConfirm = computed(
  () =>
    !!draftId.value &&
    !!title.value.trim() &&
    !!body.value.trim() &&
    !confirming.value,
);
const quotaLine = computed(() => {
  if (!quota.value) return '';
  return t('create.quotaLine', {
    used: quota.value.aiUsed ?? 0,
    total: quota.value.aiLimit ?? 0,
  });
});

const selectedProvider = computed(
  () => providers.value[providerIndex.value] || null,
);
const providerLabels = computed(() =>
  providers.value.map((item) => item.modelName || item.modelCode),
);
const providerLabel = computed(
  () =>
    selectedProvider.value?.modelName ||
    selectedProvider.value?.modelCode ||
    t('create.aiProviderRequired'),
);

onLoad((q: any) => {
  draftId.value = Number(q?.id || q?.draft_id || 0);
  load();
  loadProviders();
});

onShow(() => {
  loadProviders();
});

async function loadProviders() {
  try {
    const list = await aiApi.list();
    const current = selectedProvider.value?.modelCode;
    providers.value = list;
    const next = list.findIndex((item) => item.modelCode === current);
    if (next >= 0) {
      providerIndex.value = next;
      return;
    }
    const recommended = list.findIndex((item) => item.recommended);
    providerIndex.value = recommended >= 0 ? recommended : 0;
  } catch (e) {
    providers.value = [];
  }
}

function onProviderChange(event: any) {
  const index = Number(event?.detail?.value);
  if (!Number.isNaN(index)) providerIndex.value = index;
}

async function load() {
  if (!draftId.value) return;
  try {
    const [d, q] = await Promise.all([
      draftApi.detail(draftId.value),
      mineApi.quota().catch(() => null),
    ]);
    draft.value = d;
    quota.value = q;
    title.value = d.title || d.sourceTitle || '';
    titleKey.value += 1;
    body.value = d.body || '';
  } catch (e) {
    toast(errMessage(e));
  }
}

/** uni-input 的 input 事件有约 100ms 节流，点保存时 ref 可能还是旧标题。 */
function fieldValue(inst: any): string | undefined {
  const root = inst?.$el || inst;
  if (root && typeof root.value === 'string') return root.value;
  const field = root?.querySelector?.('input,textarea');
  return field && typeof field.value === 'string' ? field.value : undefined;
}

function eventValue(event: any): string | undefined {
  if (typeof event?.detail?.value === 'string') return event.detail.value;
  if (typeof event?.target?.value === 'string') return event.target.value;
  return undefined;
}

function onTitleInput(event: any) {
  const next = eventValue(event);
  if (next != null) title.value = next;
}

function onBodyInput(event: any) {
  const next = eventValue(event);
  if (next != null) body.value = next;
}

function commitEditors() {
  const nextTitle = fieldValue(titleInput.value);
  if (nextTitle != null) title.value = nextTitle;
  // #ifdef H5
  const html = bodyInput.value?.getHtml?.();
  if (typeof html === 'string') body.value = html;
  // #endif
  // #ifndef H5
  const nextBody = fieldValue(bodyInput.value);
  if (nextBody != null) body.value = nextBody;
  // #endif
}

function onPromptInput(event: any) {
  const next = eventValue(event);
  if (next != null) customPrompt.value = next;
}

function buildGenerateDto(): DraftGenerateDTO | null {
  const prompt = customPrompt.value.trim();
  if (promptStyle.value === 'custom' && !prompt) {
    toast(t('create.customPromptRequired'));
    return null;
  }
  if (!selectedProvider.value?.modelCode) {
    toast(t('create.aiProviderRequired'));
    return null;
  }
  const dto: DraftGenerateDTO = {
    promptStyle: promptStyle.value,
    modelCode: selectedProvider.value.modelCode,
  };
  if (prompt) dto.prompt = prompt;
  return dto;
}

function openBind() {
  if (!selectedProvider.value) {
    toast(t('create.aiProviderRequired'));
    return;
  }
  bindKey.value = '';
  bindOpenedAt.value = Date.now();
  showBind.value = true;
}

function closeBindMask() {
  if (Date.now() - bindOpenedAt.value < 400) return;
  showBind.value = false;
}

function onBindInput(event: any) {
  const next = eventValue(event);
  if (next != null) bindKey.value = next;
}

async function onBind() {
  if (!selectedProvider.value || binding.value) return;
  const apiKey = bindKey.value.trim();
  if (!apiKey) {
    toast(t('create.aiKeyRequired'));
    return;
  }
  binding.value = true;
  try {
    await aiApi.bind({ modelCode: selectedProvider.value.modelCode, apiKey });
    showBind.value = false;
    bindKey.value = '';
    toast(t('create.aiSaveOk'));
    await loadProviders();
  } catch (e) {
    toast(errMessage(e));
  } finally {
    binding.value = false;
  }
}

function onGenerate() {
  if (!draftId.value || generating.value) return;
  if (!buildGenerateDto()) return;
  runGenerate();
}

async function runGenerate() {
  if (!draftId.value || generating.value) return;
  const dto = buildGenerateDto();
  if (!dto) return;
  generating.value = true;
  generateHint.value = '';
  try {
    const res = await draftApi.generate(draftId.value, dto);
    if (res && res.generated && res.body) {
      body.value = res.body;
      if (res.title) {
        title.value = res.title;
        titleKey.value += 1;
      }
      draft.value = res;
      toast(t('create.generatedOk'));
    } else {
      generateHint.value = t('create.generateSkeleton');
    }
  } catch (e) {
    const code = errorCodeOf(e);
    generateHint.value = bizMessage(e, t, t('create.generateSkeleton'));
    if (
      code === 'AI_MODEL_NOT_SELECTED' ||
      code === 'AI_USER_KEY_MISSING' ||
      code === 'AI_PLATFORM_KEY_MISSING'
    ) {
      toast(generateHint.value);
    }
  } finally {
    generating.value = false;
    mineApi
      .quota()
      .then((q) => {
        quota.value = q;
      })
      .catch(() => {});
  }
}

async function onSave() {
  if (!draftId.value) return;
  commitEditors();
  saving.value = true;
  try {
    const d = await draftApi.save(draftId.value, {
      title: title.value,
      body: body.value,
    });
    draft.value = d;
    title.value = d.title || '';
    titleKey.value += 1;
    body.value = d.body || '';
    toast(t('create.saved'));
  } catch (e) {
    toast(errMessage(e));
  } finally {
    saving.value = false;
  }
}

function askConfirm() {
  commitEditors();
  if (
    !draftId.value ||
    !title.value.trim() ||
    !body.value.trim() ||
    confirming.value
  ) {
    toast(t('create.confirmNeedBody'));
    return;
  }
  showConfirm.value = true;
}

function askDelete() {
  if (!draftId.value || deleting.value) return;
  showDelete.value = true;
}

function closeDelete() {
  if (deleting.value) return;
  showDelete.value = false;
}

async function onDelete() {
  if (!draftId.value || deleting.value) return;
  deleting.value = true;
  try {
    await draftApi.cancel(draftId.value);
    showDelete.value = false;
    toast(t('common.deleted'));
    setTimeout(() => uni.navigateBack(), 400);
  } catch (e) {
    deleting.value = false;
    toast(errMessage(e));
  }
}

async function onConfirm() {
  if (!draftId.value || confirming.value) return;
  commitEditors();
  confirming.value = true;
  try {
    const d = await draftApi.confirm(draftId.value, {
      title: title.value,
      body: body.value,
    });
    draft.value = d;
    showConfirm.value = false;
    toast(t('create.confirmed'));
    setTimeout(() => {
      uni.navigateTo({ url: `/pages/publish/detail?draftId=${draftId.value}` });
    }, 400);
  } catch (e) {
    toast(errMessage(e));
  } finally {
    confirming.value = false;
  }
}
</script>

<style scoped>
.col {
  display: flex;
  flex-direction: column;
  height: 100%;
  min-height: 0;
  overflow: hidden;
}
.body {
  flex: 1;
  height: 0;
  min-height: 0;
  margin-bottom: 0 !important;
  overflow: hidden;
}
.body :deep(.uni-scroll-view) {
  height: 100%;
  overflow-y: auto !important;
}
.body :deep(.uni-scroll-view-content) {
  height: auto !important;
}
.foot {
  flex: 0 0 auto;
  height: auto;
  min-height: 0;
  margin-top: 0;
}
.is-off {
  opacity: 0.35;
  pointer-events: none;
}
.pad {
  padding: 24rpx 32rpx 40rpx;
}
.src-title {
  font-size: 30rpx;
  font-weight: 600;
  line-height: 46rpx;
  color: #131722;
}
.gen-row {
  margin: 8rpx 0 16rpx;
}
.gen {
  margin: 0;
}
.gen.busy {
  opacity: 0.72;
  pointer-events: none;
}
.gen-spin {
  width: 28rpx;
  height: 28rpx;
  border: 4rpx solid rgba(255, 255, 255, 0.35);
  border-top-color: #ffffff;
  border-radius: 50%;
  animation: xbg-rotate 0.9s linear infinite;
}
.picker-val {
  color: #131722;
}
.bind-root {
  position: fixed;
  left: 0;
  right: 0;
  top: 0;
  bottom: 0;
  z-index: 500;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 40rpx;
}
.bind-mask {
  position: absolute;
  left: 0;
  right: 0;
  top: 0;
  bottom: 0;
  background: rgba(15, 23, 42, 0.45);
}
.bind-panel {
  position: relative;
  z-index: 1;
  width: 100%;
  background: #ffffff;
  border: 1rpx solid #f0f2f5;
  border-radius: 16rpx;
  padding: 40rpx 40rpx 32rpx;
}
.cfg-link {
  margin-top: 16rpx;
  font-size: 26rpx;
  line-height: 40rpx;
  color: #131722;
  text-decoration: underline;
}
.block {
  margin-top: 8rpx;
}
.page-rich-editor {
  min-height: 240px;
  border: 1rpx solid #e0e3eb;
  border-radius: 12rpx;
  box-shadow: none;
}
.page-rich-editor:focus-within {
  border-color: #131722;
}
.page-rich-editor :deep(.rich-editor-toolbar) {
  position: relative;
  z-index: 6;
  overflow: visible;
}
.page-rich-editor :deep(.w-e-toolbar),
.page-rich-editor :deep(.w-e-bar),
.page-rich-editor :deep(.w-e-bar-item),
.page-rich-editor :deep(.w-e-bar-item-group) {
  overflow: visible;
}
.page-rich-editor :deep(.rich-editor-body),
.page-rich-editor :deep(.w-e-text-container) {
  min-height: 350px !important;
  height: auto !important;
}
.page-rich-editor :deep(.w-e-text-container [data-slate-editor]) {
  min-height: 240px !important;
  padding: 12px 16px !important;
  font-size: 15px !important;
}
.page-rich-editor :deep(.w-e-text-placeholder) {
  top: 12px !important;
  left: 16px !important;
}
.ph {
  color: #94a3b8;
}
</style>
<style>
page {
  background: #f5f7fa;
  height: 100%;
  overflow: hidden;
}
</style>
