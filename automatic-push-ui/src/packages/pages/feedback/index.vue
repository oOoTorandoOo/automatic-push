<template>
  <pc-layout>
    <view class="feedback-page" :class="containerClass">
      <u-navbar
        v-if="isH5"
        :title="'意见反馈'"
        :border-bottom="true"
        :fixed="true"
        :placeholder="true"
        left-icon="arrow-left"
        @click-left="goBack"
      ></u-navbar>

      <scroll-view scroll-y class="page-scroll">
        <view class="page-content">
          <view class="form-section">
            <view class="section-title">反馈类型</view>
            <view class="type-options">
              <view
                v-for="type in feedbackTypes"
                :key="type.value"
                class="type-item"
                :class="{ active: formData.type === type.value }"
                @click="selectType(type.value)"
              >
                <text class="iconfont" :class="type.icon"></text>
                <text class="type-text">{{ type.label }}</text>
              </view>
            </view>
          </view>

          <view class="form-section">
            <view class="section-title">
              <text>反馈标题</text>
              <text class="required">*</text>
            </view>
            <view class="input-wrapper">
              <input
                v-model="formData.title"
                class="input-field"
                placeholder="请简要描述您的问题或建议"
                maxlength="50"
              />
              <text class="char-count">{{ formData.title.length }}/50</text>
            </view>
          </view>

          <view class="form-section">
            <view class="section-title">
              <text>详细描述</text>
              <text class="required">*</text>
            </view>
            <view class="textarea-wrapper">
              <textarea
                v-model="formData.content"
                class="textarea-field"
                :placeholder="contentPlaceholder"
                maxlength="500"
                :auto-height="true"
              ></textarea>
              <text class="char-count">{{ formData.content.length }}/500</text>
            </view>
            <view class="textarea-tip">
              <text>{{ contentTip }}</text>
            </view>
          </view>

          <view class="form-section">
            <view class="section-title">
              <text>上传截图</text>
              <text class="optional">(选填，最多3张)</text>
            </view>
            <view class="upload-container">
              <view
                v-for="(image, index) in formData.images"
                :key="index"
                class="image-item"
              >
                <image
                  :src="image"
                  mode="aspectFill"
                  class="preview-image"
                ></image>
                <view class="delete-btn" @click="deleteImage(index)">
                  <text class="iconfont icon-shanchu"></text>
                </view>
              </view>
              <view
                v-if="formData.images.length < 3"
                class="upload-btn"
                @click="chooseImage"
              >
                <text class="iconfont icon-tupian"></text>
                <text class="upload-text">添加图片</text>
              </view>
            </view>
            <view class="upload-tip">
              <text class="iconfont icon-tishi"></text>
              <text>支持 jpg、png 格式，单张不超过 5MB。</text>
            </view>
          </view>

          <view class="form-section">
            <view class="section-title">
              <text>联系方式</text>
              <text class="optional">（选填，便于我们联系您）</text>
            </view>
            <view class="input-wrapper">
              <input
                v-model="formData.contact"
                class="input-field"
                placeholder="请输入手机号或邮箱"
                maxlength="50"
              />
            </view>
          </view>

          <view class="submit-section">
            <button
              :class="['submit-btn', { disabled: !canSubmit }]"
              :disabled="!canSubmit"
              @click="submitFeedback"
            >
              <text v-if="!submitting">提交反馈</text>
              <text v-else>提交中...</text>
            </button>
          </view>
        </view>
      </scroll-view>
    </view>
  </pc-layout>
</template>

<script setup lang="ts">
import { ref, computed } from "vue";
import { submitFeedback as submitFeedbackApi } from "@/api/feedback";
import { uploadImage } from "@/api/app";
import PCLayout from "@/components/pc-layout/pc-layout.vue";
import { useLayout } from "@/composables/useLayout";

const { containerClass } = useLayout();

const feedbackTypes = [
  { value: 1, label: "功能建议", icon: "icon-xinzenggongneng" },
  { value: 2, label: "Bug反馈", icon: "icon-cuowu" },
  { value: 3, label: "产品体验", icon: "icon-tiyan" },
  { value: 4, label: "其他", icon: "icon-qita" },
];

const contentPlaceholder =
  "请详细描述您的问题或建议，包含触发场景、期望效果等信息。";
const contentTip =
  "建议补充：问题出现的场景、期望的功能表现、其他补充信息，便于我们快速定位。";

const formData = ref({
  type: 1,
  title: "",
  content: "",
  images: [] as string[],
  contact: "",
});

const submitting = ref(false);

const selectType = (type: number) => {
  formData.value.type = type;
};

const chooseImage = () => {
  const remain = 3 - formData.value.images.length;
  if (remain <= 0) return;
  uni.chooseImage({
    count: remain,
    sizeType: ["compressed"],
    sourceType: ["album", "camera"],
    success: async (res) => {
      uni.showLoading({ title: "上传中..." });
      try {
        for (const tempFilePath of res.tempFilePaths) {
          const uploadRes = await uploadImage(tempFilePath);
          const fileUrl =
            uploadRes?.data?.fileUrl ||
            uploadRes?.data?.url ||
            uploadRes?.data ||
            "";
          if (fileUrl) {
            formData.value.images.push(fileUrl);
          }
        }
      } catch (error) {
        console.error("上传失败:", error);
        uni.showToast({ title: "上传失败", icon: "none" });
      } finally {
        uni.hideLoading();
      }
    },
  });
};

const deleteImage = (index: number) => {
  formData.value.images.splice(index, 1);
};

const canSubmit = computed(() => {
  return (
    formData.value.title.trim().length > 0 &&
    formData.value.content.trim().length > 0 &&
    !submitting.value
  );
});

const submitFeedback = async () => {
  if (!canSubmit.value) return;
  const systemInfo = uni.getSystemInfoSync();
  submitting.value = true;
  try {
    const params = {
      type: formData.value.type,
      title: formData.value.title.trim(),
      content: formData.value.content.trim(),
      images: formData.value.images.join(","),
      contact: formData.value.contact.trim(),
      platform: systemInfo.platform || "",
      deviceInfo: `${systemInfo.brand || ""} ${systemInfo.model || ""}`.trim(),
      appVersion: systemInfo.appVersion || systemInfo.version || "",
    };
    const response = await submitFeedbackApi(params);
    if (response.code === 0) {
      uni.showToast({
        title: "提交成功，感谢您的反馈",
        icon: "success",
        duration: 2000,
      });
      setTimeout(() => {
        uni.redirectTo({ url: "/packages/pages/feedback/success" });
      }, 2000);
    } else {
      uni.showToast({ title: response.message || "提交失败", icon: "none" });
    }
  } catch (error) {
    console.error("提交反馈失败:", error);
    uni.showToast({ title: "提交失败，请重试", icon: "none" });
  } finally {
    submitting.value = false;
  }
};

const goBack = () => {
  uni.navigateBack();
};
</script>

<style lang="scss" scoped>
.feedback-page {
  min-height: 100vh;
  background: #f5f6fa;
}

.page-content {
  padding: 20rpx;
}

.form-section {
  background: white;
  border-radius: 16rpx;
  padding: 30rpx;
  margin-bottom: 20rpx;

  .section-title {
    font-size: 30rpx;
    font-weight: 600;
    color: #1a1a1a;
    margin-bottom: 24rpx;

    .required {
      color: #ff4d4f;
      margin-left: 4rpx;
    }

    .optional {
      font-size: 24rpx;
      color: #999;
      font-weight: normal;
      margin-left: 8rpx;
    }
  }
}

.type-options {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 20rpx;

  .type-item {
    display: flex;
    flex-direction: column;
    align-items: center;
    padding: 30rpx;
    border-radius: 12rpx;
    background: #f8f9fa;
    border: 2rpx solid transparent;
    transition: all 0.3s;

    &.active {
      background: #fff7e6;
      border-color: #f5b21b;

      .iconfont {
        color: #f5b21b;
      }

      .type-text {
        color: #f5b21b;
      }
    }

    .iconfont {
      font-size: 48rpx;
      color: #666;
      margin-bottom: 12rpx;
    }

    .type-text {
      font-size: 26rpx;
      color: #333;
    }
  }
}

.input-wrapper,
.textarea-wrapper {
  position: relative;

  .input-field {
    width: 100%;
    padding: 24rpx;
    background: #f8f9fa;
    border-radius: 12rpx;
    font-size: 28rpx;
    color: #333;
  }

  .textarea-field {
    width: 100%;
    min-height: 300rpx;
    padding: 24rpx;
    background: #f8f9fa;
    border-radius: 12rpx;
    font-size: 28rpx;
    color: #333;
    line-height: 1.6;
  }

  .char-count {
    position: absolute;
    right: 20rpx;
    bottom: 20rpx;
    font-size: 24rpx;
    color: #999;
  }
}

.upload-container {
  display: flex;
  flex-wrap: wrap;
  gap: 20rpx;

  .image-item {
    position: relative;
    width: 200rpx;
    height: 200rpx;

    .preview-image {
      width: 100%;
      height: 100%;
      border-radius: 12rpx;
    }

    .delete-btn {
      position: absolute;
      top: -10rpx;
      right: -10rpx;
      width: 48rpx;
      height: 48rpx;
      background: #ff4d4f;
      border-radius: 50%;
      display: flex;
      align-items: center;
      justify-content: center;

      .iconfont {
        color: white;
        font-size: 28rpx;
      }
    }
  }

  .upload-btn {
    width: 200rpx;
    height: 200rpx;
    border: 2rpx dashed #d9d9d9;
    border-radius: 12rpx;
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    background: #fafafa;

    .iconfont {
      font-size: 48rpx;
      color: #999;
      margin-bottom: 8rpx;
    }

    .upload-text {
      font-size: 24rpx;
      color: #999;
    }
  }
}

.upload-tip {
  display: flex;
  align-items: center;
  margin-top: 16rpx;
  font-size: 24rpx;
  color: #999;

  .iconfont {
    margin-right: 8rpx;
  }
}

.submit-section {
  padding: 40rpx 30rpx;

  .submit-btn {
    width: 100%;
    height: 88rpx;
    line-height: 88rpx;
    background: #f5b21b;
    color: white;
    border-radius: 44rpx;
    font-size: 32rpx;
    font-weight: 600;
    text-align: center;
    border: none;

    &.disabled {
      background: #d9d9d9;
      color: #999;
    }

    &::after {
      border: none;
    }
  }
}

.history-link {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 12rpx;
  padding: 30rpx;
  color: #666;
  font-size: 28rpx;

  .icon-jiantou {
    font-size: 24rpx;
  }
}
</style>