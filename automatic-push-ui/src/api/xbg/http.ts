import request from '@/utils/request'
import { apiPath } from './config'
import type {
  AiConfigDTO,
  AiConfigVO,
  AiModelOption,
  ChannelBindingVO,
  DraftConfirmDTO,
  DraftGenerateDTO,
  DraftManualDTO,
  DraftSaveDTO,
  DraftVO,
  IngestAssetVO,
  IngestSourceVO,
  MineProfileVO,
  MineQuotaVO,
  MineSubscriptionVO,
  MpPage,
  OAuthStartVO,
  PageQuery,
  PlanVO,
  PublishJobVO,
  PublishPlatformCatalogVO,
  PublishPreviewVO,
  PublishSubmitDTO,
  PublishTab,
  PublishUpdateDTO
} from './types'

/** 兼容 R.code = 0（常见）或 200。业务失败用 msg 抛出，并带上 data.errorCode，不编造成功。 */
export async function unwrap<T>(p: Promise<any>): Promise<T> {
  const res = await p
  if (res && typeof res === 'object' && 'code' in res) {
    const ok = res.code === 0 || res.code === 200
    if (!ok) {
      throw makeBizError(res)
    }
    return res.data as T
  }
  return res as T
}

export function makeBizError(res: any) {
  const err: any = new Error(res?.msg || res?.message || '请求失败')
  err.code = res?.code
  err.msg = res?.msg || res?.message
  err.errorCode = res?.data?.errorCode || res?.errorCode
  err.data = res?.data
  return err
}

export function errorCodeOf(e: any): string | undefined {
  if (!e) return undefined
  if (typeof e === 'string') return undefined
  return e.errorCode || e.data?.errorCode
}

export function errMessage(e: any, fallback = '请求失败，请重试') {
  if (typeof e === 'string' && e.trim()) return e
  return e?.msg || e?.message || fallback
}

/** 优先用稳定错误码对应文案，其次用服务端 msg。 */
export function bizMessage(e: any, t: (key: string) => string, fallback = '请求失败，请重试') {
  const code = errorCodeOf(e)
  const key = code ? `error.${code}` : ''
  if (key) {
    const mapped = t(key)
    if (mapped && mapped !== key) return mapped
  }
  return errMessage(e, fallback)
}

/** 只用本批条数判断是否还有更多，不读 total / pages。 */
export function batchHasMore(records: any[] | undefined, size: number) {
  return (records?.length || 0) >= size
}

function get<T>(url: string, data?: Record<string, any>, extra?: { timeout?: number }) {
  return unwrap<T>(request.get({ url: apiPath(url), data, timeout: extra?.timeout }))
}
function post<T>(url: string, data?: Record<string, any>, extra?: { timeout?: number }) {
  return unwrap<T>(request.post({ url: apiPath(url), data, timeout: extra?.timeout }))
}
function put<T>(url: string, data?: Record<string, any>) {
  return unwrap<T>(request.put({ url: apiPath(url), data }))
}

export const ingestApi = {
  listSources() {
    return get<IngestSourceVO[]>('/source/list')
  },
  createSource(data: { sourceName: string; sourceUrl: string; sourceType?: number }) {
    return post<number>('/source/create', data)
  },
  updateSource(data: { id: number; sourceName: string; sourceUrl: string; sourceType?: number }) {
    return post<boolean>('/source/update', data)
  },
  deleteSource(sourceId: number) {
    return post<boolean>(`/source/delete/${sourceId}`)
  },
  fetchSource(sourceId: number) {
    return get<string>('/content/fetch', { sourceId }, { timeout: 120000 })
  },
  pageAssets(query: object) {
    return get<MpPage<IngestAssetVO>>('/assets/list', query)
  },
  getAsset(assetsId: number) {
    return get<IngestAssetVO>(`/assets/${assetsId}`)
  },
  select(assetsId: number) {
    return post<DraftVO>(`/assets/${assetsId}/select`)
  },
  discard(assetsId: number) {
    return post<void>(`/assets/${assetsId}/discard`)
  },
  delete(assetsId: number) {
    return post<void>(`/assets/${assetsId}/delete`)
  },
  update(dto: IngestAssetVO) {
    return post<IngestAssetVO>(`/assets/update`, dto)
  }
}

export const draftApi = {
  pagePool(query: PageQuery & { status?: number }) {
    const data: Record<string, any> = { current: query.current, size: query.size }
    if (query.status != null) data.status = query.status
    return get<MpPage<DraftVO>>('/draft/pool/list', data)
  },
  detail(id: number) {
    return get<DraftVO>(`/draft/${id}`)
  },
  save(id: number, dto: DraftSaveDTO) {
    return put<DraftVO>(`/draft/${id}`, dto)
  },
  confirm(id: number, dto?: DraftConfirmDTO) {
    return post<DraftVO>(`/draft/${id}/confirm`, dto || {})
  },
  manual(dto: DraftManualDTO) {
    return post<DraftVO>('/draft/manual', dto)
  },
  /** 成功时 data.generated=true 且含 title/body。失败看 msg 与 data.errorCode，不把空正文当成功。 */
  generate(id: number, dto?: DraftGenerateDTO) {
    return post<DraftVO>(`/draft/${id}/generate`, dto, { timeout: 120000 })
  },
  cancel(id: number) {
    return post<void>(`/draft/${id}/cancel`)
  }
}

export const publishApi = {
  pageJobs(query: PageQuery & { tab?: PublishTab }) {
    return get<MpPage<PublishJobVO>>('/publish/job/list', query)
  },
  detail(id: number) {
    return get<PublishJobVO>(`/publish/job/${id}`)
  },
  preview(id: number) {
    return get<PublishPreviewVO>(`/publish/job/${id}/preview`)
  },
  submit(dto: PublishSubmitDTO) {
    return post<PublishJobVO>('/publish/submit', dto)
  },
  update(id: number, dto: PublishUpdateDTO) {
    return put<PublishJobVO>(`/publish/job/${id}`, dto)
  },
  /** 保存任务后调用第三方平台发帖。 */
  send(id: number, dto: PublishUpdateDTO) {
    return post<PublishJobVO>(`/publish/job/${id}/send`, dto)
  },
  retry(id: number) {
    return post<PublishJobVO>(`/publish/job/${id}/retry`)
  },
  cancel(id: number) {
    return post<void>(`/publish/job/${id}/cancel`)
  },
  delete(id: number) {
    return post<void>(`/publish/job/${id}/delete`)
  },
  listPlatforms() {
    return get<PublishPlatformCatalogVO[]>('/publish/platforms')
  },
  authUrl(platformCode: string) {
    const code = String(platformCode || '').trim().toLowerCase()
    return get<OAuthStartVO>(`/publish/platforms/${encodeURIComponent(code)}/auth-url`)
  }
}

export const mineApi = {
  profile() {
    return get<MineProfileVO>('/mine/profile')
  },
  subscription() {
    return get<MineSubscriptionVO>('/mine/subscription')
  },
  quota() {
    return get<MineQuotaVO>('/mine/quota')
  },
  poolPage(query: PageQuery) {
    return get<MpPage<DraftVO>>('/mine/pool/page', query)
  },
  publishedPage(query: PageQuery) {
    return get<MpPage<PublishJobVO>>('/mine/published/page', query)
  },
  bindings() {
    return get<ChannelBindingVO[]>('/mine/bindings')
  },
  /** 主路径。别名 GET /ai/config 不用。未保存选型时 configured=false。 */
  aiConfig() {
    return get<AiConfigVO>('/mine/ai-config')
  },
  /** 主路径。别名 POST /ai/config 不用。仅 keySource=user 时传 apiKey。 */
  saveAiConfig(dto: AiConfigDTO) {
    return put<AiConfigVO>('/mine/ai-config', dto)
  }
}

/** App 套餐只读目录。主路径 GET /plans（经网关 /push/plans）；不要用管理端 GET /plan/page。data 为数组，无数据时为 []。 */
export const aiApi = {
  async list() {
    const data = await get<AiModelOption[] | null>('/ai/list')
    return Array.isArray(data) ? data : []
  },
  bind(data: { modelCode: string; apiKey: string }) {
    return post<AiModelOption>('/ai/bind', data)
  }
}

export const plansApi = {
  async list() {
    const data = await get<PlanVO[] | null>('/plans')
    return Array.isArray(data) ? data : []
  }
}
