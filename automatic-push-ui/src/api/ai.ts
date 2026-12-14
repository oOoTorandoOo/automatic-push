import request from '@/utils/request'

export type AIGenerateOutputType = 'json' | 'html' | 'text'

export interface GenerateFundamentalArticlePayload {
    /** 文章分类ID（可选，取决于你的后端模型/存储） */
    categoryId?: string | number
    /** 文章分类名称（可选） */
    categoryName?: string
    /** 合约/品种标识（例如 rb、AU、IF 或后端 value 字段） */
    symbol?: string
    /** 展示用品种名称（可选） */
    symbolName?: string
    /** 系统提示词 */
    systemPrompt: string
    /** 用户提示词 */
    userPrompt: string
    /** 输出格式：json/html/text */
    outputType: AIGenerateOutputType

    /**
     * 可选：本次请求的超时时间（毫秒）。
     * 生成类接口可能需要较长时间，默认给 5 分钟。
     */
    timeoutMs?: number
}

export interface GenerateFundamentalArticleResponse {
    /** 后端可能直接返回 content，也可能是 {content, ...} */
    content?: any
    /** 兼容一些后端返回字段 */
    data?: any
    msg?: string
    code?: number
}

/**
 * 生成“基本面分析报告/文章”
 *
 * 注意：这是遗留基本面文章生成接口，不是 MVP 的 POST /draft/{id}/generate。
 * 路径不再使用 /trading 前缀；本服务未必提供该接口，请勿当作已对齐的起草能力。
 */
export function generateFundamentalArticle(data: GenerateFundamentalArticlePayload) {
    const timeout = typeof data?.timeoutMs === 'number' ? data.timeoutMs : 2 * 60 * 1000
    // 不把 timeoutMs 透传给后端
    // eslint-disable-next-line @typescript-eslint/no-unused-vars
    const { timeoutMs, ...payload } = data as any
    return request.post<GenerateFundamentalArticleResponse>({
        url: '/ai/fundamental/article/generate',
        data: payload,
        timeout
    })
}

/**
 * 文本转语音 - 返回音频文件URL
 * 参数改为data对象，方便后续扩展其他参数（如语音类型、速度等）
 * 
 * @param data 包含要转换的文本及其他可选参数
 */
export function textToSpeech(data: any) {
    return request.post<{ url: string }>({
        url: '/api/article/ai/tts',
        data,
        timeout: 30000
    })
}
