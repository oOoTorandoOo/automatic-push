<template>
  <view
    class="register bg-white min-h-full flex flex-col items-center px-[40rpx] pt-[100rpx] box-border"
  >
    <view class="w-full">
      <view class="text-2xl font-medium mb-[60rpx]">注册新用户</view>
      <u-form borderBottom :label-width="150">
        <u-form-item label="手机号" borderBottom>
          <u-input
            class="flex-1"
            v-model="formData.mobile"
            :border="false"
            placeholder="请输入手机号码"
          />
        </u-form-item>
        <u-form-item label="图形码" borderBottom v-if="needImageCaptcha">
          <u-input
            class="flex-1"
            v-model="imageCaptcha.code"
            placeholder="请输入图形验证码"
            :border="false"
          />
          <image
            class="captcha-image"
            :src="imgSrc"
            mode="scaleToFill"
            @click="getVerifyImageCode"
          />
        </u-form-item>
        <u-form-item label="验证码" borderBottom>
          <u-input
            class="flex-1"
            v-model="formData.mobileCode"
            placeholder="请输入验证码"
            :border="false"
          />
          <view
            class="sms-code-btn"
            :class="{ disabled: smsCountdown > 0 || isSendingSms }"
            @tap.stop="sendSms"
          >
            <text class="sms-code-text" :class="{ active: formData.mobile }">
              {{ codeTips }}
            </text>
          </view>
        </u-form-item>

        <u-form-item label="新密码" borderBottom>
          <u-input
            class="flex-1"
            type="password"
            v-model="formData.password"
            placeholder="6-20位数字+字母或符号组合"
            :border="false"
          />
        </u-form-item>
        <u-form-item label="确认密码" borderBottom>
          <u-input
            class="flex-1"
            type="password"
            v-model="formData.password2"
            placeholder="再次输入新密码"
            :border="false"
          />
        </u-form-item>
      </u-form>
      <view class="mt-[100rpx]">
        <u-button
          type="primary"
          shape="circle"
          :custom-style="confirmButtonStyle"
          @click="handleConfirm"
        >
          确定
        </u-button>
      </view>
    </view>
  </view>
</template>

<script setup lang="ts">
import { register } from "@/api/account";
import { smsSend } from "@/api/app";
import { generateUUID } from "@/utils/uuid";
import { apiPath } from "@/api/xbg/config";
import { computed, onUnmounted, reactive, ref, watch } from "vue";

const codeTips = ref("获取验证码");
const smsCountdown = ref(0);
const isSendingSms = ref(false);
const verifyImageEnable = ref(true);
const imgSrc = ref("");
const imageCaptcha = reactive({
  randomStr: "",
  code: "",
});
const needImageCaptcha = computed(() => verifyImageEnable.value);
let smsCountdownTimer: ReturnType<typeof setInterval> | null = null;
const confirmButtonStyle = {
  backgroundColor: "#f5b21b !important",
  borderColor: "#f5b21b !important",
  color: "#ffffff !important",
  padding: "40rpx 0 !important",
};
const formData = reactive({
  mobile: "",
  mobileCode: "",
  password: "",
  password2: "",
});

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

const startSmsCountdown = (seconds = 60) => {
  if (smsCountdownTimer) {
    clearInterval(smsCountdownTimer);
    smsCountdownTimer = null;
  }

  smsCountdown.value = seconds;
  codeTips.value = `${seconds}秒后重新发送`;

  smsCountdownTimer = setInterval(() => {
    if (smsCountdown.value <= 1) {
      smsCountdown.value = 0;
      codeTips.value = "重新获取";
      if (smsCountdownTimer) {
        clearInterval(smsCountdownTimer);
        smsCountdownTimer = null;
      }
      return;
    }

    smsCountdown.value -= 1;
    codeTips.value = `${smsCountdown.value}秒后重新发送`;
  }, 1000);
};

const resetSmsCountdown = () => {
  if (smsCountdownTimer) {
    clearInterval(smsCountdownTimer);
    smsCountdownTimer = null;
  }
  smsCountdown.value = 0;
  codeTips.value = "获取验证码";
};

const sendSms = async () => {
  if (!formData.mobile || formData.mobile.length !== 11) {
    return uni.$u.toast("请输入正确的手机号");
  }
  if (smsCountdown.value > 0 || isSendingSms.value) {
    return uni.$u.toast("请稍后再试");
  }

  if (needImageCaptcha.value) {
    if (!imageCaptcha.code.trim()) {
      return uni.$u.toast("请输入图形验证码");
    }
    if (!imageCaptcha.randomStr) {
      getVerifyImageCode();
      return uni.$u.toast("验证码已刷新，请重新输入");
    }
  }

  isSendingSms.value = true;
  startSmsCountdown(60);
  try {
    let params: any = {
      mobile: formData.mobile,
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
  } catch (error: any) {
    resetSmsCountdown();
    if (needImageCaptcha.value) {
      imageCaptcha.code = "";
      getVerifyImageCode();
    }
    uni.$u.toast(error?.message || "发送失败，请重试");
  } finally {
    isSendingSms.value = false;
  }
};

onUnmounted(() => {
  if (smsCountdownTimer) {
    clearInterval(smsCountdownTimer);
    smsCountdownTimer = null;
  }
});

const handleConfirm = async () => {
  if (!formData.mobile) return uni.$u.toast("请输入手机号码");
  if (!formData.mobileCode) return uni.$u.toast("请输入手机号码");
  if (!formData.password) return uni.$u.toast("请输入密码");
  if (!formData.password2) return uni.$u.toast("请输入确认密码");
  if (formData.password != formData.password2)
    return uni.$u.toast("两次输入的密码不一致");
  const { code, msg } = await register(formData);

  if (code === 1) {
    uni.$u.toast(msg);
    if (msg.includes("手机号已注册")) {
      setTimeout(() => {
        //跳转到登陆页面
        uni.navigateTo({
          url:
            "/packages/pages/login/login" +
            "?mobile=" +
            formData.mobile +
            "&password=" +
            formData.password,
        });
      }, 1000);
    }
  } else {
    uni.$u.toast("注册成功");
    setTimeout(() => {
      //跳转到登陆页面
      uni.navigateTo({
        url:
          "/packages/pages/login/login" +
          "?mobile=" +
          formData.mobile +
          "&password=" +
          formData.password,
      });
    }, 1000);
  }
};
</script>

<style lang="scss">
page {
  height: 100%;
}

.sms-code-btn {
  flex-shrink: 0;
  min-width: 190rpx;
  margin-left: 24rpx;
  padding-left: 24rpx;
  border-left: 1px solid #e5e7eb;
  text-align: center;

  &.disabled {
    opacity: 0.7;
  }
}

.sms-code-text {
  font-size: 28rpx;
  color: #9ca3af;

  &.active {
    color: #f5b21b;
  }
}

.captcha-image {
  width: 190rpx;
  height: 64rpx;
  margin-left: 24rpx;
  border-radius: 10rpx;
  border: 1px solid #e5e7eb;
  flex-shrink: 0;
}
</style>
