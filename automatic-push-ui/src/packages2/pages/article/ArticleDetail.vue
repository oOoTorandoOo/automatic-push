<template>
  <pc-layout>
    <view class="article-detail-container" :class="containerClass">
      <!-- 加载状态 -->
      <view v-if="loading" class="loading-state">
        <view class="spinner"></view>
      </view>

      <!-- 错误状态 -->
      <view v-else-if="error" class="error-state">
        <text class="error-title">加载失败</text>
        <text class="error-message">{{ error }}</text>
      </view>

      <!-- 文章内容 -->
      <view v-else-if="article" class="article-wrapper">
        <!-- 文章头部 -->
        <view class="article-header">
          <!-- 文章标题 -->
          <text class="article-title">{{ article.title }}</text>

          <!-- 文章元信息 -->
          <view class="article-meta-info">
            <view class="meta-left">
              <text class="meta-item">{{
                formatTime(article.createTime)
              }}</text>
              <text class="meta-divider"> </text>
              <!-- <text class="meta-item">阅读时长</text>
              <text class="meta-item">：</text>
              <text class="meta-item">{{ article.duration || 0 }}分钟</text> -->
              <view class="posts-list-payload-box">
                <view class="posts-list-payload-item">
                  <text class="iconfont icon-yuedu1 icon-eye"></text>
                  <text class="payload-value">{{ article.visit || 0 }}</text>
                </view>
                <view class="posts-list-payload-item">
                  <text class="iconfont icon-jianyi"></text>
                  <text class="payload-value">{{ article.comments || 0 }}</text>
                </view>
              </view>
            </view>

            <view class="meta-right">
              <view class="action-group">
                <view
                  class="action-item"
                  :class="{ active: hasLiked }"
                  @tap="handleLike"
                >
                  <text class="iconfont icon-dianzan"></text>
                  <text class="action-text">{{ article.approvals || 0 }}</text>
                </view>
                <view class="action-item" @tap="handleShare">
                  <text class="iconfont icon-fenxiang"></text>
                  <text class="action-text">分享</text>
                </view>
                <view
                  v-if="isAdmin"
                  class="action-item edit-item"
                  @tap="handleEdit"
                >
                  <text class="iconfont icon-xiewenzhang"></text>
                  <text class="action-text">编辑</text>
                </view>
              </view>
            </view>
          </view>
        </view>

        <!-- 头图 -->
        <view v-if="article.image" class="article-hero">
          <image
            :src="article.image"
            :alt="article.title"
            class="hero-image"
            mode="widthFix"
          />
        </view>

        <!-- 音频播放器 -->
        <view
          class="tts-inline-player"
          v-if="article && !isRecording && hasReadPermission"
        >
          <view class="tts-inline-bar">
            <!-- 播放/暂停按钮 -->
            <view
              class="tts-play-btn"
              @click="ttsState === 'idle' ? startTTS() : toggleTTS()"
            >
              <text
                v-if="ttsState === 'playing'"
                class="iconfont tts-play-icon icon-weibiaoti519"
              ></text>
              <text v-else class="iconfont tts-play-icon icon-bofang"></text>
            </view>
            <!-- 进度条区域 -->
            <view class="tts-progress-area">
              <view class="tts-progress-track">
                <view
                  class="tts-progress-fill"
                  :style="{ width: ttsProgress + '%' }"
                ></view>
              </view>
              <text class="tts-time-text">
                {{ formatTtsTime(ttsCurrentTime) }} /
                {{ formatTtsTime(ttsDuration) }}
              </text>
            </view>
            <!-- 停止按钮 -->
            <view
              class="tts-stop-btn"
              v-if="ttsState !== 'idle'"
              @click="stopTTS"
            >
              <text class="iconfont tts-play-icon icon-ai08"></text>
            </view>
            <!-- 倍速选择 -->
            <!-- <picker
              :range="['0.8x', '1.0x', '1.2x', '1.5x', '2.0x']"
              :value="[0.8, 1.0, 1.2, 1.5, 2.0].indexOf(ttsRate)"
              @change="onSpeedPickerChange"
            >
              <view class="tts-speed-select">
                <text>{{ ttsRate }}x</text>
              </view>
            </picker> -->
          </view>
        </view>

        <!-- 文章正文 -->
        <view class="article-body">
          <view
            class="article-content"
            :class="{ 'content-locked': !hasReadPermission }"
          >
            <template v-if="article.contentType === 'json'">
              <view class="ai-report-content">
                <!-- 报告摘要 -->
                <view
                  class="report-summary"
                  v-if="
                    article.summary ||
                    (article.content &&
                      typeof article.content === 'object' &&
                      article.content.summary)
                  "
                >
                  <view class="summary-title">
                    <text class="iconfont icon-huiyuanshengji1"></text>
                    <text>报告摘要</text>
                  </view>
                  <text class="summary-text">{{
                    article.summary ||
                    (article.content && article.content.summary)
                  }}</text>
                </view>

                <!-- 核心逻辑 - 所有用户都可见 -->
                <view
                  class="ai-section"
                  v-if="
                    article.content &&
                    typeof article.content === 'object' &&
                    article.content.overallLogic
                  "
                >
                  <view class="ai-section-title">核心逻辑</view>
                  <view class="ai-section-content">{{
                    article.content.overallLogic
                  }}</view>
                </view>

                <!-- 多维度分析 - 无权限时显示前2个，有权限显示全部 -->
                <view
                  class="ai-section"
                  v-if="
                    article.content &&
                    typeof article.content === 'object' &&
                    article.content.multiDimensionsAnalysis &&
                    article.content.multiDimensionsAnalysis.length
                  "
                >
                  <view class="ai-section-title">多维度分析</view>
                  <view class="ai-dimensions">
                    <view
                      class="ai-dimension"
                      v-for="(item, idx) in hasReadPermission
                        ? article.content.multiDimensionsAnalysis
                        : article.content.multiDimensionsAnalysis.slice(0, 2)"
                      :key="idx"
                    >
                      <view class="ai-dimension-title">
                        {{ item.dimension }}
                        <text
                          v-if="getExplain(item.dimension)"
                          class="dimension-explain-btn"
                          @click.stop="showDimensionExplain(item.dimension)"
                          >?</text
                        >
                      </view>
                      <view class="ai-dimension-detail">{{
                        item.details
                      }}</view>
                    </view>
                  </view>
                </view>

                <!-- 投资建议 - 仅有权限用户可见 -->
                <view
                  class="ai-section ai-suggestion"
                  v-if="
                    hasReadPermission &&
                    article.content &&
                    typeof article.content === 'object' &&
                    article.content.investmentSuggestions
                  "
                >
                  <view class="ai-section-title">投资建议</view>
                  <view class="ai-section-suggestion">{{
                    article.content.investmentSuggestions
                  }}</view>
                </view>

                <!-- 技术操作建议 - 仅有权限用户可见 -->
                <view
                  class="ai-section ai-suggestion"
                  v-if="
                    hasReadPermission &&
                    article.content &&
                    typeof article.content === 'object' &&
                    article.content.technicalSuggestions
                  "
                >
                  <view class="ai-section-title">技术操作</view>
                  <view class="ai-section-technical-suggestion">{{
                    article.content.technicalSuggestions
                  }}</view>
                </view>

                <!-- 维度说明弹出层 -->
                <view
                  v-if="showExplainPopup"
                  class="dimension-popup-mask"
                  @click="showExplainPopup = false"
                >
                  <view class="dimension-popup" @click.stop>
                    <view class="dimension-popup-header">
                      <!-- <text class="dimension-popup-title">{{
                        currentExplain.dimension
                      }}</text> -->
                      <text class="dimension-popup-title">解释说明</text>
                      <text
                        class="dimension-popup-close"
                        @click="showExplainPopup = false"
                        >✕</text
                      >
                    </view>
                    <rich-text
                      class="dimension-popup-content"
                      :nodes="explainHtml"
                    ></rich-text>
                  </view>
                </view>

                <!-- AI免责声明 -->
                <view class="ai-disclaimer">
                  <text class="iconfont icon-warning"></text>
                  <text class="disclaimer-text"
                    >免责声明：本文内容由AI提供，仅供参考，不构成任何投资建议。投资有风险，入市需谨慎。</text
                  >
                </view>
              </view>
            </template>
            <!-- 纯文本内容 -->
            <view
              v-else-if="article.contentType === 'text'"
              class="content-text"
            >
              <text>{{ displayTextContent }}</text>
            </view>
            <!-- HTML内容使用rich-text组件 -->
            <view v-else-if="article.content" class="rich-text-wrapper">
              <rich-text
                class="content-rich"
                :nodes="displayHtmlContent"
              ></rich-text>
            </view>
            <!-- 兜底 -->
            <view v-else class="content-text">
              <text>{{ "暂无内容" }}</text>
            </view>

            <!-- 无权限遮罩层 - Medium风格 -->
            <view v-if="!hasReadPermission" class="content-lock-mask">
              <view class="lock-mask-content">
                <view class="lock-header">
                  <text class="lock-title">继续阅读更多精彩内容</text>
                  <text class="lock-subtitle"
                    >升级会员，解锁专业分析与投资建议</text
                  >
                </view>
                <view class="lock-actions">
                  <view
                    class="lock-btn-primary"
                    @tap="handleUnlock(article.cid)"
                  >
                    <text class="btn-text">立即订阅</text>
                  </view>
                  <!-- <view class="lock-benefits">
                    <view class="benefit-item">
                      <text class="iconfont icon-right benefit-icon"></text>
                      <text class="benefit-text">无限访问所有文章</text>
                    </view>
                    <view class="benefit-item">
                      <text class="iconfont icon-right benefit-icon"></text>
                      <text class="benefit-text">专业投资分析报告</text>
                    </view>
                    <view class="benefit-item">
                      <text class="iconfont icon-right benefit-icon"></text>
                      <text class="benefit-text">历史报告无限查看</text>
                    </view>
                  </view> -->
                </view>
              </view>
            </view>
          </view>

          <!-- 标签 -->
          <view v-if="article.tags && article.tags.length" class="article-tags">
            <view
              v-for="tag in article.tags"
              :key="tag.id"
              class="tag-item"
              @tap="navigateToTag(tag.name)"
            >
              <text class="tag-text"># {{ tag.name }}</text>
            </view>
          </view>

          <!-- 底部操作栏 -->

          <view class="article-actions" v-if="article.cid != 6">
            <view class="actions-left">
              <view
                class="action-btn like-btn"
                :class="{ liked: hasLiked }"
                @tap="handleLike"
              >
                <text class="iconfont icon-dianzan"></text>
                <text class="btn-text">{{ hasLiked ? "已赞" : "点赞" }}</text>
                <text class="btn-count" v-if="article.approvals"
                  >({{ article.approvals }})</text
                >
              </view>

              <!-- <view
                class="action-btn comment-btn"
                v-if="!isAuditMode"
                @tap="scrollToComments"
              >
                <text class="iconfont icon-jianyi"></text>
                <text class="btn-text">评论</text>
                <text class="btn-count" v-if="comments.length"
                  >({{ comments.length }})</text
                >
              </view> -->
            </view>

            <view class="actions-right">
              <view class="action-btn share-btn" @tap="handleShare">
                <text class="iconfont icon-fenxiang"></text>
                <text class="btn-text">分享</text>
              </view>
              <!-- <view
                v-if="isAdmin"
                class="action-btn edit-btn"
                @tap="handleEdit"
              >
                <text class="iconfont icon-xiewenzhang"></text>
                <text class="btn-text">编辑</text>
              </view> -->
            </view>
          </view>
        </view>

        <!-- 作者信息卡片 -->
        <view class="author-card" v-if="article.cid != 6">
          <view class="author-info">
            <view class="author-avatar">
              <image
                :src="article.authorAvatar || defaultAvatar"
                :alt="article.author"
                class="avatar-img"
                mode="aspectFill"
                @error="onAvatarError"
              />
            </view>
            <view class="author-details">
              <view class="author-name" @tap="navigateToUser(article.authorId)">
                <text class="name-text">{{ article.author }}</text>
              </view>
              <view class="author-desc">
                <text class="desc-text">专注财经分享</text>
              </view>
            </view>
          </view>
          <view class="follow-btn" @tap="handleFollow">
            <text class="follow-text">{{
              hasFollowed ? "已关注" : "+ 关注"
            }}</text>
          </view>
        </view>

        <!-- 评论区域 -->
        <view class="comments-section" id="comments" v-if="1 === 2">
          <!-- <view
          class="comments-section"
          id="comments"
          v-if="!isAuditMode && article.cid != 6"
        > -->
          <!-- <view class="section-title">
          <text class="title-text">全部评论</text>
          <text class="title-count" v-if="comments.length"
            >({{ comments.length }})</text
          >
          </view> -->

          <!-- 评论输入框 -->
          <view class="comment-input-section">
            <view class="input-wrapper">
              <textarea
                v-model="newComment"
                placeholder="写下你的评论..."
                class="comment-textarea"
                :disabled="commenting"
                auto-height
                :maxlength="500"
              ></textarea>
              <view class="input-footer">
                <view class="char-count">
                  <text>{{ newComment.length }}/500</text>
                </view>
                <view
                  class="submit-btn"
                  :class="{ disabled: !newComment.trim() || commenting }"
                  @tap="submitComment"
                >
                  <text class="submit-text">{{
                    commenting ? "发布中..." : "发布"
                  }}</text>
                </view>
              </view>
            </view>
          </view>

          <!-- 评论列表 -->
          <view class="comments-list" v-if="comments.length > 0">
            <view
              v-for="comment in comments"
              :key="comment.id"
              class="comment-item"
            >
              <view class="comment-avatar">
                <image
                  :src="comment.authorAvatar || defaultAvatar"
                  :alt="comment.authorName"
                  class="avatar-img"
                  mode="aspectFill"
                />
              </view>
              <view class="comment-main">
                <view class="comment-header">
                  <text class="comment-author">{{ comment.authorName }}</text>
                  <text class="comment-time">{{
                    formatTime(comment.createAt)
                  }}</text>
                </view>
                <view class="comment-body">
                  <text class="comment-text">{{ comment.content }}</text>
                </view>
                <view class="comment-footer">
                  <view class="comment-actions">
                    <view class="comment-action" @tap="likeComment(comment)">
                      <text class="iconfont icon-dianzan"></text>
                      <text class="action-count" v-if="comment.likes">{{
                        comment.likes
                      }}</text>
                    </view>
                    <view class="comment-action" @tap="replyToComment(comment)">
                      <text class="action-text">回复</text>
                    </view>
                  </view>
                </view>
              </view>
            </view>
          </view>

          <!-- 评论为空状态 -->
          <view v-else class="comments-empty">
            <text class="empty-text">暂无评论，快来抢沙发吧~</text>
          </view>
        </view>

        <!-- 相关推荐 -->
        <view class="related-section" v-if="relatedArticles.length > 0">
          <view class="section-title">
            <text class="title-text">相关推荐</text>
          </view>

          <view class="related-list">
            <view
              v-for="item in relatedArticles"
              :key="item.id"
              class="related-item"
              @tap="navigateToArticle(item.id)"
            >
              <view class="related-content">
                <text class="related-title">{{ item.title }}</text>
                <!-- <view class="related-meta">
                <text class="meta-text">{{ item.views }} 阅读</text>
                <text class="meta-divider">·</text>
                <text class="meta-text">{{ item.comments }} 评论</text>
              </view> -->
                <view class="posts-list-payload-box">
                  <view class="posts-list-payload-item">
                    <text class="payload-text">阅读时间：</text>
                    <text class="payload-value"
                      >{{ item.duration || 0 }}分钟</text
                    >
                  </view>
                  <view class="posts-list-payload-item">
                    <text class="iconfont icon-yuedu1 icon-eye"></text>
                    <text class="payload-value">{{ item.visit || 0 }}</text>
                  </view>
                  <view class="posts-list-payload-item">
                    <text class="iconfont icon-dianzan"></text>
                    <text class="payload-value">{{ item.approvals || 0 }}</text>
                  </view>
                  <view class="posts-list-payload-item">
                    <text class="iconfont icon-jianyi"></text>
                    <text class="payload-value">{{ item.comments || 0 }}</text>
                  </view>
                  <view
                    class="posts-list-payload-item tags-item"
                    v-if="item.tagList && item.tagList.length"
                  >
                    <text class="icon-tag">🏷</text>
                    <view class="tag-list">
                      <text
                        v-for="tag in item.tagList"
                        :key="tag.id"
                        class="tag-link"
                        @tap.stop="navigateToTag(tag.name)"
                        >{{ tag.name }}</text
                      >
                    </view>
                  </view>
                </view>
              </view>
              <view class="related-image" v-if="item.image">
                <image
                  :src="item.image"
                  :alt="item.title"
                  class="thumb-img"
                  mode="aspectFill"
                />
              </view>
            </view>
          </view>
        </view>
      </view>
    </view>

    <!-- #ifdef H5 -->
    <!-- 录制视频浮动按钮（仅管理员） -->
    <view
      class="record-fab"
      v-if="!isRecording && article && isAdmin"
      @click="showRecordPanel = true"
    >
      <!-- <text class="iconfont icon-video-camera">🎬</text> -->
      <text class="fab-text">录制</text>
    </view>

    <!-- 录制设置面板 -->
    <view
      class="record-panel-mask"
      v-if="showRecordPanel"
      @click="showRecordPanel = false"
    >
      <view class="record-panel" @click.stop>
        <view class="panel-header">
          <text class="panel-title">录制文章视频</text>
          <text class="panel-close" @click="showRecordPanel = false">✕</text>
        </view>

        <view class="panel-body">
          <!-- 视频比例选择 -->
          <view class="panel-section">
            <text class="section-label">视频比例</text>
            <view class="ratio-options">
              <view
                class="ratio-item"
                :class="{ active: recordOptions.ratio === '9:16' }"
                @click="recordOptions.ratio = '9:16'"
              >
                <text class="ratio-text">9:16</text>
                <text class="ratio-desc">竖版(抖音)</text>
              </view>
              <view
                class="ratio-item"
                :class="{ active: recordOptions.ratio === '16:9' }"
                @click="recordOptions.ratio = '16:9'"
              >
                <text class="ratio-text">16:9</text>
                <text class="ratio-desc">横版(B站)</text>
              </view>
              <view
                class="ratio-item"
                :class="{ active: recordOptions.ratio === '1:1' }"
                @click="recordOptions.ratio = '1:1'"
              >
                <text class="ratio-text">1:1</text>
                <text class="ratio-desc">方形</text>
              </view>
            </view>
          </view>

          <!-- 滚动速度 -->
          <view class="panel-section">
            <text class="section-label">滚动速度</text>
            <view class="speed-options">
              <view
                class="speed-item"
                :class="{ active: recordOptions.speed === 'slow' }"
                @click="recordOptions.speed = 'slow'"
              >
                慢速
              </view>
              <view
                class="speed-item"
                :class="{ active: recordOptions.speed === 'normal' }"
                @click="recordOptions.speed = 'normal'"
              >
                中速
              </view>
              <view
                class="speed-item"
                :class="{ active: recordOptions.speed === 'fast' }"
                @click="recordOptions.speed = 'fast'"
              >
                快速
              </view>
            </view>
          </view>

          <!-- 停顿设置 -->
          <view class="panel-section">
            <view class="section-row">
              <text class="section-label">首尾停顿(秒)</text>
              <text class="section-value"
                >{{ recordOptions.pauseDuration }}s</text
              >
            </view>
            <view class="speed-options">
              <view
                class="speed-item"
                :class="{ active: recordOptions.pauseDuration === 1 }"
                @click="recordOptions.pauseDuration = 1"
              >
                1s
              </view>
              <view
                class="speed-item"
                :class="{ active: recordOptions.pauseDuration === 2 }"
                @click="recordOptions.pauseDuration = 2"
              >
                2s
              </view>
              <view
                class="speed-item"
                :class="{ active: recordOptions.pauseDuration === 3 }"
                @click="recordOptions.pauseDuration = 3"
              >
                3s
              </view>
            </view>
          </view>
        </view>

        <view class="panel-footer">
          <view class="start-record-btn" @click="startRecording">
            <text class="btn-icon">⏺</text>
            <text class="btn-text">开始录制</text>
          </view>
          <text class="panel-tip">录制过程中请勿切换页面</text>
        </view>
      </view>
    </view>

    <!-- 录制进度遮罩 -->
    <view class="record-overlay" v-if="isRecording">
      <view class="record-status">
        <view class="record-dot"></view>
        <text class="record-label">正在录制</text>
      </view>
      <view class="record-progress-bar">
        <view
          class="progress-fill"
          :style="{ width: recordProgress + '%' }"
        ></view>
      </view>
      <text class="record-progress-text">{{ recordProgress }}%</text>
      <view class="record-stop-btn" @click="stopRecording">
        <text>停止录制</text>
      </view>
    </view>

    <!-- #endif -->
  </pc-layout>
</template>

<script>
import {
  getArticleDetail,
  addCollect,
  cancelCollectByArticleId,
  getComments,
  addComment,
  likeComment as likeCommentApi,
  getRelatedArticleList
} from "@/api/news";
import { getUserId } from "@/utils/auth";
import { textToSpeech } from "@/api/ai";
import PCLayout from '@/components/pc-layout/pc-layout.vue';
import { useLayout } from '@/composables/useLayout';
// #ifdef H5
import html2canvas from 'html2canvas';
import fixWebmDuration from 'fix-webm-duration';
// 必须静态引入：App 端 IIFE 打包不支持动态 import 引发的 code-splitting
import wechatOa from '@/utils/wechat';
// #endif
import { useAppStore } from "@/stores/app";
import { storeToRefs } from "pinia";

export default {
  name: 'ArticleDetail',
  setup() {
    const appStore = useAppStore();
    const { isAuditMode } = storeToRefs(appStore);
    const { containerClass } = useLayout();

    // 音频实例存储在 setup 闭包中，不进入 Vue 响应式系统
    // 避免被 Proxy 包裹导致微信小程序原生对象方法失效
    let audioCtxRef = null;
    const getAudioCtx = () => audioCtxRef;
    const setAudioCtx = (ctx) => { audioCtxRef = ctx; };

    return { isAuditMode, containerClass, getAudioCtx, setAudioCtx };
  },
  props: {
    articleId: {
      type: [String, Number],
      required: false,
      default: ''
    },
    apiBaseUrl: {
      type: String,
      default: '/api/articles'
    }
  },
  data() {
    return {
      // 页面路由参数（Vue3 下不要给 props 直接赋值）
      pageArticleId: '',
      article: null,
      loading: false,
      error: null,
      hasLiked: false,
      hasFollowed: false,
      showExplainPopup: false,
      currentExplain: { dimension: '', explain: '' },
      liking: false,
      following: false,
      relatedArticles: [],
      comments: [],
      newComment: '',
      commenting: false,
      commentsLoading: false,
      defaultAvatar: 'https://yshan.oss-cn-shanghai.aliyuncs.com/static/logo.png',
      // 语音播报相关
      ttsState: 'idle', // idle | playing | paused
      ttsProgress: 0,
      ttsCurrentSection: '',
      ttsCurrentTime: 0,
      ttsDuration: 0,
      ttsRate: 1.0,
      ttsAudioUrl: '', // 缓存的音频URL
      ttsAudioLoading: false, // 音频是否正在生成中
      // 录制相关
      showRecordPanel: false,
      isRecording: false,
      isAdmin: false,
      recordProgress: 0,
      recordOptions: {
        ratio: '9:16',
        speed: 'normal',
        pauseDuration: 2,
      },
      _recordChunks: [],
      _animFrameId: null,
      _capturedCanvas: null,
    }
  },
  computed: {
    effectiveArticleId() {
      // 兼容：外部传入 prop（少见）或页面路由参数
      return this.pageArticleId || this.articleId
    },
    // 是否为管理员（userId === 1）
    isAdmin() {
      return String(getUserId()) === '1'
    },
    // 是否有阅读权限
    hasReadPermission() {
      // 从接口返回的数据中获取权限信息
      // 可能的字段名：hasReadPermission, canRead, hasAccess, readPermission等
      if (!this.article) return true
      return this.article.hasReadPermission !== false &&
        this.article.canRead !== false &&
        this.article.readPermission !== false
    },
    // 处理后的文本内容（直接使用后端返回的内容）
    displayTextContent() {
      if (!this.article || !this.article.content) return '暂无内容'
      return this.article.content
    },
    // 处理后的HTML内容（直接使用后端返回的内容）
    displayHtmlContent() {
      if (!this.article || !this.article.content) return ''
      let html = this.article.content

      // 处理图片样式，让图片适应移动端
      html = this.injectInlineStyle(
        html,
        'img',
        'max-width:100%;height:auto;display:block;margin:16rpx auto;border-radius:8rpx;box-shadow:0 2rpx 8rpx rgba(0,0,0,0.1);'
      )
      // 处理段落样式
      html = this.injectInlineStyle(
        html,
        'p',
        'margin-bottom:32rpx;line-height:1.8;color:#333;'
      )
      // rich-text 对外部 CSS 支持有限，表格边框需内联样式
      html = this.injectInlineStyle(
        html,
        'table',
        'width:100%;border-collapse:collapse;margin:16px 0;font-size:14px;border:1px solid #e0e0e0;'
      )
      html = this.injectInlineStyle(
        html,
        'th',
        'border:1px solid #e0e0e0;padding:8px 12px;background:#fafafa;font-weight:600;text-align:left;color:#333;'
      )
      html = this.injectInlineStyle(
        html,
        'td',
        'border:1px solid #e0e0e0;padding:8px 12px;color:#333;'
      )
      html = this.injectInlineStyle(
        html,
        'tr',
        'border:1px solid #e0e0e0;'
      )

      // #ifdef MP-WEIXIN
      html = html.replace(/<img/gi, '<img class="rt-img"');
      // #endif

      return html
    },
    processedHtmlContent() {
      return this.displayHtmlContent
    },
    // 解析 dimensionExplains
    dimensionExplains() {
      try {
        if (!this.article?.dimensionExplains) return null
        if (typeof this.article.dimensionExplains === 'object') return this.article.dimensionExplains
        return JSON.parse(this.article.dimensionExplains)
      } catch {
        return null
      }
    },
    // 当前弹出层 explain 的 HTML
    explainHtml() {
      return this.markdownToHtml(this.currentExplain.explain)
    }
  },
  onLoad(options) {
    // 兼容：不同页面可能传 id / articleId
    if (options?.id) {
      this.pageArticleId = options.id
    }
    if (options?.articleId) {
      this.pageArticleId = options.articleId
    }

    // 预览模式：从本地缓存读取（用于 AI 生成页面的“预览文章”）
    if (options?.previewKey) {
      const draft = uni.getStorageSync(options.previewKey)
      if (draft) {
        this.article = draft
        // json 内容兜底解析
        if (this.article.contentType === 'json' && typeof this.article.content === 'string') {
          try {
            this.article.content = JSON.parse(this.article.content)
          } catch (e) {
            console.error('解析预览文章内容JSON失败:', e)
            this.article.content = {}
          }
        }
        this.loading = false
        this.error = null
        return
      }
    }

    this.loadArticle()
    // 检查是否为管理员
    const uid = getUserId();
    this.isAdmin = uid == 1 || uid === '1';
  },
  beforeUnmount() {
    this.stopTTS();
  },
  onUnload() {
    this.stopTTS();
  },
  onHide() {
    // 页面隐藏时暂停音频（小程序后台切换等场景）
    if (this.getAudioCtx() && this.ttsState === 'playing') {
      this.getAudioCtx().pause();
      this.ttsState = 'paused';
    }
  },
  onShareAppMessage() {
    return this.buildMpSharePayload()
  },
  onShareTimeline() {
    const payload = this.buildMpSharePayload()
    return {
      title: payload.title,
      query: payload.query,
      imageUrl: payload.imageUrl
    }
  },
  methods: {
    /**
     * 给 HTML 标签注入/合并内联 style（rich-text 对外部 CSS 支持有限）
     */
    injectInlineStyle(html, tagName, styleText) {
      if (!html || !tagName || !styleText) return html || ''
      const tagRe = new RegExp(`<${tagName}(\\s[^>]*)?>`, 'gi')
      return html.replace(tagRe, (match) => {
        // 自闭合或已有属性
        if (/\sstyle\s*=\s*(["'])([\s\S]*?)\1/i.test(match)) {
          return match.replace(
            /\sstyle\s*=\s*(["'])([\s\S]*?)\1/i,
            (_m, quote, existStyle) => {
              const merged = `${String(existStyle || '').replace(/;?\s*$/, ';')}${styleText}`
              return ` style=${quote}${merged}${quote}`
            }
          )
        }
        // 无 style：插入到标签名后
        return match.replace(
          new RegExp(`^<${tagName}`, 'i'),
          `<${tagName} style="${styleText}"`
        )
      })
    },

    // 简单 Markdown → HTML 转换
    markdownToHtml(md) {
      if (!md) return ''
      const styleMap = {
        p: 'color:#444;line-height:1.8;margin:0 0 8px;',
        h1: 'font-size:17px;font-weight:700;color:#222;line-height:1.5;margin:14px 0 8px;',
        h2: 'font-size:15px;font-weight:700;color:#222;line-height:1.5;margin:14px 0 8px;',
        h3: 'font-size:14px;font-weight:700;color:#222;line-height:1.5;margin:14px 0 8px;',
        ul: 'padding-left:18px;margin:8px 0;',
        li: 'font-size:13px;color:#444;line-height:1.8;list-style:disc;margin-bottom:4px;',
        strong: 'font-weight:700;color:#222;',
        em: 'font-style:italic;color:#555;',
        br: 'line-height:1.8;'
      }

      let html = md
        .replace(/&/g, '&amp;')
        .replace(/</g, '&lt;')
        .replace(/>/g, '&gt;')
        .replace(/^### (.+)$/gm, `<h3 style="${styleMap.h3}">$1</h3>`)
        .replace(/^## (.+)$/gm, `<h2 style="${styleMap.h2}">$1</h2>`)
        .replace(/^# (.+)$/gm, `<h1 style="${styleMap.h1}">$1</h1>`)
        .replace(/^[\-\*] (.+)$/gm, `<li style="${styleMap.li}">$1</li>`)
        .replace(/\*\*(.+?)\*\*/g, `<strong style="${styleMap.strong}">$1</strong>`)
        .replace(/\*(.+?)\*/g, `<em style="${styleMap.em}">$1</em>`)
        .replace(/\n{2,}/g, '</p><p>')
        .replace(/\n/g, `<br style="${styleMap.br}">`)
      html = `<p style="${styleMap.p}">${html}</p>`
      html = html.replace(/(<li[\s\S]*?<\/li>)+/g, match => `<ul style="${styleMap.ul}">${match}</ul>`)
      html = html.replace(new RegExp(`<p style="${styleMap.p}"><\\/p>`, 'g'), '')
      return html
    },
    // 根据维度名称查找说明
    getExplain(dimensionName) {
      return this.dimensionExplains?.find(item => item.dimension === dimensionName) || null
    },
    // 点击问号，显示弹出层
    showDimensionExplain(dimensionName) {
      const explainItem = this.getExplain(dimensionName)
      if (explainItem) {
        this.currentExplain = explainItem
        this.showExplainPopup = true
      }
    },
    async loadArticle() {
      this.loading = true
      this.error = null
      try {
        const id = this.effectiveArticleId
        console.log('Fetching article with ID:', id)
        const queryParam = {
          id: id,
          userId: getUserId(),
        }
        const response = await getArticleDetail(queryParam);
        if (response.code === 0 && response.data) {
          this.article = response.data
          //如果contentType是json，则解析content
          if (this.article.contentType === 'json' && typeof this.article.content === 'string') {
            try {
              this.article.content = JSON.parse(this.article.content);
            } catch (e) {
              console.error('解析文章内容JSON失败:', e);
              this.article.content = {};
            }
          }
          this.checkUserInteractions()
          this.loadRelatedArticles()
          this.loadComments()
          this.preloadTtsAudio()
          this.$emit('articleLoaded', this.article)
        } else {
          this.error = response.msg || '文章不存在或已被删除'
        }
      } catch (error) {
        console.error('加载文章失败:', error)
        this.error = '加载文章失败，请稍后重试'
      } finally {
        this.loading = false
      }
    },

    checkUserInteractions() {
      // 检查用户交互状态
    },

    async loadRelatedArticles() {
      try {
        const response = await getRelatedArticleList({ id: this.effectiveArticleId });
        if (response.code === 0 && response.data.records) {
          this.relatedArticles = response.data.records;
        }
      } catch (error) {
        console.error('加载相关文章失败:', error)
      }
    },

    async handleLike() {
      if (this.liking) return

      this.liking = true
      try {
        this.hasLiked = !this.hasLiked
        this.article.approvals += this.hasLiked ? 1 : -1

        uni.showToast({
          title: this.hasLiked ? '点赞成功' : '取消点赞',
          icon: 'success'
        })
      } catch (error) {
        console.error('点赞失败:', error)
        uni.showToast({
          title: '操作失败',
          icon: 'error'
        })
      } finally {
        this.liking = false
      }
    },

    async handleFollow() {
      if (this.following) return

      this.following = true
      try {
        this.hasFollowed = !this.hasFollowed
        uni.showToast({
          title: this.hasFollowed ? '关注成功' : '取消关注',
          icon: 'success'
        })
      } catch (error) {
        console.error('关注失败:', error)
        uni.showToast({
          title: '操作失败',
          icon: 'error'
        })
      } finally {
        this.following = false
      }
    },

    /** 小程序分享卡片数据 */
    buildMpSharePayload() {
      const id = this.effectiveArticleId
      const title = (this.article && this.article.title) || '文章分享'
      const imageUrl =
        (this.article && (this.article.image || this.article.coverImage)) ||
        this.defaultAvatar
      const path = `/packages2/pages/article/ArticleDetail?articleId=${id}`
      return {
        title,
        path,
        imageUrl,
        query: `articleId=${id}`,
        desc: this.getShareSummary()
      }
    },

    /** 分享摘要 */
    getShareSummary() {
      if (!this.article) return '来自信号蜂巢的精彩内容'
      const summary = this.article.summary || ''
      if (summary) {
        return summary.length > 60 ? `${summary.slice(0, 60)}...` : summary
      }
      // JSON 报告类
      if (this.article.contentType === 'json' && this.article.content) {
        const c = this.article.content
        const text = c.summary || c.overallLogic || ''
        if (text) return text.length > 60 ? `${text.slice(0, 60)}...` : text
      }
      // HTML/纯文本去标签
      if (typeof this.article.content === 'string') {
        const plain = this.article.content
          .replace(/<[^>]+>/g, '')
          .replace(/\s+/g, ' ')
          .trim()
        if (plain) return plain.length > 60 ? `${plain.slice(0, 60)}...` : plain
      }
      return '来自信号蜂巢的精彩内容'
    },

    /** 分享封面图（网络地址优先，微信分享要求可访问 URL） */
    getShareImageUrl() {
      const img =
        (this.article && (this.article.image || this.article.coverImage)) ||
        this.defaultAvatar
      return img || ''
    },

    /**
     * H5 落地页完整链接（App 微信分享 type:0 的 href 必须是 http(s)）
     * 优先级：环境变量 VITE_H5_SHARE_BASE_URL > 当前 H5 location.origin > 生产默认域名
     */
    getSharePageUrl() {
      const id = this.effectiveArticleId
      const path = `/packages2/pages/article/ArticleDetail?articleId=${id}`
      const envBase = (import.meta.env.VITE_H5_SHARE_BASE_URL || '').replace(/\/$/, '')
      if (envBase) return `${envBase}${path}`

      // #ifdef H5
      if (typeof window !== 'undefined' && window.location && window.location.origin) {
        return `${window.location.origin}${path}`
      }
      // #endif

      // App 端默认 H5 域名（与线上一致时可改 .env）
      return `https://h5.signalhive.com.cn${path}`
    },

    /** 复制分享文案/链接 */
    copyShareLink() {
      const title = (this.article && this.article.title) || '文章分享'
      const url = this.getSharePageUrl()
      const text = `${title}\n${this.getShareSummary()}\n${url}`
      uni.setClipboardData({
        data: text,
        success: () => {
          uni.showToast({ title: '链接已复制', icon: 'success' })
        },
        fail: () => {
          uni.showToast({ title: '复制失败', icon: 'none' })
        }
      })
    },

    /**
     * App 端分享到微信
     * @param {'WXSceneSession'|'WXSceneTimeline'} scene 好友会话 / 朋友圈
     */
    shareToWechatApp(scene = 'WXSceneSession') {
      const title = (this.article && this.article.title) || '文章分享'
      const summary = this.getShareSummary()
      const href = this.getSharePageUrl()
      const imageUrl = this.getShareImageUrl()

      uni.share({
        provider: 'weixin',
        scene,
        type: 0, // 图文
        href,
        title,
        summary,
        imageUrl,
        success: () => {
          uni.showToast({ title: '分享成功', icon: 'success' })
        },
        fail: (err) => {
          console.error('微信分享失败:', err)
          const msg = (err && (err.errMsg || err.message)) || ''
          // 用户取消不打扰
          if (String(msg).includes('cancel') || String(msg).includes('取消')) {
            return
          }
          // 未安装微信 / 未配置分享模块时，降级复制链接
          uni.showModal({
            title: '分享失败',
            content: '无法调起微信分享，是否复制链接手动分享？',
            confirmText: '复制链接',
            success: (res) => {
              if (res.confirm) this.copyShareLink()
            }
          })
        }
      })
    },

    /** 微信浏览器内：配置 JS-SDK 分享（右上角菜单） */
    async shareToWechatH5() {
      // #ifndef H5
      this.copyShareLink()
      // #endif
      // #ifdef H5
      try {
        await wechatOa.config()
        wechatOa.share({
          shareTitle: (this.article && this.article.title) || '文章分享',
          shareDesc: this.getShareSummary(),
          shareLink: this.getSharePageUrl(),
          shareImage: this.getShareImageUrl()
        })
        uni.showToast({
          title: '请点击右上角分享',
          icon: 'none',
          duration: 2500
        })
      } catch (e) {
        console.warn('微信 JS-SDK 分享配置失败，降级复制链接:', e)
        this.copyShareLink()
      }
      // #endif
    },

    /** 是否微信内置浏览器 */
    isWechatBrowser() {
      // #ifdef H5
      if (typeof navigator !== 'undefined') {
        return /MicroMessenger/i.test(navigator.userAgent || '')
      }
      // #endif
      return false
    },

    handleShare() {
      if (!this.article) {
        uni.showToast({ title: '文章加载中', icon: 'none' })
        return
      }

      // #ifdef APP-PLUS || APP-HARMONY
      uni.showActionSheet({
        itemList: ['分享给微信好友', '分享到朋友圈', '复制链接'],
        success: (res) => {
          if (res.tapIndex === 0) {
            this.shareToWechatApp('WXSceneSession')
          } else if (res.tapIndex === 1) {
            this.shareToWechatApp('WXSceneTimeline')
          } else if (res.tapIndex === 2) {
            this.copyShareLink()
          }
        }
      })
      return
      // #endif

      // #ifdef MP-WEIXIN
      // 小程序必须通过右上角或 button open-type=share 触发，这里引导用户
      uni.showShareMenu({
        withShareTicket: true,
        menus: ['shareAppMessage', 'shareTimeline']
      })
      uni.showToast({
        title: '请点击右上角分享',
        icon: 'none',
        duration: 2500
      })
      return
      // #endif

      // #ifdef H5
      if (this.isWechatBrowser()) {
        uni.showActionSheet({
          itemList: ['分享到微信（右上角）', '复制链接'],
          success: (res) => {
            if (res.tapIndex === 0) {
              this.shareToWechatH5()
            } else if (res.tapIndex === 1) {
              this.copyShareLink()
            }
          }
        })
        return
      }

      // 普通 H5：优先 Web Share API
      if (typeof navigator !== 'undefined' && navigator.share) {
        navigator
          .share({
            title: this.article.title || '文章分享',
            text: this.getShareSummary(),
            url: this.getSharePageUrl()
          })
          .catch((err) => {
            // 用户取消
            if (err && (err.name === 'AbortError' || String(err.message || '').includes('cancel'))) {
              return
            }
            this.copyShareLink()
          })
        return
      }

      uni.showActionSheet({
        itemList: ['复制链接'],
        success: (res) => {
          if (res.tapIndex === 0) this.copyShareLink()
        }
      })
      // #endif
    },

    handleEdit() {
      const id = this.effectiveArticleId
      if (!id) return
      uni.navigateTo({
        url: `/packages2/pages/article/ArticleEditor?id=${id}`
      })
    },

    formatTime(timestamp) {
      if (!timestamp) return ''
      const date = new Date(timestamp)
      const now = new Date()
      const diff = now - date

      if (diff < 60000) return '刚刚'
      if (diff < 3600000) return `${Math.floor(diff / 60000)}分钟前`
      if (diff < 86400000) return `${Math.floor(diff / 3600000)}小时前`
      if (diff < 2592000000) return `${Math.floor(diff / 86400000)}天前`

      return date.toLocaleDateString('zh-CN', {
        year: 'numeric',
        month: 'numeric',
        day: 'numeric'
      })
    },

    scrollToComments() {
      uni.pageScrollTo({
        selector: '#comments',
        duration: 300
      })
    },

    async loadComments() {
      this.commentsLoading = true
      try {
        this.comments = [
          //   {
          //     id: 1,
          //     authorName: '技术爱好者',
          //     authorAvatar: 'https://www.gravatar.com/avatar/1?d=identicon',
          //     content: '这篇文章写得非常详细，对我帮助很大，感谢作者的分享！',
          //     createAt: Date.now() - 86400000,
          //     likes: 8
          //   },
          //   {
          //     id: 2,
          //     authorName: '前端小白',
          //     authorAvatar: 'https://www.gravatar.com/avatar/2?d=identicon',
          //     content: '正好遇到这个问题，按照文章的方法解决了，赞！',
          //     createAt: Date.now() - 172800000,
          //     likes: 5
          //   }
        ]
      } catch (error) {
        console.error('加载评论失败:', error)
      } finally {
        this.commentsLoading = false
      }
    },

    async submitComment() {
      if (!this.newComment.trim() || this.commenting) return

      this.commenting = true
      try {
        const newComment = {
          id: Date.now(),
          authorName: '当前用户',
          authorAvatar: this.defaultAvatar,
          content: this.newComment,
          createAt: Date.now(),
          likes: 0
        }
        this.comments.unshift(newComment)
        this.newComment = ''

        uni.showToast({
          title: '评论发布成功',
          icon: 'success'
        })
      } catch (error) {
        console.error('发布评论失败:', error)
        uni.showToast({
          title: '发布失败',
          icon: 'error'
        })
      } finally {
        this.commenting = false
      }
    },

    async likeComment(comment) {
      try {
        comment.likes = (comment.likes || 0) + 1
        uni.showToast({
          title: '点赞成功',
          icon: 'success'
        })
      } catch (error) {
        console.error('点赞评论失败:', error)
      }
    },

    replyToComment(comment) {
      this.newComment = `@${comment.authorName} `
      uni.pageScrollTo({
        selector: '.comment-textarea',
        duration: 300
      })
    },

    navigateToArticle(articleId) {
      uni.navigateTo({
        url: `/packages2/pages/article/ArticleDetail?articleId=${articleId}`
      })
    },

    navigateToUser(userId) {
      uni.navigateTo({
        url: `/packages2/pages/user/UserProfile?id=${userId}`
      })
    },

    navigateToTag(tagName) {
      uni.navigateTo({
        url: `/packages2/pages/article/ArticleList?tag=${tagName}`
      })
    },
    formatTime(timestamp) {
      if (!timestamp) return ''
      const date = new Date(timestamp)
      const now = new Date()
      const diff = now.getTime() - date.getTime()

      if (diff < 60000) return '刚刚'
      if (diff < 3600000) return `${Math.floor(diff / 60000)}分钟前`
      if (diff < 86400000) return `${Math.floor(diff / 3600000)}小时前`
      if (diff < 2592000000) return `${Math.floor(diff / 86400000)}天前`
      const formattedDate = date.toLocaleDateString('zh-CN', { year: 'numeric', month: 'long', day: 'numeric' });

      return formattedDate;
    },


    onAvatarError() {
      // 头像加载失败处理
    },

    // 截断文本
    truncateText(text, maxLength) {
      if (!text) return ''
      if (text.length <= maxLength) return text
      return text.substring(0, maxLength) + '...'
    },

    // 处理解锁订阅
    handleUnlock(cid) {
      let url;
      if (cid == 6) {
        url = '/packages2/pages/plan/subscribe'
      } else {
        url = "/pages/mine/plans";
      }
      uni.navigateTo({
        url: url
      })
    },

    // ========== 录制视频功能 ==========
    /** 根据比例计算画布尺寸 */
    _getCanvasSize() {
      const ratioMap = {
        '9:16': { w: 1080, h: 1920 },
        '16:9': { w: 1920, h: 1080 },
        '1:1': { w: 1080, h: 1080 },
      };
      return ratioMap[this.recordOptions.ratio] || ratioMap['9:16'];
    },

    /** 根据速度获取每帧像素滚动量 */
    _getScrollSpeed() {
      const speedMap = { slow: 0.5, normal: 1, fast: 2 };
      return speedMap[this.recordOptions.speed] || 1;
    },

    /** 将容器内所有跨域图片转为 base64 内联 */
    async _convertImagesToBase64(container) {
      const imgs = container.querySelectorAll('img');
      const promises = Array.from(imgs).map(async (img) => {
        const src = img.src;
        if (!src || src.startsWith('data:')) return;
        if (src.startsWith(location.origin)) return;
        try {
          // 方式1：通过 fetch 获取
          const resp = await fetch(src, { mode: 'cors' });
          const blob = await resp.blob();
          const base64 = await new Promise((resolve) => {
            const reader = new FileReader();
            reader.onloadend = () => resolve(reader.result);
            reader.readAsDataURL(blob);
          });
          img.src = base64;
        } catch {
          // 方式2：通过 canvas 中转（需要图片服务器允许 crossorigin）
          try {
            const base64 = await this._imgToBase64ViaCanvas(src);
            if (base64) img.src = base64;
          } catch (e2) {
            console.warn('图片转 base64 均失败，跳过:', src);
          }
        }
      });
      await Promise.all(promises);
    },

    /** 通过 canvas 转图片为 base64 */
    _imgToBase64ViaCanvas(src) {
      return new Promise((resolve) => {
        const img = new Image();
        img.crossOrigin = 'anonymous';
        img.onload = () => {
          const cvs = document.createElement('canvas');
          cvs.width = img.naturalWidth;
          cvs.height = img.naturalHeight;
          cvs.getContext('2d').drawImage(img, 0, 0);
          try {
            resolve(cvs.toDataURL('image/png'));
          } catch {
            resolve(null);
          }
        };
        img.onerror = () => resolve(null);
        img.src = src + (src.includes('?') ? '&' : '?') + '_t=' + Date.now();
      });
    },

    /** 开始录制 */
    async startRecording() {
      this.showRecordPanel = false;
      this.isRecording = true;
      this.recordProgress = 0;

      const size = this._getCanvasSize();
      this.canvasWidth = size.w;
      this.canvasHeight = size.h;

      uni.showLoading({ title: '正在截取页面...', mask: true });

      try {
        // 1. html2canvas（仅 H5，已在顶部静态导入）

        // 2. 找到文章容器 DOM
        const articleEl = document.querySelector('.article-wrapper');
        if (!articleEl) {
          throw new Error('未找到文章内容');
        }

        // 3. 隐藏不需要录制的区域
        const hiddenEls = articleEl.querySelectorAll('.article-meta-info, .related-section, .comments-section, .article-actions, .author-card');
        hiddenEls.forEach(el => el.style.display = 'none');

        // 3.5 将跨域图片转为 base64，避免 canvas 跨域污染
        await this._convertImagesToBase64(articleEl);

        // 4. 截取整个文章为一张大图
        this._capturedCanvas = await html2canvas(articleEl, {
          useCORS: true,
          allowTaint: false,
          scale: 2,
          backgroundColor: '#ffffff',
          logging: false,
          windowWidth: articleEl.scrollWidth,
          windowHeight: articleEl.scrollHeight,
        });

        // 恢复隐藏的区域
        hiddenEls.forEach(el => el.style.display = '');

        uni.hideLoading();

        // 4. 创建原生录制画布
        const recordCanvas = document.createElement('canvas');
        recordCanvas.width = size.w;
        recordCanvas.height = size.h;
        const ctx = recordCanvas.getContext('2d');
        //录制视频时，左右留5rpx安全边距，避免重要内容被遮挡
        ctx.translate(-5, 0);

        // 5. 启动 MediaRecorder
        const stream = recordCanvas.captureStream(30);
        const mimeType = MediaRecorder.isTypeSupported('video/webm;codecs=vp9')
          ? 'video/webm;codecs=vp9'
          : 'video/webm';
        this._recordChunks = [];
        this._mediaRecorder = new MediaRecorder(stream, {
          mimeType,
          videoBitsPerSecond: 8000000,
        });
        this._mediaRecorder.ondataavailable = (e) => {
          if (e.data && e.data.size > 0) {
            this._recordChunks.push(e.data);
          }
        };
        this._mediaRecorder.onstop = () => {
          this._onRecordingStopped();
        };
        this._mediaRecorder.start(100);
        this._recordStartTime = Date.now();

        // 6. 开始滚动动画
        this._animateScroll(ctx, recordCanvas, this._capturedCanvas, size);
      } catch (err) {
        uni.hideLoading();
        console.error('录制启动失败:', err);
        uni.showToast({ title: '录制启动失败', icon: 'none' });
        this.isRecording = false;
      }
    },

    /** 滚动动画核心 */
    _animateScroll(ctx, recordCanvas, sourceCanvas, size) {
      const srcW = sourceCanvas.width;
      const srcH = sourceCanvas.height;
      // 计算源图上的视口高度（等比缩放）
      const viewportH = Math.round((size.h / size.w) * srcW);
      const maxScroll = Math.max(0, srcH - viewportH);
      const speed = this._getScrollSpeed();
      const fps = 30;
      const pauseFrames = this.recordOptions.pauseDuration * fps;

      let scrollY = 0;
      let phase = 'pause-start'; // pause-start -> scrolling -> pause-end -> ending -> done
      let pauseCount = 0;
      const bottomPauseFrames = 30 * fps; // 滚动到底部停留10秒
      const endingFrames = 5 * fps; // 结尾卡片显示5秒

      const drawFrame = () => {
        if (!this.isRecording) return;

        // 绘制当前帧
        ctx.fillStyle = '#ffffff';
        ctx.fillRect(0, 0, size.w, size.h);

        if (phase === 'ending') {
          // 绘制结尾卡片
          // 背景渐变
          const grad = ctx.createLinearGradient(0, 0, 0, size.h);
          grad.addColorStop(0, '#fff8e6');
          grad.addColorStop(1, '#ffffff');
          ctx.fillStyle = grad;
          ctx.fillRect(0, 0, size.w, size.h);

          // 主标题
          ctx.fillStyle = '#f5b21b';
          ctx.font = `bold ${Math.round(size.w * 0.07)}px Arial, sans-serif`;
          ctx.textAlign = 'center';
          ctx.textBaseline = 'middle';
          ctx.fillText('SignalHive', size.w / 2, size.h * 0.38);

          // 分割线
          ctx.strokeStyle = '#f5b21b';
          ctx.lineWidth = 2;
          ctx.beginPath();
          ctx.moveTo(size.w * 0.3, size.h * 0.46);
          ctx.lineTo(size.w * 0.7, size.h * 0.46);
          ctx.stroke();

          // 副标题
          ctx.fillStyle = '#333333';
          ctx.font = `${Math.round(size.w * 0.04)}px Arial, sans-serif`;
          ctx.fillText('更多内容请关注小程序：', size.w / 2, size.h * 0.53);

          // 小程序名称
          ctx.fillStyle = '#f5b21b';
          ctx.font = `bold ${Math.round(size.w * 0.055)}px Arial, sans-serif`;
          ctx.fillText('SignalHive', size.w / 2, size.h * 0.60);
        } else {
          ctx.drawImage(
            sourceCanvas,
            0, scrollY, srcW, viewportH,
            0, 0, size.w, size.h
          );
        }

        // 状态机
        if (phase === 'pause-start') {
          pauseCount++;
          if (pauseCount >= pauseFrames) {
            phase = 'scrolling';
          }
        } else if (phase === 'scrolling') {
          scrollY += speed;
          this.recordProgress = Math.min(99, Math.round((scrollY / maxScroll) * 100));
          if (scrollY >= maxScroll) {
            scrollY = maxScroll;
            phase = 'pause-end';
            pauseCount = 0;
          }
        } else if (phase === 'pause-end') {
          pauseCount++;
          if (pauseCount >= bottomPauseFrames) {
            phase = 'ending';
            pauseCount = 0;
          }
        } else if (phase === 'ending') {
          pauseCount++;
          if (pauseCount >= endingFrames) {
            phase = 'done';
          }
        }

        if (phase === 'done') {
          this.recordProgress = 100;
          this.stopRecording();
          return;
        }

        this._animFrameId = requestAnimationFrame(drawFrame);
      };

      this._animFrameId = requestAnimationFrame(drawFrame);
    },

    /** 停止录制 */
    stopRecording() {
      if (this._animFrameId) {
        cancelAnimationFrame(this._animFrameId);
        this._animFrameId = null;
      }
      if (this._mediaRecorder && this._mediaRecorder.state !== 'inactive') {
        this._mediaRecorder.stop();
      } else {
        this.isRecording = false;
      }
    },

    /** 录制完成回调 */
    async _onRecordingStopped() {
      this.isRecording = false;
      const rawBlob = new Blob(this._recordChunks, { type: 'video/webm' });
      this._recordChunks = [];
      this._capturedCanvas = null;

      // 修复 WebM duration 元数据
      const duration = Date.now() - (this._recordStartTime || Date.now());
      let finalBlob = rawBlob;
      try {
        // fixWebmDuration 已在顶部静态导入
        finalBlob = await fixWebmDuration(rawBlob, duration, { logger: false });
      } catch (e) {
        console.warn('WebM duration 修复失败，使用原始文件:', e);
      }

      // 生成下载
      const url = URL.createObjectURL(finalBlob);
      const a = document.createElement('a');
      a.href = url;
      a.download = `article_${this.effectiveArticleId}_${Date.now()}.webm`;
      document.body.appendChild(a);
      a.click();
      document.body.removeChild(a);
      URL.revokeObjectURL(url);

      uni.showToast({ title: '视频已保存', icon: 'success' });
    },

    // ==================== 语音播报 ====================

    // 将所有段落合并为一段完整文本
    getFullArticleText() {
      const sections = this.extractArticleText();
      return sections.map(s => s.label + '。' + s.text).join('。\n');
    },

    // 页面加载后预加载音频
    async preloadTtsAudio() {
      // 优先使用文章自带的audioUrl
      if (this.article && this.article.audioUrl) {
        this.ttsAudioUrl = this.article.audioUrl;
        return;
      }
      // 否则调用后端接口生成
      const fullText = this.getFullArticleText();
      if (!fullText.trim()) return;

      this.ttsAudioLoading = true;
      try {
        //调用接口的请求参数添加文字ID
        const data = { text: fullText, articleId: this.articleId };
        const res = await textToSpeech(data);
        const url = res?.url || res?.data?.url;
        if (url) {
          this.ttsAudioUrl = url;
        }
      } catch (err) {
        console.warn('预加载TTS音频失败:', err);
      } finally {
        this.ttsAudioLoading = false;
      }
    },

    extractArticleText() {
      const sections = [];
      if (!this.article) return sections;

      // 标题
      if (this.article.title) {
        // sections.push({ label: '标题', text: this.article.title });
        sections.push({ label: '', text: this.article.title });
      }

      if (this.article.contentType === 'json' && typeof this.article.content === 'object') {
        const c = this.article.content;
        const summary = this.article.summary || c.summary;
        if (summary) sections.push({ label: '报告摘要', text: summary });
        if (c.overallLogic) sections.push({ label: '核心逻辑', text: c.overallLogic });
        if (c.multiDimensionsAnalysis && c.multiDimensionsAnalysis.length) {
          const dims = this.hasReadPermission ? c.multiDimensionsAnalysis : c.multiDimensionsAnalysis.slice(0, 2);
          dims.forEach(d => {
            sections.push({ label: d.dimension || '分析维度', text: d.details });
          });
        }
        if (this.hasReadPermission && c.investmentSuggestions) {
          sections.push({ label: '投资建议', text: c.investmentSuggestions });
        }
        if (this.hasReadPermission && c.technicalSuggestions) {
          sections.push({ label: '技术操作', text: c.technicalSuggestions });
        }
      } else {
        // HTML / 纯文本
        let raw = this.article.content || '';
        // 去除HTML标签（兼容小程序，不使用document）
        const plainText = raw.replace(/<[^>]+>/g, '').replace(/&nbsp;/g, ' ').replace(/&amp;/g, '&').replace(/&lt;/g, '<').replace(/&gt;/g, '>').replace(/&quot;/g, '"');
        if (plainText.trim()) {
          // 按段落拆分，每段不超过200字
          const paragraphs = plainText.split(/\n+/).filter(p => p.trim());
          let chunk = '';
          let idx = 1;
          paragraphs.forEach(p => {
            if ((chunk + p).length > 200) {
              if (chunk) sections.push({ label: `正文 (${idx})`, text: chunk.trim() });
              chunk = p;
              idx++;
            } else {
              chunk += '\n' + p;
            }
          });
          //   if (chunk.trim()) sections.push({ label: `正文 (${idx})`, text: chunk.trim() });
          if (chunk.trim()) sections.push({ label: ``, text: chunk.trim() });
        }
      }

      return sections;
    },

    onSpeedPickerChange(e) {
      const speeds = [0.8, 1.0, 1.2, 1.5, 2.0];
      this.setTtsRate(speeds[e.detail.value]);
    },

    setTtsRate(rate) {
      this.ttsRate = rate;
      if (this.getAudioCtx() && this.ttsState !== 'idle') {
        this.setPlaybackRateInternal(this.getAudioCtx(), rate);
      }
    },

    // 兼容各平台设置播放速率
    setPlaybackRateInternal(audioCtx, rate) {
      try {
        audioCtx.playbackRate = rate;
      } catch (e) { /* ignore */ }
      // H5端：uni的InnerAudioContext底层可能用<audio>标签，直接操作DOM
      // #ifdef H5
      try {
        const audios = document.querySelectorAll('audio');
        audios.forEach(a => {
          // 找到当前正在播放的audio元素
          if (!a.paused || a.currentTime > 0) {
            a.playbackRate = rate;
          }
        });
      } catch (e) { /* ignore */ }
      // #endif
    },

    startTTS() {
      if (this.ttsState !== 'idle') return;
      this.playAudioUrl();
    },

    // 小程序端：播放完整音频
    async playAudioUrl() {
      if (this.ttsAudioLoading) {
        uni.showToast({ title: '音频正在生成，请稍候...', icon: 'none' });
        return;
      }

      // 如果没有缓存的音频URL，尝试即时生成
      if (!this.ttsAudioUrl) {
        const fullText = this.getFullArticleText();
        if (!fullText.trim()) {
          uni.showToast({ title: '暂无可播报的内容', icon: 'none' });
          return;
        }
        try {
          uni.showLoading({ title: '生成语音中...', mask: true });
          //调用接口的请求参数添加文字ID
          const data = { text: fullText, articleId: this.articleId };
          const res = await textToSpeech(data);
          uni.hideLoading();
          const url = res?.url || res?.data?.url;
          if (!url) {
            uni.showToast({ title: '音频生成失败', icon: 'none' });
            return;
          }
          this.ttsAudioUrl = url;
        } catch (err) {
          uni.hideLoading();
          console.warn('TTS接口调用失败:', err);
          uni.showToast({ title: '音频生成失败', icon: 'none' });
          return;
        }
      }

      // 销毁之前的音频实例
      if (this.getAudioCtx()) {
        this.getAudioCtx().stop();
        this.getAudioCtx().destroy();
      }

      this.ttsState = 'playing';
      this.ttsCurrentSection = '正在播放';

      const audioCtx = uni.createInnerAudioContext();
      audioCtx.src = this.ttsAudioUrl;
      audioCtx.autoplay = true;

      // 保存this引用供回调使用
      const vm = this;
      const rate = this.ttsRate;

      audioCtx.onCanplay(() => {
        vm.setPlaybackRateInternal(audioCtx, rate);
      });
      audioCtx.onPlay(() => {
        vm.setPlaybackRateInternal(audioCtx, rate);
      });

      audioCtx.onTimeUpdate(() => {
        if (audioCtx.duration > 0) {
          vm.ttsCurrentTime = audioCtx.currentTime;
          vm.ttsDuration = audioCtx.duration;
          vm.ttsProgress = Math.round((audioCtx.currentTime / audioCtx.duration) * 100);
        }
      });
      audioCtx.onEnded(() => {
        vm.ttsState = 'idle';
        vm.ttsProgress = 0;
        vm.ttsCurrentTime = 0;
        vm.ttsDuration = 0;
        vm.ttsCurrentSection = '';
      });
      audioCtx.onError((err) => {
        console.warn('音频播放失败:', err);
        uni.showToast({ title: '音频播放失败', icon: 'none' });
        vm.stopTTS();
      });

      this.setAudioCtx(audioCtx);
    },

    toggleTTS() {
      if (!this.getAudioCtx()) return;
      if (this.ttsState === 'playing') {
        this.getAudioCtx().pause();
        this.ttsState = 'paused';
      } else if (this.ttsState === 'paused') {
        this.getAudioCtx().play();
        this.ttsState = 'playing';
      }
    },

    stopTTS() {
      if (this.getAudioCtx()) {
        this.getAudioCtx().stop();
        this.getAudioCtx().destroy();
        this.setAudioCtx(null);
      }
      this.ttsState = 'idle';
      this.ttsProgress = 0;
      this.ttsCurrentTime = 0;
      this.ttsDuration = 0;
      this.ttsCurrentSection = '';
    },

    formatTtsTime(seconds) {
      const s = Math.floor(seconds || 0);
      const m = Math.floor(s / 60);
      const sec = s % 60;
      return `${m}:${sec < 10 ? '0' : ''}${sec}`;
    },
  }
}
</script>

<style lang="scss">
.article-detail-container {
  background-color: #f8f9fa;
  min-height: 100vh;

  // #ifdef H5
  @media screen and (min-width: 768px) {
    &.device-tablet,
    &.device-desktop {
      padding: 16px;
    }
  }
  // #endif
}

/* 加载状态 */
.loading-state {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 60vh;
  background-color: #fff;
}

.spinner {
  width: 40rpx;
  height: 40rpx;
  border: 3rpx solid #f3f3f3;
  border-top: 3rpx solid #f5b21b;
  border-radius: 50%;
  animation: spin 1s linear infinite;
}

@keyframes spin {
  0% {
    transform: rotate(0deg);
  }
  100% {
    transform: rotate(360deg);
  }
}

/* 错误状态 */
.error-state {
  text-align: center;
  padding: 120rpx 40rpx;
  background-color: #fff;
  color: #999;
}

.error-title {
  display: block;
  font-size: 32rpx;
  font-weight: 500;
  margin-bottom: 16rpx;
  color: #333;
}

.error-message {
  display: block;
  font-size: 28rpx;
  line-height: 1.5;
}

/* 文章包装器 */
.article-wrapper {
  padding: 40rpx 30rpx;
  background-color: #fff;
}

/* 文章头部 */
.article-header {
  padding: 40rpx 16rpx 32rpx;
  border-bottom: 1rpx solid #eee;
}

.article-title {
  display: block;
  font-size: 44rpx;
  font-weight: 600;
  line-height: 1.4;
  color: #222;
  margin-bottom: 50rpx;
  word-break: break-word;
}

/* 文章元信息 */
.article-meta-info {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 26rpx;
  color: #999;
}

.meta-left {
  display: flex;
  align-items: center;
}

.meta-item {
  color: #666;
}

.meta-divider {
  margin: 0 10rpx;
  color: #ddd;
}

.posts-list-payload-box {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  font-size: 26rpx;
  color: #6b6b6b;
  gap: 30rpx;
  font-family: -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, sans-serif;
}

.posts-list-payload-item {
  display: flex;
  align-items: center;
  gap: 8rpx;
}

.posts-list-payload-item .icon-eye {
  font-size: 16rpx;
}
.payload-text {
  color: #6c757d;
  font-size: 22rpx;
}

.payload-value {
  color: #6c757d;
  font-size: 22rpx;
}

.meta-right {
  .action-group {
    display: flex;
    gap: 24rpx;
  }

  .action-item {
    display: flex;
    align-items: center;
    gap: 8rpx;
    padding: 8rpx 16rpx;
    background: #f8f9fa;
    border-radius: 20rpx;

    &.active {
      background: #e7f3ff;
      color: #f5b21b;

      .action-icon {
        color: #f5b21b;
      }
    }
  }

  .action-icon {
    font-size: 24rpx;
  }

  .action-text {
    font-size: 24rpx;
  }
}

/* 头图 */
.article-hero {
  padding: 0 16rpx;
  margin-bottom: 32rpx;
}

.hero-image {
  width: 100%;
  border-radius: 12rpx;
  box-shadow: 0 4rpx 12rpx rgba(0, 0, 0, 0.1);
}

/* 文章正文 */
// .article-body {
//   padding: 0 16rpx 40rpx;
// }

.article-content {
  margin-bottom: 40rpx;
  position: relative;

  &.content-locked {
    height: 1200rpx; /* 容器高度：确保显示足够内容 */
    overflow: hidden;
  }
}

/* rich-text包装器 */
.rich-text-wrapper {
  position: relative;
  padding: 0 0.5rem 1.25rem;
}

/* 内容锁定遮罩层 - Medium风格 */
.content-lock-mask {
  position: absolute;
  left: 0;
  right: 0;
  bottom: 0;
  //   height: 450rpx; /* 固定遮罩层高度 */
  background: linear-gradient(
    to bottom,
    rgba(255, 255, 255, 0) 0%,
    rgba(255, 255, 255, 0.85) 2%,
    rgba(255, 255, 255, 0.98) 20%,
    rgba(255, 255, 255, 1) 30%
  );
  //   background: #fff7e6;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 80rpx 30rpx;
  z-index: 10;
}

.lock-mask-content {
  text-align: center;
  max-width: 600rpx;
  width: 100%;
}

.lock-header {
  margin-bottom: 48rpx;
}

.lock-title {
  display: block;
  font-size: 44rpx;
  font-weight: 700;
  color: #1a1a1a;
  line-height: 1.3;
  margin-bottom: 20rpx;
  letter-spacing: -0.5rpx;
}

.lock-subtitle {
  display: block;
  font-size: 28rpx;
  color: #6b6b6b;
  line-height: 1.6;
  font-weight: 400;
}

.lock-actions {
  display: flex;
  flex-direction: column;
  align-items: center;
}

.lock-btn-primary {
  width: 100%;
  max-width: 400rpx;
  padding: 24rpx 48rpx;
  background: #f4b21b;
  color: #fff;
  border-radius: 60rpx;
  font-size: 32rpx;
  font-weight: 600;
  margin-bottom: 40rpx;
  transition: all 0.2s ease;

  .btn-text {
    color: #fff;
  }

  &:active {
    transform: scale(0.98);
    background: #000;
  }
}

.lock-benefits {
  display: flex;
  flex-direction: column;
  gap: 16rpx;
  align-items: center;
  width: 100%;
  max-width: 400rpx;
}

.benefit-item {
  display: flex;
  align-items: center;
  gap: 12rpx;
}

.benefit-icon {
  font-size: 24rpx;
  color: #1a1a1a;
  font-weight: 600;
}

.benefit-text {
  font-size: 26rpx;
  color: #4a4a4a;
  line-height: 1.4;
}

/* PC端适配 - Medium风格遮罩层 */
@media screen and (min-width: 768px) {
  .article-content.content-locked {
    height: 600px; /* PC端容器高度 */
  }

  .content-lock-mask {
    height: 320px; /* PC端遮罩层高度 */
    padding: 60px 40px;
  }

  .lock-mask-content {
    max-width: 500px;
  }

  .lock-header {
    margin-bottom: 40px;
  }

  .lock-title {
    font-size: 32px;
    margin-bottom: 16px;
  }

  .lock-subtitle {
    font-size: 16px;
  }

  .lock-btn-primary {
    max-width: 320px;
    padding: 16px 40px;
    font-size: 18px;
    margin-bottom: 32px;

    &:hover {
      background: #000;
      transform: translateY(-2px);
      box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
    }
  }

  .lock-benefits {
    max-width: 320px;
    gap: 12px;
  }

  .benefit-icon {
    font-size: 14px;
  }

  .benefit-text {
    font-size: 14px;
  }
}
/* #ifdef MP-WEIXIN */
::v-deep .article-content .rt-img {
  max-width: 100%;
  width: 100%;
  height: auto !important;
  display: block;
  margin: 16rpx auto;
  border-radius: 8rpx;
  box-shadow: 0 2rpx 8rpx rgba(0, 0, 0, 0.1);
}
/* #endif */

.content-rich {
  font-size: 28rpx;
  line-height: 2.3;
  color: #333;
  word-break: break-word;
}
.content-rich p {
  line-height: 2.2;
}

/* 表格样式兜底（H5 部分场景可生效；主路径依赖 displayHtmlContent 内联样式） */
.rich-text-wrapper,
.content-rich {
  ::v-deep table {
    width: 100%;
    border-collapse: collapse;
    margin: 16px 0;
    font-size: 14px;
    border: 1px solid #e0e0e0;
  }

  ::v-deep th,
  ::v-deep td {
    border: 1px solid #e0e0e0;
    padding: 8px 12px;
    color: #333;
    vertical-align: top;
  }

  ::v-deep th {
    background: #fafafa;
    font-weight: 600;
    text-align: left;
  }

  ::v-deep tr {
    border: 1px solid #e0e0e0;
  }
}

.content-text {
  font-size: 32rpx;
  line-height: 1.8;
  color: #333;
  word-break: break-word;
}

/* 标签 */
.article-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 16rpx;
  margin-bottom: 40rpx;
}

.tag-item {
  padding: 12rpx 20rpx;
  background: #f0f2f5;
  border-radius: 20rpx;
}

.tag-text {
  font-size: 24rpx;
  color: #666;
}

/* 操作按钮 */
.article-actions {
  display: flex;
  justify-content: flex-end;
  align-items: center;
  padding: 24rpx 0;
  border-top: 1rpx solid #eee;
  border-bottom: 1rpx solid #eee;
}

.actions-left {
  display: flex;
  gap: 24rpx;
}

.action-btn {
  display: flex;
  align-items: center;
  gap: 8rpx;
  padding: 12rpx 20rpx;
  background: #f8f9fa;
  border-radius: 24rpx;

  &.liked {
    background: #e7f3ff;
    color: #f5b21b;
  }
}

.btn-icon {
  font-size: 28rpx;
}

.btn-text {
  font-size: 24rpx;
  color: #666;
}

.btn-count {
  font-size: 24rpx;
  color: #999;
}

/* 作者卡片 */
.author-card {
  margin: 32rpx 0;
  padding: 32rpx;
  background: #fff;
  border-top: 1rpx solid #eee;
  border-bottom: 1rpx solid #eee;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.author-info {
  display: flex;
  align-items: center;
}

.author-avatar {
  margin-right: 24rpx;
}

.avatar-img {
  width: 80rpx;
  height: 80rpx;
  border-radius: 50%;
}

.author-details {
  .name-text {
    font-size: 32rpx;
    font-weight: 500;
    color: #222;
    margin-bottom: 8rpx;
  }

  .desc-text {
    font-size: 26rpx;
    color: #999;
  }
}

.follow-btn {
  padding: 8rpx 20rpx;
  background: #f5b21b;
  border-radius: 20rpx;

  .follow-text {
    font-size: 26rpx;
    color: #fff;
  }
}

/* 评论区域 */
.comments-section {
  background: #fff;
  padding: 40rpx 32rpx;
}

.section-title {
  display: flex;
  align-items: center;
  margin-bottom: 32rpx;

  .title-text {
    font-size: 36rpx;
    font-weight: 600;
    color: #222;
  }

  .title-count {
    font-size: 28rpx;
    color: #999;
    margin-left: 12rpx;
  }
}

/* 评论输入 */
.comment-input-section {
  margin-bottom: 40rpx;
}

.input-wrapper {
  border: 1rpx solid #e4e6ea;
  border-radius: 12rpx;
  overflow: hidden;
}

.comment-textarea {
  width: 100%;
  min-height: 120rpx;
  padding: 24rpx;
  font-size: 28rpx;
  line-height: 1.5;
  color: #333;
  background: #fafbfc;
  box-sizing: border-box;
}

.input-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16rpx 24rpx;
  background: #fff;
  border-top: 1rpx solid #eee;
}

.char-count {
  font-size: 24rpx;
  color: #999;
}

.submit-btn {
  padding: 12rpx 24rpx;
  background: #f5b21b;
  border-radius: 20rpx;

  &.disabled {
    background: #ccc;
  }

  .submit-text {
    font-size: 26rpx;
    color: #fff;
  }
}

/* 评论列表 */
.comments-list {
  .comment-item {
    display: flex;
    padding: 24rpx 0;
    border-bottom: 1rpx solid #f0f0f0;

    &:last-child {
      border-bottom: none;
    }
  }

  .comment-avatar {
    margin-right: 24rpx;
    flex-shrink: 0;
  }

  .comment-main {
    flex: 1;
    min-width: 0;
  }

  .comment-header {
    display: flex;
    align-items: center;
    margin-bottom: 12rpx;

    .comment-author {
      font-size: 28rpx;
      font-weight: 500;
      color: #333;
      margin-right: 16rpx;
    }

    .comment-time {
      font-size: 24rpx;
      color: #999;
    }
  }

  .comment-body {
    margin-bottom: 16rpx;

    .comment-text {
      font-size: 28rpx;
      line-height: 1.6;
      color: #333;
      word-break: break-word;
    }
  }

  .comment-footer {
    .comment-actions {
      display: flex;
      gap: 32rpx;
    }

    .comment-action {
      display: flex;
      align-items: center;
      gap: 8rpx;
      font-size: 24rpx;
      color: #999;
    }
  }
}

.comments-empty {
  text-align: center;
  padding: 80rpx 0;

  .empty-text {
    font-size: 28rpx;
    color: #999;
  }
}

/* 相关推荐 */
.related-section {
  background: #fff;
  margin-top: 16rpx;
  padding: 40rpx 32rpx;
}

.related-list {
  .related-item {
    display: flex;
    padding: 24rpx 0;
    border-bottom: 1rpx solid #f0f0f0;

    &:last-child {
      border-bottom: none;
    }
  }

  .related-content {
    flex: 1;
    margin-right: 24rpx;

    .related-title {
      font-size: 28rpx;
      font-weight: 500;
      line-height: 1.4;
      color: #333;
      margin-bottom: 12rpx;
      display: -webkit-box;
      -webkit-line-clamp: 2;
      -webkit-box-orient: vertical;
      overflow: hidden;
    }

    .related-meta {
      display: flex;
      align-items: center;
      font-size: 24rpx;
      color: #999;

      .meta-divider {
        margin: 0 12rpx;
      }
    }
  }

  .related-image {
    width: 120rpx;
    height: 80rpx;
    border-radius: 8rpx;
    overflow: hidden;

    .thumb-img {
      width: 100%;
      height: 100%;
    }
  }
}

/* 响应式适配 */
@media (max-width: 768px) {
  .article-title {
    font-size: 44rpx;
  }

  .content-rich,
  .content-text {
    font-size: 28rpx;
  }
  .content-rich p {
    line-height: 2.3;
  }

  .author-card {
    padding: 24rpx;
  }

  .comments-section {
    padding: 32rpx 24rpx;
  }

  .related-section {
    padding: 32rpx 24rpx;
  }

  .article-meta-info {
    font-size: 24rpx;
  }
  .posts-list-payload-box {
    font-size: 24rpx;
    gap: 20rpx;
  }
}

@media (min-width: 480px) {
}

/* AI报告内容样式 - 与报告详情页保持一致 */
.ai-report-content {
  font-family: "SF Pro", "PingFang SC", "Helvetica Neue", Arial, sans-serif;
  color: #222;
  background: #fff;
  border-radius: 16rpx;
  padding: 40rpx 32rpx;
  box-shadow: 0 4rpx 32rpx 0 rgba(0, 0, 0, 0.04);
  margin: 0 0 40rpx 0;
}

/* 报告摘要 */
.report-summary {
  padding: 30rpx;
  background: #fff7e6;
  border-radius: 16rpx;
  border-left: 4rpx solid #f5b21b;
  margin-bottom: 40rpx;

  .summary-title {
    display: flex;
    align-items: center;
    gap: 12rpx;
    font-size: 28rpx;
    font-weight: 700;
    color: #0f1419;
    margin-bottom: 16rpx;

    .iconfont {
      font-size: 32rpx;
      color: #f5b21b;
    }
  }

  .summary-text {
    font-size: 26rpx;
    color: #536471;
    line-height: 1.8;
    display: block;
  }
}
.ai-header {
  display: flex;
  justify-content: space-between;
  align-items: baseline;
  margin-bottom: 48rpx;
  flex-wrap: wrap;
  gap: 16rpx;
  .ai-commodity {
    font-size: 44rpx;
    font-weight: 700;
    letter-spacing: 2rpx;
    flex: 1;
  }
  .ai-date {
    font-size: 26rpx;
    color: #888;
    font-weight: 400;
  }
}
.ai-section {
  margin-bottom: 48rpx;
  &-title {
    font-size: 32rpx;
    font-weight: 600;
    color: #222;
    margin-bottom: 20rpx;
    letter-spacing: 1rpx;
  }
  &-content {
    font-size: 28rpx;
    color: #444;
    line-height: 1.8;
    background: #f7f7fa;
    border-radius: 12rpx;
    padding: 32rpx 28rpx;
    word-break: break-all;
  }
  &-suggestion {
    font-size: 28rpx;
    color: #444;
    line-height: 1.8;
    background: #fffefb;
    border-radius: 12rpx;
    padding: 32rpx 28rpx;
    word-break: break-all;
  }
  &-technical-suggestion {
    font-size: 28rpx;
    color: #444;
    line-height: 1.8;
    background: #fffefb;
    border-radius: 12rpx;
    padding: 32rpx 28rpx;
    word-break: break-all;
  }
}
.ai-suggestion {
  background: linear-gradient(90deg, #f5b21b0d 0%, #fff 100%);
  border-radius: 12rpx;
  .ai-section-title {
    color: #b88a00;
  }
}
.ai-dimensions {
  display: flex;
  flex-wrap: wrap;
  gap: 24rpx;
}
.ai-dimension {
  background: #f7f7fa;
  border-radius: 12rpx;
  padding: 28rpx 24rpx;
  min-width: 440rpx;
  flex: 1 1 calc(50% - 12rpx);
  box-sizing: border-box;
  .ai-dimension-title {
    display: flex;
    align-items: center;
    gap: 10rpx;
    font-weight: 600;
    color: #555;
    margin-bottom: 16rpx;
    font-size: 28rpx;
  }
  .ai-dimension-detail {
    color: #444;
    font-size: 28rpx;
    line-height: 1.8;
  }
}

/* 维度说明问号按钮 */
.dimension-explain-btn {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 26rpx;
  height: 26rpx;
  border-radius: 50%;
  background: #d0d5dd;
  color: #fff;
  font-size: 20rpx;
  font-weight: 700;
  line-height: 1;
  flex-shrink: 0;
  cursor: pointer;
  &:active {
    background: #aab0bc;
  }
}

/* 维度说明弹出层 */
.dimension-popup-mask {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.45);
  z-index: 9999;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 48rpx;
  box-sizing: border-box;
}

.dimension-popup {
  background: #fff;
  border-radius: 20rpx;
  width: 100%;
  max-width: 600rpx;
  padding: 40rpx 36rpx 48rpx;
  box-shadow: 0 16rpx 64rpx rgba(0, 0, 0, 0.18);

  .dimension-popup-header {
    display: flex;
    align-items: center;
    justify-content: space-between;
    margin-bottom: 28rpx;
  }

  .dimension-popup-title {
    font-size: 28rpx;
    font-weight: 700;
    color: #222;
  }

  .dimension-popup-close {
    font-size: 36rpx;
    color: #aaa;
    line-height: 1;
    padding: 4rpx 8rpx;
    cursor: pointer;
    &:active {
      color: #555;
    }
  }

  .dimension-popup-content {
    display: block;
    font-size: 26rpx;
    line-height: 2;
    margin: 0 0 16rpx;

    p {
      font-size: 26rpx;
      color: #444;
      line-height: 1.8;
      margin: 0 0 16rpx;
    }
    strong {
      font-weight: 700;
      color: #222;
    }
    em {
      font-style: italic;
      color: #555;
    }
    h1,
    h2,
    h3 {
      font-weight: 700;
      color: #222;
      margin: 24rpx 0 12rpx;
    }
    h1 {
      font-size: 34rpx;
    }
    h2 {
      font-size: 30rpx;
    }
    h3 {
      font-size: 28rpx;
    }
    ul {
      padding-left: 32rpx;
      margin: 12rpx 0;
    }
    li {
      font-size: 28rpx;
      color: #444;
      line-height: 1.8;
      list-style: disc;
      margin-bottom: 8rpx;
    }
  }
}

/* AI免责声明 */
.ai-disclaimer {
  display: flex;
  align-items: flex-start;
  gap: 12rpx;
  padding: 24rpx;
  background: #fff7e6;
  border-left: 4rpx solid #f5b21b;
  border-radius: 8rpx;
  margin-top: 40rpx;

  .iconfont {
    font-size: 32rpx;
    color: #f5b21b;
    flex-shrink: 0;
    margin-top: 2rpx;
  }

  .disclaimer-text {
    flex: 1;
    font-size: 24rpx;
    color: #8b6914;
    line-height: 1.7;
  }
}

/* PC端适配 */
@media screen and (min-width: 768px) {
  .ai-report-content {
    padding: 20px 40px;
    max-width: 1200px;
    margin: 0 auto 40px auto;
  }

  .report-summary {
    padding: 24px;
    margin-bottom: 32px;

    .summary-title {
      font-size: 18px;
      margin-bottom: 12px;

      .iconfont {
        font-size: 22px;
      }
    }

    .summary-text {
      font-size: 15px;
    }
  }

  .ai-header {
    margin-bottom: 40px;
    .ai-commodity {
      font-size: 36px;
    }
    .ai-date {
      font-size: 16px;
    }
  }

  .ai-section {
    margin-bottom: 40px;
    &-title {
      font-size: 20px;
      margin-bottom: 16px;
    }
    &-content {
      font-size: 16px;
      padding: 24px 20px;
    }
    &-suggestion {
      font-size: 16px;
      padding: 24px 20px;
    }
  }

  .ai-suggestion {
    padding: 24px 20px;
    margin-bottom: 40px;
  }

  .ai-dimensions {
    gap: 20px;
  }

  .ai-dimension {
    padding: 20px 18px;
    min-width: 300px;
    flex: 1 1 calc(50% - 10px);
    .ai-dimension-title {
      font-size: 16px;
      margin-bottom: 12px;
    }
    .ai-dimension-detail {
      font-size: 16px;
    }
  }

  .dimension-explain-btn {
    width: 16px;
    height: 16px;
    font-size: 11px;
  }

  .dimension-popup {
    max-width: 480px;
    padding: 28px 24px 32px;

    .dimension-popup-title {
      font-size: 18px;
    }
    .dimension-popup-close {
      font-size: 20px;
    }
    .dimension-popup-content {
      p {
        font-size: 16px;
      }
      li {
        font-size: 15px;
      }
    }
  }

  .ai-disclaimer {
    padding: 18px;
    .iconfont {
      font-size: 24px;
    }
    .disclaimer-text {
      font-size: 14px;
    }
  }
}

/* ========== 录制视频功能样式 ========== */
.record-canvas-hidden {
  position: fixed;
  left: -9999px;
  top: -9999px;
  pointer-events: none;
  opacity: 0;
}

.record-fab {
  position: fixed;
  right: 32rpx;
  bottom: 200rpx;
  width: 100rpx;
  height: 100rpx;
  border-radius: 50%;
  background: linear-gradient(135deg, #f5b21b, #f09819);
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  box-shadow: 0 6rpx 20rpx rgba(245, 178, 27, 0.4);
  z-index: 999;
  cursor: pointer;
  transition: transform 0.2s;

  &:active {
    transform: scale(0.92);
  }

  .fab-text {
    font-size: 26rpx;
    color: #fff;
    margin-top: 2rpx;
    font-weight: 500;
  }
}

/* 录制设置面板 */
.record-panel-mask {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.5);
  z-index: 1000;
  display: flex;
  align-items: flex-end;
  justify-content: center;
}

.record-panel {
  width: 100%;
  max-width: 750rpx;
  background: #fff;
  border-radius: 32rpx 32rpx 0 0;
  padding: 40rpx;
  box-sizing: border-box;

  .panel-header {
    display: flex;
    align-items: center;
    justify-content: space-between;
    margin-bottom: 40rpx;

    .panel-title {
      font-size: 34rpx;
      font-weight: 700;
      color: #131722;
    }

    .panel-close {
      font-size: 32rpx;
      color: #999;
      padding: 10rpx;
      cursor: pointer;
    }
  }

  .panel-body {
    .panel-section {
      margin-bottom: 36rpx;

      .section-label {
        font-size: 28rpx;
        color: #444;
        font-weight: 600;
        margin-bottom: 20rpx;
        display: block;
      }

      .section-row {
        display: flex;
        align-items: center;
        justify-content: space-between;
        margin-bottom: 20rpx;

        .section-value {
          font-size: 26rpx;
          color: #f5b21b;
          font-weight: 600;
        }
      }
    }
  }

  .ratio-options {
    display: flex;
    gap: 20rpx;

    .ratio-item {
      flex: 1;
      display: flex;
      flex-direction: column;
      align-items: center;
      padding: 24rpx 16rpx;
      border-radius: 16rpx;
      border: 2rpx solid #e8e8e8;
      background: #fafafa;
      cursor: pointer;
      transition: all 0.2s;

      &.active {
        border-color: #f5b21b;
        background: #fff8e6;
      }

      .ratio-text {
        font-size: 30rpx;
        font-weight: 700;
        color: #333;
      }

      .ratio-desc {
        font-size: 22rpx;
        color: #999;
        margin-top: 6rpx;
      }
    }
  }

  .speed-options {
    display: flex;
    gap: 20rpx;

    .speed-item {
      flex: 1;
      text-align: center;
      padding: 20rpx;
      border-radius: 12rpx;
      border: 2rpx solid #e8e8e8;
      background: #fafafa;
      font-size: 26rpx;
      color: #555;
      cursor: pointer;
      transition: all 0.2s;

      &.active {
        border-color: #f5b21b;
        background: #fff8e6;
        color: #f5b21b;
        font-weight: 600;
      }
    }
  }

  .panel-footer {
    margin-top: 20rpx;
    display: flex;
    flex-direction: column;
    align-items: center;

    .start-record-btn {
      width: 100%;
      display: flex;
      align-items: center;
      justify-content: center;
      gap: 12rpx;
      padding: 28rpx;
      border-radius: 16rpx;
      background: linear-gradient(135deg, #f5b21b, #f09819);
      cursor: pointer;
      transition: opacity 0.2s;

      &:active {
        opacity: 0.85;
      }

      .btn-icon {
        font-size: 32rpx;
        color: #fff;
      }

      .btn-text {
        font-size: 30rpx;
        font-weight: 600;
        color: #fff;
      }
    }

    .panel-tip {
      font-size: 22rpx;
      color: #bbb;
      margin-top: 16rpx;
    }
  }
}

/* 录制进度遮罩 */
.record-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  z-index: 1001;
  background: rgba(0, 0, 0, 0.8);
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 30rpx 40rpx;
  padding-top: calc(env(safe-area-inset-top) + 30rpx);

  .record-status {
    display: flex;
    align-items: center;
    gap: 12rpx;
    margin-bottom: 20rpx;

    .record-dot {
      width: 16rpx;
      height: 16rpx;
      border-radius: 50%;
      background: #f23645;
      animation: blink 1s infinite;
    }

    .record-label {
      font-size: 28rpx;
      color: #fff;
      font-weight: 600;
    }
  }

  .record-progress-bar {
    width: 100%;
    height: 8rpx;
    border-radius: 4rpx;
    background: rgba(255, 255, 255, 0.2);
    overflow: hidden;

    .progress-fill {
      height: 100%;
      background: linear-gradient(90deg, #f5b21b, #f09819);
      border-radius: 4rpx;
      transition: width 0.3s ease;
    }
  }

  .record-progress-text {
    font-size: 24rpx;
    color: rgba(255, 255, 255, 0.7);
    margin-top: 10rpx;
  }

  .record-stop-btn {
    margin-top: 16rpx;
    padding: 14rpx 40rpx;
    border-radius: 30rpx;
    background: rgba(255, 255, 255, 0.15);
    border: 1rpx solid rgba(255, 255, 255, 0.3);
    cursor: pointer;

    text {
      font-size: 24rpx;
      color: #fff;
    }

    &:active {
      background: rgba(255, 255, 255, 0.25);
    }
  }
}

/* ========== 音频播放器样式 ========== */
.tts-inline-player {
  margin: 16rpx 0;
  background: #f5f6f8;
  border-radius: 12rpx;
  padding: 16rpx 20rpx;
  border: 1rpx solid #ecedf0;
}
.tts-inline-bar {
  display: flex;
  align-items: center;
  gap: 16rpx;
}
.tts-play-btn {
  width: 64rpx;
  height: 64rpx;
  border-radius: 50%;
  background: #e8e9ed;
  color: #555;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 28rpx;
  flex-shrink: 0;
  cursor: pointer;
  &:active {
    background: #d8d9dd;
    transform: scale(0.92);
  }
}
.tts-play-icon {
  font-size: 28rpx;
}
.tts-progress-area {
  flex: 1;
  min-width: 0;
}
.tts-progress-track {
  height: 6rpx;
  background: #dcdee3;
  border-radius: 3rpx;
  overflow: hidden;
}
.tts-progress-fill {
  height: 100%;
  background: #999;
  border-radius: 3rpx;
  transition: width 0.3s ease;
}
.tts-time-text {
  font-size: 22rpx;
  color: #999;
  margin-top: 6rpx;
  display: block;
}
.tts-stop-btn {
  width: 52rpx;
  height: 52rpx;
  border-radius: 50%;
  background: #e8e9ed;
  color: #666;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24rpx;
  flex-shrink: 0;
  cursor: pointer;
  &:active {
    background: #d8d9dd;
    transform: scale(0.92);
  }
}
.tts-speed-select {
  min-width: 72rpx;
  height: 48rpx;
  border-radius: 24rpx;
  background: #e8e9ed;
  color: #555;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 22rpx;
  font-weight: 500;
  padding: 0 16rpx;
}

@keyframes blink {
  0%,
  100% {
    opacity: 1;
  }
  50% {
    opacity: 0.3;
  }
}
</style>