<template>
  <pc-layout>
    <view class="xbg-page-fill col">
      <xbg-nav :title="t('select.title')" center white border />
      <view class="body" :style="{ marginBottom: tabH + 'px' }">
        <z-paging
          ref="pagingRef"
          v-model="list"
          :fixed="false"
          :auto-show-back-to-top="false"
          :lower-threshold="120"
          :refresher-threshold="44"
          :refresher-enabled="true"
          :show-refresher-update-time="false"
          :empty-view-text="emptyText"
          :empty-view-error-text="t('common.loadFailed')"
          :show-loading-more-no-more-view="list.length > 0"
          :loading-more-loading-text="t('common.loadingMore')"
          :loading-more-no-more-text="t('common.noMore')"
          :loading-more-fail-text="t('common.loadFailed')"
          :refresher-default-text="t('common.refreshing')"
          :refresher-pulling-text="t('common.refreshing')"
          :refresher-refreshing-text="t('common.refreshing')"
          :refresher-complete-text="''"
          refresher-theme-style="black"
          loading-more-theme-style="black"
          bg-color="#f5f7fa"
          :paging-style="{ background: '#f5f7fa' }"
          @query="onQuery"
        >
          <template #top>
            <view class="card-top">
              <scroll-view class="card-art" scroll-x :show-scrollbar="false">
                <view
                  :class="
                    sourceId === 'all'
                      ? 'card-body-btn-select'
                      : 'card-body-btn'
                  "
                  @tap="selectSource('all')"
                >
                  <text class="type-link">{{ t('common.all') }}</text>
                </view>
                <view
                  v-for="source in sources"
                  :key="source.sourceId"
                  :class="
                    sourceId === source.sourceId
                      ? 'card-body-btn-select'
                      : 'card-body-btn'
                  "
                  @tap="selectSource(source.sourceId)"
                >
                  <text class="type-link">{{ source.sourceName }}</text>
                </view>
              </scroll-view>
            </view>
          </template>
          <view
            v-for="item in list"
            :key="item.assetsId"
            class="post-row"
            @click="openDetail(item.assetsId)"
          >
            <view class="post-head">
              <view class="post-left">
                <text v-if="item.authorName" class="author-name">{{
                  item.authorName
                }}</text>
                <text v-if="item.authorName && item.publishedTime" class="dot"
                  >·</text
                >
                <text v-if="item.publishedTime" class="post-time">{{
                  formatTime(item.publishedTime)
                }}</text>
                <text v-if="item.sourceName" class="dot"> · </text>
                <text v-if="item.sourceName" class="post-time">{{
                  item.sourceName
                }}</text>
              </view>
            </view>
            <view v-if="isPost(item.type)" class="post-text post-body">{{
              postPreview(item)
            }}</view>
            <template v-else>
              <view class="post-text">{{ item.title }}</view>
              <view v-if="item.summary" class="post-foot">
                <text class="metric">{{ item.summary }}</text>
              </view>
            </template>
          </view>
          <template #empty>
            <xbg-empty
              :text="emptyText"
              :action="t('select.goSources')"
              @action="goSources"
            />
          </template>
        </z-paging>
      </view>
      <xbg-tabbar active="select" />

      <view v-if="sheetOpen" class="scrim" @click="closeSheet" />
      <view v-if="sheetOpen" class="sheet">
        <view class="sheet-handle" @click="closeSheet">
          <view class="handle-bar" />
        </view>
        <view class="sheet-head">
          <text class="head-title">{{ t('select.detailTitle') }}</text>
          <view class="head-side">
            <template v-if="editing">
              <view
                class="head-action"
                :class="{ dis: saving || rejecting }"
                @click="cancelEdit"
              >
                <text>{{ t('common.cancel') }}</text>
              </view>
              <view
                class="head-action"
                :class="{ dis: saving || rejecting }"
                @click="onSaveEdit"
              >
                <text>{{ t('common.save') }}</text>
              </view>
            </template>
            <template v-else>
              <view
                v-if="isAdmin"
                class="head-action"
                :class="{
                  dis: rejecting || saving || detailLoading || !detail,
                }"
                @click="startEdit"
              >
                <text>{{ t('select.edit') }}</text>
              </view>
              <view
                v-if="isAdmin"
                class="reject-btn"
                :class="{ dis: rejecting || saving }"
                @click="askReject"
              >
                <text>{{ t('select.reject') }}</text>
              </view>
            </template>
            <view class="close-btn" @click="closeSheet">
              <text>{{ t('common.close') }}</text>
            </view>
          </view>
        </view>
        <view v-if="embedSource && !editing" class="sheet-rss">
          <view class="rss-fallback">
            <text class="rss-fallback-text">{{
              t('select.embedBlocked')
            }}</text>
            <text class="rss-fallback-link" @click="openSourceInBrowser">{{
              t('select.openExternal')
            }}</text>
          </view>
          <iframe
            class="detail-frame"
            :src="detail?.sourceUrl"
            :key="detail?.sourceUrl"
          />
        </view>
        <view v-else-if="editing" class="sheet-body sheet-edit">
          <view v-if="detailLoading" class="xbg-footer-hint">{{
            t('common.refreshing')
          }}</view>
          <view
            v-else-if="detailError"
            class="xbg-footer-hint"
            @click="loadDetail(detailId!)"
            >{{ t('common.loadFailed') }}</view
          >
          <view v-else-if="detail" class="detail-pane detail-pane-edit">
            <view class="xbg-kicker"
              >{{ detail.authorName }} · {{ publishedTime }}</view
            >
            <input
              ref="editTitleRef"
              class="xbg-input detail-edit-title"
              :key="'title-' + editKey"
              :value="editTitle"
              :placeholder="t('create.titleLabel')"
              placeholder-class="ph"
              @input="onEditTitle"
              @blur="onEditTitle"
            />
            <!-- #ifdef H5 -->
            <RichEditor
              ref="editBodyRef"
              v-model="editContent"
              class="select-rich-editor"
              :key="'body-' + editKey"
              :placeholder="t('create.bodyLabel')"
              :uploadImage="handleEditorImageUpload"
              minHeight="120px"
            />
            <!-- #endif -->
            <!-- #ifndef H5 -->
            <textarea
              ref="editBodyRef"
              class="xbg-textarea lg detail-edit-body"
              :key="'body-' + editKey"
              :value="editContent"
              :placeholder="t('create.bodyLabel')"
              placeholder-class="ph"
              @input="onEditContent"
              @blur="onEditContent"
            />
            <!-- #endif -->
          </view>
        </view>
        <scroll-view v-else scroll-y class="sheet-body">
          <view v-if="detailLoading" class="xbg-footer-hint">{{
            t('common.refreshing')
          }}</view>
          <view
            v-else-if="detailError"
            class="xbg-footer-hint"
            @click="loadDetail(detailId!)"
            >{{ t('common.loadFailed') }}</view
          >
          <view v-else-if="detail" class="detail-pane">
            <view class="xbg-kicker"
              >{{ detail.authorName }} · {{ publishedTime }}</view
            >
            <view
              v-if="!isPost(detail.type)"
              class="xbg-h1 detail-title"
              style="margin-bottom: 30rpx"
            >
              <u-link
                style="color: #000; font-size: 32rpx; font-weight: bold"
                :href="detail.sourceUrl"
                target="_blank"
                >{{ detail.title }}
              </u-link>
            </view>
            <view v-if="contentKind === 'rss'" class="xbg-body16 detail-html">
              <text v-if="rssSummary">{{ rssSummary }}</text>
              <view class="xbg-footer-hint">{{ t('select.noSource') }}</view>
            </view>
            <view
              v-else-if="contentKind === 'video' && isBlockedVideoUrl(mediaSrc)"
              class="detail-ext-video"
              @click="openExternalVideo(mediaSrc)"
            >
              <text>{{ t('select.openVideo') }}</text>
            </view>
            <video
              v-else-if="contentKind === 'video'"
              class="detail-media"
              :src="mediaSrc"
              controls
              object-fit="contain"
            />
            <audio
              v-else-if="contentKind === 'sound'"
              class="detail-media"
              :src="mediaSrc"
              controls
            />
            <div
              v-else-if="isRichKind"
              class="xbg-body16 detail-html"
              @click="onHtmlClick"
            >
              <template v-for="(part, index) in detailParts" :key="index">
                <div v-if="part.kind === 'html'" v-html="part.html" />
                <view
                  v-else-if="isBlockedVideoUrl(part.src)"
                  class="detail-ext-video"
                  :data-external-video="part.src"
                >
                  <text>{{ t('select.openVideo') }}</text>
                </view>
                <video
                  v-else
                  class="detail-rich-video"
                  :src="part.src"
                  :poster="part.poster || undefined"
                  controls
                  playsinline
                  object-fit="contain"
                  referrerpolicy="no-referrer"
                />
              </template>
            </div>
            <view v-else class="xbg-body16 detail-html detail-plain">
              <text>{{ detail.content }}</text>
            </view>
            <view v-if="needsMedia && !mediaSrc" class="xbg-footer-hint">{{
              t('select.noMedia')
            }}</view>
            <view style="height: 40rpx" />
          </view>
        </scroll-view>
        <view class="sheet-actions">
          <view class="action-row">
            <view
              v-if="isPost(detail?.type)"
              class="source-btn ghost"
              :class="{ dis: !detail?.sourceUrl }"
              @click="openSource"
            >
              <text>{{ t('select.viewSource') }}</text>
            </view>
            <view
              class="source-btn"
              :class="{ dis: detail?.selected || selecting }"
              @click="onSelect"
            >
              <text>{{
                detail?.selected ? t('select.chosen') : t('select.choose')
              }}</text>
            </view>
          </view>
          <view class="sheet-hint">
            {{
              detail?.selected ? t('select.hintChosen') : t('select.hintChoose')
            }}
          </view>
        </view>
      </view>

      <view
        v-if="showReject"
        class="xbg-modal-wrap"
        @click.self="showReject = false"
      >
        <view class="xbg-modal">
          <view class="xbg-modal-title">{{ t('select.rejectTitle') }}</view>
          <view class="xbg-muted14">{{ t('select.rejectBody') }}</view>
          <view class="xbg-btn-row" style="margin-top: 32rpx">
            <view class="xbg-btn ghost" @click="showReject = false">{{
              t('common.cancel')
            }}</view>
            <view
              class="xbg-btn"
              :class="{ dis: rejecting }"
              @click="onReject"
              >{{ t('common.confirm') }}</view
            >
          </view>
        </view>
      </view>
    </view>
  </pc-layout>
</template>

<script setup lang="ts">
import { computed, ref } from 'vue';
import { onShow } from '@dcloudio/uni-app';
import { useI18n } from 'vue-i18n';
import XbgNav from '@/components/xbg/xbg-nav.vue';
import XbgTabbar from '@/components/xbg/xbg-tabbar.vue';
import XbgEmpty from '@/components/xbg/xbg-empty.vue';
import { ingestApi, errMessage, batchHasMore } from '@/api/xbg';
import type { IngestAssetVO, IngestSourceVO } from '@/api/xbg';
import { getToken, getUserId } from '@/utils/auth';
import cache from '@/utils/cache';
import { uploadImage } from '@/api/app';
import { formatInTz, tabbarHeight, toast } from '@/utils/xbg';
import { isBlockedVideoUrl, openExternalVideo } from '@/utils/external-video';
import { formatTime } from '@/utils/format';
// #ifdef H5
import RichEditor from '@/components/RichEditor/RichEditor.vue';
// #endif

const { t } = useI18n();
const pagingRef = ref<any>();
const list = ref<IngestAssetVO[]>([]);
const sourceId = ref<number | 'all'>('all');
const sources = ref<IngestSourceVO[]>([]);
const tabH = computed(() => tabbarHeight());
const sheetOpen = ref(false);
const detailId = ref<number | null>(null);
const detail = ref<IngestAssetVO | null>(null);
const detailLoading = ref(false);
const detailError = ref(false);
const selecting = ref(false);
const isAdmin = ref(false);
const rejecting = ref(false);
const showReject = ref(false);
const editing = ref(false);
const saving = ref(false);
const editTitle = ref('');
const editContent = ref('');
const editKey = ref(0);
const editTitleRef = ref<any>(null);
const editBodyRef = ref<any>(null);

const emptyText = computed(() =>
  sourceId.value !== 'all' ? t('select.emptyFilter') : t('select.empty'),
);
const published = computed(() =>
  formatInTz(detail.value?.publishedTime, 'Asia/Shanghai', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
  }).replace(/\//g, '-'),
);
const publishedTime = computed(() => detail.value?.publishedTime);
const contentKind = computed(() =>
  (detail.value?.contentType || '').trim().toLowerCase(),
);
const isRichKind = computed(() =>
  ['rich', 'html', 'markdown'].includes(contentKind.value),
);
const needsMedia = computed(
  () => contentKind.value === 'video' || contentKind.value === 'sound',
);
const mediaSrc = computed(() =>
  mediaAddress(detail.value?.content, detail.value?.sourceUrl),
);
const embedSource = computed(
  () => contentKind.value === 'rss' && !!detail.value?.sourceUrl,
);
const rssSummary = computed(() =>
  toPlain(
    (detail.value?.content || detail.value?.summary || '').replace(
      /<a\b[^>]*>[\s\S]*?<\/a>/gi,
      '',
    ),
  ).trim(),
);
const safeHtml = computed(() => {
  const content = detail.value?.content || '';
  const html =
    contentKind.value === 'markdown' ? markdownToHtml(content) : content;
  return sanitizeHtml(html);
});
const detailParts = computed(() => splitDetailHtml(safeHtml.value));

function mediaAddress(content?: string, sourceUrl?: string) {
  const body = (content || '').trim();
  if (/^https?:\/\//i.test(body)) return body;
  return (sourceUrl || '').trim();
}

function isPost(type?: number) {
  return Number(type) === 1;
}

function postPreview(item: IngestAssetVO) {
  return toPlain(item.content || '')
    .replace(/\s+/g, ' ')
    .trim();
}

function openSource() {
  const url = (detail.value?.sourceUrl || '').trim();
  if (!url || typeof window === 'undefined') return;
  window.open(url, '_blank', 'noopener,noreferrer');
}

function toPlain(value: string) {
  return value
    .replace(/<br\s*\/?>/gi, '\n')
    .replace(/<[^>]+>/g, '')
    .replace(/&nbsp;/g, ' ')
    .replace(/&amp;/g, '&')
    .replace(/&lt;/g, '<')
    .replace(/&gt;/g, '>')
    .replace(/&quot;/g, '"')
    .replace(/&#39;/g, "'");
}

function markdownToHtml(markdown: string) {
  const escaped = markdown
    .replace(/&/g, '&amp;')
    .replace(/</g, '&lt;')
    .replace(/>/g, '&gt;');
  return escaped
    .replace(/^### (.*)$/gm, '<h3>$1</h3>')
    .replace(/^## (.*)$/gm, '<h2>$1</h2>')
    .replace(/^# (.*)$/gm, '<h1>$1</h1>')
    .replace(/\*\*(.+?)\*\*/g, '<strong>$1</strong>')
    .replace(/\[(.+?)\]\((https?:[^)\s]+)\)/g, '<a href="$2">$1</a>')
    .replace(/\n/g, '<br/>');
}

function openSourceInBrowser() {
  const url = detail.value?.sourceUrl;
  if (!url) return;
  window.open(url, '_blank', 'noopener');
}

function sanitizeHtml(html: string) {
  return html
    .replace(/<script[\s\S]*?>[\s\S]*?<\/script>/gi, '')
    .replace(/<style[\s\S]*?>[\s\S]*?<\/style>/gi, '')
    .replace(/\son\w+\s*=\s*(['"])[\s\S]*?\1/gi, '')
    .replace(/\son\w+\s*=\s*[^\s>]+/gi, '')
    .replace(/\s(?:width|height)\s*=\s*(['"])auto\1/gi, '');
}

function attrValue(source: string, name: string) {
  const match = source.match(
    new RegExp(
      `\\b${name}\\s*=\\s*(?:"([^"]*)"|'([^']*)'|([^\\s"'=<>]+))`,
      'i',
    ),
  );
  return (match?.[1] ?? match?.[2] ?? match?.[3] ?? '').trim();
}

type DetailPart =
  | { kind: 'html'; html: string }
  | { kind: 'video'; src: string; poster: string };

function splitDetailHtml(html: string): DetailPart[] {
  const parts: DetailPart[] = [];
  const re = /<video\b([^>]*)>([\s\S]*?)<\/video>|<video\b([^>]*?)\/?>/gi;
  let last = 0;
  let match: RegExpExecArray | null;
  while ((match = re.exec(html))) {
    const before = html.slice(last, match.index);
    if (before.trim()) parts.push({ kind: 'html', html: before });
    const attrs = match[1] ?? match[3] ?? '';
    const inner = match[2] ?? '';
    const src = attrValue(attrs, 'src') || attrValue(inner, 'src');
    if (src) {
      parts.push({
        kind: 'video',
        src,
        poster: attrValue(attrs, 'poster'),
      });
    }
    last = match.index + match[0].length;
  }
  const rest = html.slice(last);
  if (rest.trim()) parts.push({ kind: 'html', html: rest });
  if (!parts.length && html.trim()) parts.push({ kind: 'html', html });
  return parts;
}

function onHtmlClick(event: MouseEvent) {
  const target = event.target as HTMLElement | null;
  const external = target?.closest?.('[data-external-video]');
  const externalUrl = external?.getAttribute('data-external-video') || '';
  if (externalUrl) {
    event.preventDefault();
    openExternalVideo(externalUrl);
    return;
  }
  if (target?.closest?.('video, uni-video')) return;
  const anchor = target?.closest?.('a');
  const href = anchor?.getAttribute('href') || '';
  if (!href || href.startsWith('javascript:')) return;
  event.preventDefault();
  window.open(href, '_blank', 'noopener');
}

onShow(() => {
  loadSources();
  isAdmin.value = Number(getUserId()) === 1;
  if (!isAdmin.value) {
    editing.value = false;
    showReject.value = false;
  }
});

async function loadSources() {
  try {
    sources.value = await ingestApi.listSources();
  } catch {}
}
function selectSource(id: number | 'all') {
  if (sourceId.value === id) return;
  sourceId.value = id;
  pagingRef.value?.reload();
}

async function onQuery(pageNo: number, pageSize: number) {
  try {
    const res = await ingestApi.pageAssets({
      page: pageNo,
      size: pageSize,
      sourceId: sourceId.value === 'all' ? undefined : Number(sourceId.value),
    });
    const records = res?.records || [];
    pagingRef.value?.completeByNoMore(
      records,
      !batchHasMore(records, pageSize),
    );
  } catch (e) {
    pagingRef.value?.complete(false);
    toast(errMessage(e));
  }
}

function goSources() {
  uni.navigateTo({ url: '/pages/mine/sources' });
}

async function openDetail(id: number) {
  sheetOpen.value = true;
  await loadDetail(id);
}

async function loadDetail(id: number) {
  detailId.value = id;
  detailLoading.value = true;
  detailError.value = false;
  editing.value = false;
  try {
    detail.value = await ingestApi.getAsset(id);
  } catch {
    detailError.value = true;
    detail.value = null;
  } finally {
    detailLoading.value = false;
  }
}

function closeSheet() {
  sheetOpen.value = false;
  showReject.value = false;
  editing.value = false;
}

function startEdit() {
  if (
    !isAdmin.value ||
    rejecting.value ||
    saving.value ||
    detailLoading.value ||
    !detail.value
  )
    return;
  if (detail.value.assetsId !== detailId.value) return;
  showReject.value = false;
  editTitle.value = detail.value.title || '';
  editContent.value = detail.value.content || '';
  editKey.value += 1;
  editing.value = true;
}

function cancelEdit() {
  if (saving.value || rejecting.value) return;
  editTitle.value = detail.value?.title || '';
  editContent.value = detail.value?.content || '';
  editing.value = false;
}

function eventValue(event: any): string | undefined {
  if (typeof event?.detail?.value === 'string') return event.detail.value;
  if (typeof event?.target?.value === 'string') return event.target.value;
  return undefined;
}

function fieldValue(inst: any): string | undefined {
  const root = inst?.$el || inst;
  if (root && typeof root.value === 'string') return root.value;
  const field = root?.querySelector?.('input,textarea');
  return field && typeof field.value === 'string' ? field.value : undefined;
}

function onEditTitle(event: any) {
  const next = eventValue(event);
  if (next != null) editTitle.value = next;
}

function onEditContent(event: any) {
  const next = eventValue(event);
  if (next != null) editContent.value = next;
}

function commitEditors() {
  const nextTitle = fieldValue(editTitleRef.value);
  if (nextTitle != null) editTitle.value = nextTitle;
  // #ifdef H5
  const html = editBodyRef.value?.getHtml?.();
  if (typeof html === 'string') editContent.value = html;
  // #endif
  // #ifndef H5
  const nextBody = fieldValue(editBodyRef.value);
  if (nextBody != null) editContent.value = nextBody;
  // #endif
}

async function normalizeUploadFile(fileOrPath: any, fileName = 'image.png') {
  if (!fileOrPath) return null;
  if (typeof File !== 'undefined' && fileOrPath instanceof File) {
    return fileOrPath;
  }
  if (typeof Blob !== 'undefined' && fileOrPath instanceof Blob) {
    return new File([fileOrPath], fileName, {
      type: fileOrPath.type || 'image/png',
    });
  }
  if (typeof fileOrPath === 'string') {
    if (
      fileOrPath.startsWith('blob:') ||
      fileOrPath.startsWith('http') ||
      fileOrPath.startsWith('data:')
    ) {
      const resp = await fetch(fileOrPath);
      const blob = await resp.blob();
      const ext = (blob.type && blob.type.split('/')[1]) || 'png';
      return new File(
        [blob],
        fileName.includes('.') ? fileName : `image.${ext}`,
        { type: blob.type || 'image/png' },
      );
    }
  }
  return fileOrPath;
}

async function handleEditorImageUpload(fileOrPath: any) {
  const file = await normalizeUploadFile(fileOrPath);
  if (!file) {
    throw new Error('无效的图片文件');
  }
  if (typeof file === 'string') {
    const res: any = await uploadImage(file, getToken());
    if (res && res.code === 0 && res.data && res.data.fileUrl) {
      return res.data.fileUrl;
    }
    throw new Error((res && res.msg) || '上传失败');
  }
  return new Promise<string>((resolve, reject) => {
    const token = getToken();
    const tenantId = cache.getTenant();
    const isH5Env = import.meta.env.VITE_IS_H5 === 'true';
    const baseUrl = isH5Env ? '/api' : import.meta.env.VITE_APP_BASE_URL || '';
    const uploadUrl = baseUrl + '/push/file/upload';
    const formData = new FormData();
    formData.append('file', file);
    const xhr = new XMLHttpRequest();
    xhr.open('POST', uploadUrl);
    xhr.setRequestHeader('Authorization', `Bearer ${token}`);
    xhr.setRequestHeader('TENANT-ID', String(tenantId ?? ''));
    xhr.setRequestHeader('CLIENT-TOC', 'Y');
    xhr.onload = () => {
      if (xhr.status === 200) {
        try {
          const res = JSON.parse(xhr.responseText);
          if (res.code === 0 && res.data && res.data.fileUrl) {
            resolve(res.data.fileUrl);
          } else {
            uni.showToast({ title: '图片上传失败', icon: 'none' });
            reject(new Error(res.msg || '上传失败'));
          }
        } catch (e) {
          reject(e);
        }
      } else {
        uni.showToast({ title: '图片上传失败', icon: 'none' });
        reject(new Error('上传失败'));
      }
    };
    xhr.onerror = () => {
      uni.showToast({ title: '图片上传失败', icon: 'none' });
      reject(new Error('网络错误'));
    };
    xhr.send(formData);
  });
}

function isUpdatedAsset(res: unknown): res is IngestAssetVO {
  return (
    !!res &&
    typeof res === 'object' &&
    ('title' in res || 'content' in res || 'assetsId' in res)
  );
}

async function onSaveEdit() {
  if (
    !isAdmin.value ||
    !editing.value ||
    saving.value ||
    rejecting.value ||
    !detail.value
  )
    return;
  commitEditors();
  const assetsId = detail.value.assetsId;
  const title = editTitle.value;
  const content = editContent.value;
  saving.value = true;
  try {
    const res = await ingestApi.update({ assetsId, title, content });
    const updated = isUpdatedAsset(res) ? res : null;
    const nextTitle = updated?.title ?? title;
    const nextContent = updated?.content ?? content;
    if (sheetOpen.value && detail.value?.assetsId === assetsId) {
      detail.value = {
        ...detail.value,
        ...(updated || {}),
        assetsId,
        title: nextTitle,
        content: nextContent,
      };
    }
    list.value = list.value.map((it) => {
      if (it.assetsId !== assetsId) return it;
      const row: IngestAssetVO = {
        ...it,
        title: nextTitle,
        content: nextContent,
      };
      if (updated?.summary != null) row.summary = updated.summary;
      return row;
    });
    editing.value = false;
    toast(t('select.saved'));
  } catch (e) {
    toast(errMessage(e));
  } finally {
    saving.value = false;
  }
}

function askReject() {
  if (!isAdmin.value || rejecting.value || saving.value || editing.value)
    return;
  const id = detail.value?.assetsId ?? detailId.value;
  if (id == null) return;
  showReject.value = true;
}

async function onReject() {
  if (rejecting.value || saving.value || editing.value) return;
  const id = detail.value?.assetsId ?? detailId.value;
  if (id == null) return;
  rejecting.value = true;
  try {
    await ingestApi.delete(id);
    list.value = list.value.filter((it) => it.assetsId !== id);
    detail.value = null;
    detailId.value = null;
    sheetOpen.value = false;
    showReject.value = false;
    editing.value = false;
    toast(t('select.rejectOk'));
  } catch (e) {
    toast(errMessage(e));
  } finally {
    rejecting.value = false;
  }
}

async function onSelect() {
  if (!detail.value || detail.value.selected || selecting.value) return;
  selecting.value = true;
  try {
    const draft = await ingestApi.select(detail.value.assetsId);
    detail.value = { ...detail.value, selected: true, draftId: draft.id };
    list.value = list.value.map((it) =>
      it.assetsId === detail.value!.assetsId
        ? { ...it, selected: true, draftId: draft.id }
        : it,
    );
    toast(t('select.selectedToast'));
  } catch (e) {
    toast(errMessage(e));
    // 已选择则同步按钮状态
    if (String(errMessage(e)).includes('已选入')) {
      detail.value = { ...detail.value, selected: true };
    }
  } finally {
    selecting.value = false;
  }
}
</script>

<style scoped>
.col {
  display: flex;
  flex-direction: column;
  height: 100vh;
  background: #f5f7fa;
}
.col :deep(.xbg-status) {
  background: #ffffff !important;
}
.col :deep(.xbg-nav) {
  height: 88rpx;
  background: #ffffff;
  border-bottom: 1rpx solid #f0f2f5;
}
.col :deep(.xbg-nav-mid) {
  font-size: 32rpx;
  font-weight: 500;
  color: #131722;
}
.col :deep(.xbg-tabbar) {
  background: #ffffff;
  border-top: 1rpx solid #f0f2f5;
}
.col :deep(.xbg-tab) {
  color: #787b86;
  font-size: 22rpx;
  font-weight: 400;
}
.col :deep(.xbg-tab.on) {
  color: #131722;
  font-weight: 500;
}
.body {
  flex: 1;
  height: 0;
  position: relative;
  background: #f5f7fa;
}
.card-top {
  flex: none;
  height: 120rpx;
  background: #ffffff;
  padding: 20rpx 40rpx 30rpx 40rpx;
  box-sizing: border-box;
}
.card-art {
  white-space: nowrap;
  height: 70rpx;
  border-bottom: 1rpx solid rgb(227, 225, 225);
}
.card-body-btn,
.card-body-btn-select {
  display: inline-block;
  padding: 0 30rpx 8rpx;
  font-size: 28rpx;
  line-height: 60rpx;
  flex-shrink: 0;
}
.card-body-btn-select {
  border-bottom: 2rpx solid #131722;
}
.type-link {
  color: rgba(117, 117, 117, 1);
}
.card-body-btn-select .type-link {
  color: #131722;
  font-weight: 500;
}
.post-row {
  padding: 26rpx 40rpx 26rpx 40rpx;
  background: #ffffff;
  border-bottom: 1rpx solid #f0f2f5;
}
.post-head {
  display: flex;
  align-items: center;
  min-width: 0;
  margin-bottom: 8rpx;
}
.post-left {
  display: flex;
  align-items: center;
  min-width: 0;
}
.author-name {
  flex: none;
  /* max-width: 46%;
  overflow: hidden; */
  text-overflow: ellipsis;
  white-space: nowrap;
  font-size: 24rpx;
  font-weight: 300;
  color: #787b86;
}
.post-time,
.dot {
  flex: none;
  margin-left: 8rpx;
  font-size: 24rpx;
  color: #787b86;
}

.post-text {
  display: -webkit-box;
  -webkit-box-orient: vertical;
  -webkit-line-clamp: 2;
  overflow: hidden;
  font-size: 30rpx;
  font-weight: 500;
  line-height: 46rpx;
  color: #131722;
  word-break: break-word;
}
.post-body {
  -webkit-line-clamp: 3;
  font-size: 26rpx;
  font-weight: 400;
  line-height: 46rpx;
  color: #131722;
}
.post-foot {
  margin-top: 10rpx;
}
.metric {
  display: -webkit-box;
  -webkit-box-orient: vertical;
  -webkit-line-clamp: 2;
  overflow: hidden;
  font-size: 24rpx;
  line-height: 34rpx;
  color: #787b86;
}
.head-title {
  flex: 1;
  min-width: 0;
  font-size: 32rpx;
  font-weight: 500;
  color: #131722;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.head-side {
  display: flex;
  align-items: center;
  flex: none;
  flex-wrap: nowrap;
}
.head-action,
.reject-btn {
  height: 56rpx;
  padding: 0 16rpx;
  margin-left: 12rpx;
  display: flex;
  align-items: center;
  flex: none;
  font-size: 24rpx;
  font-weight: 500;
  white-space: nowrap;
  color: #131722;
  background: #f5f7fa;
  border-radius: 999rpx;
}
.head-action.dis,
.reject-btn.dis,
.source-btn.dis {
  opacity: 0.45;
  pointer-events: none;
}
.detail-edit-title,
.detail-edit-body {
  width: 100%;
  box-sizing: border-box;
  border: 1rpx solid #e0e3eb;
  background: #ffffff;
  color: #131722;
  font-size: 28rpx;
  border-radius: 12rpx;
}
.detail-edit-title {
  margin-bottom: 16rpx;
}
.detail-pane {
  width: 100%;
  max-width: 100%;
  min-width: 0;
  overflow: hidden;
  box-sizing: border-box;
  padding: 24rpx 28rpx 32rpx;
}
.xbg-link {
  color: #131722;
  word-break: break-all;
  text-decoration: underline;
}
.detail-title {
  margin-bottom: 16rpx;
  font-size: 34rpx;
  font-weight: 600;
  line-height: 48rpx;
  color: #131722;
  word-break: break-word;
}
.detail-html {
  max-width: 100%;
  overflow: hidden;
  word-break: break-word;
  overflow-wrap: anywhere;
  font-size: 28rpx;
  line-height: 1.65;
  color: #131722;
}
.detail-plain {
  white-space: pre-wrap;
}
.detail-html :deep(p) {
  margin: 0 0 16rpx;
  max-width: 100%;
}
.detail-html :deep(a) {
  color: #131722;
  text-decoration: underline;
  word-break: break-all;
}
.detail-html :deep(img) {
  display: block;
  max-width: 100% !important;
  width: auto !important;
  height: auto !important;
}
.detail-ext-video {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 100%;
  height: 60rpx;
  margin: 16rpx 0;
  border-radius: 16rpx;
  background: #131722;
  color: #ffffff;
  font-size: 28rpx;
  cursor: pointer;
}
.detail-html :deep(video),
.detail-html :deep(uni-video),
uni-video.detail-rich-video,
uni-video.detail-media {
  display: block;
  width: 100% !important;
  max-width: 100% !important;
  height: min(70vh, 520px) !important;
  max-height: 70vh !important;
  min-height: 180px !important;
  background: #111;
  border-radius: 16rpx;
  overflow: hidden;
}
.sheet-rss {
  flex: 1;
  height: 0;
  min-height: 0;
  display: flex;
  flex-direction: column;
}
.rss-fallback {
  flex: none;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16rpx;
  padding: 16rpx 28rpx;
  background: #f5f7fa;
  border-bottom: 1rpx solid #f0f2f5;
}
.rss-fallback-text {
  flex: 1;
  font-size: 24rpx;
  line-height: 36rpx;
  color: #787b86;
}
.rss-fallback-link {
  flex: none;
  font-size: 24rpx;
  color: #131722;
  text-decoration: underline;
}
.detail-frame {
  flex: 1;
  width: 100%;
  height: 0;
  min-height: 0;
  border: 0;
  background: #fff;
}
.detail-media {
  width: 100%;
  margin-top: 8rpx;
}
video.detail-media {
  height: min(70vh, 520px);
  background: #111;
  border-radius: 16rpx;
}
.scrim {
  position: fixed;
  left: 0;
  right: 0;
  top: 0;
  bottom: 0;
  background: rgba(19, 23, 34, 0.45);
  z-index: 1100;
}
.sheet {
  position: fixed;
  left: 0;
  right: 0;
  bottom: 0;
  height: 82vh;
  background: #ffffff;
  border-radius: 28rpx 28rpx 0 0;
  z-index: 1101;
  display: flex;
  flex-direction: column;
  overflow: hidden;
  max-width: 100vw;
  box-shadow: 0 -8rpx 32rpx rgba(0, 0, 0, 0.08);
}
.sheet-handle {
  flex: none;
  display: flex;
  justify-content: center;
  padding: 16rpx 0 4rpx;
}
.handle-bar {
  width: 72rpx;
  height: 8rpx;
  border-radius: 8rpx;
  background: #e0e3eb;
}
.sheet-head {
  flex: none;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 12rpx 28rpx 20rpx;
  border-bottom: 1rpx solid #f0f2f5;
}
.close-btn {
  flex: none;
  margin-left: 16rpx;
  padding: 8rpx 18rpx;
  border-radius: 999rpx;
  background: #f5f7fa;
  color: #131722;
  font-size: 24rpx;
}
.sheet-body {
  flex: 1;
  height: 0;
  min-width: 0;
  width: 100%;
  overflow-x: hidden;
  contain: inline-size;
}
.sheet-body.sheet-edit {
  overflow: visible;
  contain: none;
  display: flex;
  flex-direction: column;
}
.detail-pane.detail-pane-edit {
  flex: 1;
  min-height: 0;
  overflow: visible;
  display: flex;
  flex-direction: column;
}
.select-rich-editor {
  flex: 1 1 auto;
  min-height: 0;
  display: flex;
  flex-direction: column;
  overflow: visible;
  border: 1rpx solid #e0e3eb;
  border-radius: 12rpx;
  box-shadow: none;
}
.select-rich-editor:focus-within {
  border-color: #131722;
  box-shadow: none;
}
.select-rich-editor :deep(.rich-editor-toolbar) {
  flex: none;
  position: relative;
  z-index: 6;
  overflow: visible;
}
.select-rich-editor :deep(.w-e-toolbar),
.select-rich-editor :deep(.w-e-bar),
.select-rich-editor :deep(.w-e-bar-item),
.select-rich-editor :deep(.w-e-bar-item-group) {
  overflow: visible;
}
.select-rich-editor :deep(.w-e-bar-item button) {
  height: 28px !important;
  min-width: 28px !important;
  padding: 4px 6px !important;
}
.select-rich-editor :deep(.w-e-bar-item-menus-container),
.select-rich-editor :deep(.w-e-drop-panel) {
  z-index: 30;
}
.select-rich-editor :deep(.rich-editor-body) {
  flex: 1 1 auto;
  min-height: 120px;
  height: auto;
  overflow: auto;
}
.select-rich-editor :deep(.w-e-text-container) {
  min-height: 120px !important;
  height: auto !important;
}
.select-rich-editor :deep(.w-e-text-container [data-slate-editor]) {
  min-height: 120px !important;
  padding: 12px 16px !important;
  font-size: 15px !important;
}
.select-rich-editor :deep(.w-e-text-placeholder) {
  top: 12px !important;
  left: 16px !important;
  font-size: 15px !important;
}
.sheet-actions {
  flex: none;
  padding: 8rpx 28rpx calc(16rpx + env(safe-area-inset-bottom));
  background: #ffffff;
}
.action-row {
  display: flex;
  gap: 16rpx;
}
.source-btn {
  flex: 1;
  height: 80rpx;
  border-radius: 16rpx;
  background: #131722;
  color: #ffffff;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 28rpx;
}
.source-btn.ghost {
  background: #f5f7fa;
  color: #131722;
}
.sheet-hint {
  margin-top: 12rpx;
  text-align: center;
  font-size: 22rpx;
  color: #787b86;
}
.xbg-kicker,
.xbg-muted14,
.xbg-footer-hint {
  color: #787b86;
  font-size: 24rpx;
}
.xbg-modal-wrap {
  z-index: 1200;
}
.xbg-modal {
  border: 1rpx solid #f0f2f5;
  border-radius: 16rpx;
}
.xbg-modal-title {
  color: #131722;
  font-size: 32rpx;
  font-weight: 500;
}
.xbg-btn {
  height: 80rpx;
  border-radius: 16rpx;
  background: #131722;
  color: #ffffff;
  font-size: 28rpx;
  font-weight: 500;
}
.xbg-btn.ghost {
  background: #f5f7fa;
  color: #131722;
  border: none;
}
.xbg-empty {
  color: #787b86;
  font-size: 28rpx;
}
</style>
<style>
page {
  background: #f5f7fa;
}
.sheet .uni-scroll-view,
.sheet .uni-scroll-view-content {
  width: 100% !important;
  max-width: 100% !important;
  min-width: 0 !important;
  box-sizing: border-box;
}
.sheet :deep(uni-video) {
  display: block;
  width: 100%;
  max-width: 100%;
}
.sheet :deep(.detail-html video),
.sheet :deep(.w-e-text-container video) {
  display: block !important;
  width: 100% !important;
  max-width: 100% !important;
  height: min(70vh, 520px) !important;
  max-height: 70vh !important;
  min-height: 180px !important;
  object-fit: contain !important;
  background: #111;
  pointer-events: auto !important;
}
.sheet :deep(video.uni-video-video) {
  display: block !important;
  width: 100% !important;
  height: 100% !important;
  max-width: 100% !important;
  max-height: none !important;
  min-height: 0 !important;
  aspect-ratio: auto !important;
  object-fit: contain !important;
  pointer-events: auto !important;
  background: transparent !important;
}
</style>
