<template>
  <pc-layout>
  <view class="xbg-page-fill col">
    <xbg-nav :title="t('mine.sources')" back center>
      <template #right>
        <view class="xbg-nav-link" @click="openCreate">{{
          t('mine.addSource')
        }}</view>
      </template>
    </xbg-nav>
    <view class="hint">{{ t('mine.sourcesHint') }}</view>
    <scroll-view
      scroll-y
      class="source-list"
      :refresher-enabled="true"
      :refresher-triggered="refreshing"
      @refresherrefresh="load"
    >
      <view v-if="!list.length && !loading" class="empty-wrap">
        <xbg-empty
          :text="t('mine.sourcesEmpty')"
          :action="t('mine.addSource')"
          @action="openCreate"
        />
      </view>
      <view v-for="item in list" :key="item.sourceId" class="card">
        <view class="title-row">
          <text class="name">{{ item.sourceName || '#' + item.sourceId }}</text>
          <text v-if="item.systemSource" class="tag">{{
            t('mine.systemSource')
          }}</text>
          <text v-else class="tag">{{ typeLabel(item.sourceType) }}</text>
        </view>
        <text v-if="item.sourceUrl" class="url">{{ item.sourceUrl }}</text>
        <view class="ops">
          <view
            class="op primary"
            :class="{ dis: fetchingId === item.sourceId }"
            @click="onFetch(item)"
          >
            {{
              fetchingId === item.sourceId
                ? t('mine.sourceFetching')
                : t('mine.sourceExecute')
            }}
          </view>
          <view v-if="!item.systemSource" class="op" @click="openEdit(item)">{{
            t('mine.editSource')
          }}</view>
          <view v-if="!item.systemSource" class="op" @click="askDelete(item)">{{
            t('common.delete')
          }}</view>
        </view>
      </view>
      <view class="tail" />
    </scroll-view>

    <view v-if="formOpen" class="xbg-modal-wrap form-layer">
      <view class="form-mask" @click="closeForm" />
      <view class="xbg-modal">
        <view class="xbg-modal-title">{{
          editingId ? t('mine.editSource') : t('mine.addSource')
        }}</view>
        <view class="field">
          <text class="lab">{{ t('mine.sourceName') }}</text>
          <input
            class="xbg-input"
            v-model="form.name"
            :placeholder="t('mine.sourceName')"
          />
        </view>
        <view class="field">
          <text class="lab">{{ t('mine.sourceUrl') }}</text>
          <input
            class="xbg-input"
            v-model="form.url"
            :placeholder="t('mine.sourceUrl')"
          />
        </view>
        <view class="field">
          <text class="lab">{{ t('mine.sourceType') }}</text>
          <view class="types">
            <view
              v-for="opt in typeOptions"
              :key="opt.id"
              class="type"
              :class="{ on: form.type === opt.id }"
              @click="form.type = opt.id"
            >
              {{ opt.label }}
            </view>
          </view>
        </view>
        <view class="xbg-btn-row" style="margin-top: 32rpx">
          <view class="xbg-btn ghost" @click="closeForm">{{
            t('common.cancel')
          }}</view>
          <view class="xbg-btn" :class="{ dis: saving }" @click="onSave">{{
            t('common.save')
          }}</view>
        </view>
      </view>
    </view>

    <view v-if="deleteTarget" class="xbg-modal-wrap form-layer">
      <view class="form-mask" @click="deleteTarget = null" />
      <view class="xbg-modal">
        <view class="xbg-modal-title">{{ t('common.delete') }}</view>
        <view class="xbg-muted14">{{ t('mine.sourceDeleteConfirm') }}</view>
        <view class="xbg-btn-row" style="margin-top: 32rpx">
          <view class="xbg-btn ghost" @click="deleteTarget = null">{{
            t('common.cancel')
          }}</view>
          <view class="xbg-btn" :class="{ dis: deleting }" @click="onDelete">{{
            t('common.confirm')
          }}</view>
        </view>
      </view>
    </view>
  </view>
  </pc-layout>
</template>

<script setup lang="ts">
import { computed, reactive, ref } from 'vue';
import { onShow } from '@dcloudio/uni-app';
import { useI18n } from 'vue-i18n';
import XbgNav from '@/components/xbg/xbg-nav.vue';
import XbgEmpty from '@/components/xbg/xbg-empty.vue';
import { errMessage, ingestApi } from '@/api/xbg';
import type { IngestSourceVO } from '@/api/xbg';
import { toast } from '@/utils/xbg';

const { t } = useI18n();
const list = ref<IngestSourceVO[]>([]);
const loading = ref(false);
const refreshing = ref(false);
const saving = ref(false);
const deleting = ref(false);
const fetchingId = ref<number | null>(null);
const formOpen = ref(false);
const editingId = ref<number | null>(null);
const deleteTarget = ref<IngestSourceVO | null>(null);
const form = reactive({ name: '', url: '', type: 1 });
const typeOptions = computed(() => [
  { id: 1, label: t('mine.typeRss') },
  { id: 2, label: t('mine.typeApi') },
  { id: 3, label: t('mine.typeCrawl') },
]);

onShow(() => {
  load();
});

function typeLabel(type?: number) {
  return (
    typeOptions.value.find((item) => item.id === type)?.label ||
    t('mine.typeRss')
  );
}

async function load() {
  loading.value = true;
  refreshing.value = true;
  try {
    list.value = (await ingestApi.listSources()) || [];
  } catch (e) {
    toast(errMessage(e));
  } finally {
    loading.value = false;
    refreshing.value = false;
  }
}

function openCreate() {
  editingId.value = null;
  form.name = '';
  form.url = '';
  form.type = 1;
  formOpen.value = true;
}

function openEdit(item: IngestSourceVO) {
  editingId.value = item.sourceId;
  form.name = item.sourceName || '';
  form.url = item.sourceUrl || '';
  form.type = item.sourceType || 1;
  formOpen.value = true;
}

function closeForm() {
  if (saving.value) return;
  formOpen.value = false;
}

async function onSave() {
  const sourceName = form.name.trim();
  const sourceUrl = form.url.trim();
  if (!sourceName || !sourceUrl || saving.value) {
    toast(t('mine.sourceNeedName'));
    return;
  }
  saving.value = true;
  try {
    const payload = { sourceName, sourceUrl, sourceType: form.type };
    if (editingId.value) {
      await ingestApi.updateSource({ id: editingId.value, ...payload });
    } else {
      await ingestApi.createSource(payload);
    }
    formOpen.value = false;
    toast(t('mine.saved'));
    await load();
  } catch (e) {
    toast(errMessage(e));
  } finally {
    saving.value = false;
  }
}

function askDelete(item: IngestSourceVO) {
  deleteTarget.value = item;
}

async function onDelete() {
  if (!deleteTarget.value || deleting.value) return;
  deleting.value = true;
  try {
    await ingestApi.deleteSource(deleteTarget.value.sourceId);
    deleteTarget.value = null;
    toast(t('common.deleted'));
    await load();
  } catch (e) {
    toast(errMessage(e));
  } finally {
    deleting.value = false;
  }
}

async function onFetch(item: IngestSourceVO) {
  if (fetchingId.value != null) return;
  fetchingId.value = item.sourceId;
  try {
    const message = await ingestApi.fetchSource(item.sourceId);
    // toast(typeof message === 'string' && message ? message : t('mine.sourceExecute'))
    //显示时间要久一些

    setTimeout(() => {
      uni.showModal({
        title: t('mine.sourceExecute'),
        content:
          typeof message === 'string' && message
            ? message
            : t('mine.sourceExecute'),
      });
    }, 2000);
  } catch (e) {
    toast(errMessage(e));
  } finally {
    fetchingId.value = null;
  }
}
</script>

<style scoped>
.col {
  display: flex;
  flex-direction: column;
  height: 100vh;
  min-height: 0;
  overflow: hidden;
  background: #f5f7fa;
}
.hint {
  flex: none;
  padding: 20rpx 28rpx;
  background: #ffffff;
  border-bottom: 1rpx solid #f0f2f5;
  color: #787b86;
  font-size: 24rpx;
  line-height: 36rpx;
}
.source-list {
  flex: 1;
  height: 0;
  min-height: 0;
  margin-bottom: 0 !important;
  overflow: hidden;
  background: #f5f7fa;
}
.source-list :deep(.uni-scroll-view) {
  height: 100%;
  overflow-y: auto !important;
}
.source-list :deep(.uni-scroll-view-content) {
  height: auto !important;
}
.empty-wrap {
  padding-top: 80rpx;
}
.card {
  margin: 20rpx 28rpx 0;
  padding: 28rpx;
  background: #ffffff;
  border-radius: 16rpx;
}
.title-row {
  display: flex;
  align-items: center;
  gap: 12rpx;
}
.name {
  flex: 1;
  min-width: 0;
  font-size: 30rpx;
  font-weight: 600;
  line-height: 44rpx;
  color: #131722;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.tag {
  flex: none;
  padding: 2rpx 12rpx;
  border-radius: 8rpx;
  background: #eff1f3;
  color: #787b86;
  font-size: 22rpx;
}
.url {
  display: block;
  margin-top: 12rpx;
  font-size: 24rpx;
  line-height: 36rpx;
  color: #787b86;
  word-break: break-all;
}
.ops {
  display: flex;
  gap: 12rpx;
  margin-top: 24rpx;
}
.op {
  flex: 1;
  height: 64rpx;
  border-radius: 12rpx;
  background: #f5f7fa;
  color: #131722;
  font-size: 24rpx;
  display: flex;
  align-items: center;
  justify-content: center;
}
.op.primary {
  background: #131722;
  color: #ffffff;
}
.op.dis {
  opacity: 0.45;
  pointer-events: none;
}
.tail {
  height: 32rpx;
}
.field {
  margin-top: 24rpx;
}
.lab {
  display: block;
  margin-bottom: 12rpx;
  font-size: 24rpx;
  color: #787b86;
}
.types {
  display: flex;
  gap: 12rpx;
}
.type {
  flex: 1;
  height: 64rpx;
  border-radius: 12rpx;
  background: #f5f7fa;
  color: #787b86;
  font-size: 24rpx;
  display: flex;
  align-items: center;
  justify-content: center;
}
.type.on {
  background: #131722;
  color: #ffffff;
}
.form-layer {
  background: transparent;
  z-index: 1200;
}
.form-mask {
  position: absolute;
  inset: 0;
  background: rgba(19, 23, 34, 0.45);
}
.form-layer .xbg-modal {
  position: relative;
  z-index: 1;
}
</style>
<style>
page {
  background: #f5f7fa;
  height: 100%;
  overflow: hidden;
}
</style>
