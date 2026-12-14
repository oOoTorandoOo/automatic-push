<template>
  <view class="article-detail">
    <!-- 加载状态 -->
    <view v-if="loading" class="loading-container">
      <u-loading-icon mode="spinner" size="40"></u-loading-icon>
      <text class="loading-text">加载中...</text>
    </view>

    <!-- 文章不存在时的外链处理 -->
    <view
      v-else-if="!newsData.id && externalUrl"
      class="external-link-container"
    >
      <view class="external-notice">
        <u-icon name="info-circle" size="24" color="#1976d2"></u-icon>
        <text class="notice-text">文章将在外部浏览器中打开</text>
      </view>
      <u-button type="primary" @click="openExternalLink" class="open-link-btn">
        打开文章链接
      </u-button>
    </view>

    <!-- 文章内容 -->
    <view v-else-if="newsData.id" class="article-container">
      <!-- 文章头部 -->
      <view class="article-header">
        <view class="article-title">{{ newsData.title }}</view>

        <!-- 文章元信息 -->
        <view class="article-meta">
          <view class="author-info" v-if="newsData.author">
            <view class="author-avatar">
              <image
                :src="
                  newsData.authorAvatar ||
                  '/static/images/user/default-avatar.png'
                "
                class="avatar-img"
              ></image>
            </view>
            <view class="author-details">
              <text class="author-name">{{ newsData.author }}</text>
              <text class="publish-time">{{
                formatTime(newsData.createTime)
              }}</text>
            </view>
          </view>

          <view class="article-stats">
            <view class="stat-item">
              <u-icon name="eye" size="16" color="#666"></u-icon>
              <text class="stat-text">{{ newsData.visit || 0 }}</text>
            </view>
          </view>
        </view>

        <!-- 文章操作栏 -->
        <view class="article-actions">
          <view class="action-btn" @click="handleShare">
            <u-icon name="share" size="20" color="#666"></u-icon>
            <text>分享</text>
          </view>
          <view class="action-btn" @click="handleAddCollect(newsData.id)">
            <u-icon
              :name="newsData.collect ? 'star-fill' : 'star'"
              size="20"
              :color="newsData.collect ? '#F7BA47' : '#666'"
            ></u-icon>
            <text>{{ newsData.collect ? "已收藏" : "收藏" }}</text>
          </view>
        </view>
      </view>

      <!-- 文章摘要 -->
      <view v-if="newsData.summary" class="article-summary">
        <text class="summary-text">{{ newsData.summary }}</text>
      </view>

      <!-- 文章内容 -->
      <view class="article-content">
        <u-parse
          :html="newsData.content"
          :selectable="true"
          :lazyLoad="true"
          :domain="domain"
        ></u-parse>
      </view>

      <!-- 分隔线 -->
      <view class="divider"></view>

      <!-- 评论区域 -->
      <view class="comments-section">
        <view class="comments-header">
          <text class="comments-title">评论 ({{ comments.length }})</text>
        </view>

        <!-- 评论输入框 -->
        <view class="comment-input-container">
          <view class="user-avatar">
            <image
              :src="
                userInfo?.appUser?.avatar ||
                '/static/images/user/default-avatar.png'
              "
              class="avatar-img"
            ></image>
          </view>
          <view class="comment-input-wrapper">
            <u-textarea
              v-model="commentText"
              placeholder="写下你的评论..."
              :maxlength="500"
              :showCount="true"
              class="comment-textarea"
            ></u-textarea>
            <view class="comment-actions">
              <u-button
                type="primary"
                size="small"
                @click="submitComment"
                :disabled="!commentText.trim()"
              >
                发布评论
              </u-button>
            </view>
          </view>
        </view>

        <!-- 评论列表 -->
        <view class="comments-list">
          <view
            v-for="comment in comments"
            :key="comment.id"
            class="comment-item"
          >
            <view class="comment-avatar">
              <image
                :src="
                  comment.userAvatar || '/static/images/user/default-avatar.png'
                "
                class="avatar-img"
              ></image>
            </view>
            <view class="comment-content">
              <view class="comment-header">
                <text class="comment-author">{{ comment.userName }}</text>
                <text class="comment-time">{{
                  formatTime(comment.createTime)
                }}</text>
              </view>
              <view class="comment-text">{{ comment.content }}</view>
              <view class="comment-actions">
                <view class="comment-action" @click="likeComment(comment.id)">
                  <u-icon
                    :name="comment.liked ? 'thumb-up-fill' : 'thumb-up'"
                    size="14"
                    :color="comment.liked ? '#1976d2' : '#999'"
                  ></u-icon>
                  <text class="action-text">{{ comment.likeCount || 0 }}</text>
                </view>
                <view class="comment-action" @click="replyComment(comment)">
                  <u-icon name="chat" size="14" color="#999"></u-icon>
                  <text class="action-text">回复</text>
                </view>
              </view>

              <!-- 回复列表 -->
              <view
                v-if="comment.replies && comment.replies.length > 0"
                class="replies-list"
              >
                <view
                  v-for="reply in comment.replies"
                  :key="reply.id"
                  class="reply-item"
                >
                  <view class="reply-avatar">
                    <image
                      :src="
                        reply.userAvatar ||
                        '/static/images/user/default-avatar.png'
                      "
                      class="avatar-img"
                    ></image>
                  </view>
                  <view class="reply-content">
                    <view class="reply-header">
                      <text class="reply-author">{{ reply.userName }}</text>
                      <text class="reply-time">{{
                        formatTime(reply.createTime)
                      }}</text>
                    </view>
                    <view class="reply-text">{{ reply.content }}</view>
                  </view>
                </view>
              </view>
            </view>
          </view>
        </view>

        <!-- 加载更多评论 -->
        <view
          v-if="hasMoreComments"
          class="load-more"
          @click="loadMoreComments"
        >
          <text class="load-more-text">加载更多评论</text>
        </view>
      </view>
    </view>

    <!-- 文章未找到 -->
    <view v-else class="not-found-container">
      <u-icon name="file-text" size="60" color="#ccc"></u-icon>
      <text class="not-found-text">文章未找到</text>
      <u-button type="primary" @click="goBack" class="back-btn">返回</u-button>
    </view>
  </view>
</template>

<script lang='ts' setup>
import { ref, computed } from "vue";
import { onShareAppMessage } from "@dcloudio/uni-app";
import { useUserStore } from "@/stores/user";
import { onLoad } from "@dcloudio/uni-app";
import {
  getArticleDetail,
  addCollect,
  cancelCollectByArticleId,
  getComments,
  addComment,
  likeComment as likeCommentApi,
} from "@/api/news";
import { storeToRefs } from "pinia";

const newsData = ref<any>({});
const comments = ref<any[]>([]);
const commentText = ref("");
const loading = ref(true);
const externalUrl = ref("");
const hasMoreComments = ref(false);
const commentsPage = ref(1);
let newsId = "";

const domain = import.meta.env.VITE_APP_BASE_URL;
const userStore = useUserStore();
const { userInfo } = storeToRefs(userStore);

const getData = async (id: string) => {
  try {
    loading.value = true;
    const userId = userInfo.value?.appUser?.userId;
    const { data } = await getArticleDetail({ id, userId });

    if (data && data.id) {
      newsData.value = data;
      await loadComments();
    } else if (data && data.externalUrl) {
      // 如果文章不存在但有外链
      externalUrl.value = data.externalUrl;
    }
  } catch (error) {
    console.error("获取文章详情失败:", error);
    // 尝试从URL参数中获取外链
    if (newsId.includes("http")) {
      externalUrl.value = newsId;
    }
  } finally {
    loading.value = false;
  }
};

const loadComments = async () => {
  try {
    const { data } = await getComments({
      articleId: newsData.value.id,
      page: commentsPage.value,
      pageSize: 10,
    });

    if (commentsPage.value === 1) {
      comments.value = data.list || [];
    } else {
      comments.value.push(...(data.list || []));
    }

    hasMoreComments.value = data.hasMore || false;
  } catch (error) {
    console.error("获取评论失败:", error);
  }
};

const loadMoreComments = () => {
  commentsPage.value++;
  loadComments();
};

const submitComment = async () => {
  if (!commentText.value.trim()) return;

  try {
    await addComment({
      articleId: newsData.value.id,
      content: commentText.value.trim(),
      userId: userInfo.value?.appUser?.userId,
    });

    commentText.value = "";
    commentsPage.value = 1;
    await loadComments();
    uni.$u.toast("评论发布成功");
  } catch (error) {
    console.error("发布评论失败:", error);
    uni.$u.toast("评论发布失败");
  }
};

const likeComment = async (commentId: string) => {
  try {
    await likeCommentApi({ commentId });
    // 更新本地评论状态
    const comment = comments.value.find((c) => c.id === commentId);
    if (comment) {
      comment.liked = !comment.liked;
      comment.likeCount = comment.liked
        ? (comment.likeCount || 0) + 1
        : Math.max((comment.likeCount || 0) - 1, 0);
    }
  } catch (error) {
    console.error("点赞失败:", error);
  }
};

const replyComment = (comment: any) => {
  commentText.value = `@${comment.userName} `;
  // 可以添加回复逻辑
};

const handleAddCollect = async (articleId: string) => {
  try {
    if (newsData.value.collect) {
      await cancelCollectByArticleId({ articleId });
      uni.$u.toast("已取消收藏");
    } else {
      await addCollect({ articleId });
      uni.$u.toast("收藏成功");
    }
    getData(newsId);
  } catch (e) {
    console.error("收藏操作失败:", e);
  }
};

const handleShare = () => {
  uni.share({
    provider: "weixin",
    scene: "WXSceneSession",
    type: 0,
    href: `/pages/news/detail?id=${newsId}`,
    title: newsData.value.title,
    summary: newsData.value.summary,
    imageUrl: newsData.value.cover,
  });
};

const openExternalLink = () => {
  plus.runtime.openURL(externalUrl.value);
};

const goBack = () => {
  uni.navigateBack();
};

const formatTime = (time: string) => {
  if (!time) return "";
  const date = new Date(time);
  const now = new Date();
  const diff = now.getTime() - date.getTime();

  if (diff < 60000) return "刚刚";
  if (diff < 3600000) return `${Math.floor(diff / 60000)}分钟前`;
  if (diff < 86400000) return `${Math.floor(diff / 3600000)}小时前`;
  if (diff < 604800000) return `${Math.floor(diff / 86400000)}天前`;

  return date.toLocaleDateString();
};

onShareAppMessage(() => {
  return {
    title: newsData.value.title,
    path: "/pages/news/detail?id=" + newsId,
  };
});

onLoad((options: any) => {
  //显示原生的分享按钮和返回按钮

  //   uni.setNavigationBarTitle({ title: "资讯" });
  //   uni.showShareMenu();
  //   uni.setNavigationBarColor({
  //     frontColor: "#000000", // 将标题颜色设置为黑色，通常与背景色对比度较高
  //     backgroundColor: "#ffffff", // 设置背景颜色为白色
  //     success: function () {
  //       console.log("设置导航栏颜色成功");
  //     },
  //     fail: function (err) {
  //       console.log("设置导航栏颜色失败", err);
  //     },
  //   });

  newsId = options.id;
  getData(newsId);
});
</script>

<style lang='scss' scoped>
.article-detail {
  min-height: 100vh;
  background-color: #fafafa;
  font: 24rpx sans-serif;
}

.loading-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  height: 50vh;

  .loading-text {
    margin-top: 20rpx;
    color: #666;
    font-size: 28rpx;
  }
}

.external-link-container {
  padding: 80rpx 40rpx;
  text-align: center;

  .external-notice {
    display: flex;
    align-items: center;
    justify-content: center;
    margin-bottom: 40rpx;

    .notice-text {
      margin-left: 16rpx;
      color: #666;
      font-size: 28rpx;
    }
  }

  .open-link-btn {
    width: 300rpx;
  }
}

.article-container {
  padding-left: 60rpx;
  padding-right: 60rpx;
  //   font-size: 20rpx;
  background: white;
  margin-bottom: 20rpx;
}

.article-header {
  padding: 40rpx 0;
  border-bottom: 1px solid #f0f0f0;
}

.article-title {
  font-size: 48rpx;
  font-weight: 700;
  line-height: 1.4;
  color: #1a1a1a;
  margin-bottom: 30rpx;
}

.article-meta {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20rpx;
}

.author-info {
  display: flex;
  align-items: center;

  .author-avatar {
    margin-right: 24rpx;

    .avatar-img {
      width: 80rpx;
      height: 80rpx;
      border-radius: 50%;
    }
  }

  .author-details {
    display: flex;
    flex-direction: column;

    .author-name {
      font-size: 28rpx;
      font-weight: 500;
      color: #1a1a1a;
      margin-bottom: 8rpx;
    }

    .publish-time {
      font-size: 24rpx;
      color: #666;
    }
  }
}

.article-stats {
  .stat-item {
    display: flex;
    align-items: center;

    .stat-text {
      margin-left: 8rpx;
      font-size: 24rpx;
      color: #666;
    }
  }
}

.article-actions {
  display: flex;
  gap: 40rpx;

  .action-btn {
    display: flex;
    align-items: center;
    gap: 12rpx;
    padding: 10rpx 24rpx;
    border-radius: 24rpx;
    background: #f8f9fa;
    font-size: 24rpx;
    color: #666;
    cursor: pointer;

    &:active {
      background: #e9ecef;
    }
  }
}

.article-summary {
  padding: 40rpx;
  background: #f8f9fa;
  margin: 30rpx 0;
  border-radius: 16rpx;
  border-left: 6rpx solid #1976d2;

  .summary-text {
    font-size: 26rpx;
    line-height: 1.8;
    color: #009688;
    font-style: italic;
  }
}

.article-content {
  //   padding: 0 40rpx 80rpx;
  font-size: 28rpx;
  line-height: 2;
  color: #353638;
}
p {
  line-height: 2;
  //   margin-top: 0;
  margin-bottom: 1rem;
  display: block;
}
.divider {
  height: 1px;
  background: #e9ecef;
  margin: 0 40rpx;
}

.comments-section {
  padding: 60rpx 0;
}

.comments-header {
  margin-bottom: 40rpx;

  .comments-title {
    font-size: 36rpx;
    font-weight: 600;
    color: #1a1a1a;
  }
}

.comment-input-container {
  display: flex;
  gap: 24rpx;
  margin-bottom: 60rpx;
  padding: 40rpx;
  background: #f8f9fa;
  border-radius: 16rpx;

  .user-avatar {
    .avatar-img {
      width: 80rpx;
      height: 80rpx;
      border-radius: 50%;
    }
  }

  .comment-input-wrapper {
    flex: 1;

    .comment-textarea {
      margin-bottom: 20rpx;
    }

    .comment-actions {
      display: flex;
      justify-content: flex-end;
    }
  }
}

.comments-list {
  .comment-item {
    display: flex;
    gap: 24rpx;
    margin-bottom: 40rpx;

    .comment-avatar {
      .avatar-img {
        width: 72rpx;
        height: 72rpx;
        border-radius: 50%;
      }
    }

    .comment-content {
      flex: 1;

      .comment-header {
        display: flex;
        align-items: center;
        gap: 20rpx;
        margin-bottom: 16rpx;

        .comment-author {
          font-size: 28rpx;
          font-weight: 500;
          color: #1a1a1a;
        }

        .comment-time {
          font-size: 24rpx;
          color: #999;
        }
      }

      .comment-text {
        font-size: 28rpx;
        line-height: 1.6;
        color: #333;
        margin-bottom: 20rpx;
      }

      .comment-actions {
        display: flex;
        gap: 40rpx;

        .comment-action {
          display: flex;
          align-items: center;
          gap: 8rpx;
          cursor: pointer;

          .action-text {
            font-size: 24rpx;
            color: #999;
          }
        }
      }
    }
  }
}

.replies-list {
  margin-top: 30rpx;
  padding-left: 40rpx;
  border-left: 2px solid #f0f0f0;

  .reply-item {
    display: flex;
    gap: 20rpx;
    margin-bottom: 30rpx;

    .reply-avatar {
      .avatar-img {
        width: 60rpx;
        height: 60rpx;
        border-radius: 50%;
      }
    }

    .reply-content {
      flex: 1;

      .reply-header {
        display: flex;
        align-items: center;
        gap: 16rpx;
        margin-bottom: 12rpx;

        .reply-author {
          font-size: 26rpx;
          font-weight: 500;
          color: #1a1a1a;
        }

        .reply-time {
          font-size: 22rpx;
          color: #999;
        }
      }

      .reply-text {
        font-size: 26rpx;
        line-height: 1.5;
        color: #333;
      }
    }
  }
}

.load-more {
  text-align: center;
  padding: 40rpx;
  cursor: pointer;

  .load-more-text {
    font-size: 28rpx;
    color: #1976d2;
  }
}

.not-found-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  height: 50vh;

  .not-found-text {
    margin: 40rpx 0;
    font-size: 32rpx;
    color: #999;
  }

  .back-btn {
    width: 200rpx;
  }
}
</style>
