<template>
  <pc-layout>
    <view class="ai-page" v-if="isAuditMode">
      <view class="position-stop">
        <text>该页面已停止维护</text>
      </view>
    </view>
    <view v-else class="ai-page" :class="containerClass">
      <view class="ai-card" :style="containerStyle">
        <!-- 生成中遮罩 -->
        <view v-if="loading" class="loading-mask">
          <view class="loading-box">
            <view class="loading-spinner"></view>
            <text class="loading-text">正在生成…</text>
          </view>
        </view>

        <view class="ai-header">
          <text class="ai-title">基本面报告生成</text>
          <text class="ai-subtitle" @click="gotoReportManager()">查看报告</text>
        </view>

        <!-- 基础信息 -->
        <view class="section">
          <view class="row">
            <view class="field half">
              <text class="label">文章分类</text>
              <picker
                mode="selector"
                :range="articleCategories"
                range-key="name"
                :value="categoryIndex"
                @change="onCategoryChange"
              >
                <view class="picker">
                  <text class="picker-text">{{ categoryText }}</text>
                  <text class="picker-arrow">▼</text>
                </view>
              </picker>
            </view>

            <view class="field half">
              <text class="label">期货品种</text>
              <picker
                mode="selector"
                :range="contractOptions"
                range-key="label"
                :value="contractIndex"
                @change="onContractChange"
              >
                <view class="picker">
                  <text class="picker-text">{{ contractText }}</text>
                  <text class="picker-arrow">▼</text>
                </view>
              </picker>
            </view>
          </view>

          <view class="row">
            <view class="field">
              <text class="label">是否免费</text>
              <radio-group @change="onIsFreeChange" class="radio-group">
                <label class="radio-item">
                  <radio value="1" :checked="isFree === 1" color="#3b82f6" />
                  <text class="radio-text">免费</text>
                </label>
                <label class="radio-item">
                  <radio value="0" :checked="isFree === 0" color="#3b82f6" />
                  <text class="radio-text">付费</text>
                </label>
              </radio-group>
            </view>
          </view>

          <view class="row">
            <view class="field">
              <text class="label">文章标题（可选）</text>
              <input
                v-model="title"
                class="input"
                placeholder="例如：螺纹钢基本面分析（供需）"
                maxlength="80"
              />
            </view>
          </view>

          <view class="row">
            <view class="field">
              <text class="label">文章简介（可选）</text>
              <textarea
                v-model="summary"
                class="textarea"
                placeholder="一句话概括，便于列表展示"
                maxlength="200"
                auto-height
              />
            </view>
          </view>

          <view class="row">
            <view class="field">
              <view class="label-row">
                <text class="label">输出格式</text>
              </view>
              <view class="seg">
                <view
                  v-for="item in outputTypes"
                  :key="item.value"
                  class="seg-item"
                  :class="{ active: outputType === item.value }"
                  @tap="outputType = item.value"
                >
                  <text class="seg-text">{{ item.label }}</text>
                </view>
              </view>
            </view>
          </view>
        </view>

        <!-- 提示词 -->
        <view class="section">
          <view class="row">
            <view class="field">
              <view class="label-row">
                <text class="label">系统提示词</text>
                <text class="link" @tap="applySystemTemplate">使用模板</text>
              </view>
              <textarea
                v-model="systemPrompt"
                class="textarea"
                placeholder="系统提示词（约束输出结构、风格、免责声明等）"
                :maxlength="5000"
                auto-height
              />
            </view>
          </view>

          <view class="row">
            <view class="field">
              <view class="label-row">
                <text class="label">用户提示词</text>
                <text class="hint">建议写清：时间范围、关注维度、结论偏好</text>
              </view>
              <textarea
                v-model="userPrompt"
                class="textarea"
                placeholder="例如：请分析近7天的供需变化、库存、政策扰动，并给出多空逻辑与风险点"
                :maxlength="8000"
                auto-height
              />
            </view>
          </view>

          <view class="actions">
            <button class="btn ghost" :disabled="loading" @tap="resetAll">
              清空
            </button>
            <button class="btn" :disabled="loading" @tap="generate">
              {{ loading ? "生成中…" : "生成" }}
            </button>
          </view>

          <view v-if="loading" class="generating-inline">
            <view class="generating-spinner"></view>
            <text class="generating-text">正在生成，请稍等…</text>
          </view>

          <view class="tip">
            <text class="tip-text">
              免责声明：AI生成内容仅供参考，不构成投资建议。
            </text>
          </view>
        </view>

        <!-- 结果 -->
        <view class="section">
          <view class="result-header">
            <text class="label">AI 返回结果</text>
            <view class="result-actions">
              <text class="link" @tap="copyResult" v-if="resultText">复制</text>
              <text class="link" @tap="previewInArticle" v-if="canPreview">
                预览文章
              </text>
            </view>
          </view>

          <view v-if="error" class="error">
            <text class="error-text">{{ error }}</text>
          </view>

          <textarea
            v-model="resultText"
            class="textarea result"
            placeholder="生成结果会显示在这里"
            :maxlength="999999"
            auto-height
          />
        </view>
      </view>
    </view>
  </pc-layout>
</template>

<script>
import PCLayout from '@/components/pc-layout/pc-layout.vue'
import { useLayout } from '@/composables/useLayout'
import { getAllArticleCate } from '@/api/news'
import { getContractSelectList } from '@/api/contract'
import { generateFundamentalArticle } from '@/api/ai'
// 获取全局配置
import { useAppStore } from "@/stores/app";
import { storeToRefs } from "pinia";

const PREVIEW_STORAGE_KEY = 'AI_ARTICLE_PREVIEW_DRAFT'

export default {
  name: 'ArticleAIGenerate',
  components: { PCLayout },
  setup() {
    const { containerClass, containerStyle } = useLayout();
    const appStore = useAppStore();
    const { isAuditMode } = storeToRefs(appStore);
    return { containerClass, containerStyle, isAuditMode };
  },
  data() {
    return {
      loading: false,
      error: '',

      articleCategories: [{ id: '', name: '未选择' }],
      categoryIndex: 0,

      contractOptions: [{ label: '未选择', value: '', code: '', category: '' }],
      contractIndex: 0,

      title: '',
      summary: '',
      isFree: 1, // 是否免费：1免费，0付费

      outputTypes: [
        { label: '结构化(JSON)', value: 'json' },
        { label: '富文本(HTML)', value: 'html' },
        { label: '纯文本', value: 'text' }
      ],
      outputType: 'json',

      systemPrompt: '',
      userPrompt: '',

      // 展示/复制用
      resultText: '',

      // 预览用
      parsedJsonContent: null
    }
  },
  computed: {
    categoryText() {
      return this.articleCategories?.[this.categoryIndex]?.name || '未选择'
    },
    selectedCategory() {
      return this.articleCategories?.[this.categoryIndex] || null
    },
    contractText() {
      return this.contractOptions?.[this.contractIndex]?.label || '未选择'
    },
    selectedContract() {
      return this.contractOptions?.[this.contractIndex] || null
    },
    canPreview() {
      if (!this.resultText) return false
      if (this.outputType === 'json') return !!this.parsedJsonContent
      return true
    }
  },
  onLoad() {
    this.applySystemTemplate()
    this.loadArticleCategories()
    this.loadContractOptions()
  },
  methods: {
    onCategoryChange(e) {
      this.categoryIndex = Number(e.detail.value || 0)
    },
    onContractChange(e) {
      this.contractIndex = Number(e.detail.value || 0)
    },
    onIsFreeChange(e) {
      this.isFree = Number(e.detail.value)
    },

    async loadArticleCategories() {
      try {
        const res = await getAllArticleCate()
        const data = res?.data ?? res
        const list = Array.isArray(data) ? data : []
        this.articleCategories = [{ id: '', name: '未选择' }, ...list]
      } catch (e) {
        console.error('加载文章分类失败:', e)
        this.articleCategories = [{ id: '', name: '未选择' }]
      }
    },

    async loadContractOptions() {
      try {
        const res = await getContractSelectList()
        const data = res?.data ?? res
        const contracts = Array.isArray(data?.contracts) ? data.contracts : []
        this.contractOptions = [
          { label: '未选择', value: '', code: '', category: '' },
          ...contracts.map((c) => ({
            label: c.label,
            value: c.value,
            code: c.code,
            category: c.category,
            exchange: c.exchange,
            categoryName: c.categoryName,
            price: c.price ?? null
          }))
        ]
      } catch (e) {
        console.error('加载合约列表失败:', e)
        this.contractOptions = [{ label: '未选择', value: '', code: '', category: '' }]
      }
    },

    applySystemTemplate() {
      const today = new Date()
      const yyyy = today.getFullYear()
      const mm = String(today.getMonth() + 1).padStart(2, '0')
      const dd = String(today.getDate()).padStart(2, '0')
      const dateStr = `${yyyy}-${mm}-${dd}`

      // 根据 outputType 给一个“能直接喂给 ArticleDetail.json 模板”的结构
      const base = `你是一名专业的中国期货研究员，拥有10年以上经验。你的分析必须数据驱动、逻辑严谨、多维度，避免泛泛而谈或空洞结论。严格按照用户指定的JSON结构输出，不要添加任何解释、Markdown或额外文字。`

      if (this.outputType === 'json') {
        this.systemPrompt = base
        this.userPrompt =
          `请根据我给定的期货品种、时间范围、关注维度，进行深度基本面逻辑分析：聚焦最近一周价格波动，从以下维度阐述原因和未来走势：
{
  "commodity": "#品种名称#",
  "dateRange": "最近一周（截止到${dateStr}）",
  "priceMovement": "价格走势概述",
  "overallLogic": "整体逻辑（核心驱动 + 关键矛盾）",
  "multiDimensionsAnalysis": [
    {"dimension": "国家政策", "details": "..."},
    {"dimension": "国内外供需关系", "details": "..."},
    {"dimension": "国际宏观政策", "details": "..."},
    {"dimension": "进出口利润", "details": "..."},
    {"dimension": "现货期货基差", "details": "..."},
    {"dimension": "供需平衡表", "details": "..."},
    {"dimension": "天气影响", "details": "..."},
    {"dimension": "机构持仓变化", "details": "包括但不限于摩根，乾坤等大机构的持仓分配情况等"},
    {"dimension": "其他重要维度", "details": "..."}
  ],
  "investmentSuggestions": "投资建议（多空逻辑、关键观察点、风险点）",
  "bullishOrBearish": "看多还是看空？（多 or 空）",
  "technicalSuggestions": "技术面操作的建议，比如使用什么指标，指标值的入场范围，还有使用什么K线级别、K线周期等等"
}
`
      } else if (this.outputType === 'html') {
        this.systemPrompt =
          base +
          `
输出为 HTML 片段（仅使用 h2/h3/p/ul/li/strong 等基础标签），不要外链 CSS，不要脚本。
`
      } else {
        this.systemPrompt =
          base +
          `
输出为纯文本，结构清晰（分段/小标题），不要 Markdown 代码块。
`
      }

      //   uni.showToast({ title: '已应用系统提示词模板', icon: 'none' })
    },

    resetAll() {
      this.error = ''
      this.title = ''
      this.summary = ''
      this.userPrompt = ''
      this.resultText = ''
      this.parsedJsonContent = null
      this.categoryIndex = 0
      this.contractIndex = 0
      this.isFree = 1
    },

    buildDefaultTitle() {
      const contract = this.selectedContract
      const cate = this.selectedCategory
      const contractName = contract?.label || '期货品种'
      const cateName = cate?.name && cate?.id !== '' ? cate.name : '基本面'
      return `${contractName}基本面分析报告（${cateName}）`
    },

    async generate() {
      this.error = ''
      this.parsedJsonContent = null

      if (!this.userPrompt || !this.userPrompt.trim()) {
        uni.showToast({ title: '请先输入用户提示词', icon: 'none' })
        return
      }

      const contract = this.selectedContract
      const cate = this.selectedCategory

      const payload = {
        isFree: this.isFree,
        title: this.title,
        categoryId: cate?.id,
        categoryName: cate?.name,
        symbol: contract?.value || contract?.code || '',
        symbolName: contract?.label || '',
        systemPrompt: this.systemPrompt || '',
        userPrompt: this.userPrompt,
        outputType: this.outputType
      }

      this.loading = true
      try {
        const res = await generateFundamentalArticle(payload)
        if (res.code !== 0) {
          uni.showToast({ title: res.msg || '生成失败，请稍后重试', icon: 'none' })
          throw new Error(res.msg || '生成失败，请稍后重试')
        }

        const data = res?.data ?? res

        // 兼容：后端可能返回 {content} / 直接字符串 / 直接对象
        const content = data?.content ?? data

        if (this.outputType === 'json') {
          let obj = null
          if (typeof content === 'string') {
            try {
              obj = JSON.parse(content)
            } catch (e) {
              // 有些模型会返回前后空白/多余文本，这里不做复杂清洗，直接提示
              throw new Error('返回内容不是合法 JSON（请调整提示词或后端输出）')
            }
          } else {
            obj = content
          }
          this.parsedJsonContent = obj
          this.resultText = JSON.stringify(obj, null, 2)
        } else {
          this.resultText = typeof content === 'string' ? content : JSON.stringify(content, null, 2)
        }

        if (!this.title) {
          this.title = this.buildDefaultTitle()
        }

      } catch (e) {
        console.error('AI 生成失败:', e)
        this.error = typeof e === 'string' ? e : e?.message || '生成失败，请稍后重试'
      } finally {
        this.loading = false
      }
    },

    copyResult() {
      if (!this.resultText) return
      uni.setClipboardData({
        data: this.resultText,
        success: () => {
          uni.showToast({ title: '已复制', icon: 'none' })
        }
      })
    },
    gotoReportManager() {
      uni.navigateTo({
        url: '/packages2/pages/plan/subscribe'
      })
    },

    previewInArticle() {
      if (!this.canPreview) return

      const now = Date.now()
      const contract = this.selectedContract

      const draft = {
        id: 'preview',
        title: this.title || this.buildDefaultTitle(),
        summary: this.summary || '',
        createTime: now,
        author: 'AI',
        authorId: 0,
        authorAvatar: 'https://yshan.oss-cn-shanghai.aliyuncs.com/static/logo.png',
        image: '',
        approvals: 0,
        visit: 0,
        comments: 0,
        tags: [],
        contentType: this.outputType === 'json' ? 'json' : (this.outputType === 'html' ? 'html' : 'text'),
        content: this.outputType === 'json' ? this.parsedJsonContent : this.resultText,
        // 给 json 模板里 commodity 一个兜底
        _meta: {
          symbol: contract?.value || contract?.code || '',
          symbolName: contract?.label || ''
        }
      }

      uni.setStorageSync(PREVIEW_STORAGE_KEY, draft)

      uni.navigateTo({
        url: `/packages2/pages/article/ArticleDetail?previewKey=${PREVIEW_STORAGE_KEY}`
      })
    }
  }
}
</script>

<style lang="scss" scoped>
.ai-page {
  padding: 24rpx;
}
.position-stop {
  display: flex;
  justify-content: center;
  align-items: center;
  height: 200px;
  font-size: 16px;
  color: #888;
}
.ai-card {
  background: var(--pc-content-bg);
  border-radius: var(--pc-border-radius-large);
  padding: 24rpx;
}

.ai-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 20rpx;
}

.ai-title {
  font-size: 36rpx;
  font-weight: 600;
  color: #111;
}

.ai-subtitle {
  display: block;
  margin-top: 8rpx;
  font-size: 24rpx;
  color: #666;
}

.section {
  padding: 18rpx 0;
  border-top: 1rpx solid rgba(0, 0, 0, 0.06);
}

.row {
  display: flex;
  gap: 16rpx;
  margin-bottom: 16rpx;
  flex-wrap: wrap;
}

.field {
  width: 100%;
}

.half {
  width: calc(50% - 8rpx);
}

.label-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 8rpx;
}

.label {
  font-size: 26rpx;
  color: #222;
}

.hint {
  font-size: 22rpx;
  color: #888;
}

.link {
  font-size: 24rpx;
  color: #f5b21b;
}

.picker {
  height: 76rpx;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 18rpx;
  border-radius: 12rpx;
  background: rgba(0, 0, 0, 0.04);
}

.picker-text {
  color: #222;
  font-size: 26rpx;
}

.picker-arrow {
  color: #999;
  font-size: 22rpx;
}

.input {
  height: 76rpx;
  padding: 0 18rpx;
  border-radius: 12rpx;
  background: rgba(0, 0, 0, 0.04);
  font-size: 26rpx;
}

.textarea {
  width: 100%;
  min-height: 140rpx;
  padding: 18rpx;
  border-radius: 12rpx;
  background: rgba(0, 0, 0, 0.04);
  font-size: 26rpx;
  line-height: 1.6;
}

.textarea.result {
  min-height: 240rpx;
}

.radio-group {
  display: flex;
  gap: 32rpx;
  padding: 12rpx 0;
}

.radio-item {
  display: flex;
  align-items: center;
  gap: 8rpx;
}

.radio-text {
  font-size: 26rpx;
  color: #222;
}

.seg {
  display: flex;
  border-radius: 12rpx;
  overflow: hidden;
  background: rgba(0, 0, 0, 0.04);
}

.seg-item {
  flex: 1;
  text-align: center;
  padding: 18rpx 0;
}

.seg-item.active {
  background: rgba(41, 121, 255, 0.12);
}

.seg-text {
  font-size: 24rpx;
  color: #222;
}

.actions {
  display: flex;
  gap: 16rpx;
  justify-content: space-between;
  margin-top: 8rpx;
}

.btn {
  height: 76rpx;
  line-height: 76rpx;
  padding: 0 28rpx;
  flex: 1;
  min-width: 240rpx;
  border-radius: 14rpx;
  background: #f5b21b;
  color: #fff;
  font-size: 26rpx;
}

.btn[disabled] {
  opacity: 0.7;
}

.btn.ghost {
  background: rgba(0, 0, 0, 0.06);
  color: #222;
}

.tip {
  margin-top: 14rpx;
}

.tip-text {
  font-size: 22rpx;
  color: #888;
}

.result-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 10rpx;
}

.result-actions {
  display: flex;
  gap: 18rpx;
}

.error {
  padding: 12rpx 14rpx;
  border-radius: 12rpx;
  background: rgba(255, 0, 0, 0.08);
  margin-bottom: 12rpx;
}

.error-text {
  color: #b00020;
  font-size: 24rpx;
}

.generating-inline {
  margin-top: 12rpx;
  display: flex;
  align-items: center;
  gap: 12rpx;
}

.generating-text {
  font-size: 24rpx;
  color: #666;
}

.generating-spinner {
  width: 28rpx;
  height: 28rpx;
  border-radius: 50%;
  border: 4rpx solid rgba(0, 0, 0, 0.12);
  border-top-color: rgba(0, 0, 0, 0.45);
  animation: spin 0.8s linear infinite;
}

.loading-mask {
  position: fixed;
  left: 0;
  top: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.15);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 9999;
}

.loading-box {
  background: rgba(255, 255, 255, 0.96);
  border-radius: 16rpx;
  padding: 28rpx 32rpx;
  display: flex;
  align-items: center;
  gap: 16rpx;
}

.loading-text {
  font-size: 26rpx;
  color: #222;
}

.loading-spinner {
  width: 34rpx;
  height: 34rpx;
  border-radius: 50%;
  border: 4rpx solid rgba(0, 0, 0, 0.12);
  border-top-color: rgba(0, 0, 0, 0.55);
  animation: spin 0.8s linear infinite;
}

@keyframes spin {
  from {
    transform: rotate(0deg);
  }
  to {
    transform: rotate(360deg);
  }
}

/* PC 适配：更紧凑一点 */
.device-desktop .ai-page,
.device-wide .ai-page {
  padding: 24px;
}

.device-desktop .ai-card,
.device-wide .ai-card {
  padding: 20px;
}

/* 移动端：半屏字段自动堆叠 */
@media (max-width: 768px) {
  .half {
    width: 100%;
  }
}
</style>
