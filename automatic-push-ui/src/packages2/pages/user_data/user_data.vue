<template>
  <pc-layout>
    <view class="user-data-page" :class="containerClass">
      <!-- Main Start -->
      <!-- 头部修改头像 -->
      <!-- 头部修改头像 -->
      <view class="header bg-white py-[30rpx]">
        <view class="flex">
          <button
            class="flex flex-col items-center after:border-0"
            hover-class="none"
            open-type="chooseAvatar"
            style="background-color: transparent"
            @click="chooseAvatar"
            @chooseavatar="chooseAvatar"
          >
            <image
              :src="
                getImageUrl(userInfo?.appUser?.avatar) ||
                '/static/images/icon/icon_unlogin2.png'
              "
              class="avatar-img"
            ></image>
            <view class="mt-[10rpx] text-center text-muted text-xs">
              点击修改头像
            </view>
          </button>
        </view>
      </view>

      <!-- 用户ID -->
      <view class="flex justify-between item text-nr">
        <view class="label">账号</view>
        <!-- 如果账户字符串太长，需要截断处理 -->
        <view
          class="content"
          style="overflow: hidden; text-overflow: ellipsis; white-space: nowrap"
        >
          {{ userInfo?.appUser?.username }}
        </view>
      </view>

      <!-- 昵称 -->
      <view
        class="flex justify-between item text-nr"
        @click="handleNicknameClick"
      >
        <view class="label">昵称</view>
        <view class="content">{{ userInfo?.appUser?.nickname }}</view>
        <u-icon name="arrow-right" size="22" color="#666"></u-icon>
      </view>

      <!-- 手机号 -->
      <view class="flex justify-between item text-nr">
        <view class="label">手机号</view>
        <view class="content">{{
          userInfo.appUser?.mobile ? userInfo.appUser?.mobile : "未绑定手机号"
        }}</view>

        <view class="bind-phone-btn" @click="handleMobileClick">
          <text>{{
            userInfo.appUser?.mobile == "" ? "绑定手机号" : "更换手机号"
          }}</text>
        </view>
      </view>

      <!-- 注册时间 -->
      <view class="flex justify-between item text-nr">
        <view class="label">注册时间</view>
        <view class="content">{{ userInfo?.appUser?.createdTime }}</view>
      </view>

      <!-- 退出登录按钮 -->
      <view class="logout-wrapper">
        <u-button
          @click="handleLogout"
          type="error"
          shape="circle"
          :plain="true"
          :custom-style="{
            width: '100%',
            marginTop: '40rpx',
            backgroundColor: '#f5b21b !important',
            borderColor: '#f5b21b !important',
            color: '#ffffff !important',
          }"
          class="bg-primary"
        >
          退出登录
        </u-button>
        <view
          v-if="revokeButtonDisabled === false"
          class="revoke-section"
          @click="handleRevoke"
        >
          <text class="revoke-link">用户注销，注销后不可恢复</text>
        </view>
      </view>

      <!-- 昵称修改弹窗（自绘 overlay，不依赖 u-popup） -->
      <view v-if="showNickName" class="uc-overlay">
        <view class="uc-mask" @click="closeNickNamePopup"></view>
        <view class="uc-modal">
          <view class="user-modal-header">
            <view class="user-modal-title">修改昵称</view>
            <view class="user-modal-close" @click.stop="closeNickNamePopup">
              <u-icon name="close" size="18" color="#868e96"></u-icon>
            </view>
          </view>
          <view class="user-modal-body">
            <u-form-item borderBottom>
              <u-input
                class="flex-1"
                v-model="newNickname"
                placeholder="请输入昵称"
                :border="false"
                maxlength="10"
              />
            </u-form-item>
          </view>
          <view class="user-modal-footer">
            <view class="user-modal-footer-btn" @click.stop="changeNameConfirm"
              >确定</view
            >
          </view>
        </view>
      </view>

      <!-- 手机号修改弹窗（自绘 overlay） -->
      <view v-if="showMobilePop" class="uc-overlay">
        <view class="uc-mask" @click="closeMobilePopup"></view>
        <view class="uc-modal">
          <view class="user-modal-header">
            <view class="user-modal-title">修改手机号码</view>
            <view class="user-modal-close" @click.stop="closeMobilePopup">
              <u-icon name="close" size="18" color="#868e96"></u-icon>
            </view>
          </view>
          <view class="user-modal-body">
            <u-form-item borderBottom>
              <u-input
                class="flex-1"
                v-model="newMobile"
                placeholder="请输入新的手机号码"
                :border="false"
              />
            </u-form-item>
            <view class="captcha-input-wrapper" v-if="needImageCaptcha">
              <u-form-item borderBottom class="code-form-item">
                <u-input
                  v-model="imageCaptcha.code"
                  placeholder="请输入图形验证码"
                  :border="false"
                />
              </u-form-item>
              <image
                class="captcha-image"
                :src="imgSrc"
                mode="scaleToFill"
                @click="getVerifyImageCode"
              />
            </view>
            <view class="code-input-wrapper">
              <u-form-item borderBottom class="code-form-item">
                <u-input
                  v-model="mobileCode"
                  placeholder="请输入验证码"
                  :border="false"
                />
              </u-form-item>
              <view class="code-btn-wrapper" @click.stop="sendSms">
                <u-verification-code
                  ref="uCodeRef"
                  :seconds="60"
                  @change="codeChange"
                  change-text="x秒"
                />
                <text class="code-text">{{ codeTips }}</text>
              </view>
            </view>
          </view>
          <view class="user-modal-footer">
            <view class="user-modal-footer-btn" @click.stop="changeCodeMobile"
              >确定</view
            >
          </view>
        </view>
      </view>

      <!-- 退出登录确认弹窗（自绘 overlay） -->
      <view v-if="showLogoutModal" class="uc-overlay">
        <view class="uc-mask" @click="closeLogoutModal"></view>
        <view class="uc-modal" @click.stop>
          <view class="user-modal-header">
            <view class="user-modal-title">提示</view>
          </view>
          <view class="user-modal-body">
            <view class="user-modal-desc">确认退出登录？</view>
            <view class="user-modal-desc-sub">退出后需要重新登录</view>
          </view>
          <view class="user-modal-actions">
            <view
              class="user-modal-btn user-modal-btn-cancel"
              @click.stop="closeLogoutModal"
              >取消</view
            >
            <view
              class="user-modal-btn user-modal-btn-confirm"
              @click.stop="confirmLogout"
              >确定</view
            >
          </view>
        </view>
      </view>

      <!-- 用户注销确认弹窗（自绘 overlay） -->
      <view v-if="showRevokeModal" class="uc-overlay">
        <view class="uc-mask" @click="closeRevokeModal"></view>
        <view class="uc-modal" @click.stop>
          <view class="user-modal-header">
            <view class="user-modal-title">账户注销</view>
          </view>
          <view class="user-modal-body">
            <view class="user-modal-desc">确认注销当前账户？</view>
            <view class="user-modal-desc-sub">注销后账户数据将无法恢复</view>
          </view>
          <view class="user-modal-actions">
            <view
              class="user-modal-btn user-modal-btn-cancel"
              @click.stop="closeRevokeModal"
              >取消</view
            >
            <view
              class="user-modal-btn user-modal-btn-danger"
              @click.stop="confirmRevoke"
              >确认注销</view
            >
          </view>
        </view>
      </view>
    </view>
  </pc-layout>
</template>

<script lang="ts" setup>
import { computed, reactive, ref, shallowRef, watch } from "vue";
import { onShow, onUnload } from "@dcloudio/uni-app";
import { userEdit, getUserCenter, revokeUser } from "@/api/user";
import { smsSend, getVariableConfig } from "@/api/app";
import { FieldType } from "@/enums/appEnums";
import { uploadImage } from "@/api/app";
import { useAppStore } from "@/stores/app";
import { useUserStore } from "@/stores/user";
import PCLayout from "@/components/pc-layout/pc-layout.vue";
import { useLayout } from "@/composables/useLayout";
import { generateUUID } from "@/utils/uuid";
import { apiPath } from "@/api/xbg/config";

const { containerClass } = useLayout();
// 用户信息
const userInfo = ref<any>({});
// 用户信息的枚举
const fieldType = ref(FieldType.NONE);
//显示昵称弹窗
const showNickName = ref<boolean | null>(false);
// 显示手机号验证码调整弹窗 非小程序才需要
const showMobilePop = ref<boolean | null>(false);
// 显示退出登录确认弹窗
const showLogoutModal = ref<boolean>(false);
// 显示用户注销确认弹窗
const showRevokeModal = ref<boolean>(false);
const isRevoking = ref<boolean>(false);
const revokeButtonDisabled = ref<boolean>(false);

//新昵称
const newNickname = ref<string>("");
//新的手机号码
const newMobile = ref<string>("");

//修改手机验证码
const mobileCode = ref<string>("");
const codeTips = ref("获取验证码");
const uCodeRef = shallowRef();
const verifyImageEnable = ref(true);
const imgSrc = ref("");
const imageCaptcha = reactive({
  randomStr: "",
  code: "",
});
const needImageCaptcha = computed(() => verifyImageEnable.value);

const { getImageUrl } = useAppStore();
const userStore = useUserStore();

const getVerifyImageCode = () => {
  const randomStr = generateUUID();
  imageCaptcha.randomStr = randomStr;
  imgSrc.value = `${
    import.meta.env.VITE_APP_BASE_URL
  }${apiPath('/appmobile/image')}?randomStr=${randomStr}`;
};

watch(
  needImageCaptcha,
  (required) => {
    if (required) {
      imageCaptcha.code = "";
      getVerifyImageCode();
    }
  },
  { immediate: true }
);

// 关闭弹窗的方法
const closeNickNamePopup = () => {
  showNickName.value = false;
};

const closeMobilePopup = () => {
  showMobilePop.value = false;
};

const closeLogoutModal = () => {
  showLogoutModal.value = false;
};

const closeRevokeModal = () => {
  showRevokeModal.value = false;
};

// popup 状态变化 handler（与 detail.vue 同模式）
// const handleNickNamePopupChange = (value: boolean) => {
//   showNickName.value = value;
// };

// const handleMobilePopupChange = (value: boolean) => {
//   showMobilePop.value = value;
// };

// const handleLogoutPopupChange = (value: boolean) => {
//   showLogoutModal.value = value;
// };

// const handleRevokePopupChange = (value: boolean) => {
//   showRevokeModal.value = value;
// };

// 点击事件处理
const handleNicknameClick = () => {
  console.log("点击昵称");
  newNickname.value = userInfo.value?.appUser?.nickname || "";
  showNickName.value = true;
};

const handleMobileClick = () => {
  console.log("点击手机号");
  showMobilePop.value = true;
};

// 获取用户信息
const getUser = async (): Promise<void> => {
  const { data } = await getUserCenter();
  userInfo.value = data;
};

// 获取验证码显示字段
const codeChange = (text: string) => {
  codeTips.value = text;
};

// 发送验证码
const sendSms = async () => {
  if (!newMobile.value || newMobile.value.length !== 11)
    return uni.$u.toast("请输入正确的手机号");

  if (needImageCaptcha.value) {
    if (!imageCaptcha.code.trim()) {
      return uni.$u.toast("请输入图形验证码");
    }
    if (!imageCaptcha.randomStr) {
      getVerifyImageCode();
      return uni.$u.toast("验证码已刷新，请重新输入");
    }
  }

  if (uCodeRef.value?.canGetCode) {
    try {
      let params: any = {
        mobile: newMobile.value,
        code: imageCaptcha.code.trim(),
        randomStr: imageCaptcha.randomStr,
      };
      const result = await smsSend(params);
      if (result.code !== 0) {
        if (needImageCaptcha.value) {
          imageCaptcha.code = "";
          getVerifyImageCode();
        }
        throw new Error(result.msg || "发送失败，请重试");
      }
      uni.$u.toast("发送成功");
      uCodeRef.value?.start();
    } catch (error: any) {
      if (needImageCaptcha.value) {
        imageCaptcha.code = "";
        getVerifyImageCode();
      }
      uni.$u.toast(error?.message || "发送失败，请重试");
    }
  } else {
    uni.$u.toast("请稍后再试");
  }
};

// 验证码修改手机号-非微信小程序
const changeCodeMobile = async () => {
  await setUserInfoFun({
    mobile: newMobile.value,
    mobileCode: mobileCode.value,
  });
  showMobilePop.value = false;
  getUser();
};

// 修改用户信息
const setUserInfoFun = async (data: any): Promise<void> => {
  const { code, msg } = await userEdit(
    Object.assign(data, {
      userId: userInfo.value.appUser?.id,
      username: userInfo.value.appUser?.username,
    })
  );

  if (code === 1) {
    uni.$u.toast(msg);
  } else {
    uni.$u.toast("操作成功");
    getUser();
  }
};

// 上传头像 - 修复 H5 兼容性问题
const chooseAvatar = (e: any) => {
  fieldType.value = FieldType.AVATAR;

  // #ifdef MP-WEIXIN
  // 微信小程序使用官方头像选择
  if (e.detail?.avatarUrl) {
    console.log("avatarUrl: " + e.detail.avatarUrl);
    uploadAvatar(e.detail.avatarUrl);
    return;
  }
  // #endif

  // #ifndef MP-WEIXIN
  // H5 和 APP 使用 uni.chooseImage
  uni.chooseImage({
    count: 1,
    sizeType: ["compressed"], // 已经选择压缩类型
    sourceType: ["album", "camera"],
    success: (res) => {
      const tempFilePath = res.tempFilePaths[0];

      // #ifdef APP-PLUS || APP-HARMONY
      // 仅在 APP 环境使用 compressImage
      uni.compressImage({
        src: tempFilePath,
        quality: 80,
        width: 300,
        success: (compressRes) => {
          uploadAvatar(compressRes.tempFilePath);
        },
        fail: () => {
          // 压缩失败直接上传原图
          uploadAvatar(tempFilePath);
        },
      });
      // #endif

      // #ifdef H5
      // H5 环境直接上传(chooseImage 已经做了压缩)
      uploadAvatar(tempFilePath);
      // #endif
    },
    fail: (err) => {
      console.error("选择图片失败:", err);
      uni.$u.toast("选择图片失败");
    },
  });
  // #endif
};

// 上传头像
const chooseAvatar3 = (e: any) => {
  fieldType.value = FieldType.AVATAR;

  // #ifdef MP-WEIXIN
  // 微信小程序使用微信提供的头像选择
  if (e.detail.avatarUrl) {
    console.log("avatarUrl: " + e.detail.avatarUrl);
    uploadAvatar(e.detail.avatarUrl);
  }
  // #endif

  // #ifndef MP-WEIXIN
  // H5 和 APP 使用系统相册选择
  uni.chooseImage({
    count: 1,
    sizeType: ["compressed"],
    sourceType: ["album", "camera"],
    success: (res) => {
      const tempFilePath = res.tempFilePaths[0];
      uploadAvatar(tempFilePath);
    },
    fail: (err) => {
      console.error("选择图片失败:", err);
      uni.$u.toast("选择图片失败");
    },
  });
  // #endif
};

// 修改用户昵称
// 修改用户昵称
const changeNameConfirm = async () => {
  if (!newNickname.value || newNickname.value.trim() === "") {
    return uni.$u.toast("昵称不能为空");
  }

  if (newNickname.value.length > 10) {
    return uni.$u.toast("昵称长度不得超过十位数");
  }

  fieldType.value = FieldType.NICKNAME;
  await setUserInfoFun({ nickname: newNickname.value });
  showNickName.value = false;
};

// 上传头像
const uploadAvatar = (path: string) => {
  uni.showLoading({
    title: "正在上传中...",
    mask: true,
  });

  uploadImage(path)
    .then((res) => {
      console.log("res: " + JSON.stringify(res));
      uni.hideLoading();
      setUserInfoFun({ avatar: res.data?.fileUrl });
    })
    .catch((err) => {
      console.error("上传失败:", err);
      uni.hideLoading();
      uni.$u.toast("上传失败");
    });
};

// 退出登录处理
const handleLogout = () => {
  console.log("点击退出登录");
  showLogoutModal.value = true;
};

const handleRevoke = () => {
  showRevokeModal.value = true;
};

// 确认退出登录
const confirmLogout = async () => {
  try {
    uni.showLoading({
      title: "退出中...",
      mask: true,
    });

    // 清除 token
    // 清除用户信息
    userStore.logout();

    // 断开 WebSocket 连接（如果有）
    // webSocketManager?.disconnect?.();

    uni.hideLoading();

    uni.showToast({
      title: "退出成功",
      icon: "success",
      duration: 1500,
    });

    // 关闭弹窗
    showLogoutModal.value = false;

    // 延迟跳转，让用户看到提示
    setTimeout(() => {
      // 跳转到登录页或首页
      uni.reLaunch({
        url: "/packages/pages/login/login", // 根据你的实际登录页路径修改
      });
    }, 1500);
  } catch (error) {
    console.error("退出登录失败:", error);
    uni.hideLoading();
    uni.showToast({
      title: "退出失败，请重试",
      icon: "none",
    });
    showLogoutModal.value = false;
  }
};

// 确认用户注销
const confirmRevoke = async () => {
  if (isRevoking.value) return;
  try {
    isRevoking.value = true;
    uni.showLoading({
      title: "注销中...",
      mask: true,
    });

    await revokeUser();

    userStore.logout();
    showRevokeModal.value = false;

    uni.hideLoading();
    uni.showToast({
      title: "注销成功",
      icon: "success",
      duration: 1500,
    });

    setTimeout(() => {
      uni.reLaunch({
        url: "/packages/pages/login/login",
      });
    }, 1500);
  } catch (error: any) {
    console.error("用户注销失败:", error);
    uni.hideLoading();
    uni.showToast({
      title: error || "注销失败，请重试",
      icon: "none",
    });
  } finally {
    isRevoking.value = false;
  }
};

// 监听从裁剪页发布的事件，获得裁剪结果
// uni.$on("uAvatarCropper", (path) => {
//   uploadAvatar(path);
// });

onShow(async () => {
  getUser();

  //调用后端接口获取用户注销按钮开关状态
  await getVariableConfig("USER_REVOKE_BUTTON_SWITCH").then((res) => {
    if (res.code === 0 && res.data) {
      try {
        if (res.data === "ON") {
          revokeButtonDisabled.value = false;
        } else if (res.data === "OFF") {
          revokeButtonDisabled.value = true;
        }
      } catch (error) {
        // console.error("解析用户注销按钮开关状态失败:", error);
      }
    }
  });
});

onUnload(() => {
  //   uni.$off("uAvatarCropper");
});
</script>

<style lang="scss">
.header {
  width: 100%;

  .avatar-img {
    width: 120rpx;
    height: 120rpx;
    border-radius: 50%;
    object-fit: cover;
  }
}
.user-data-page {
  padding: 20rpx;

  // #ifdef H5
  @media screen and (min-width: 768px) {
    &.device-tablet,
    &.device-desktop {
      padding: 16px;
    }
  }
  // #endif
}

.item {
  margin-top: 2rpx;
  padding: 30rpx;
  background-color: #ffffff;

  .label {
    width: 150rpx;
  }

  .content {
    flex: 1;
    width: 80%;
  }
}

.logout-wrapper {
  padding: 0 30rpx;
  margin-top: 40rpx;
}

.revoke-section {
  margin-top: 40rpx;
  text-align: center;
}

.revoke-link {
  font-size: 14px;
  color: #3b82f6;
}

.item {
  margin-top: 2rpx;
  padding: 30rpx;
  background-color: #ffffff;

  .label {
    width: 150rpx;
  }

  .content {
    flex: 1;
    width: 80%;
  }

  .bind-phone-btn {
    padding: 8rpx 24rpx;
    border: 1rpx solid #f5b21b;
    border-radius: 50rpx;
    font-size: 24rpx;
    color: #f5b21b;
    background-color: transparent;
    white-space: nowrap;
    display: flex;
    align-items: center;
    justify-content: center;

    &:active {
      opacity: 0.7;
      background-color: rgba(245, 178, 27, 0.1);
    }
  }
}

/* 如果使用 u-popup 实现退出登录弹窗，添加以下样式 */
.logout-modal-content {
  width: 600rpx;
  padding: 50rpx;
  background-color: #fff;
  border-radius: 20rpx;
}

.nickname-modal {
  background: #ffffff;
  border-radius: 20rpx;
  overflow: hidden;
  display: flex;
  flex-direction: column;
  height: auto;
  max-height: 75vh;
  width: 640rpx !important;
  max-width: 92vw !important;
  min-width: 0 !important;
  box-sizing: border-box;
}

.mobile-code-input {
  display: flex;
  flex-direction: row;
  align-items: center;
  gap: 50rpx;
}

/* 新增验证码区域样式 */
.code-input-wrapper {
  display: flex;
  flex-direction: row;
  align-items: center;
  gap: 20rpx;
  width: 100%;
}

.code-form-item {
  flex: 1;
  min-width: 0; /* 防止 flex 子元素溢出 */
}

.code-btn-wrapper {
  flex-shrink: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  min-width: 176rpx;
  padding: 0 16rpx;
  height: 60rpx;
  background-color: #f5b21b;
  border-radius: 8rpx;
  border-left: 1rpx solid #e5e5e5;
  white-space: nowrap;

  &:active {
    opacity: 0.8;
  }
}

.code-text {
  font-size: 26rpx;
  color: #ffffff;
  line-height: 60rpx;
}

.captcha-input-wrapper {
  margin-top: 20rpx;
  display: flex;
  flex-direction: row;
  align-items: center;
  gap: 20rpx;
  width: 100%;
}

.captcha-image {
  flex-shrink: 0;
  width: 176rpx;
  height: 60rpx;
  border-radius: 8rpx;
  border: 1rpx solid #e5e5e5;
}

/* 弹窗 custom-class 圆角（与 detail.vue 同模式） */
/* 自绘 overlay 弹窗 */
.uc-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  z-index: 10075;
  display: flex;
  align-items: center;
  justify-content: center;
}

/* 遮罩层：铺满全屏，点击关闭 */
.uc-mask {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.5);
}

/* 弹窗内容：z-index 高于遮罩，脱离遮罩点击事件 */
.uc-modal {
  position: relative;
  z-index: 1;
  background: #ffffff;
  border-radius: 20rpx;
  overflow: hidden;
  display: flex;
  flex-direction: column;
  width: 680rpx;
  max-width: 92vw;
  box-sizing: border-box;
  margin-bottom: 50%;
}

/* 弹窗内容层 */
.user-modal-box {
  background: #ffffff;
  border-radius: 20rpx;
  overflow: hidden;
  display: flex;
  flex-direction: column;
  width: 680rpx;
  max-width: 92vw;
  box-sizing: border-box;
}

.user-modal-header {
  display: flex;
  flex-direction: row;
  align-items: center;
  justify-content: space-between;
  padding: 40rpx 40rpx 20rpx;
}

.user-modal-title {
  font-size: 36rpx;
  font-weight: bold;
  color: #333;
  flex: 1;
  text-align: center;
}

.user-modal-close {
  width: 60rpx;
  height: 60rpx;
  display: flex;
  align-items: center;
  justify-content: flex-end;
}

.user-modal-body {
  padding: 20rpx 40rpx 40rpx;
}

.user-modal-desc {
  font-size: 32rpx;
  text-align: center;
  color: #333;
  margin-bottom: 10rpx;
}

.user-modal-desc-sub {
  font-size: 28rpx;
  text-align: center;
  color: #999;
  margin-top: 10rpx;
}

.user-modal-footer {
  padding: 10rpx 40rpx 50rpx;
}

.user-modal-footer-btn {
  height: 80rpx;
  line-height: 80rpx;
  text-align: center;
  border-radius: 50rpx;
  font-size: 32rpx;
  background-color: #f5b21b;
  color: #fff;
  cursor: pointer;
  &:active {
    opacity: 0.8;
  }
}

.user-modal-actions {
  display: flex;
  gap: 20rpx;
  padding: 10rpx 40rpx 50rpx;
}

.user-modal-btn {
  flex: 1;
  height: 80rpx;
  line-height: 80rpx;
  text-align: center;
  border-radius: 50rpx;
  font-size: 32rpx;
  cursor: pointer;
  &:active {
    opacity: 0.8;
  }
}

.user-modal-btn-cancel {
  background-color: #f5f5f5;
  color: #666;
}

.user-modal-btn-confirm {
  background-color: #f5b21b;
  color: #fff;
}

.user-modal-btn-danger {
  background-color: #ef4444;
  color: #fff;
}
</style>
