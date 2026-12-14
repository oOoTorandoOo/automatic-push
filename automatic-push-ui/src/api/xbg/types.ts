/**
 * 对齐研发 MVP App API 与 Java VO/DTO（camelCase）。
 * 依据：doc/mvp-app-api.md 与 automatic-push-api/.../dto|vo/app。
 * 分页为 MyBatis-Plus：请求 current、size；响应 records。界面只用本批 records 长度判断是否还有更多，不按 total/pages。
 */

export type MpPage<T> = {
  records: T[]
  current?: number
  size?: number
  total?: number
  pages?: number
}

export type PageQuery = {
  current?: number
  size?: number
  page?: number
}

export type IngestSourceVO = {
  sourceId: number
  sourceName: string
  sourceType?: number
  sourceUrl?: string
  systemSource?: boolean
}

export type IngestAssetVO = {
  assetsId: number
  sourceId?: number
  sourceName?: string
  title: string
  summary?: string
  content?: string
  /** 1 帖文（无标题和摘要），2 文章 */
  type?: number
  contentType?: string
  sourceUrl?: string
  authorName?: string
  language?: string
  tags?: string
  publishedTime?: string | null
  fetchedTime?: string | null
  ingestStatus?: number
  selected?: boolean
  draftId?: number | null
}

export type DraftVO = {
  id: number
  assetsId?: number
  title: string
  body: string
  /** 0未创作 1已创作 2待发布 3已发布 */
  status: number
  statusName?: string
  isPublic?: number
  targetLang?: string
  persona?: string
  aiPromptSummary?: string
  aiModel?: string
  confirmedBy?: number
  confirmedTime?: string | null
  createdBy?: number
  createdTime?: string
  updatedTime?: string
  /** 正文仍为空时为未生成 */
  generated?: boolean
  sourceTitle?: string
  sourceUrl?: string
}

export type DraftSaveDTO = {
  title?: string
  body?: string
  isPublic?: number
  targetLang?: string
  persona?: string
}

export type DraftConfirmDTO = {
  title?: string
  body?: string
  isPublic?: number
}

export type DraftManualDTO = {
  assetsId?: number
  title: string
  body: string
  isPublic?: number
  targetLang?: string
  persona?: string
}

/** POST /draft/{id}/generate 请求体。promptStyle 也兼容中文。 */
export type PromptStyle = 'humor' | 'news' | 'discuss' | 'roast' | 'custom'

export type DraftGenerateDTO = {
  modelCode?: string
  promptStyle?: PromptStyle
  prompt?: string
  persona?: string
}

/** GET /ai/list。modelId 是平台默认调用的模型型号，不含密钥。 */
export type AiModelOption = {
  id?: number
  modelCode: string
  modelName?: string
  provider?: string
  modelId?: string
  recommended?: boolean
  implemented?: boolean
  platformKeyConfigured?: boolean
  userKeyConfigured?: boolean
  keyMasked?: string
}

export type AiProviderCode = 'deepseek' | 'grok' | 'openai' | 'gemini'

/** GET/PUT /mine/ai-config。未保存选型时 configured=false，不要当成已选 DeepSeek。永不回显完整 key。 */
export type AiConfigVO = {
  configured: boolean
  provider?: AiProviderCode | string
  keySource?: 'platform' | 'user' | string
  keyMasked?: string
  recommendedProvider?: AiProviderCode | string
}

export type AiConfigDTO = {
  provider: string
  keySource: 'platform' | 'user'
  apiKey?: string
}

/** GET /publish/platforms。绑定展示字段不含令牌。 */
export type PublishPlatformCatalogVO = {
  code: string
  name: string
  platformCode?: string
  platformName?: string
  oauthConfigured?: boolean
  bound?: boolean
  channelAccountId?: number | null
  platformUsername?: string
  avatarUrl?: string
  bindStatus?: number | null
  bindStatusName?: string
  authorizedTime?: string | null
  authUrlPath?: string
  callbackPath?: string
}

/** GET /publish/platforms/{platformCode}/auth-url */
export type OAuthStartVO = {
  platformCode?: string
  authUrl?: string
  authorizeUrl?: string
  callbackUrl?: string
  state?: string
}

export type PublishPlatformVO = {
  id: number
  platformCode?: string
  channelAccountId?: number
  platformUsername?: string
  status: number
  statusName?: string
  lastErrorMsg?: string
  publishedTime?: string | null
  platformPostId?: string
  platformPostUrl?: string
}

export type PublishJobVO = {
  id: number
  draftId: number
  title: string
  body: string
  isPublic?: number
  platformCode?: string
  publishType?: number
  scheduledTime?: string | null
  status: number
  statusName?: string
  retryCount?: number
  maxRetry?: number
  publishedTime?: string | null
  createdTime?: string
  canRetry?: boolean
  allPlatformSuccess?: boolean
  platforms?: PublishPlatformVO[]
}

export type PublishPreviewVO = {
  jobId: number
  draftId: number
  title: string
  body: string
  isPublic?: number
  publishType?: number
  scheduledTime?: string | null
  contentSnapshot?: string
  platforms?: PublishPlatformVO[]
}

export type PublishSubmitDTO = {
  draftId: number
  publishType?: 1 | 2
  scheduledTime?: string | null
  isPublic?: number
  title?: string
  body?: string
  channelAccountIds?: number[]
}

export type PublishUpdateDTO = {
  title?: string
  body?: string
  isPublic?: number
  scheduledTime?: string | null
  publishType?: number
  channelAccountIds?: number[]
}

export type PublishTab = 'unpublished' | 'published' | 'allPlatform' | 'failed' | 'all'

export type ChannelBindingVO = {
  id: number
  platformCode?: string
  platformUserId?: string
  platformUsername?: string
  avatarUrl?: string
  authType?: string
  tokenExpireTime?: string | null
  authorizedTime?: string | null
  status: number
  statusName?: string
}


/** GET /plans（App 只读目录已落地）。data 为数组；无启用中套餐时为 []。售价与配额以列值为准，不用 content 里的数字覆盖。 */
export type PlanContent = {
  tier?: 'trial' | 'creator' | 'pro' | 'studio' | string
  tagline?: string
  features?: string[]
  scheduledPublish?: boolean
  quotaScope?: 'month' | 'period' | string
  publicSourcesIncluded?: boolean
  expireRule?: string
  warnPercent?: number[]
  yearPayMonths?: number
}

/** 与后端 PlanCatalogVO 对齐。content：合法 JSON 时为已解析对象，否则为原字符串。 */
export type PlanVO = {
  id?: number
  planCode?: string
  planName?: string
  /** 0试用 1创作者，2专业，3工作室 */
  planType?: number
  /** 0天 1月 2年 */
  periodType?: number
  periodValue?: number
  quotaAccount?: number
  quotaPublishMonth?: number
  quotaAiMonth?: number
  quotaSource?: number
  /** BigDecimal，可能是 number 或小数文字列 */
  priceAmount?: number | string
  /** 优惠价；有值时作为实付金额 */
  discountPrice?: number | string
  /** 苹果内购商品 ID */
  ipaCode?: string
  currency?: string
  sortOrder?: number
  content?: string | PlanContent | null
}

export type PlanCatalogVO = PlanVO

export type MineQuotaVO = {
  periodKey?: string
  publishUsed?: number
  publishLimit?: number
  aiUsed?: number
  aiLimit?: number
  accountUsed?: number
  accountLimit?: number
  sourceUsed?: number
  sourceLimit?: number
}

export type MineSubscriptionVO = {
  subscriptionId?: number
  planId?: number
  planCode?: string
  planName?: string
  /** 0试用中 1已生效 2已过期 3已取消 4已暂停 */
  status?: number
  startTime?: string | null
  endTime?: string | null
  autoRenew?: number
  planType?: number
}

export type MineProfileVO = {
  userId?: number
  tenantId?: number
  username?: string
  nickname?: string
  avatar?: string
  mobile?: string
  memberType?: number
  memberExpireTime?: string | null
  points?: number
  timezone?: string
  locale?: string
  subscription?: MineSubscriptionVO
  quota?: MineQuotaVO
}
