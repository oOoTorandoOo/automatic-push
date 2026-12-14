<template>
  <view class="enhanced-news-card" @click="handleClick">
    <!-- 如果有图片 -->
    <view v-if="item.coverUrl || item.image" class="card-with-image">
      <view class="card-content">
        <view class="card-title">
          <view class="news-header">
            <text class="news-category" v-if="item.categoryName">{{
              item.categoryName
            }}</text>
            <text class="news-source" v-if="item.source">{{
              item.source
            }}</text>
          </view>

          <text class="news-title">{{ item.title }}</text>

          <text class="news-summary" v-if="item.summary">{{
            item.summary
          }}</text>
        </view>

        <view class="card-image">
          <image
            :src="item.coverUrl || item.image"
            mode="aspectFill"
            :lazy-load="true"
            @error="handleImageError"
            class="news-image"
          />
          <!-- 图片加载失败占位 -->
          <view v-if="imageError" class="image-placeholder">
            <text class="placeholder-icon">🖼️</text>
          </view>
        </view>
      </view>

      <view class="news-meta">
        <text class="publish-time">{{
          formatTime(item.publishTime || item.createTime)
        }}</text>
        <view class="meta-right">
          <view class="flex items-center" v-if="item.visit">
            <image
              src="/static/images/icon/icon_visit.png"
              class="w-[30rpx] h-[30rpx]"
            ></image>
            <view class="read-count">{{ item.visit }}</view>
          </view>

          <view class="flex items-center" v-if="item.likeCount">
            <image
              src="/static/images/icon/icon_liked.png"
              class="w-[30rpx] h-[30rpx]"
            ></image>
            <view class="like-count">{{ item.likeCount }}</view>
          </view>
        </view>
      </view>
    </view>

    <!-- 无图片版本 -->
    <view v-else class="card-no-image">
      <view class="news-header">
        <text class="news-category" v-if="item.categoryName">{{
          item.categoryName
        }}</text>
        <text class="news-source" v-if="item.source">{{ item.source }}</text>
      </view>

      <text class="news-title">{{ item.title }}</text>

      <text class="news-summary" v-if="item.summary">{{ item.summary }}</text>

      <view class="news-meta">
        <text class="publish-time">{{
          formatTime(item.publishTime || item.createTime)
        }}</text>
        <view class="meta-right">
          <!-- <text class="read-count" v-if="item.visit"
            >{{ formatCount(item.visit) }}阅读</text
          > -->

          <view class="flex items-center" v-if="item.visit">
            <image
              src="/static/images/icon/icon_visit.png"
              class="w-[30rpx] h-[30rpx]"
            ></image>
            <view class="read-count">{{ item.visit }}</view>
          </view>

          <view class="flex items-center" v-if="item.likeCount">
            <image
              src="/static/images/icon/icon_liked.png"
              class="w-[30rpx] h-[30rpx]"
            ></image>
            <view class="like-count">{{ item.likeCount }}</view>
          </view>
        </view>
      </view>
    </view>

    <!-- 热门标识 -->
    <view v-if="item.isHot || item.hot" class="hot-badge">🔥</view>

    <!-- 置顶标识 -->
    <view v-if="item.isTop || item.top" class="top-badge">置顶</view>
  </view>
</template>

<script setup lang="ts">
import { ref } from "vue";
import { formatTime, formatCount } from "@/utils/format"; // 假设你有这些工具函数

const props = defineProps<{
  item: any;
  index?: number;
  newsId: string | number;
}>();

const emit = defineEmits<{
  click: [item: any];
}>();

const imageError = ref(false);

const handleClick = () => {
  emit("click", props.item);
};

const handleImageError = () => {
  imageError.value = true;
};

// 如果没有格式化工具函数，这里提供简单版本
// const formatTime = (time: string) => {
//   if (!time) return "";

//   const now = new Date();
//   const publishTime = new Date(time);
//   const diff = now.getTime() - publishTime.getTime();

//   const minutes = Math.floor(diff / (1000 * 60));
//   const hours = Math.floor(diff / (1000 * 60 * 60));
//   const days = Math.floor(diff / (1000 * 60 * 60 * 24));

//   if (minutes < 60) {
//     return `${minutes}分钟前`;
//   } else if (hours < 24) {
//     return `${hours}小时前`;
//   } else if (days < 7) {
//     return `${days}天前`;
//   } else {
//     return publishTime.toLocaleDateString();
//   }
// };

// const formatCount = (count: number) => {
//   if (!count) return "0";

//   if (count >= 10000) {
//     return (count / 10000).toFixed(1) + "w";
//   } else if (count >= 1000) {
//     return (count / 1000).toFixed(1) + "k";
//   }
//   return count.toString();
// };
</script>

<style lang="scss" scoped>
.enhanced-news-card {
  position: relative;
  background: white;
  border-radius: 16rpx;
  overflow: hidden;
  box-shadow: 0 2rpx 16rpx rgba(0, 0, 0, 0.08);
  transition: all 0.3s ease;

  &:active {
    transform: translateY(2rpx);
    box-shadow: 0 4rpx 24rpx rgba(0, 0, 0, 0.12);
  }
}

.items-center {
  align-items: center;
  gap: 5px;
}
// 有图片的卡片布局
.card-with-image {
  display: flex;
  padding: 24rpx;
  flex-direction: column;

  .card-content {
    flex: 1;
    // margin-right: 20rpx;
    display: flex;
    // flex-direction: column;
    justify-content: space-between;
    gap: 10px;
  }

  .card-image {
    width: 160rpx;
    height: 160rpx;
    border-radius: 12rpx;
    overflow: hidden;
    position: relative;
    flex-shrink: 0;
    margin-top: 10px;

    .news-image {
      width: 100%;
      height: 100%;
      object-fit: cover;
    }

    .image-placeholder {
      position: absolute;
      top: 0;
      left: 0;
      width: 100%;
      height: 100%;
      display: flex;
      align-items: center;
      justify-content: center;
      background: #f5f5f5;

      .placeholder-icon {
        font-size: 40rpx;
        opacity: 0.5;
      }
    }
  }
}

// 无图片的卡片布局
.card-no-image {
  padding: 24rpx;
}

// 新闻头部信息
.news-header {
  display: flex;
  align-items: center;
  margin-bottom: 12rpx;

  .news-category {
    background: linear-gradient(135deg, #f5b21b, #764ba2);
    color: white;
    font-size: 20rpx;
    padding: 4rpx 8rpx;
    border-radius: 8rpx;
    margin-right: 12rpx;
    font-weight: 500;
  }

  .news-source {
    font-size: 20rpx;
    color: #999;
  }
}

// 标题样式
.news-title {
  font-size: 30rpx;
  font-weight: 600;
  color: #333;
  line-height: 1.4;
  margin-bottom: 12rpx;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  word-break: break-word;
}

// 摘要样式
.news-summary {
  font-size: 26rpx;
  color: #666;
  line-height: 1.5;
  margin-bottom: 16rpx;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  word-break: break-word;
}

// 底部元数据
.news-meta {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: auto;

  .publish-time {
    font-size: 22rpx;
    color: #999;
  }

  .meta-right {
    display: flex;
    align-items: center;
    gap: 30rpx;

    .read-count,
    .like-count {
      font-size: 22rpx;
      color: #999;
    }
  }
}

// 热门标识
.hot-badge {
  position: absolute;
  top: 16rpx;
  right: 16rpx;
  font-size: 20rpx;
  z-index: 1;
}

// 置顶标识
.top-badge {
  position: absolute;
  top: 16rpx;
  left: 16rpx;
  background: linear-gradient(135deg, #ff4757, #ff3838);
  color: white;
  font-size: 18rpx;
  padding: 4rpx 8rpx;
  border-radius: 6rpx;
  font-weight: 600;
  z-index: 1;
}

// 响应式适配
@media screen and (max-width: 750rpx) {
  .card-with-image {
    padding: 20rpx;

    .card-image {
      width: 140rpx;
      height: 100rpx;
    }
  }

  .card-no-image {
    padding: 20rpx;
  }

  .news-title {
    font-size: 28rpx;
  }

  .news-summary {
    font-size: 24rpx;
  }
}
</style>