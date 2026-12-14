<template>
  <pc-layout>
    <view class="article-list-container" :class="containerClass">
      <!-- 文章类型筛选 - 简洁风格 -->
      <view class="card-top">
        <scroll-view class="card-art" scroll-x="true" show-scrollbar="false">
          <view
            v-for="(type, index) in articleTypes"
            :key="`type-${index}-${type.name || type.id}`"
            :class="
              String(selectedType) === String(type.id)
                ? 'card-body-btn-select'
                : 'card-body-btn'
            "
            @tap="selectType(type.id)"
          >
            <text class="type-link">
              {{ type.name }}
              <!-- <text v-if="type.id" class="type-count">({{ type.id }})</text> -->
            </text>
          </view>
        </scroll-view>
      </view>

      <!-- 文章列表 -->
      <view class="article-list">
        <view v-if="loading" class="text-center">
          <view class="spinner-border">
            <view class="loading-spinner"></view>
            <text class="sr-only">加载中...</text>
          </view>
        </view>

        <view v-else-if="articleList.length === 0" class="empty-state">
          <text>暂无文章</text>
        </view>

        <view v-else class="list-group">
          <view
            v-for="article in articleList"
            :key="article.id"
            class="list-group-item"
            @tap="handleTitleClick(article, $event)"
          >
            <!-- 作者 写作时间 -->
            <view class="article_author">
              <view
                class="author-info"
                @tap.stop="navigateToUser(article.authorId)"
              >
                <image
                  :src="article.authorAvatar || defaultAvatar"
                  class="author-avatar"
                  :alt="article.author"
                  mode="aspectFill"
                />
                <text class="posts-list-payload-box-author">{{
                  article.author
                }}</text>
              </view>
              <view class="time-info">
                <text class="ld">· </text>
                <text class="time-text">{{
                  formatTime(article.createTime)
                }}</text>
              </view>
            </view>

            <!-- 文章 -->
            <view class="article-content-start">
              <view
                class="article-main-content"
                :style="
                  article.image
                    ? 'width: 80%; padding-right: 30rpx;'
                    : 'width: 100%;'
                "
              >
                <!-- <view class="article-header-tags">
                <text
                  v-if="article.official == 1"
                  class="posts-admin-tag posts-admin-tag-official"
                  >官</text
                >
                <text
                  v-if="article.top == 1"
                  class="posts-admin-tag posts-admin-tag-top"
                  >顶</text
                >
                <text
                  v-if="article.marrow == 1"
                  class="posts-admin-tag posts-admin-tag-marrow"
                  >精</text
                >
              </view> -->
                <view class="article-title-wrapper">
                  <text class="posts-list-title">
                    <text
                      v-if="article.official == 1"
                      class="iconfont icon-guanfangfabu posts-admin-tag posts-admin-tag-official"
                    ></text>
                    <text
                      v-if="article.top == 1"
                      class="iconfont icon-remen posts-admin-tag posts-admin-tag-top"
                    ></text>
                    <text
                      v-if="article.marrow == 1"
                      class="iconfont icon-jinghua posts-admin-tag posts-admin-tag-marrow"
                    ></text>
                    {{ article.title }}</text
                  >
                </view>

                <view class="article-desc-wrapper">
                  <text class="posts-list-desc">
                    {{ article.summary || article.intro }}
                  </text>
                </view>
              </view>
              <view v-if="article.image" class="article_first_img">
                <image
                  :src="article.image"
                  class="article-thumb"
                  :alt="article.title"
                  mode="aspectFill"
                />
              </view>
            </view>

            <!-- 底部信息 -->
            <view class="posts-list-payload-box">
              <view class="posts-list-payload-item">
                <text class="payload-text">阅读时间：</text>
                <text class="payload-value"
                  >{{ article.duration || 0 }}分钟</text
                >
              </view>
              <view class="posts-list-payload-item">
                <text class="iconfont icon-yuedu1 icon-eye"></text>
                <text class="payload-value">{{ article.visit || 0 }}</text>
              </view>
              <view class="posts-list-payload-item">
                <text class="iconfont icon-dianzan"></text>
                <text class="payload-value">{{ article.approvals || 0 }}</text>
              </view>
              <view class="posts-list-payload-item">
                <text class="iconfont icon-jianyi"></text>
                <text class="payload-value">{{ article.comments || 0 }}</text>
              </view>
              <view
                class="posts-list-payload-item tags-item"
                v-if="article.tagList && article.tagList.length"
              >
                <text class="icon-tag">🏷</text>
                <view class="tag-list">
                  <text
                    v-for="tag in article.tagList"
                    :key="tag.id"
                    class="tag-link"
                    @tap.stop="navigateToTag(tag.name)"
                    >{{ tag.name }}</text
                  >
                </view>
              </view>
            </view>
          </view>
        </view>
      </view>

      <!-- 无限滚动加载指示器 -->
      <view class="infinite-scroll-indicator">
        <!-- 加载更多状态 -->
        <view v-if="loadingMore" class="loading-more">
          <view class="loading-spinner"></view>
          <text class="loading-text">加载更多文章...</text>
        </view>

        <!-- 没有更多数据状态 -->
        <view
          v-else-if="noMoreData && articleList.length > 0"
          class="no-more-data"
        >
          <text class="no-more-text">已显示全部文章</text>
        </view>

        <!-- 滚动提示 -->
        <view v-else-if="articleList.length > 0" class="scroll-hint">
          <text class="scroll-text">向下滚动查看更多</text>
        </view>
      </view>
      <view class="tabbar-placeholder"></view>
      <tabbar />
    </view>
  </pc-layout>
</template>

<script>
import { getArticleCate, getArticleList } from "@/api/news";
// import { formatChineseTime } from "@/utils/format";
import PCLayout from '@/components/pc-layout/pc-layout.vue';
import { useLayout } from '@/composables/useLayout';
import { useAppStore } from "@/stores/app";
import { storeToRefs } from "pinia";

export default {
  name: 'ArticleList',
  setup() {
    // 获取全局配置
    const appStore = useAppStore();
    const { isAuditMode } = storeToRefs(appStore);
    const { containerClass } = useLayout();
    return { isAuditMode, containerClass };
  },
  props: {
    initialType: {
      type: String,
      default: ''
    },
    pageSize: {
      type: Number,
      default: 10
    },
    apiBaseUrl: {
      type: String,
      default: '/api/articles'
    }
  },
  data() {
    return {
      articleList: [],
      articleTypes: [],
      selectedType: this.initialType,
      loading: false,
      loadingMore: false,
      noMoreData: false,
      currentPage: 1,
      defaultAvatar: 'https://yshan.oss-cn-shanghai.aliyuncs.com/static/logo.png'
    }
  },
  onLoad(options) {
    if (options && options.cid !== undefined) {
      this.selectedType = String(options.cid)
    }
    if (options.tag) {
      this.selectedType = options.tag
    }
    this.loadArticleTypes()
    this.loadArticleList()
  },
  onShow(options) {
    // #ifdef MP-WEIXIN
    // 仅在微信小程序中隐藏 home 键
    uni.hideHomeButton();
    // #endif


  },
  onReachBottom() {
    // 触底加载更多
    this.loadArticleList(true)
  },
  onPullDownRefresh() {
    // 下拉刷新
    this.refresh()
    setTimeout(() => {
      uni.stopPullDownRefresh()
    }, 1000)
  },
  methods: {
    async loadArticleTypes() {
      try {
        console.log("加载文章类型，非会员模式:", this.isAuditMode);
        //如果是非会员模式，查看固定的类别
        if (this.isAuditMode) {
          this.articleTypes = [{ "name": "热点资讯", "id": 1 }, { "name": "学习资料", "id": 5 }]
        } else {
          const { data } = await getArticleCate();
          this.articleTypes = [{ name: "全部", id: "" }].concat(data);
        }

        // 模拟文章类型数据

        // this.articleTypes = [
        //   { name: '全部文章', count: 156 },
        //   { name: '技术分享', count: 89 },
        //   { name: '市场分析', count: 45 },
        //   { name: '交易策略', count: 32 },
        //   { name: '新手指南', count: 28 },
        //   { name: '行业动态', count: 67 }
        // ]
      } catch (error) {
        console.error('加载文章类型失败:', error)
      }
    },

    async loadArticleList(isLoadMore = false) {
      if (isLoadMore) {
        if (this.loadingMore || this.noMoreData) return
        this.loadingMore = true
      } else {
        this.loading = true
        this.currentPage = 1
        this.noMoreData = false
      }

      try {
        let cid = this.selectedType === "0" ? "" : this.selectedType;
        if (this.isAuditMode && cid != "1") {
          cid = 5;
        }
        const queryParams = {
          cid: cid,
          current: this.currentPage,
          size: this.pageSize,
          delFlag: "0",
        };
        // console.log("请求参数:", queryParams);
        const response = await getArticleList(queryParams);
        // 模拟文章数据
        // const mockArticles = this.generateMockArticles(this.currentPage, this.pageSize)
        // console.log("API返回数据:", response.data);

        // 处理返回的数据
        let records = [];
        if (response.code == 0 && response.data) {
          records = response.data.records;
        } else if (Array.isArray(response.data)) {
          records = response.data;
        } else {
          console.warn("API返回数据格式异常:", response.data);
          records = [];
        }

        console.log("处理后的记录数量:", records.length);

        if (isLoadMore) {
          this.articleList = [...this.articleList, ...records]
        } else {
          this.articleList = records
        }

        if (records.length < this.pageSize || this.currentPage >= 5) {
          this.noMoreData = true
        } else {
          this.currentPage++
        }

      } catch (error) {
        console.error('加载文章列表失败:', error)
        uni.showToast({
          title: '加载失败',
          icon: 'error'
        })
      } finally {
        this.loading = false
        this.loadingMore = false
      }
    },

    generateMockArticles(page, size) {
      const articles = []
      const categories = ['ARTICLE', 'FAQ']
      const authors = ['技术专家', '分析师', '资深交易员', '产品经理', '市场研究员']
      const titles = [
        '深入理解JavaScript异步编程：Promise、async/await完全指南',
        'Vue.js 3.0 Composition API实战教程与最佳实践',
        '现代前端性能优化技巧：从100ms到10ms的优化之路',
        'Node.js微服务架构设计与实现详解',
        'React Hook深度解析：从基础到高级用法',
        'TypeScript项目实战：类型安全的大型应用开发',
        'webpack5.0新特性详解与配置优化指南',
        '移动端适配解决方案：从rem到vw的演进',
        'GraphQL实战：构建高效的API查询系统',
        '前端监控体系搭建：性能监控与错误追踪'
      ]

      for (let i = 0; i < size; i++) {
        const index = (page - 1) * size + i
        if (index >= 50) break // 模拟总共50篇文章

        const category = categories[Math.floor(Math.random() * categories.length)]
        const isArticle = category === 'ARTICLE'

        articles.push({
          id: index + 1,
          title: titles[index % titles.length] + ` ${index + 1}`,
          category,
          authorName: authors[Math.floor(Math.random() * authors.length)],
          authorId: index % 5 + 1,
          authorHeadImg: `https://www.gravatar.com/avatar/${index}?d=identicon`,
          createdAt: this.formatTime(Date.now() - Math.random() * 30 * 24 * 60 * 60 * 1000),
          headImg: isArticle && Math.random() > 0.3 ? `https://picsum.photos/400/240?random=${index}` : null,
          desc: isArticle ? `这是第${index + 1}篇文章的摘要内容，介绍了相关技术的核心概念和实际应用场景...` : null,
          views: Math.floor(Math.random() * 5000) + 100,
          approvals: Math.floor(Math.random() * 500) + 10,
          comments: Math.floor(Math.random() * 100) + 5,
          duration: Math.floor(Math.random() * 15) + 3,
          official: Math.random() > 0.8,
          top: Math.random() > 0.9,
          marrow: Math.random() > 0.85,
          isSolution: category === 'FAQ' && Math.random() > 0.6,
          solution: category === 'FAQ' ? '这是问题的最佳答案解释...' : null,
          tagList: [
            { id: 1, name: 'JavaScript' },
            { id: 2, name: 'Vue.js' }
          ].slice(0, Math.floor(Math.random() * 3))
        })
      }

      return articles
    },

    selectType(typeId) {
      this.selectedType = typeId
      this.loadArticleList(false)
      this.$emit('typeChanged', typeId)
    },

    handleTitleClick(article, event) {
      // 导航到文章详情页
      uni.navigateTo({
        url: `/packages2/pages/article/ArticleDetail?articleId=${article.id}`
      })
      this.$emit('articleClick', article, event)
    },

    navigateToUser(userId) {
      if (!userId) return
      uni.navigateTo({
        url: `/packages2/pages/user/UserProfile?id=${userId}`
      })
    },

    navigateToTag(tagName) {
      if (!tagName) return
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

    refresh() {
      this.loadArticleList(false)
    },

    resetToFirstPage() {
      this.loadArticleList(false)
    },

    loadMore() {
      this.loadArticleList(true)
    }
  }
}
</script>

<style lang="scss">
page {
  background-color: #ffffff;
  min-height: 100vh;
}

/* 简洁的容器设计 - 类似原始页面风格 */
.article-list-container {
  max-width: 1600rpx;
  margin: 0 auto;
  padding: 64rpx 48rpx 0;
  background-color: #ffffff;
  font-family: charter, Georgia, Cambria, "Times New Roman", Times, serif;
  min-height: 100vh;
  display: flex;
  flex-direction: column;

  // #ifdef H5
  @media screen and (min-width: 768px) {
    &.device-tablet,
    &.device-desktop {
      padding: 16px;
    }
  }
  // #endif
}

.tabbar-placeholder {
  height: 100rpx; /* 增加高度，确保完全显示 */
  background-color: #ffffff;
  flex-shrink: 0; /* 防止被压缩 */
}

/* #ifdef MP-WEIXIN */
.tabbar-placeholder {
  height: calc(100rpx + env(safe-area-inset-bottom));
  background-color: #ffffff;
}
/* #endif */

/* 类型筛选容器 - 完全按原始样式设计 */
.card-top {
  height: 70rpx;
  border-bottom: 1rpx solid rgb(227, 225, 225);
  margin-bottom: 30rpx;
}

.card-art {
  white-space: nowrap;
  line-height: 2.5;
  flex-direction: row;
  margin-bottom: 0;
  margin-right: 20rpx;
  color: rgba(117, 117, 117, 1);
  display: flex;
  align-items: center;
}

.card-body-btn {
  display: inline-block;
  padding-left: 30rpx;
  padding-right: 30rpx;
  font-size: 28rpx;
  padding-bottom: 1rpx;
  color: inherit;
  flex-shrink: 0;
}

.card-body-btn-select {
  display: inline-block;
  padding-left: 30rpx;
  padding-right: 30rpx;
  font-size: 28rpx;
  color: inherit;
  border-bottom: 1rpx solid #999;
  flex-shrink: 0;
}

.type-link {
  color: rgba(117, 117, 117, 1);
}

.card-body-btn-select .type-link {
  color: rgba(85, 85, 85, 1);
  font-weight: 500;
}

.type-count {
  font-size: 24rpx;
  color: rgba(150, 150, 150, 1);
  margin-left: 6rpx;
}

/* 文章列表样式 */
.article-list {
  flex: 1;
  margin: 0;
}

.list-group2 {
  margin: 0;
}

.list-group-item {
  border-bottom: 2rpx solid #f9f9f9;
  padding: 48rpx 0;
  background: transparent;
  transition: background-color 0.15s ease;
}

.list-group-item:last-child {
  border-bottom: none;
}

/* 作者信息样式 - Medium风格 */
.article_author {
  margin-bottom: 20rpx;
  font-size: 26rpx;
  color: #6b6b6b;
  display: flex;
  align-items: center;
  font-family: -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, sans-serif;
}

.author-info {
  display: flex;
  align-items: center;
  font-weight: 400;
}

.author-avatar {
  width: 48rpx;
  height: 48rpx;
  border-radius: 50%;
  margin-right: 16rpx;
}

.posts-list-payload-box-author {
  //   font-weight: 500;
  color: #6c757d;
  font-size: 0.6875rem;
}

.time-info {
  display: flex;
  align-items: center;
}

.ld {
  color: #6b6b6b;
  font-weight: 300;
  font-size: 28rpx;
  margin: 0 10rpx;
}

.time-text {
  color: #6b6b6b;
}

/* 文章内容容器 */
.article-content-start {
  display: flex;
  margin-bottom: 22rpx;
}

.article-main-content {
  display: flex;
  flex-direction: column;
}

.article-header-tags {
  display: flex;
  align-items: center;
  margin-bottom: 16rpx;
}

/* 标签样式 - Medium风格 */
.posts-admin-tag {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 42rpx;
  height: 42rpx;
  font-size: 26rpx;
  border-radius: 50%;
  //   margin-right: 10rpx;
  vertical-align: middle;
}

.posts-admin-tag-official {
  background-color: #ff4081;
  color: white;
}

.posts-admin-tag-top {
  //   background-color: #ffc107;
  color: #1a8917;
}

.posts-admin-tag-marrow {
  background-color: #1a8917;
  color: white;
}

/* 文章标题 - Medium风格 */
.article-title-wrapper {
  margin-bottom: 20rpx;
}

.posts-list-title {
  font-size: 44rpx;
  font-weight: 700;
  color: #242424;
  line-height: 1.25;
  font-family: charter, Georgia, Cambria, "Times New Roman", Times, serif;
  letter-spacing: -0.06rpx;
}

/* 文章描述 - Medium风格 */
.article-desc-wrapper {
  margin-bottom: 20rpx;
}

.posts-list-desc {
  color: #6b6b6b;
  font-size: 30rpx;
  line-height: 2;
  font-family: charter, Georgia, Cambria, "Times New Roman", Times, serif;
  overflow: hidden;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}

/* 文章首图 - Medium风格 */
.article_first_img {
  width: 224rpx;
  height: 224rpx;
  flex-shrink: 0;
  padding-top: 20rpx;
}

.article-thumb {
  width: 100%;
  height: 100%;
  border-radius: 8rpx;
}

/* FAQ样式 */
.faq-title-wrapper {
  margin-bottom: 20rpx;
}

.faq-solution-box {
  background-color: #f8f9fa;
  border-left: 8rpx solid #28a745;
  padding: 30rpx;
  margin: 20rpx 0;
  border-radius: 8rpx;
}

.solution-label {
  display: block;
  margin-bottom: 10rpx;
  font-weight: 500;
  color: #333;
}

.solution-content {
  margin: 0;
  color: #666;
  line-height: 1.5;
}

/* 文章底部信息 */
.posts-list-payload-box {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  font-size: 26rpx;
  color: #6b6b6b;
  gap: 50rpx;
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

.icon-eye,
.icon-heart,
.icon-comment,
.icon-tag {
  font-size: 28rpx;
}

.tags-item {
  flex: 1;
  min-width: 0;
}

.tag-list {
  display: flex;
  flex-wrap: wrap;
  gap: 10rpx;
}

.tag-link {
  margin-left: 10rpx;
  padding: 2rpx 10rpx;
  color: #6c757d;
  background-color: #f0f0f0;
  border-radius: 40rpx;
  font-size: 24rpx;
}

/* 无限滚动指示器 - 简化样式 */
.infinite-scroll-indicator {
  text-align: center;
  padding: 60rpx 0;
}

.loading-more {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 20rpx;
  color: #6c757d;
}

.loading-spinner {
  width: 40rpx;
  height: 40rpx;
  border: 4rpx solid #e9ecef;
  border-top: 4rpx solid #007bff;
  border-radius: 50%;
  animation: spin 1s linear infinite;
}

.loading-text {
  font-size: 28rpx;
  color: #6c757d;
}

.no-more-data {
  color: #6c757d;
  font-size: 28rpx;
  padding: 32rpx 0;
}

.no-more-text {
  font-size: 28rpx;
  color: #999;
  position: relative;
  padding: 0 48rpx;
  background: #ffffff;
}

.no-more-text::before {
  content: "";
  position: absolute;
  top: 50%;
  left: 0;
  right: 0;
  height: 2rpx;
  background: #e6e6e6;
  z-index: -1;
}

.scroll-hint {
  color: #adb5bd;
  font-size: 26rpx;
  font-style: italic;
}

.scroll-text {
  font-size: 26rpx;
  color: #999;
  font-style: italic;
}

@keyframes spin {
  0% {
    transform: rotate(0deg);
  }
  100% {
    transform: rotate(360deg);
  }
}

/* 加载状态样式 */
.text-center {
  text-align: center;
  padding: 80rpx 0;
}

.spinner-border {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 20rpx;
}

.sr-only {
  font-size: 28rpx;
  color: #6c757d;
}

/* 空状态样式 */
.empty-state {
  text-align: center;
  padding: 120rpx 0;
  color: #6c757d;
  font-size: 32rpx;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .article-list-container {
    padding: 80rpx 30rpx;
    max-width: 100%;
    height: 100vh;
    //     padding-bottom: calc(260rpx + env(safe-area-inset-bottom));
    //     padding-bottom: calc(260rpx + constant(safe-area-inset-bottom));
  }

  .list-group-item {
    padding: 30rpx 0 20rpx 20rpx;
  }

  .posts-list-title {
    font-size: 30rpx;
    line-height: 1.3;
  }

  .posts-list-desc {
    font-size: 30rpx;
    line-height: 2;
  }

  .article_first_img {
    width: 160rpx;
    height: 160rpx;
  }

  .posts-list-payload-box {
    gap: 40rpx;
  }
}

@media (max-width: 480px) {
  .article-list-container {
    padding: 40rpx 40rpx;
    // padding-bottom: calc(260rpx + env(safe-area-inset-bottom));
    // padding-bottom: calc(260rpx + constant(safe-area-inset-bottom));
  }

  .posts-list-title {
    font-size: 34rpx;
    font-weight: 700;
  }

  .posts-list-desc {
    font-size: 26rpx;
    line-height: 2;
  }

  .article_author {
    font-size: 24rpx;
  }

  .author-avatar {
    width: 40rpx;
    height: 40rpx;
  }

  .posts-admin-tag {
    width: 34rpx;
    height: 34rpx;
    font-size: 26rpx;
    // margin-right: 8rpx;
  }

  .posts-list-payload-box {
    font-size: 24rpx;
    gap: 40rpx;
    padding: 16px 0px;
  }

  .no-more-text {
    font-size: 24rpx;
  }
}
</style>