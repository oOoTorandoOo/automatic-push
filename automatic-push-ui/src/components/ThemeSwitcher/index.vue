<template>
  <view class="theme-switcher">
    <view class="switcher-btn" @click="showPicker = true">
      <u-icon
        name="palette"
        :color="themeStore.themeColors.primary"
        size="20"
      />
      <text :style="{ color: themeStore.themeColors.textSecondary }">主题</text>
    </view>

    <u-popup v-model="showPicker" mode="bottom" border-radius="20" height="50%">
      <view class="theme-picker">
        <view class="picker-header">
          <text class="picker-title">选择主题</text>
          <view class="close-btn" @click="showPicker = false">
            <u-icon name="close" size="18" color="#999" />
          </view>
        </view>

        <view class="theme-list">
          <view
            v-for="(theme, key) in themes"
            :key="key"
            class="theme-item"
            :class="{ active: themeStore.currentTheme === key }"
            @click="selectTheme(key)"
          >
            <view class="theme-preview">
              <view
                class="preview-circle"
                :style="{ background: theme.primary }"
              />
              <view
                class="preview-circle small"
                :style="{ background: theme.primaryLight }"
              />
              <view
                class="preview-circle small"
                :style="{ background: theme.success }"
              />
            </view>

            <text class="theme-name">{{ theme.name }}</text>

            <view v-if="themeStore.currentTheme === key" class="check-icon">
              <u-icon
                name="checkmark-circle-fill"
                :color="theme.primary"
                size="20"
              />
            </view>
          </view>
        </view>
      </view>
    </u-popup>
  </view>
</template>

<script setup lang="ts">
import { ref } from "vue";
import { useThemeStore } from "@/stores/theme";
import { themeColors } from "@/theme";
import type { ThemeType } from "@/theme";

const themeStore = useThemeStore();
const showPicker = ref(false);
const themes = themeColors;

function selectTheme(theme: ThemeType) {
  themeStore.setTheme(theme);
  uni.vibrateShort();

  setTimeout(() => {
    showPicker.value = false;
  }, 300);
}
</script>

<style lang="scss" scoped>
.theme-switcher {
  .switcher-btn {
    display: flex;
    align-items: center;
    gap: 8rpx;
    padding: 12rpx 20rpx;
    background: rgba(0, 0, 0, 0.05);
    border-radius: 50rpx;

    &:active {
      opacity: 0.8;
    }

    text {
      font-size: 26rpx;
    }
  }
}

.theme-picker {
  background: #ffffff;
  border-radius: 20rpx 20rpx 0 0;

  .picker-header {
    display: flex;
    align-items: center;
    justify-content: space-between;
    padding: 32rpx;
    border-bottom: 1px solid #f0f0f0;

    .picker-title {
      font-size: 32rpx;
      font-weight: 600;
      color: #131722;
    }

    .close-btn {
      padding: 8rpx;
      border-radius: 50%;
      background: #f5f5f5;

      &:active {
        background: #e0e0e0;
      }
    }
  }

  .theme-list {
    padding: 24rpx 32rpx;

    .theme-item {
      display: flex;
      align-items: center;
      padding: 24rpx;
      margin-bottom: 16rpx;
      background: #f8f9fd;
      border-radius: 12rpx;
      border: 2px solid transparent;
      transition: all 0.3s;

      &.active {
        border-color: currentColor;
      }

      &:active {
        transform: scale(0.98);
      }

      .theme-preview {
        display: flex;
        align-items: center;
        gap: 8rpx;
        margin-right: 20rpx;

        .preview-circle {
          width: 40rpx;
          height: 40rpx;
          border-radius: 50%;

          &.small {
            width: 24rpx;
            height: 24rpx;
          }
        }
      }

      .theme-name {
        flex: 1;
        font-size: 28rpx;
        color: #131722;
        font-weight: 500;
      }

      .check-icon {
        margin-left: auto;
      }
    }
  }
}
</style>