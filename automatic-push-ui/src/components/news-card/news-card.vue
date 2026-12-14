<template>
  <navigator
    :url="`/packages2/pages/article/ArticleDetail?articleId=${newsId}`"
  >
    <view class="news-card flex bg-white px-[20rpx] py-[32rpx]">
      <view
        class="news-card-thumb mr-[20rpx]"
        v-if="item.coverUrl || item.image"
      >
        <image
          class="news-thumb-img"
          :src="getImageUrl(item.coverUrl || item.image)"
          mode="aspectFill"
        ></image>
      </view>
      <view class="flex flex-col justify-between flex-1 news-card-content">
        <view class="text-lg[16rpx] font-medium news-card-content-title">{{
          item.title
        }}</view>
        <view
          class="news-card-content-intro text-gray-400 text-sm mt-[14rpx] view-summary"
          >{{ item.summary }}</view
        >

        <view class="text-muted text-xs w-full flex justify-between mt-[12rpx]">
          <view>{{ item.createTime }}</view>
          <view class="flex items-center">
            <image
              src="/static/images/icon/icon_visit.png"
              class="w-[30rpx] h-[30rpx]"
            ></image>
            <view class="ml-[10rpx]">{{ item.visit }}</view>
          </view>
        </view>
      </view>
    </view>
  </navigator>
</template>

<script lang="ts" setup>
import { useAppStore } from "@/stores/app";

withDefaults(
  defineProps<{
    item: any;
    newsId: string;
  }>(),
  {
    item: {},
    newsId: "",
  }
);

const { getImageUrl } = useAppStore();
</script>

<style lang="scss" scoped>
.news-card {
  border-bottom: 1px solid #f8f8f8;

  &-thumb {
    flex-shrink: 0;
  }

  .news-thumb-img {
    width: 200rpx;
    height: 160rpx;
    border-radius: 8rpx;
  }

  &-content {
    &-title {
      -webkit-line-clamp: 2;
      overflow: hidden;
      word-break: break-all;
      text-overflow: ellipsis;
      display: -webkit-box;
      -webkit-box-orient: vertical;
    }

    &-intro {
      -webkit-line-clamp: 1;
      overflow: hidden;
      word-break: break-all;
      text-overflow: ellipsis;
      display: -webkit-box;
      -webkit-box-orient: vertical;
    }
  }

  .news-card-content-intro {
    overflow: hidden;
    word-break: break-all;
    text-overflow: ellipsis;
    display: -webkit-box;
    -webkit-box-orient: vertical;
    -webkit-line-clamp: 2;
    overflow: hidden;
  }
}
</style>
