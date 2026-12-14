<template>
  <view class="user-set">
    <navigator :url="`/packages2/pages/user_data/user_data`">
      <view class="item flex bg-white mt-[20rpx]">
        <u-avatar
          :src="getImageUrl(userInfo.appUser.avatar)"
          shape="square"
          :size="100"
        ></u-avatar>
        <view class="ml-[20rpx] flex flex-1 justify-between items-center">
          <view>
            <view class="mb-[15rpx] text-xl font-medium">{{
              userInfo.appUser.nickname
            }}</view>
            <view class="text-xs text-content"
              >账号：{{
                userInfo.appUser.mobile
                  ? userInfo.appUser.username
                  : "请绑定手机"
              }}</view
            >
          </view>
          <u-icon name="arrow-right" color="#666"></u-icon>
        </view>
      </view>
    </navigator>
    <view
      class="item bg-white mt-[20rpx] btn-border flex flex-1 justify-between"
      @click="handlePwd"
    >
      <view class="">登录密码</view>
      <u-icon name="arrow-right" color="#666"></u-icon>
    </view>
    <!-- #ifdef MP-WEIXIN || H5 -->
    <view
      v-if="isWeixin"
      class="flex justify-between flex-1 bg-white item"
      @click="bindWechatLock"
    >
      <view class="">绑定微信</view>
      <view class="flex justify-between">
        <view class="text-muted mr-[20rpx]">
          {{ userInfo.appUser.wxOpenid ? "已绑定" : "未绑定" }}
        </view>
        <u-icon
          v-if="userInfo.isBindWechat == 0"
          name="arrow-right"
          color="#666"
        ></u-icon>
      </view>
    </view>
    <!-- #endif -->
    <navigator
      :url="`/packages/pages/agreement/agreement?type=${AgreementEnum.PRIVACY}`"
    >
      <view
        class="item bg-white mt-[20rpx] btn-border flex flex-1 justify-between"
      >
        <view class="">隐私政策</view>
        <u-icon name="arrow-right" color="#666"></u-icon>
      </view>
    </navigator>
    <navigator
      :url="`/packages/pages/agreement/agreement?type=${AgreementEnum.SERVICE}`"
    >
      <view class="flex justify-between flex-1 bg-white item btn-border">
        <view class="">服务协议</view>
        <u-icon name="arrow-right" color="#666"></u-icon>
      </view>
    </navigator>
    <navigator url="/packages/pages/as_us/as_us">
      <view class="flex justify-between flex-1 bg-white item">
        <view class="">关于我们</view>
        <view class="flex justify-between">
          <view class="text-muted mr-[20rpx]">
            {{ appStore.config.version }}
          </view>
          <u-icon name="arrow-right" color="#666"></u-icon>
        </view>
      </view>
    </navigator>

    <view class="mt-[60rpx] mx-[26rpx]">
      <u-button type="primary" shape="circle" @click="logoutHandle">
        退出登录
      </u-button>
    </view>

    <u-action-sheet
      :list="list"
      v-model="show"
      @click="handleClick"
      :safe-area-inset-bottom="true"
    ></u-action-sheet>
  </view>
</template>

<script setup lang="ts">
import { mnpAuthBind, oaAuthBind } from "@/api/user";
import { onLoad, onShow } from "@dcloudio/uni-app";
import { ref, computed } from "vue";
import { useAppStore } from "@/stores/app";
import { useUserStore } from "@/stores/user";
import { AgreementEnum } from "@/enums/agreementEnums";
import { isWeixinClient } from "@/utils/client";
import wechatOa from "@/utils/wechat";
import { useLockFn } from "@/hooks/useLockFn";

const appStore = useAppStore();
const userStore = useUserStore();
const userInfo = computed(() => userStore.userInfo);
const list = ref([
  {
    text: "修改密码",
  },
  {
    text: "忘记密码",
  },
]);
const isWeixin = ref(true);
// #ifdef H5
isWeixin.value = isWeixinClient();
// #endif

const show = ref(false);

// 修改/忘记密码
const handleClick = (index: number) => {
  switch (index) {
    case 0:
      uni.navigateTo({
        url: "/packages/pages/change_password/change_password",
      });
      break;
    case 1:
      uni.navigateTo({ url: "/packages/pages/forget_pwd/forget_pwd" });
      break;
  }
};

const handlePwd = () => {
  if (!userInfo.value.hasPwd)
    return uni.navigateTo({
      url: "/packages/pages/change_password/change_password?type=set",
    });
  show.value = true;
};

// 退出登录
const logoutHandle = () => {
  uni.showModal({
    content: "是否退出登录？",
    confirmColor: "#f5b21b",
    success: ({ cancel }) => {
      if (cancel) return;
      uni.redirectTo({ url: "/packages/pages/login/login" });
    },
  });
};

const bindWechat = async () => {
  if (userInfo.value.isBindWechat) return;
  try {
    uni.showLoading({
      title: "请稍后...",
    });
    // #ifdef MP-WEIXIN
    const { code }: any = await uni.login({
      provider: "weixin",
    });
    await mnpAuthBind({
      code: code,
    });

    uni.$u.toast("绑定成功");
    //#endif
    // #ifdef H5
    if (isWeixin.value) {
      wechatOa.getUrl();
    }
    // #endif
    await userStore.getUser();
    uni.hideLoading();
  } catch (e) {
    uni.hideLoading();
    uni.$u.toast(e);
  }
};
const { lockFn: bindWechatLock } = useLockFn(bindWechat);

onShow(() => {
  userStore.getUser();
});
onLoad(async (options) => {
  // #ifdef H5
  const { code } = options;
  if (!isWeixin.value) return;
  if (code) {
    uni.showLoading({
      title: "请稍后...",
    });
    try {
      await oaAuthBind({ code });
      uni.$u.toast("绑定成功");
      await userStore.getUser();
    } catch (error) {
      uni.$u.toast("绑定失败");
    }
    //用于清空code
    uni.redirectTo({
      url: "/packages2/pages/user_set/user_set",
    });
  }
  // #endif
});

const { getImageUrl } = useAppStore();
</script>

<style lang="scss" scoped>
.user-set {
  .item {
    padding: 30rpx;
  }

  .btn-border {
    border-bottom: 2rpx solid #f8f8f8;
  }
}
</style>
