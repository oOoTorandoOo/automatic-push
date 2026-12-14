<template>
  <pc-layout>
  <view class="xbg-page-fill col">
    <xbg-nav :title="t('publish.detailTitle')" back center>
      <template #right>
        <view v-if="jobId" class="xbg-nav-link" :class="{ 'is-off': deleting }" @click="askDelete">{{ t('common.delete') }}</view>
        <view v-if="jobId" class="xbg-nav-link" @click="goPreview">{{ t('publish.preview') }}</view>
      </template>
    </xbg-nav>
    <scroll-view scroll-y class="body">
      <view class="pad">
        <view v-if="!jobId" class="banner">{{ t('publish.submitFirstHint') }}</view>
        <view v-if="authWarn" class="banner">{{ t('publish.authHint') }}</view>
        <view v-if="!bindings.length && loaded" class="banner" @click="goBind">{{ t('publish.bindHint') }}</view>
        <view v-if="job && (job.status === 3 || job.status === 5) && !pretendSuccess" class="banner">
          {{ job.platforms?.find(p => p.lastErrorMsg)?.lastErrorMsg || t('publish.publishNotFake') }}
        </view>
        <view v-if="job && job.publishType === 2 && job.status === 0" class="banner">{{ t('publish.scheduleStored') }}</view>

        <view class="xbg-field">
          <view class="xbg-label">{{ t('publish.fieldTitle') }}</view>
          <input
            ref="titleInput"
            class="xbg-input"
            :key="titleKey"
            :value="title"
            :placeholder="t('publish.fieldTitle')"
            placeholder-class="ph"
            @input="onTitleInput"
            @blur="onTitleInput"
          />
        </view>
        <view class="xbg-field">
          <view class="xbg-label">{{ t('publish.fieldBody') }}</view>
          <!-- #ifdef H5 -->
          <RichEditor
            ref="bodyInput"
            v-model="body"
            class="page-rich-editor"
            :placeholder="t('publish.fieldBody')"
            :uploadImage="uploadEditorImage"
            minHeight="240px"
          />
          <!-- #endif -->
          <!-- #ifndef H5 -->
          <textarea
            ref="bodyInput"
            class="xbg-textarea"
            :value="body"
            @input="onBodyInput"
            @blur="onBodyInput"
          />
          <!-- #endif -->
        </view>

        <view class="xbg-row">
          <text class="xbg-row-l">{{ t('publish.isPublic') }}</text>
          <xbg-switch v-model="isPublic" :label="isPublic ? t('publish.publicOn') : t('publish.publicOff')" />
        </view>
        <view class="xbg-row" @click="pickSchedule">
          <text class="xbg-row-l">{{ t('publish.method') }}</text>
          <view class="xbg-row-r">
            <text>{{ scheduleLabel }}</text>
            <xbg-icon name="caret-right" :size="16" />
          </view>
        </view>

        <view class="xbg-label" style="margin-top:24rpx;">{{ t('publish.choosePlatforms') }}</view>
        <view class="xbg-tiny" style="margin: 8rpx 0 8rpx;">{{ t('publish.choosePlatformsHint') }}</view>
        <view v-if="catalogFallback" class="xbg-tiny" style="margin-bottom:8rpx;">{{ t('publish.catalogFallback') }}</view>
        <view class="xbg-tiny" style="margin-bottom:8rpx;">{{ t('publish.bindReturnHint') }}</view>
        <view class="bind-btn" style="align-self:flex-start;margin:0 0 16rpx;" @click="onRefreshBindings">{{ t('publish.refreshBindings') }}</view>
        <view v-for="row in platformRows" :key="row.key" class="xbg-plat">
          <view class="plat-top">
            <view
              class="pick"
              :class="{ on: row.selected, dis: !row.selectable }"
              @click="togglePlatform(row)"
            >
              <xbg-icon :name="row.selected ? 'check' : 'circle'" :size="18" />
              <text class="plat-name">{{ row.label }}</text>
            </view>
            <view v-if="!row.selectable" class="bind-btn" @click="onBindPlatform(row.code)">{{ t('publish.bindAction') }}</view>
            <xbg-pill v-else-if="row.accountLabel" :text="row.accountLabel" tone="ok" icon="check" />
          </view>
          <view v-if="row.oauthConfigured === false" class="xbg-tiny" style="margin-top:8rpx;">{{ t('publish.oauthNotReady') }}</view>
        </view>

        <view v-if="platforms.length" class="xbg-label" style="margin-top:24rpx;">{{ t('publish.platformStatus') }}</view>
        <view v-for="row in platforms" :key="row.id" class="xbg-plat">
          <view class="plat-top">
            <text class="plat-name">{{ platName(row) }}</text>
            <xbg-pill :text="row.statusName || platLabel(row.status)" :tone="platTone(row.status)" :icon="platIcon(row.status)" />
          </view>
          <view v-if="row.lastErrorMsg" class="xbg-muted14" style="margin-top:12rpx;">{{ row.lastErrorMsg }}</view>
        </view>
        <view class="xbg-tiny" style="margin-top:8rpx;">{{ t('publish.bindFirst') }}</view>
      </view>
    </scroll-view>
    <view class="xbg-actions-bar foot">
      <view class="xbg-btn-row">
        <view v-if="jobId" class="xbg-btn ghost" @click="onSave">{{ t('publish.saveEdit') }}</view>
        <view class="xbg-btn" :class="{ dis: submitting }" @click="onPrimary">{{ primaryLabel }}</view>
      </view>
    </view>
    <view v-if="showDelete" class="xbg-modal-wrap" @click.self="closeDelete">
      <view class="xbg-modal">
        <view class="xbg-modal-title">{{ t('common.delete') }}</view>
        <view class="xbg-muted14">{{ t('publish.deleteConfirm') }}</view>
        <view class="xbg-btn-row" style="margin-top:32rpx;">
          <view class="xbg-btn ghost" @click="closeDelete">{{ t('common.cancel') }}</view>
          <view class="xbg-btn" :class="{ dis: deleting }" @click="onDelete">{{ t('common.confirm') }}</view>
        </view>
      </view>
    </view>
  </view>
  </pc-layout>
</template>

<script setup lang="ts">
import { computed, ref } from 'vue'
import { onLoad, onShow } from '@dcloudio/uni-app'
import { useI18n } from 'vue-i18n'
import XbgNav from '@/components/xbg/xbg-nav.vue'
import XbgSwitch from '@/components/xbg/xbg-switch.vue'
import XbgPill from '@/components/xbg/xbg-pill.vue'
import XbgIcon from '@/components/xbg/xbg-icon.vue'
import { draftApi, mineApi, publishApi, errMessage, bizMessage } from '@/api/xbg'
import type { ChannelBindingVO, PublishJobVO, PublishPlatformCatalogVO, PublishPlatformVO } from '@/api/xbg'
import { formatDateTime, openOfficialAuthUrl, toast } from '@/utils/xbg'
import { uploadEditorImage } from '@/utils/editor-image'
// #ifdef H5
import RichEditor from '@/components/RichEditor/RichEditor.vue'
// #endif

const { t } = useI18n()
const jobId = ref(0)
const draftId = ref(0)
const job = ref<PublishJobVO | null>(null)
const bindings = ref<ChannelBindingVO[]>([])
const selectedAccountIds = ref<number[]>([])
const loaded = ref(false)
const title = ref('')
const titleKey = ref(0)
const titleInput = ref<any>(null)
const body = ref('')
const bodyInput = ref<any>(null)
const isPublic = ref(true) // 未传时后端按 1；界面默认开
const publishType = ref<1 | 2>(1)
const scheduledTime = ref<string | null>(null)
const submitting = ref(false)
const deleting = ref(false)
const showDelete = ref(false)
const pretendSuccess = false

const platforms = computed(() => job.value?.platforms || [])

/** 仅在官方目录请求失败时降级使用，不作为主数据源。 */
const FALLBACK_CATALOG = [
  { code: 'x', name: 'X' },
  { code: 'instagram', name: 'Instagram' },
  { code: 'toutiao', name: '今日头条' },
  { code: 'douyin', name: '抖音' },
  { code: 'xiaohongshu', name: '小红书' }
]

type CatalogItem = { code: string; name: string; oauthConfigured?: boolean; bound?: boolean; channelAccountId?: number | null; platformUsername?: string; bindStatus?: number | null }

type PlatformRow = {
  key: string
  code: string
  label: string
  accountId?: number
  selectable: boolean
  selected: boolean
  accountLabel?: string
  oauthConfigured?: boolean
}

const catalogItems = ref<CatalogItem[]>([])
const catalogFallback = ref(false)
const knownOkIds = ref<Set<number>>(new Set())
const binding = ref(false)

function isBindingOk(item: ChannelBindingVO) {
  return item.status === 0
}

function codeOf(item: { platformCode?: string }) {
  return (item.platformCode || '').trim().toLowerCase()
}

function catalogList(): CatalogItem[] {
  if (catalogItems.value.length) return catalogItems.value
  return FALLBACK_CATALOG
}

const platformRows = computed<PlatformRow[]>(() => {
  const used = new Set<number>()
  const rows: PlatformRow[] = []
  for (const p of catalogList()) {
    const accounts = bindings.value.filter((b) => codeOf(b) === p.code)
    if (!accounts.length) {
      const id = p.channelAccountId != null ? Number(p.channelAccountId) : undefined
      const ok = !!id && p.bound !== false && p.bindStatus === 0
      if (id) used.add(id)
      rows.push({
        key: id ? `${p.code}-${id}` : p.code,
        code: p.code,
        label: p.name,
        accountId: ok ? id : id,
        selectable: ok,
        selected: !!(ok && id && selectedAccountIds.value.includes(id)),
        accountLabel: p.platformUsername || '',
        oauthConfigured: p.oauthConfigured
      })
      continue
    }
    for (const a of accounts) {
      used.add(a.id)
      const ok = isBindingOk(a)
      rows.push({
        key: `${p.code}-${a.id}`,
        code: p.code,
        label: p.name,
        accountId: a.id,
        selectable: ok,
        selected: ok && selectedAccountIds.value.includes(a.id),
        accountLabel: a.platformUsername || a.statusName || '',
        oauthConfigured: p.oauthConfigured
      })
    }
  }
  for (const a of bindings.value) {
    if (used.has(a.id)) continue
    const ok = isBindingOk(a)
    const code = codeOf(a) || String(a.id)
    rows.push({
      key: `extra-${a.id}`,
      code,
      label: (a.platformCode || code).toUpperCase(),
      accountId: a.id,
      selectable: ok,
      selected: ok && selectedAccountIds.value.includes(a.id),
      accountLabel: a.platformUsername || a.statusName || ''
    })
  }
  return rows
})
const authWarn = computed(() => bindings.value.some((a) => a.status === 1))
const scheduleLabel = computed(() => {
  if (publishType.value === 2 && scheduledTime.value) {
    return t('publish.methodSchedule') + ' · ' + formatDateTime(scheduledTime.value)
  }
  return publishType.value === 2 ? t('publish.methodSchedule') : t('publish.methodNow')
})
const primaryLabel = computed(() => {
  if (loaded.value && !platformRows.value.some((r) => r.selectable)) return t('publish.goBind')
  if (publishType.value === 2) return t('publish.methodSchedule')
  return t('publish.sendNow')
})

onLoad((q: any) => {
  jobId.value = Number(q?.id || q?.jobId || 0)
  draftId.value = Number(q?.draftId || q?.draft_id || 0)
  load()
})

onShow(() => {
  if (!loaded.value) return
  refreshAccounts({ keepSelection: true })
})

function collectOkIds(): number[] {
  const ids: number[] = []
  for (const a of bindings.value) {
    if (isBindingOk(a)) ids.push(a.id)
  }
  for (const p of catalogItems.value) {
    const id = p.channelAccountId != null ? Number(p.channelAccountId) : 0
    if (id && p.bound !== false && p.bindStatus === 0 && !ids.includes(id)) ids.push(id)
  }
  return ids
}

function mapCatalog(list: PublishPlatformCatalogVO[]): CatalogItem[] {
  return (list || []).map((item) => {
    const code = String(item.code || item.platformCode || '').trim().toLowerCase()
    return {
      code,
      name: item.name || item.platformName || code,
      oauthConfigured: item.oauthConfigured,
      bound: item.bound,
      channelAccountId: item.channelAccountId,
      platformUsername: item.platformUsername,
      bindStatus: item.bindStatus
    }
  }).filter((item) => item.code)
}

async function refreshAccounts(opt: { keepSelection: boolean }) {
  const prevSelected = [...selectedAccountIds.value]
  const prevKnown = new Set(knownOkIds.value)
  const [catalogRes, binds] = await Promise.all([
    publishApi.listPlatforms()
      .then((list) => ({ ok: true as const, list: Array.isArray(list) ? list : [] }))
      .catch(() => ({ ok: false as const, list: [] as PublishPlatformCatalogVO[] })),
    mineApi.bindings().catch(() => [] as ChannelBindingVO[])
  ])
  if (catalogRes.ok) {
    catalogFallback.value = false
    catalogItems.value = mapCatalog(catalogRes.list)
  } else if (!catalogItems.value.length) {
    catalogFallback.value = true
    catalogItems.value = FALLBACK_CATALOG.map((p) => ({ ...p }))
  } else {
    catalogFallback.value = true
  }
  bindings.value = binds
  const okIds = collectOkIds()
  if (!opt.keepSelection) {
    selectedAccountIds.value = okIds
  } else {
    const kept = prevSelected.filter((id) => okIds.includes(id))
    const newcomers = okIds.filter((id) => !prevKnown.has(id))
    selectedAccountIds.value = [...new Set([...kept, ...newcomers])]
  }
  knownOkIds.value = new Set(okIds)
}

async function onRefreshBindings() {
  try {
    await refreshAccounts({ keepSelection: true })
  } catch (e) {
    toast(errMessage(e))
  }
}

async function load() {
  loaded.value = false
  try {
    await refreshAccounts({ keepSelection: false })
    if (jobId.value) {
      const d = await publishApi.detail(jobId.value)
      applyJob(d)
    } else if (draftId.value) {
      const d = await draftApi.detail(draftId.value)
      setTitle(d.title || d.sourceTitle || '')
      body.value = d.body
      isPublic.value = d.isPublic !== 0
    }
  } catch (e) {
    toast(errMessage(e))
  } finally {
    loaded.value = true
  }
}

function setTitle(value: string) {
  title.value = value
  titleKey.value += 1
}

function fieldValue(inst: any): string | undefined {
  const root = inst?.$el || inst
  if (root && typeof root.value === 'string') return root.value
  const field = root?.querySelector?.('input,textarea')
  return field && typeof field.value === 'string' ? field.value : undefined
}

function eventValue(event: any): string | undefined {
  if (typeof event?.detail?.value === 'string') return event.detail.value
  if (typeof event?.target?.value === 'string') return event.target.value
  return undefined
}

function onTitleInput(event: any) {
  const next = eventValue(event)
  if (next != null) title.value = next
}

function onBodyInput(event: any) {
  const next = eventValue(event)
  if (next != null) body.value = next
}

function commitEditors() {
  const nextTitle = fieldValue(titleInput.value)
  if (nextTitle != null) title.value = nextTitle
  // #ifdef H5
  const html = bodyInput.value?.getHtml?.()
  if (typeof html === 'string') body.value = html
  // #endif
  // #ifndef H5
  const nextBody = fieldValue(bodyInput.value)
  if (nextBody != null) body.value = nextBody
  // #endif
}

function applyJob(d: PublishJobVO) {
  job.value = d
  jobId.value = d.id
  draftId.value = d.draftId
  setTitle(d.title || '')
  body.value = d.body
  isPublic.value = d.isPublic !== 0
  if (d.publishType === 2) {
    publishType.value = 2
    scheduledTime.value = d.scheduledTime || null
  }
}

function platName(row: PublishPlatformVO) {
  return `${(row.platformCode || 'X').toUpperCase()} · ${row.platformUsername || ''}`
}
function platLabel(s: number) {
  return ['待发布', '发布中', '成功', '失败', '已取消', '死信'][s] || ''
}
function platTone(s: number) {
  return s === 2 ? 'ok' : s === 3 || s === 5 ? 'bad' : s === 1 ? 'warn' : ''
}
function platIcon(s: number) {
  return s === 2 ? 'check-circle' : s === 3 || s === 5 ? 'close-circle' : 'circle'
}

function pickSchedule() {
  if (publishType.value === 1) {
    publishType.value = 2
    if (!scheduledTime.value) {
      const d = new Date()
      d.setDate(d.getDate() + 1)
      d.setHours(9, 0, 0, 0)
      scheduledTime.value = d.toISOString()
    }
  } else {
    publishType.value = 1
  }
}

function askDelete() {
  if (!jobId.value || deleting.value) return
  showDelete.value = true
}

function closeDelete() {
  if (deleting.value) return
  showDelete.value = false
}

async function onDelete() {
  if (!jobId.value || deleting.value) return
  deleting.value = true
  try {
    await publishApi.delete(jobId.value)
    showDelete.value = false
    toast(t('common.deleted'))
    setTimeout(() => uni.navigateBack(), 400)
  } catch (e) {
    deleting.value = false
    toast(errMessage(e))
  }
}

function goPreview() {
  if (!jobId.value) {
    toast(t('publish.needJobForPreview'))
    return
  }
  uni.navigateTo({ url: `/pages/publish/preview?id=${jobId.value}` })
}
function goBind() { uni.navigateTo({ url: '/pages/mine/bindings' }) }

function togglePlatform(row: PlatformRow) {
  if (!row.selectable || row.accountId == null) {
    onBindPlatform(row.code)
    return
  }
  const id = row.accountId
  if (selectedAccountIds.value.includes(id)) {
    selectedAccountIds.value = selectedAccountIds.value.filter((x) => x !== id)
  } else {
    selectedAccountIds.value = [...selectedAccountIds.value, id]
  }
}

async function onBindPlatform(code: string) {
  if (binding.value) return
  binding.value = true
  try {
    const vo = await publishApi.authUrl(code)
    const url = (vo?.authUrl || vo?.authorizeUrl || '').trim()
    if (!url) {
      toast(t('error.BIND_OAUTH_NOT_CONFIGURED'))
      return
    }
    // 拿到官方授权地址后再跳转；跳转前不把状态改成已绑定。
    openOfficialAuthUrl(url, catalogList().find((p) => p.code === code)?.name || code)
  } catch (e) {
    toast(bizMessage(e, t, t('error.BIND_OAUTH_FAILED')))
  } finally {
    binding.value = false
  }
}

async function onSave() {
  if (!jobId.value) return
  commitEditors()
  try {
    const d = await publishApi.update(jobId.value, {
      title: title.value,
      body: body.value,
      isPublic: isPublic.value ? 1 : 0,
      publishType: publishType.value,
      scheduledTime: publishType.value === 2 ? scheduledTime.value : null
    })
    applyJob(d)
    toast(t('create.saved'))
  } catch (e) {
    toast(errMessage(e))
  }
}

function showPublishResult(d: PublishJobVO) {
  applyJob(d)
  if (publishType.value === 2 && d.status === 0) {
    toast(t('publish.scheduleStored'))
    return
  }
  if (d.status === 2 || d.allPlatformSuccess) {
    toast(t('publish.submitOk'))
    return
  }
  const err = d.platforms?.find((p) => p.lastErrorMsg)?.lastErrorMsg
  toast(err || t('publish.publishNotFake'))
}

async function onPrimary() {
  if (loaded.value && !platformRows.value.some((r) => r.selectable)) return goBind()
  if (!draftId.value && !jobId.value) {
    toast(t('publish.needDraft'))
    return
  }
  commitEditors()
  if (publishType.value === 1 && !selectedAccountIds.value.length) {
    toast(t('publish.needPlatform'))
    return
  }
  submitting.value = true
  try {
    if (publishType.value === 2) {
      if (!jobId.value) {
        const d = await publishApi.submit({
          draftId: draftId.value,
          publishType: 2,
          scheduledTime: scheduledTime.value,
          isPublic: isPublic.value ? 1 : 0,
          title: title.value,
          body: body.value,
          channelAccountIds: selectedAccountIds.value
        })
        showPublishResult(d)
      } else {
        const d = await publishApi.update(jobId.value, {
          title: title.value,
          body: body.value,
          isPublic: isPublic.value ? 1 : 0,
          publishType: 2,
          scheduledTime: scheduledTime.value
        })
        showPublishResult(d)
      }
      return
    }
    const payload = {
      title: title.value,
      body: body.value,
      isPublic: isPublic.value ? 1 : 0,
      publishType: 1 as const,
      channelAccountIds: selectedAccountIds.value
    }
    const d = jobId.value
      ? await publishApi.send(jobId.value, payload)
      : await publishApi.submit({ draftId: draftId.value, ...payload, scheduledTime: null })
    showPublishResult(d)
  } catch (e) {
    toast(errMessage(e))
  } finally {
    submitting.value = false
  }
}

</script>

<style scoped>
.col { display: flex; flex-direction: column; height: 100%; min-height: 0; overflow: hidden; }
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
.foot { flex: 0 0 auto; height: auto; min-height: 0; margin-top: 0; }
.is-off { opacity: 0.35; pointer-events: none; }
.pad { padding: 24rpx 32rpx 40rpx; }
.banner { padding: 16rpx 0 8rpx; font-size: 24rpx; line-height: 40rpx; color: #787b86; }
.ph { color: #94A3B8; }
.page-rich-editor {
  min-height: 240px;
  border: 1rpx solid #e0e3eb;
  border-radius: 12rpx;
  box-shadow: none;
}
.page-rich-editor:focus-within { border-color: #131722; }
.page-rich-editor :deep(.rich-editor-toolbar) { position: relative; z-index: 6; overflow: visible; }
.page-rich-editor :deep(.w-e-toolbar),
.page-rich-editor :deep(.w-e-bar),
.page-rich-editor :deep(.w-e-bar-item),
.page-rich-editor :deep(.w-e-bar-item-group) { overflow: visible; }
.page-rich-editor :deep(.rich-editor-body),
.page-rich-editor :deep(.w-e-text-container) { min-height: 240px !important; height: auto !important; }
.page-rich-editor :deep(.w-e-text-container [data-slate-editor]) {
  min-height: 240px !important;
  padding: 12px 16px !important;
  font-size: 15px !important;
}
.page-rich-editor :deep(.w-e-text-placeholder) { top: 12px !important; left: 16px !important; }
.plat-top { display: flex; align-items: center; justify-content: space-between; gap: 16rpx; }
.plat-name { font-size: 30rpx; font-weight: 600; color: #131722; }
.pick { display: flex; align-items: center; gap: 12rpx; flex: 1; min-width: 0; }
.pick.dis { opacity: 0.45; }
.bind-btn {
  flex: none;
  height: 56rpx;
  padding: 0 20rpx;
  border-radius: 999rpx;
  background: #f5f7fa;
  color: #131722;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24rpx;
  font-weight: 500;
}
</style>
<style>
page { background: #f5f7fa; height: 100%; overflow: hidden; }
</style>
