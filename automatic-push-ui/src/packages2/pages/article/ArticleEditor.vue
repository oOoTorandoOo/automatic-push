<template>
  <view class="article-editor" :class="containerClass">
    <view v-if="isAuditMode" class="position-stop">
      <text>该页面已停止维护</text>
    </view>
    <view v-else class="article-editor-container">
      <!-- 顶部导航栏 -->
      <view class="editor-navbar">
        <view class="navbar-left">
          <view class="nav-icon" @tap="goBack">
            <text class="icon-arrow">←</text>
          </view>
          <text class="nav-title">{{
            isEditMode ? '编辑文章' : '创建文章'
          }}</text>
        </view>
        <view class="navbar-right">
          <!-- 自动保存状态 -->
          <view v-if="isAutoSaving" class="auto-save-indicator">
            <view class="save-spinner"></view>
            <text class="save-text">保存中</text>
          </view>
          <view v-else-if="lastAutoSaveTime" class="auto-save-success">
            <text class="save-icon">✓</text>
            <text class="save-text">{{
              formatSaveTime(lastAutoSaveTime)
            }}</text>
          </view>
        </view>
      </view>

      <!-- 主要内容区域 -->
      <scroll-view
        class="editor-content"
        scroll-y="true"
        :style="{ height: contentHeight }"
      >
        <view class="article-form">
          <!-- 标题输入 -->
          <view class="form-section">
            <view class="section-header">
              <text class="section-title">文章标题</text>
              <text class="char-count">{{ article.title.length }}/80</text>
            </view>
            <view class="input-wrapper">
              <textarea
                v-model="article.title"
                placeholder="输入吸引人的标题..."
                class="title-input"
                :maxlength="80"
                auto-height
                @input="onTitleInput"
                @blur="triggerAutoSave"
              />
            </view>
          </view>

          <!-- 简介输入 -->
          <view class="form-section">
            <view class="section-header">
              <text class="section-title">文章简介</text>
              <text class="char-count">{{ article.summary.length }}/200</text>
            </view>
            <view class="input-wrapper">
              <textarea
                v-model="article.summary"
                placeholder="简要描述文章内容，吸引读者阅读..."
                class="description-input"
                :maxlength="200"
                auto-height
                @input="onDescriptionInput"
                @blur="triggerAutoSave"
              />
            </view>
          </view>

          <!-- 分类和标签 -->
          <view class="form-row">
            <!-- 分类选择 -->
            <view class="form-section form-half">
              <view class="section-header">
                <text class="section-title">分类</text>
              </view>
              <view class="category-select">
                <picker
                  mode="selector"
                  :range="types"
                  range-key="name"
                  :value="selectedTypeIndex"
                  @change="onCategoryChange"
                >
                  <view class="picker-display">
                    <text class="picker-text">
                      {{ selectedTypeText || '选择分类' }}
                    </text>
                    <text class="picker-arrow">▼</text>
                  </view>
                </picker>
              </view>
            </view>

            <!-- 标签选择 -->
            <view class="form-section form-half">
              <view class="section-header">
                <text class="section-title">标签</text>
                <text class="tag-limit">{{ article.tags.length }}/5</text>
              </view>
              <view class="tag-select" @tap="showTagModal">
                <text class="select-text">
                  {{
                    article.tags.length > 0
                      ? `已选${article.tags.length}个`
                      : '选择标签'
                  }}
                </text>
                <text class="select-arrow">▼</text>
              </view>
            </view>
          </view>

          <!-- 已选标签展示 -->
          <view v-if="article.tags.length > 0" class="form-section">
            <view class="selected-tags">
              <view v-for="tag in article.tags" :key="tag.id" class="tag-item">
                <text class="tag-text">{{ tag.name }}</text>
                <text class="tag-remove" @tap="removeTag(tag.id)">×</text>
              </view>
            </view>
          </view>

          <!-- 封面图片 -->
          <view class="form-section">
            <view class="section-header">
              <text class="section-title">封面图片</text>
              <text class="optional-text">可选</text>
            </view>
            <view class="cover-upload-area">
              <view v-if="article.coverImage" class="cover-preview">
                <image
                  :src="article.coverImage"
                  class="cover-image"
                  mode="aspectFill"
                />
                <view class="cover-overlay">
                  <view class="overlay-actions">
                    <view class="action-btn" @tap="chooseImage">
                      <text class="action-icon">🔄</text>
                      <text class="action-text">替换</text>
                    </view>
                    <view class="action-btn" @tap="removeCoverImage">
                      <text class="action-icon">🗑️</text>
                      <text class="action-text">删除</text>
                    </view>
                  </view>
                </view>
              </view>
              <!-- #ifdef H5 -->
              <div
                v-else
                ref="coverDropzone"
                class="cover-upload-placeholder cover-dropzone"
                :class="{ 'drag-over': coverDragOver }"
                role="button"
                tabindex="0"
                @click.stop.prevent="chooseCoverImageH5"
                @keydown.enter.prevent="chooseCoverImageH5"
                @keydown.space.prevent="chooseCoverImageH5"
              >
                <div class="dropzone-inner">
                  <div class="dropzone-icon">
                    <span class="icon-img">🖼️</span>
                  </div>
                  <span class="upload-text">点击或拖拽图片到此处上传</span>
                  <span class="upload-hint"
                    >建议尺寸 1200×630，支持 JPG / PNG，最大 10MB</span
                  >
                </div>
              </div>
              <!-- #endif -->
              <!-- #ifndef H5 -->
              <view v-else class="cover-upload-placeholder" @tap="chooseImage">
                <text class="upload-icon">📷</text>
                <text class="upload-text">添加封面图片</text>
                <text class="upload-hint">建议尺寸 1200×630</text>
              </view>
              <!-- #endif -->
            </view>
          </view>

          <!-- 内容编辑 -->
          <view class="form-section content-section">
            <view class="section-header">
              <text class="section-title">文章内容</text>
              <view class="header-actions">
                <text class="content-stats">
                  <text class="stats-text">{{ contentStats.words }} 字</text>
                  <text class="stats-divider">·</text>
                  <text class="stats-text"
                    >约 {{ contentStats.readTime }} 分钟阅读</text
                  >
                </text>
              </view>
            </view>

            <!-- #ifdef H5 -->
            <!-- H5/PC端：使用 wangEditor 富文本编辑器 -->
            <view class="wangeditor-container">
              <RichEditor
                ref="richEditorRef"
                v-model="article.content"
                :placeholder="editorPlaceholder"
                :uploadImage="handleEditorImageUpload"
                minHeight="600px"
                @blur="triggerAutoSave"
                @ready="onRichEditorReady"
              />
            </view>
            <!-- #endif -->

            <!-- #ifndef H5 -->
            <!-- 小程序端：使用原生编辑器 -->
            <view class="editor-toolbar">
              <scroll-view
                class="toolbar-scroll"
                scroll-x="true"
                show-scrollbar="false"
              >
                <view class="toolbar-group">
                  <view class="toolbar-btn" @tap="format('bold')">
                    <text class="toolbar-icon bold">B</text>
                  </view>
                  <view class="toolbar-btn" @tap="format('italic')">
                    <text class="toolbar-icon italic">I</text>
                  </view>
                  <view class="toolbar-btn" @tap="format('underline')">
                    <text class="toolbar-icon">U</text>
                  </view>
                  <view class="toolbar-btn" @tap="format('strike')">
                    <text class="toolbar-icon">S</text>
                  </view>
                  <view class="toolbar-divider"></view>
                  <view class="toolbar-btn" @tap="formatHeader(1)">
                    <text class="toolbar-icon">H1</text>
                  </view>
                  <view class="toolbar-btn" @tap="formatHeader(2)">
                    <text class="toolbar-icon">H2</text>
                  </view>
                  <view class="toolbar-btn" @tap="formatHeader(3)">
                    <text class="toolbar-icon">H3</text>
                  </view>
                  <view class="toolbar-divider"></view>
                  <view class="toolbar-btn" @tap="format('align', 'left')">
                    <text class="toolbar-icon">⬅️</text>
                  </view>
                  <view class="toolbar-btn" @tap="format('align', 'center')">
                    <text class="toolbar-icon">↔️</text>
                  </view>
                  <view class="toolbar-btn" @tap="format('align', 'right')">
                    <text class="toolbar-icon">➡️</text>
                  </view>
                  <view class="toolbar-divider"></view>
                  <view class="toolbar-btn" @tap="insertOrderedList">
                    <text class="toolbar-icon">1.</text>
                  </view>
                  <view class="toolbar-btn" @tap="insertUnorderedList">
                    <text class="toolbar-icon">•</text>
                  </view>
                  <view class="toolbar-divider"></view>
                  <view class="toolbar-btn" @tap="insertImage">
                    <text class="toolbar-icon">📷</text>
                  </view>
                  <view class="toolbar-btn" @tap="insertLink">
                    <text class="toolbar-icon">🔗</text>
                  </view>
                  <view class="toolbar-btn" @tap="insertDivider">
                    <text class="toolbar-icon">—</text>
                  </view>
                  <view class="toolbar-divider"></view>
                  <view class="toolbar-btn" @tap="removeFormat">
                    <text class="toolbar-icon">🧹</text>
                  </view>
                  <view class="toolbar-btn" @tap="undo">
                    <text class="toolbar-icon">↶</text>
                  </view>
                  <view class="toolbar-btn" @tap="redo">
                    <text class="toolbar-icon">↷</text>
                  </view>
                </view>
              </scroll-view>
            </view>
            <view class="content-editor-wrapper">
              <editor
                id="editor"
                class="content-editor"
                :placeholder="editorPlaceholder"
                :show-img-size="true"
                :show-img-toolbar="true"
                :show-img-resize="true"
                @ready="onEditorReady"
                @focus="onEditorFocus"
                @blur="onEditorBlur"
                @input="onEditorInput"
                @statuschange="onStatusChange"
              ></editor>
            </view>
            <!-- #endif -->
          </view>

          <!-- 高级设置 -->
          <!-- <view class="form-section">
            <view class="section-header">
              <text class="section-title">发布设置</text>
            </view>
            <view class="settings-list">
              <view class="setting-item">
                <view class="setting-info">
                  <text class="setting-title">同步到社交媒体</text>
                  <text class="setting-desc">发布时同步分享到社交平台</text>
                </view>
                <switch
                  style="transform: scale(0.7, 0.7)"
                  :checked="article.isSendTwitter"
                  @change="onSocialShareChange"
                  color="#f5b21b"
                />
              </view>
            </view>
          </view> -->
        </view>
      </scroll-view>

      <!-- 底部操作栏 -->
      <view class="editor-footer">
        <view class="footer-actions">
          <button
            class="action-btn secondary"
            @tap="saveDraft"
            :disabled="isSaving"
          >
            <!-- <text class="btn-icon">💾</text> -->
            <text class="btn-text">{{ isSaving ? '保存中...' : '草稿' }}</text>
          </button>

          <button
            class="action-btn primary"
            @tap="publishArticle"
            :disabled="isPublishing || !canPublish"
          >
            <!-- <text class="btn-icon">🚀</text> -->
            <text class="btn-text">{{
              isPublishing ? '发布中...' : '发布'
            }}</text>
          </button>
        </view>
      </view>

      <!-- 标签选择模态框 -->
      <view v-if="showTagSelector" class="modal-overlay" @tap="hideTagModal">
        <view class="modal-content" @tap.stop="">
          <view class="modal-header">
            <text class="modal-title">选择标签</text>
            <view class="modal-close" @tap="hideTagModal">
              <text class="close-icon">×</text>
            </view>
          </view>

          <scroll-view class="modal-body" scroll-y="true">
            <view
              v-for="group in tagGroups"
              :key="group.groupName"
              class="tag-group"
            >
              <text class="group-title">{{ group.groupName }}</text>
              <view class="group-tags">
                <view
                  v-for="tag in group.tags"
                  :key="tag.id"
                  class="tag-option"
                  :class="{ selected: isTagSelected(tag.id) }"
                  @tap="toggleTag(tag)"
                >
                  <text class="option-text">{{ tag.name }}</text>
                  <text v-if="isTagSelected(tag.id)" class="option-check"
                    >✓</text
                  >
                </view>
              </view>
            </view>
          </scroll-view>

          <view class="modal-footer">
            <button class="modal-btn confirm" @tap="confirmTagSelection">
              <text>确定选择 ({{ tempSelectedTags.length }})</text>
            </button>
          </view>
        </view>
      </view>

      <!-- 图片上传进度提示 -->
      <view v-if="uploadingImage" class="upload-progress">
        <view class="progress-content">
          <view class="progress-spinner"></view>
          <text class="progress-text">上传图片中...</text>
        </view>
      </view>

      <!-- 链接插入对话框 -->
      <view v-if="showLinkDialog" class="modal-overlay" @tap="hideLinkDialog">
        <view class="modal-content small" @tap.stop="">
          <view class="modal-header">
            <text class="modal-title">插入链接</text>
            <view class="modal-close" @tap="hideLinkDialog">
              <text class="close-icon">×</text>
            </view>
          </view>
          <view class="modal-body">
            <view class="form-group">
              <text class="form-label">链接文字</text>
              <input
                v-model="linkForm.text"
                class="form-input"
                placeholder="请输入链接文字"
              />
            </view>
            <view class="form-group">
              <text class="form-label">链接地址</text>
              <input
                v-model="linkForm.url"
                class="form-input"
                placeholder="请输入链接地址"
                type="url"
              />
            </view>
          </view>
          <view class="modal-footer">
            <button class="modal-btn secondary" @tap="hideLinkDialog">
              取消
            </button>
            <button class="modal-btn primary" @tap="confirmInsertLink">
              确定
            </button>
          </view>
        </view>
      </view>
    </view>
  </view>
</template>

<script>
import { getArticleDetail, publishArticle } from '@/api/news';
import { uploadImage } from '@/api/app';
import { useAppStore } from '@/stores/app';
import { storeToRefs } from 'pinia';
import { useLayout } from '@/composables/useLayout';
// #ifdef H5
import RichEditor from '@/components/RichEditor/RichEditor.vue';
import { getToken } from '@/utils/auth';
import cache from '@/utils/cache';
// #endif

export default {
  name: 'ArticleEditor',
  // #ifdef H5
  components: { RichEditor },
  // #endif
  setup() {
    const appStore = useAppStore();
    const { isAuditMode } = storeToRefs(appStore);
    const { containerClass } = useLayout();
    return { isAuditMode, containerClass };
  },
  data() {
    return {
      // UI状态
      contentHeight: '400px',
      showTagSelector: false,
      uploadingImage: false,
      showLinkDialog: false,
      coverDragOver: false,

      // Editor相关
      editorCtx: null,
      editorPlaceholder:
        '开始写作...\n\n使用上方工具栏可以设置文字格式、插入图片和链接等。',

      // 链接表单
      linkForm: {
        text: '',
        url: '',
      },

      // 数据状态
      isLoading: false,
      isSaving: false,
      isPublishing: false,
      isAutoSaving: false,
      lastAutoSaveTime: null,

      // 基础数据
      types: [],
      allTags: [],
      tagGroups: [],

      // 文章数据
      article: {
        id: null,
        cid: '',
        title: '',
        summary: '',
        content: '', // 改为HTML内容
        coverImage: '',
        tags: [],
        isReprint: 0, // 是否转载
        link: '', // 转载链接
      },

      // 临时选择的标签
      tempSelectedTags: [],

      // 自动保存定时器
      autoSaveTimer: null,
      contentChangeTimer: null,
    };
  },

  computed: {
    isEditMode() {
      return !!this.$route?.query?.id || !!this.articleId;
    },

    canPublish() {
      return (
        this.article.title.trim() &&
        this.article.summary.trim() &&
        this.article.content.trim() &&
        this.article.cid
      );

      // && this.article.tags.length > 0
    },

    contentStats() {
      // 去除HTML标签后计算字数
      const textContent = this.article.content.replace(/<[^>]*>/g, '') || '';
      const words = textContent.replace(/[^\u4e00-\u9fa5\w]/g, '').length;
      const readTime = Math.max(1, Math.ceil(words / 300));

      return {
        words,
        readTime,
      };
    },

    selectedTypeIndex() {
      return this.types.findIndex((type) => type.id === this.article.cid);
    },

    selectedTypeText() {
      const type = this.types.find((type) => type.id === this.article.cid);
      return type ? type.name : '';
    },
  },

  async onLoad(options) {
    this.articleId = options.id;

    console.log('=== ArticleEditor onLoad ===');

    const appStore = useAppStore();

    // #ifdef MP-WEIXIN
    if (!appStore.isAuditModeLoaded) {
      appStore
        .initAuditMode()
        .then(() => {
          //   console.log("首页初始化完成:", appStore.isAuditMode);
        })
        .catch((err) => {
          //   console.error("首页初始化 非会员失败:", err);
        });
    }
    // #endif

    // 2. 等待加载完成（带超时保护）
    const checkAuditMode = (retryCount = 0) => {
      if (retryCount >= 30) {
        // console.error('❌ 加载超时，使用默认值');
        this.initEditor();
        this.loadInitialData();
        return;
      }

      if (!appStore.isAuditModeLoaded) {
        setTimeout(() => checkAuditMode(retryCount + 1), 100);
        return;
      }
      this.initEditor();
      this.loadInitialData();
    };

    checkAuditMode();
  },

  onShow() {
    this.calculateContentHeight();
  },

  // #ifdef H5
  mounted() {
    this.$nextTick(() => {
      this.initCoverDropzone();
    });
  },
  // #endif

  onUnload() {
    this.cleanup();
  },

  onHide() {
    // 页面隐藏时自动保存
    if (this.article.title || this.article.content) {
      this.performAutoSave();
    }
  },

  methods: {
    // ========== 初始化方法 ==========
    initEditor() {
      this.calculateContentHeight();

      if (this.isEditMode) {
        this.loadArticle(this.articleId);
      } else {
        uni.setNavigationBarTitle({
          title: '创建文章',
        });
      }
    },

    calculateContentHeight() {
      const systemInfo = uni.getSystemInfoSync();
      const navHeight = 44; // 导航栏高度
      const footerHeight = 100; // 底部操作栏高度
      const padding = 40; // 内边距

      this.contentHeight = `${
        systemInfo.windowHeight - navHeight - footerHeight - padding
      }px`;
    },

    async loadInitialData() {
      try {
        await Promise.all([this.loadTypes(), this.loadTags()]);
      } catch (error) {
        console.error('初始化数据加载失败:', error);
        uni.showToast({
          title: '初始化失败',
          icon: 'error',
        });
      }
    },

    // ========== Editor 相关方法 ==========
    onEditorReady() {
      uni
        .createSelectorQuery()
        .select('#editor')
        .context((res) => {
          this.editorCtx = res.context;
          console.log('Editor ready:', this.editorCtx);

          // 如果有内容，设置到编辑器
          if (this.article.content) {
            this.editorCtx.setContents({
              html: this.article.content,
            });
          }
        })
        .exec();
    },

    onEditorFocus() {
      console.log('Editor focused');
    },

    onEditorBlur() {
      this.triggerAutoSave();
    },

    onEditorInput(e) {
      console.log('Editor input:', e);
      this.article.content = e.detail.html || '';
      this.scheduleAutoSave();
    },

    onStatusChange(e) {
      console.log('Editor status change:', e);
    },

    // ========== 格式化方法 ==========
    format(name, value = '') {
      if (!this.editorCtx) return;

      this.editorCtx.format(name, value);
    },

    formatHeader(level) {
      this.format('header', level);
    },

    insertOrderedList() {
      this.format('list', 'ordered');
    },

    insertUnorderedList() {
      this.format('list', 'bullet');
    },

    insertDivider() {
      this.format('divider');
    },

    removeFormat() {
      this.format('removeFormat');
    },

    undo() {
      if (this.editorCtx) {
        this.editorCtx.undo();
      }
    },

    redo() {
      if (this.editorCtx) {
        this.editorCtx.redo();
      }
    },

    // ========== 插入内容方法 ==========
    insertImage() {
      this.chooseImageForContent();
    },

    insertLink() {
      this.showLinkDialog = true;
      this.linkForm = { text: '', url: '' };
    },

    hideLinkDialog() {
      this.showLinkDialog = false;
      this.linkForm = { text: '', url: '' };
    },

    confirmInsertLink() {
      if (!this.linkForm.url.trim()) {
        uni.showToast({
          title: '请输入链接地址',
          icon: 'none',
        });
        return;
      }

      if (!this.linkForm.text.trim()) {
        this.linkForm.text = this.linkForm.url;
      }

      if (this.editorCtx) {
        this.editorCtx.insertText({
          text: this.linkForm.text,
        });
        this.editorCtx.format('link', this.linkForm.url);
      }

      this.hideLinkDialog();
    },

    // ========== 数据加载方法 ==========
    async loadArticle(id) {
      try {
        uni.showLoading({ title: '加载中...' });
        const response = await getArticleDetail({ id });

        if (response.code === 0) {
          this.article = {
            ...this.article,
            ...response.data,
            coverImage: response.data.image || '',
            tags: response.data.tags || [],
            content:
              response.data.content || response.data.markdownContent || '', // 兼容旧数据
          };

          // 如果编辑器已准备好，设置内容
          if (this.editorCtx) {
            this.editorCtx.setContents({
              html: this.article.content,
            });
          }

          uni.setNavigationBarTitle({
            title: '编辑文章',
          });
        } else {
          throw new Error(response.msg);
        }
      } catch (error) {
        console.error('加载文章失败:', error);
        uni.showToast({
          title: '加载失败',
          icon: 'error',
        });
        setTimeout(() => {
          uni.navigateBack();
        }, 1500);
      } finally {
        uni.hideLoading();
      }
    },

    async loadTypes() {
      try {
        this.types = [
          { id: 1, name: '新闻资讯' },
          { id: 2, name: '行情分析' },
          { id: 3, name: '专业报告' },
          { id: 4, name: '宏观解读' },
          { id: 5, name: '学习资料' },
          { id: 6, name: '基本面报告' },
        ];
      } catch (error) {
        console.error('加载分类失败:', error);
        throw error;
      }
    },

    async loadTags() {
      try {
        this.allTags = [
          { id: 1, name: 'K线', groupName: '技术' },
          { id: 2, name: '技术指标', groupName: '技术' },
          { id: 3, name: '交易策略', groupName: '技术' },
          { id: 4, name: '股票', groupName: '交易' },
          { id: 5, name: '期货', groupName: '交易' },
          { id: 6, name: '期权', groupName: '交易' },
          { id: 9, name: '虚拟币', groupName: '交易' },
          { id: 10, name: '外汇', groupName: '交易' },
          { id: 11, name: '技术分析', groupName: '分析' },
          { id: 12, name: '基本面分析', groupName: '分析' },
          { id: 13, name: '热点新闻', groupName: '分析' },
          { id: 14, name: '政策', groupName: '分析' },
          { id: 15, name: '宏观', groupName: '分析' },
        ];

        this.groupTags();
      } catch (error) {
        console.error('加载标签失败:', error);
        throw error;
      }
    },

    groupTags() {
      const groups = {};
      this.allTags.forEach((tag) => {
        if (!groups[tag.groupName]) {
          groups[tag.groupName] = {
            groupName: tag.groupName,
            tags: [],
          };
        }
        groups[tag.groupName].tags.push(tag);
      });
      this.tagGroups = Object.values(groups);
    },

    // ========== 输入处理方法 ==========
    onTitleInput(e) {
      this.article.title = e.detail.value;
      this.scheduleAutoSave();
    },

    onDescriptionInput(e) {
      this.article.summary = e.detail.value;
      this.scheduleAutoSave();
    },

    onSocialShareChange(e) {
      this.article.isSendTwitter = e.detail.value;
      this.scheduleAutoSave();
    },

    // ========== 分类选择 ==========
    onCategoryChange(e) {
      const index = e.detail.value;
      this.article.cid = this.types[index].id;
      this.triggerAutoSave();
    },

    // ========== 标签管理 ==========
    showTagModal() {
      this.tempSelectedTags = [...this.article.tags];
      this.showTagSelector = true;
    },

    hideTagModal() {
      this.showTagSelector = false;
      this.tempSelectedTags = [];
    },

    isTagSelected(tagId) {
      return this.tempSelectedTags.some((tag) => tag.id === tagId);
    },

    toggleTag(tag) {
      const index = this.tempSelectedTags.findIndex((t) => t.id === tag.id);

      if (index > -1) {
        this.tempSelectedTags.splice(index, 1);
      } else {
        if (this.tempSelectedTags.length >= 5) {
          uni.showToast({
            title: '最多选择5个标签',
            icon: 'none',
          });
          return;
        }
        this.tempSelectedTags.push(tag);
      }
    },

    confirmTagSelection() {
      this.article.tags = [...this.tempSelectedTags];
      this.hideTagModal();
      this.scheduleAutoSave();
    },

    removeTag(tagId) {
      const index = this.article.tags.findIndex((tag) => tag.id === tagId);
      if (index > -1) {
        this.article.tags.splice(index, 1);
        this.scheduleAutoSave();
      }
    },

    // ========== 图片上传 ==========
    async chooseImage() {
      try {
        const res = await uni.chooseImage({
          count: 1,
          sizeType: ['compressed'],
          sourceType: ['album', 'camera'],
        });

        this.uploadImage(res.tempFilePaths[0], 'cover');
      } catch (error) {
        console.log('用户取消选择图片');
      }
    },

    async chooseImageForContent() {
      try {
        const res = await uni.chooseImage({
          count: 1,
          sizeType: ['compressed'],
          sourceType: ['album', 'camera'],
        });

        this.uploadImage(res.tempFilePaths[0], 'content');
      } catch (error) {
        console.log('用户取消选择图片');
      }
    },

    // #ifdef H5
    // 统一：File / blob URL / 本地路径 -> 可上传对象
    async normalizeUploadFile(fileOrPath, fileName = 'image.png') {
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
        // uni.chooseImage 在 H5 常返回 blob: URL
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
            {
              type: blob.type || 'image/png',
            },
          );
        }
      }
      return fileOrPath;
    },

    // wangEditor 富文本编辑器图片上传处理（支持 File 或路径）
    async handleEditorImageUpload(fileOrPath) {
      const file = await this.normalizeUploadFile(fileOrPath);
      if (!file) {
        throw new Error('无效的图片文件');
      }

      // 路径字符串走 uni.uploadFile 封装
      if (typeof file === 'string') {
        const res = await uploadImage(file);
        if (res && res.code === 0 && res.data && res.data.fileUrl) {
          return res.data.fileUrl;
        }
        throw new Error((res && res.msg) || '上传失败');
      }

      return new Promise((resolve, reject) => {
        const token = getToken();
        const tenantId = cache.getTenant();
        // 根据环境选择正确的上传地址
        const isH5Env = import.meta.env.VITE_IS_H5 === 'true';
        const baseUrl = isH5Env
          ? '/api'
          : import.meta.env.VITE_APP_BASE_URL || '';
        const uploadUrl = baseUrl + '/push/file/upload';

        const formData = new FormData();
        formData.append('file', file);

        const xhr = new XMLHttpRequest();
        xhr.open('POST', uploadUrl);
        xhr.setRequestHeader('Authorization', `Bearer ${token}`);
        xhr.setRequestHeader('TENANT-ID', tenantId);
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
    },

    onRichEditorReady(editor) {
      console.log('RichEditor ready:', editor);
      // 如果有已有内容需要设置
      if (this.article.content) {
        editor.setHtml(this.article.content);
      }
    },
    // #endif

    async uploadImage(filePath, type = 'cover') {
      try {
        this.uploadingImage = true;

        // 模拟上传
        // await new Promise(resolve => setTimeout(resolve, 2000))
        // const imageUrl = 'https://picsum.photos/800/600?random=' + Date.now()
        let imageUrl = '';
        uploadImage(filePath).then((res) => {
          console.log('上传图片返回结果： ' + JSON.stringify(res));
          uni.hideLoading();
          if (res.code === 0 && res.data) {
            imageUrl = res.data.fileUrl;
            if (type === 'cover') {
              this.article.coverImage = imageUrl;
            } else if (type === 'content' && this.editorCtx) {
              this.editorCtx.insertImage({
                src: imageUrl,
                alt: '图片',
                width: '100%',
                height: 'auto',
              });
            }

            uni.showToast({
              title: '上传成功',
              icon: 'success',
            });

            this.scheduleAutoSave();
          } else {
            uni.hideLoading();
            uni.$u.toast('上传失败');
          }
        });
      } catch (error) {
        console.error('图片上传失败:', error);
        uni.showToast({
          title: '上传失败',
          icon: 'error',
        });
      } finally {
        this.uploadingImage = false;
      }
    },

    removeCoverImage() {
      uni.showModal({
        title: '确认删除',
        content: '确定要删除封面图片吗？',
        success: (res) => {
          if (res.confirm) {
            this.article.coverImage = '';
            this.scheduleAutoSave();
          }
        },
      });
    },

    // #ifdef H5
    // ========== H5 封面：点击用 uni.chooseImage，拖拽保留原生 drop ==========
    initCoverDropzone() {
      this._coverDropzoneObserver = new MutationObserver(() => {
        this.bindCoverDropEvents();
      });
      if (this.$el) {
        this._coverDropzoneObserver.observe(this.$el, {
          childList: true,
          subtree: true,
        });
      }
      this.bindCoverDropEvents();
    },
    bindCoverDropEvents() {
      const el = this.resolveDomEl(this.$refs.coverDropzone);
      if (!el || el._dropBound) return;
      el._dropBound = true;

      el.addEventListener('dragover', (e) => {
        e.preventDefault();
        e.stopPropagation();
        this.coverDragOver = true;
      });
      el.addEventListener('dragleave', (e) => {
        e.preventDefault();
        e.stopPropagation();
        if (e.relatedTarget && el.contains(e.relatedTarget)) return;
        this.coverDragOver = false;
      });
      el.addEventListener('drop', (e) => {
        e.preventDefault();
        e.stopPropagation();
        this.coverDragOver = false;
        const files = e.dataTransfer && e.dataTransfer.files;
        if (files && files.length > 0) {
          this.handleCoverFile(files[0]);
        }
      });
    },
    resolveDomEl(refVal) {
      if (!refVal) return null;
      if (typeof HTMLElement !== 'undefined' && refVal instanceof HTMLElement)
        return refVal;
      if (
        refVal.$el &&
        typeof HTMLElement !== 'undefined' &&
        refVal.$el instanceof HTMLElement
      ) {
        return refVal.$el;
      }
      // uni-app H5 某些节点可能是包装对象
      if (refVal.nodeType === 1) return refVal;
      return null;
    },
    // 点击上传：走 uni.chooseImage（项目内 H5 已验证可用），避免原生 file input 被框架拦截
    chooseCoverImageH5() {
      if (this.uploadingImage) return;
      uni.chooseImage({
        count: 1,
        sizeType: ['compressed'],
        sourceType: ['album', 'camera'],
        success: (res) => {
          const path = res && res.tempFilePaths && res.tempFilePaths[0];
          if (path) {
            this.uploadCoverFileH5(path);
          }
        },
        fail: (err) => {
          // 用户取消不提示
          if (err && (err.errMsg || '').includes('cancel')) return;
          console.error('选择封面图片失败:', err);
          uni.showToast({ title: '选择图片失败', icon: 'none' });
        },
      });
    },
    handleCoverFile(file) {
      if (!file || !file.type || !file.type.startsWith('image/')) {
        uni.showToast({ title: '请选择图片文件', icon: 'none' });
        return;
      }
      if (file.size > 10 * 1024 * 1024) {
        uni.showToast({ title: '图片不能超过10MB', icon: 'none' });
        return;
      }
      this.uploadCoverFileH5(file);
    },
    async uploadCoverFileH5(fileOrPath) {
      try {
        this.uploadingImage = true;
        uni.showLoading({ title: '上传中...', mask: true });
        const url = await this.handleEditorImageUpload(fileOrPath);
        if (url) {
          this.article.coverImage = url;
          this.scheduleAutoSave();
          uni.showToast({ title: '封面上传成功', icon: 'success' });
        }
      } catch (error) {
        console.error('封面上传失败:', error);
        uni.showToast({ title: '封面上传失败', icon: 'none' });
      } finally {
        uni.hideLoading();
        this.uploadingImage = false;
      }
    },
    // #endif

    // ========== 自动保存 ==========
    scheduleAutoSave() {
      if (this.autoSaveTimer) {
        clearTimeout(this.autoSaveTimer);
      }

      this.autoSaveTimer = setTimeout(() => {
        this.performAutoSave();
      }, 3000);
    },

    triggerAutoSave() {
      this.scheduleAutoSave();
    },

    async performAutoSave() {
      if (!this.article.title && !this.article.content) {
        return;
      }

      try {
        this.isAutoSaving = true;
        await this.saveArticleData(false);
        this.lastAutoSaveTime = new Date();
      } catch (error) {
        console.error('自动保存失败:', error);
      } finally {
        this.isAutoSaving = false;
      }
    },

    // ========== 保存和发布 ==========
    async saveDraft() {
      if (!this.article.title.trim()) {
        uni.showToast({
          title: '请输入标题',
          icon: 'none',
        });
        return;
      }

      try {
        this.isSaving = true;
        await this.saveArticleData(false);
        uni.showToast({
          title: '草稿保存成功',
          icon: 'success',
        });
      } catch (error) {
        uni.showToast({
          title: '保存失败',
          icon: 'error',
        });
      } finally {
        this.isSaving = false;
      }
    },

    async publishArticle() {
      if (!this.validateArticle()) {
        return;
      }

      try {
        this.isPublishing = true;
        const articleId = await this.saveArticleData(true);

        uni.showToast({
          title: '发布成功',
          icon: 'success',
        });

        setTimeout(() => {
          uni.redirectTo({
            url: `/packages2/pages/article/ArticleDetail?articleId=${articleId}`,
          });
        }, 1500);
      } catch (error) {
        uni.showToast({
          title: '发布失败',
          icon: 'error',
        });
      } finally {
        this.isPublishing = false;
      }
    },

    async saveArticleData(isPublish = false) {
      const requestData = {
        id: this.article.id,
        cid: this.article.cid,
        title: this.article.title,
        summary: this.article.summary,
        content: this.article.content, // HTML内容
        image: this.article.coverImage,
        tagIds: this.article.tags.map((tag) => tag.id),
        isReprint: this.article.isReprint,
        link: this.article.link,
        isPublish: isPublish,
      };

      // 模拟API调用
      const response = await publishArticle(requestData);
      let articleId = null;
      if (response.code === 0) {
        console.log('保存文章成功: ' + JSON.stringify(response));
        articleId = response.data;
        this.article.id = articleId;
      } else {
        throw new Error(response.msg || '保存失败');
      }
      return articleId;
    },

    // ========== 验证方法 ==========
    validateArticle() {
      if (!this.article.title.trim()) {
        uni.showToast({
          title: '请输入文章标题',
          icon: 'none',
        });
        return false;
      }

      if (!this.article.summary.trim()) {
        uni.showToast({
          title: '请输入文章简介',
          icon: 'none',
        });
        return false;
      }

      if (!this.article.content.trim()) {
        uni.showToast({
          title: '请输入文章内容',
          icon: 'none',
        });
        return false;
      }

      if (!this.article.cid) {
        uni.showToast({
          title: '请选择文章分类',
          icon: 'none',
        });
        return false;
      }

      //   if (this.article.tags.length === 0) {
      //     uni.showToast({
      //       title: '请至少选择一个标签',
      //       icon: 'none'
      //     })
      //     return false
      //   }

      return true;
    },

    // ========== 工具方法 ==========
    formatSaveTime(date) {
      const now = new Date();
      const diff = now - date;

      if (diff < 60000) return '刚刚保存';
      if (diff < 3600000) return `${Math.floor(diff / 60000)}分钟前保存`;
      return (
        date.toLocaleTimeString('zh-CN', {
          hour: '2-digit',
          minute: '2-digit',
        }) + ' 保存'
      );
    },

    goBack() {
      if (this.isAutoSaving || this.isSaving || this.isPublishing) {
        uni.showToast({
          title: '正在保存中，请稍候...',
          icon: 'none',
        });
        return;
      }

      uni.navigateBack();
    },

    cleanup() {
      if (this.autoSaveTimer) {
        clearTimeout(this.autoSaveTimer);
      }
      if (this.contentChangeTimer) {
        clearTimeout(this.contentChangeTimer);
      }
      // #ifdef H5
      if (this._coverDropzoneObserver) {
        this._coverDropzoneObserver.disconnect();
        this._coverDropzoneObserver = null;
      }
      // #endif
    },
  },
};
</script>

<style lang="scss">
.article-editor {
  min-height: 100vh;
  display: flex;
  justify-content: center;

  // #ifdef H5
  @media screen and (min-width: 768px) {
    &.device-tablet,
    &.device-desktop {
      padding: 16px;
    }
    .rank-section {
      margin: 0 20rpx 120rpx;
    }
  }
  // #endif
}
.position-stop {
  display: flex;
  justify-content: center;
  align-items: center;
  height: 200px;
  font-size: 16px;
  color: #888;
}

.article-editor-container {
  width: 100%;
  max-width: 800px;
  margin: 0 auto;
}

/* ========== 顶部导航栏 ========== */
.editor-navbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 24rpx 32rpx;
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(10rpx);
  border-bottom: 1rpx solid rgba(0, 0, 0, 0.06);
  position: sticky;
  top: 0;
  z-index: 100;
}

.navbar-left {
  display: flex;
  align-items: center;
  gap: 24rpx;
}

.nav-icon {
  width: 64rpx;
  height: 64rpx;
  border-radius: 50%;
  background: linear-gradient(135deg, #f5b21b 0%, #f5b21b 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 4rpx 16rpx rgba(102, 126, 234, 0.3);
}

.icon-arrow {
  color: white;
  font-size: 28rpx;
  font-weight: bold;
}

.nav-title {
  font-size: 32rpx;
  font-weight: 600;
  color: #2c3e50;
}

.navbar-right {
  display: flex;
  align-items: center;
}

/* ========== 自动保存状态 ========== */
.auto-save-indicator,
.auto-save-success {
  display: flex;
  align-items: center;
  gap: 8rpx;
  padding: 12rpx 20rpx;
  border-radius: 32rpx;
  font-size: 22rpx;
}

.auto-save-indicator {
  background: rgba(52, 152, 219, 0.1);
  color: #3498db;
}

.auto-save-success {
  background: rgba(39, 174, 96, 0.1);
  color: #27ae60;
}

.save-spinner {
  width: 20rpx;
  height: 20rpx;
  border: 2rpx solid #3498db;
  border-top: 2rpx solid transparent;
  border-radius: 50%;
  animation: spin 1s linear infinite;
}

.save-icon,
.save-text {
  font-size: 22rpx;
}

@keyframes spin {
  from {
    transform: rotate(0deg);
  }
  to {
    transform: rotate(360deg);
  }
}

/* ========== 主要内容区域 ========== */
.editor-content {
  flex: 1;
  padding: 24rpx 0;
}

.article-form {
  background: white;
  border-radius: 20rpx;
  box-shadow: 0 8rpx 40rpx rgba(0, 0, 0, 0.06);
  overflow: hidden;
}

/* ========== 表单区域 ========== */
.form-section {
  padding: 32rpx;
  border-bottom: 1rpx solid #f8f9fa;

  &:last-child {
    border-bottom: none;
  }
}

.form-row {
  display: flex;
  gap: 24rpx;
  border-bottom: 1rpx solid #f8f9fa;

  .form-half {
    flex: 1;
    border-bottom: none;
  }
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20rpx;
}

.header-actions {
  display: flex;
  align-items: center;
  gap: 24rpx;
}

.section-title {
  font-size: 28rpx;
  font-weight: 600;
  color: #2c3e50;
}

.char-count,
.tag-limit,
.optional-text {
  font-size: 22rpx;
  color: #95a5a6;
}

/* ========== 预览切换 ========== */
.preview-toggle {
  display: flex;
  background: #f8f9fa;
  border-radius: 20rpx;
  padding: 4rpx;
  gap: 4rpx;
}

.toggle-btn {
  padding: 12rpx 20rpx;
  border-radius: 16rpx;
  transition: all 0.3s ease;

  &.active {
    background: white;
    box-shadow: 0 2rpx 8rpx rgba(0, 0, 0, 0.06);
  }
}

.toggle-text {
  font-size: 22rpx;
  color: #7f8c8d;
  font-weight: 500;

  .active & {
    color: #2c3e50;
  }
}

/* ========== 输入框样式 ========== */
.input-wrapper {
  position: relative;
  max-width: 100%;
}

.title-input,
.description-input {
  max-width: 100%;
  display: block;
  width: 100%;
  box-sizing: border-box;
  word-break: break-word;
  overflow-wrap: break-word;
  white-space: pre-wrap;
}

.pc-container-small .content-editor-wrapper,
.pc-container-medium .content-editor-wrapper,
.pc-container-large .content-editor-wrapper {
  max-width: 100%;
}

.pc-container-small .content-editor,
.pc-container-medium .content-editor,
.pc-container-large .content-editor {
  width: 100%;
}

.title-input {
  font-weight: 600;
  font-size: 32rpx;
}

.title-input:focus,
.description-input:focus {
  background: white;
  border-color: #f5b21b;
  box-shadow: 0 0 0 4rpx rgba(102, 126, 234, 0.1);
}

/* ========== 选择器样式 ========== */
.category-select,
.tag-select {
  padding: 24rpx;
  background: #f8f9fa;
  border: 2rpx solid transparent;
  border-radius: 12rpx;
  transition: all 0.3s ease;

  &:active {
    background: white;
    border-color: #f5b21b;
  }
}

.picker-display,
.tag-select {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.picker-text,
.select-text {
  font-size: 28rpx;
  color: #2c3e50;
}

.picker-arrow,
.select-arrow {
  font-size: 20rpx;
  color: #95a5a6;
  transition: transform 0.3s ease;
}

/* ========== 标签样式 ========== */
.selected-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 12rpx;
}

.tag-item {
  display: flex;
  align-items: center;
  gap: 8rpx;
  padding: 12rpx 20rpx;
  background: linear-gradient(135deg, #f5b21b 0%, #f5b21b 100%);
  color: white;
  border-radius: 32rpx;
  font-size: 22rpx;
}

.tag-text {
  font-weight: 500;
}

.tag-remove {
  font-size: 28rpx;
  font-weight: bold;
  opacity: 0.8;
  transition: opacity 0.2s;

  &:active {
    opacity: 1;
  }
}

/* ========== 封面上传 ========== */
.cover-upload-area {
  position: relative;
}

.cover-preview {
  position: relative;
  border-radius: 12rpx;
  overflow: hidden;
}

.cover-image {
  width: 100%;
  height: 320rpx;
}

.cover-overlay {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  opacity: 0;
  transition: opacity 0.3s ease;
}

.cover-preview:active .cover-overlay {
  opacity: 1;
}

.overlay-actions {
  display: flex;
  gap: 24rpx;
}

.setting-switch {
  height: 44rpx;
}

.editor-footer {
  background-color: #ecf0f1;
}
.footer-actions {
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 8rpx;
  margin-bottom: 80rpx;
}
.action-btn {
  display: flex;
  flex-direction: column;
  align-items: center;
  flex: 1;

  padding: 20rpx;
  background: rgba(255, 255, 255, 0.9);
  border-radius: 12rpx;
  transition: transform 0.2s;

  &:active {
    transform: scale(0.95);
  }
}

.action-icon {
  font-size: 32rpx;
}

.action-text {
  font-size: 20rpx;
  color: #2c3e50;
}

.cover-upload-placeholder {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  height: 240rpx;
  background: #f8f9fa;
  border: 2rpx dashed #bdc3c7;
  border-radius: 12rpx;
  transition: all 0.3s ease;

  &:active {
    background: #ecf0f1;
    border-color: #f5b21b;
  }
}

/* H5 封面拖拽上传区 */
.cover-dropzone {
  position: relative;
  height: auto;
  min-height: 200rpx;
  padding: 48rpx 32rpx;
  cursor: pointer;
  border: 2px dashed #d0d5dd;
  border-radius: 12px;
  background: #fafbfc;
  transition: all 0.25s ease;

  &:hover {
    border-color: #f5b21b;
    background: #fffdf5;
  }

  &.drag-over {
    border-color: #f5b21b;
    background: #fff8e1;
    box-shadow: inset 0 0 0 2px rgba(245, 178, 27, 0.15);

    .dropzone-icon .icon-img {
      transform: scale(1.15);
    }
  }
}

.dropzone-inner {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 12rpx;
  pointer-events: none;
}

.dropzone-icon {
  width: 72rpx;
  height: 72rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 50%;
  background: rgba(245, 178, 27, 0.1);
  margin-bottom: 8rpx;

  .icon-img {
    font-size: 36rpx;
    transition: transform 0.2s;
  }
}

/* PC hover 显示 overlay */
.cover-preview:hover .cover-overlay {
  opacity: 1;
}

.upload-icon {
  font-size: 60rpx;
  margin-bottom: 16rpx;
  opacity: 0.6;
}

.upload-text {
  font-size: 28rpx;
  font-weight: 500;
  color: #7f8c8d;
  margin-bottom: 8rpx;
}

.upload-hint {
  font-size: 22rpx;
  color: #95a5a6;
}

/* ========== 编辑工具栏 ========== */
.editor-toolbar {
  margin-bottom: 20rpx;
  background: #f8f9fa;
  border-radius: 12rpx;
  overflow: hidden;
  position: relative;

  &::after {
    content: '';
    position: absolute;
    right: 0;
    top: 0;
    bottom: 0;
    width: 40rpx;
    background: linear-gradient(to right, transparent, #f8f9fa);
    pointer-events: none;
  }
}

.toolbar-scroll {
  white-space: nowrap;

  &::-webkit-scrollbar {
    display: none;
  }
}

.toolbar-group {
  display: flex;
  align-items: center;
  padding: 16rpx;
  gap: 8rpx;
  padding-right: 60rpx;
}

.toolbar-btn {
  display: flex;
  align-items: center;
  justify-content: center;
  min-width: 56rpx;
  height: 56rpx;
  border-radius: 8rpx;
  background: white;
  box-shadow: 0 2rpx 8rpx rgba(0, 0, 0, 0.06);
  transition: all 0.2s ease;
  flex-shrink: 0;
  position: relative;

  &:active {
    transform: scale(0.95);
    box-shadow: 0 1rpx 4rpx rgba(0, 0, 0, 0.1);
  }

  &:hover::after {
    content: attr(data-tooltip);
    position: absolute;
    bottom: 100%;
    left: 50%;
    transform: translateX(-50%);
    background: rgba(0, 0, 0, 0.8);
    color: white;
    padding: 8rpx 12rpx;
    border-radius: 6rpx;
    font-size: 20rpx;
    white-space: nowrap;
    z-index: 1000;
    margin-bottom: 8rpx;
  }
}

.toolbar-icon {
  font-size: 22rpx;
  font-weight: bold;
  color: #7f8c8d;

  &.bold {
    font-weight: 800;
  }

  &.italic {
    font-style: italic;
  }
}

.toolbar-divider {
  width: 2rpx;
  height: 32rpx;
  background: #e9ecef;
  margin: 0 8rpx;
  flex-shrink: 0;
}

/* ========== 内容编辑器 ========== */
.content-editor-wrapper {
  position: relative;
  background: white;
  border-radius: 12rpx;
  overflow: hidden;
  border: 2rpx solid #f8f9fa;
  transition: all 0.3s ease;

  &:focus-within {
    border-color: #f5b21b;
    box-shadow: 0 0 0 4rpx rgba(102, 126, 234, 0.1);
  }
}

.content-editor {
  min-height: 600rpx;
  padding: 24rpx;
  background: transparent;
}

/* ========== 链接对话框样式 ========== */
.modal-content.small {
  max-width: 600rpx;
}

.form-group {
  margin-bottom: 24rpx;
}

.form-label {
  display: block;
  font-size: 24rpx;
  color: #7f8c8d;
  margin-bottom: 8rpx;
}

.form-input {
  width: 100%;
  padding: 20rpx;
  background: #f8f9fa;
  border: 2rpx solid transparent;
  border-radius: 8rpx;
  font-size: 26rpx;
  color: #2c3e50;
  box-sizing: border-box;
  transition: all 0.3s ease;

  &:focus {
    background: white;
    border-color: #f5b21b;
    box-shadow: 0 0 0 4rpx rgba(102, 126, 234, 0.1);
    outline: none;
  }
}

.modal-footer {
  display: flex;
  gap: 16rpx;
  padding: 24rpx 32rpx;
  border-top: 1rpx solid #f8f9fa;
}

.modal-btn {
  flex: 1;
  padding: 20rpx;
  border-radius: 8rpx;
  font-size: 26rpx;
  border: none;
  cursor: pointer;
  transition: all 0.2s ease;

  &.secondary {
    background: #f8f9fa;
    color: #7f8c8d;

    &:active {
      background: #ecf0f1;
    }
  }

  &.primary {
    background: linear-gradient(135deg, #f5b21b 0%, #f5b21b 100%);
    color: white;

    &:active {
      transform: translateY(1rpx);
      box-shadow: 0 2rpx 8rpx rgba(102, 126, 234, 0.3);
    }
  }

  &.confirm {
    background: linear-gradient(135deg, #f5b21b 0%, #f5b21b 100%);
    color: white;
    width: 100%;

    &:active {
      transform: translateY(1rpx);
    }
  }
}

/* ========== 模态框样式 ========== */
.modal-overlay {
  position: fixed;
  left: 0;
  top: 0;
  width: 100vw;
  height: 100vh;
  background: rgba(44, 62, 80, 0.25);
  z-index: 9999;
  display: flex;
  align-items: center;
  justify-content: center;
}

.modal-content {
  background: #fff;
  border-radius: 20rpx;
  box-shadow: 0 8rpx 40rpx rgba(0, 0, 0, 0.16);
  max-width: 90vw;
  min-width: 600rpx;
  max-height: 80vh;
  overflow: auto;
  padding: 32rpx 24rpx;
  position: relative;
  display: flex;
  flex-direction: column;
}

.modal-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24rpx;
}

.modal-title {
  font-size: 32rpx;
  font-weight: 600;
  color: #2c3e50;
}

.modal-close {
  font-size: 36rpx;
  color: #7f8c8d;
  cursor: pointer;
  padding: 8rpx;
}

.modal-body {
  flex: 1;
  min-height: 200rpx;
  max-height: 50vh;
  overflow-y: auto;
  margin-bottom: 24rpx;
}

.modal-footer {
  display: flex;
  gap: 16rpx;
  padding-top: 12rpx;
  border-top: 1rpx solid #f8f9fa;
}

/* ========== 标签选择弹窗内容样式 ========== */
.tag-group {
  margin-bottom: 32rpx;
}

.group-title {
  font-size: 26rpx;
  font-weight: 600;
  color: #f5b21b;
  margin-bottom: 16rpx;
  display: block;
}

.group-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 16rpx;
}

.tag-option {
  display: flex;
  align-items: center;
  gap: 8rpx;
  padding: 12rpx 24rpx;
  background: #f8f9fa;
  border-radius: 32rpx;
  font-size: 24rpx;
  color: #2c3e50;
  cursor: pointer;
  border: 2rpx solid transparent;
  transition: all 0.2s;

  &.selected {
    background: linear-gradient(135deg, #f5b21b 0%, #f5b21b 100%);
    color: #fff;
    border-color: #f5b21b;
  }

  &:active {
    background: #e0e7ff;
    color: #f5b21b;
  }
}

.option-text {
  font-weight: 500;
}

.option-check {
  font-size: 28rpx;
  font-weight: bold;
  margin-left: 4rpx;
}

.modal-footer .modal-btn.confirm {
  margin-top: 8rpx;
}

/* ========== wangEditor 容器样式 (H5/PC) ========== */
.wangeditor-container {
  margin-top: 16rpx;
}

/* 内容编辑区域 - 去除多余内边距让编辑器铺满 */
.content-section {
  padding-bottom: 0 !important;

  .section-header {
    padding-bottom: 16rpx;
  }
}

/* ========== PC端优化布局 ========== */
@media screen and (min-width: 768px) {
  .article-editor-container {
    max-width: 960px;
  }

  .editor-navbar {
    border-radius: 12px 12px 0 0;
    padding: 16px 24px;
  }

  .article-form {
    border-radius: 0 0 12px 12px;
  }

  .form-section {
    padding: 24px 32px;
  }

  .form-row {
    .form-half {
      padding: 24px 32px;
    }
  }

  /* 编辑器在PC上有更好的展示 */
  .wangeditor-container {
    margin: 0 -32px -1px;
  }

  .title-input {
    font-size: 22px !important;
    line-height: 1.4;
  }

  .description-input {
    font-size: 15px !important;
    line-height: 1.6;
  }

  .editor-footer {
    border-radius: 0 0 12px 12px;
    padding: 16px 24px;

    .footer-actions {
      max-width: 400px;
      margin: 0 auto 0;
    }
  }

  /* 封面图片在PC上更大 */
  .cover-image {
    height: 240px !important;
  }

  .cover-upload-placeholder {
    height: 200px !important;
  }
}

@media (max-width: 768px) {
  .article-editor-container {
    background: linear-gradient(135deg, #f4f4f6 0%, #f4f4f6 100%);
    display: flex;
    flex-direction: column;
  }

  /* 移动端编辑器容器边距调整 */
  .wangeditor-container {
    margin: 0 -32rpx;
  }
}

@media (max-width: 480px) {
  .article-editor-container {
    background: linear-gradient(135deg, #f4f4f6 0%, #f4f4f6 100%);
    max-width: 700rpx;
  }
}
</style>
