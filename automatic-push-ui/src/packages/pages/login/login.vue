<template>
  <view class="login-container">
    <!-- 安全区域适配 -->
    <view class="status-bar" :style="{ height: statusBarHeight + 'px' }"></view>

    <!-- #ifdef APP-PLUS || APP-HARMONY -->
    <!-- <view class="app-home-entry" @click="goHome">
      <u-icon name="home" color="#1f2937" size="20"></u-icon>
    </view> -->
    <!-- #endif -->

    <!-- 主要内容 -->
    <view class="main-content">
      <!-- Logo和标题区域 -->
      <view class="header-section">
        <view class="logo-container">
          <image
            class="logo-image"
            src="@/static/images/logo/logo.png"
            mode="aspectFit"
          />
        </view>
        <view class="app-title">{{ appName }}</view>
        <view class="app-subtitle">专业量化学习平台</view>
      </view>

      <!-- H5 登录表单 -->
      <view
        class="form-section"
        v-if="
          clientScene === ClientSceneEnum.H5 ||
          (clientScene === ClientSceneEnum.APP && showTraditionalLogin)
        "
      >
        <!-- 登录方式切换 -->
        <view class="login-tabs">
          <view
            class="tab-item"
            :class="{ active: loginWay === LoginWayEnum.ACCOUNT }"
            @click="switchToAccount"
          >
            账号登录
          </view>
          <view
            class="tab-item"
            :class="{ active: loginWay === LoginWayEnum.MOBILE }"
            @click="switchToMobile"
          >
            验证码登录
          </view>
        </view>

        <!-- 账号密码登录 -->
        <view class="login-form" v-if="loginWay === LoginWayEnum.ACCOUNT">
          <view class="input-group">
            <view class="input-item">
              <u-icon name="account" color="#6b7280" size="18"></u-icon>
              <input
                class="form-input"
                v-model="formData.username"
                placeholder="手机号/账号"
                :placeholder-style="placeholderStyle"
              />
            </view>
            <view class="input-item">
              <u-icon name="lock" color="#6b7280" size="18"></u-icon>
              <input
                class="form-input"
                v-model="formData.password"
                type="password"
                placeholder="密码"
                :placeholder-style="placeholderStyle"
              />
            </view>
          </view>
        </view>

        <!-- 手机验证码登录 -->
        <view class="login-form" v-if="loginWay === LoginWayEnum.MOBILE">
          <view class="input-group">
            <view class="input-item">
              <u-icon name="phone" color="#6b7280" size="18"></u-icon>
              <input
                class="form-input"
                v-model="formData.mobile"
                type="number"
                maxlength="11"
                placeholder="手机号码"
                :placeholder-style="placeholderStyle"
              />
            </view>
            <view class="input-item" v-if="needImageCaptcha">
              <u-icon name="photo" color="#6b7280" size="18"></u-icon>
              <input
                class="form-input flex-1"
                v-model="imageCaptcha.code"
                placeholder="请输入图形验证码"
                :placeholder-style="placeholderStyle"
              />
              <image
                class="captcha-image"
                :src="imgSrc"
                mode="scaleToFill"
                @click="getVerifyImageCode"
              />
            </view>
            <view class="input-item">
              <u-icon name="chat" color="#6b7280" size="18"></u-icon>
              <input
                class="form-input flex-1"
                v-model="formData.code"
                placeholder="验证码"
                :placeholder-style="placeholderStyle"
              />
              <view
                class="send-code-btn"
                :class="{ disabled: smsCountdown > 0 }"
                @tap.stop="sendSms"
              >
                <u-verification-code
                  ref="uCodeRef"
                  :seconds="60"
                  @change="codeChange"
                  change-text="x秒后重新发送"
                />
                <text class="code-text" :class="{ active: formData.mobile }">
                  {{ codeTips }}
                </text>
              </view>
            </view>
          </view>
        </view>

        <!-- 登录按钮 -->
        <view class="login-btn-container">
          <view
            class="login-btn"
            :class="{ disabled: !canLogin }"
            @click="handleLogin(formData.scene)"
          >
            登录
          </view>
        </view>

        <!-- 注册链接 -->
        <view class="register-section">
          <navigator url="/packages/pages/register/register" hover-class="none">
            <text class="register-link">还没有账号？立即注册</text>
          </navigator>
        </view>

        <!-- APP端添加返回一键登录（仅开关开启时显示） -->
        <!-- #ifdef APP-PLUS || APP-HARMONY -->
        <view
          class="switch-login-btn"
          @click="showTraditionalLogin = false"
          v-if="showTraditionalLogin && thirdLoginEnabled"
        >
          <text class="switch-text">返回一键登录</text>
        </view>
        <!-- #endif -->
      </view>

      <!-- 微信小程序一键登录 -->
      <!-- #ifdef MP-WEIXIN -->
      <view
        class="form-section quick-login"
        v-if="clientScene === ClientSceneEnum.MP"
      >
        <view class="quick-login-title">手机号快捷登录</view>
        <view class="quick-login-desc">
          点击授权即可快速获取手机号完成登录
        </view>
        <!-- ✅ 未勾选协议时显示普通按钮 -->
        <view
          v-if="!isCheckAgreement"
          class="quick-login-btn mp disabled"
          @click="showAgreementTip"
        >
          一键获取手机号登录
        </view>

        <!-- ✅ 勾选协议后显示授权按钮 -->
        <button
          v-else
          class="quick-login-btn mp"
          open-type="getPhoneNumber"
          @getphonenumber="handleMpPhoneLogin"
        >
          一键获取手机号登录
        </button>
      </view>
      <!-- #endif -->

      <!-- APP 一键登录（受开关控制） -->
      <!-- #ifdef APP-PLUS || APP-HARMONY -->
      <view
        class="form-section quick-login"
        v-if="
          clientScene === ClientSceneEnum.APP &&
          !showTraditionalLogin &&
          thirdLoginEnabled
        "
      >
        <view class="quick-login-title">本机号码一键登录</view>
        <view class="quick-login-desc"> 认证本机号码即可完成快速登录 </view>
        <view
          class="quick-login-btn app"
          :class="{ disabled: !isSupportUniverify }"
          @click="handleAppPhoneLogin"
        >
          本机号码一键登录
        </view>
        <view class="quick-login-tips" v-if="!isSupportUniverify">
          当前设备暂不支持一键登录，请尝试其他方式
        </view>
        <!-- 添加切换按钮 -->
        <view class="switch-login-btn" @click="showTraditionalLogin = true">
          <text class="switch-text">使用账号密码登录</text>
        </view>
      </view>
      <!-- #endif -->

      <!-- 第三方登录区域 -->
      <view class="third-party-section" v-if="showThirdPartyLogin">
        <view class="divider">
          <view class="divider-line"></view>
          <text class="divider-text">其他登录方式</text>
          <view class="divider-line"></view>
        </view>

        <view class="third-party-list">
          <!-- 微信登录 -->
          <!-- #ifdef MP-WEIXIN -->
          <view class="third-party-item" @click="wxLogin" v-if="isWeixin">
            <view class="third-party-icon wechat-icon">
              <text class="iconfont icon-weixin"></text>
            </view>
          </view>
          <!-- #endif -->


          <!-- #ifdef APP-HARMONY -->
          <view class="third-party-item" @click="huaweiLogin">
            <view class="third-party-icon huawei-icon">
              <text class="iconfont icon-huawei"></text>
            </view>
          </view>
          <!-- #endif -->

          <!-- #ifdef APP-PLUS || APP-HARMONY -->
          <!-- 微信App登录 -->
          <view class="third-party-item" @click="wechatAppLogin">
            <view class="third-party-icon wechat-icon">
              <text class="iconfont icon-weixin"></text>
            </view>
          </view>

          <!-- QQ登录
          <view class="third-party-item" @click="qqLogin">
            <view class="third-party-icon qq-icon">
              <text class="iconfont icon-QQdenglu"></text>
            </view>
          </view>
           -->

          <!-- 苹果登录 -->
          <view class="third-party-item" @click="appleLogin" v-if="isIOS">
            <view class="third-party-icon apple-icon">
              <text class="iconfont icon-apple"></text>
            </view>
          </view>
          <!-- #endif -->

          <!-- #ifdef H5 -->
          <!-- 微信H5登录 -->
          <view class="third-party-item" @click="wechatH5Login" v-if="isWeixin">
            <view class="third-party-icon wechat-icon">
              <text class="iconfont icon-weixin"></text>
            </view>
          </view>
          <!-- #endif -->
        </view>
      </view>

      <!-- 用户协议 -->
      <view class="agreement-section">
        <view class="agreement-container" @click="toggleAgreement">
          <view class="custom-checkbox" :class="{ checked: isCheckAgreement }">
            <u-icon
              v-if="isCheckAgreement"
              name="checkmark"
              color="#ffffff"
              size="12"
            ></u-icon>
          </view>
          <view class="agreement-text">
            已阅读并同意
            <text
              class="agreement-link"
              @click.stop="navigateToAgreement('service')"
            >
              《服务协议》
            </text>
            和
            <text
              class="agreement-link"
              @click.stop="navigateToAgreement('privacy')"
            >
              《隐私协议》
            </text>
          </view>
        </view>
      </view>
    </view>

    <!-- 租户选择弹窗 -->
    <!-- <u-action-sheet
      :list="tenantList"
      title="选择租户"
      v-model="showTenantList"
      :safe-area-inset-bottom="true"
      @click="handleTenantClick"
    ></u-action-sheet> -->

    <!-- 微信小程序授权弹窗 -->
    <mplogin-popup
      v-model:show="showLoginPopup"
      :logo="websiteConfig.logo"
      :title="appName"
      @update="handleUpdateUser"
    />

    <view v-if="showLongToast" class="long-toast-wrapper">
      <text class="long-toast-text">{{ longToastMessage }}</text>
    </view>
  </view>
</template>

<script setup lang="ts">
import {
  mobileLogin,
  accountLogin,
  mnpLogin,
  appLogin,
  getMiniPhone,
  appleLoginApi,
  huaweiLoginApi,
  wechatAppLoginApi,
  wechatH5LoginApi,
} from "@/api/account";
import { smsSend, queryTenantList, getVariableConfig } from "@/api/app";
import { getUserCenter, userEdit } from "@/api/user";
import { useLockFn } from "@/hooks/useLockFn";
import { useAppStore } from "@/stores/app";
import { useUserStore } from "@/stores/user";
import cache from "@/utils/cache";
import { isWeixinClient } from "@/utils/client";
import { generateUUID } from "@/utils/uuid";
import { apiPath } from "@/api/xbg/config";
import { onHide, onLoad, onShow } from "@dcloudio/uni-app";
import { computed, onUnmounted, reactive, ref, shallowRef, watch } from "vue";

enum LoginTypeEnum {
  MOBILE = "mobile",
  ACCOUNT = "account",
}

enum LoginWayEnum {
  ACCOUNT = 1,
  MOBILE = 2,
}

enum ClientSceneEnum {
  H5 = "H5",
  MP = "MP",
  APP = "APP",
}

// 响应式数据
const isWeixin = ref(false);
const isIOS = ref(false);
const showLoginPopup = ref(false);
const showTenantList = ref(false);
const loginWay = ref<LoginWayEnum>(LoginWayEnum.ACCOUNT);
const codeTips = ref("获取验证码");
const smsCountdown = ref(0);
const isCheckAgreement = ref(false); // 默认选中
const agreementInteractive = ref(true);
let ignoreAgreementTapUntil = 0;
const loginData = ref<any>({});
const statusBarHeight = ref(0);
const isSupportUniverify = ref(false);
const clientScene = ref<ClientSceneEnum>(ClientSceneEnum.H5);
// 第三方/一键登录开关（由后端 THIRD_LOGIN_CONTROL 变量控制）
const thirdLoginEnabled = ref(false);
const verifyImageEnable = ref(true);
const imgSrc = ref("");
const imageCaptcha = reactive({
  randomStr: "",
  code: "",
});
const needImageCaptcha = computed(() => verifyImageEnable.value);

// 调用图形证码进行校验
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

// #ifdef MP-WEIXIN
clientScene.value = ClientSceneEnum.MP;
// #endif

// #ifdef APP-PLUS || APP-HARMONY
clientScene.value = ClientSceneEnum.APP;
// #endif

// 改为统一声明，根据 clientScene 和开关动态设置
// 开关关闭时 APP 也直接展示传统登录表单
const showTraditionalLogin = ref(
  clientScene.value !== ClientSceneEnum.APP || !thirdLoginEnabled.value
);

// 获取状态栏高度
const getSystemInfo = () => {
  const systemInfo = uni.getWindowInfo();
  statusBarHeight.value = systemInfo.statusBarHeight || 0;

  // #ifdef APP-PLUS || APP-HARMONY
  const systemDeviceInfo = uni.getDeviceInfo();
  isIOS.value = systemDeviceInfo.platform === "ios";
  // #endif
};

// #ifdef H5
isWeixin.value = isWeixinClient();
// #endif

const userStore = useUserStore();
const appStore = useAppStore();
const websiteConfig = computed(() => appStore.getWebsiteConfig);
const appName = computed(() => appStore.getAppName);
const uCodeRef = shallowRef();

const formData = reactive({
  scene: LoginTypeEnum.ACCOUNT,
  username: "",
  password: "",
  code: "",
  mobile: "",
});

const tenantList = ref([]);
const showLongToast = ref(false);
const longToastMessage = ref("");
let longToastTimer: ReturnType<typeof setTimeout> | null = null;
let smsCountdownTimer: ReturnType<typeof setInterval> | null = null;
const LOGIN_TIMEOUT_MS = 5000;

const withTimeout = async <T>(
  promise: Promise<T>,
  timeoutMs: number,
  timeoutMessage: string
): Promise<T> => {
  let timer: ReturnType<typeof setTimeout> | null = null;

  const timeoutPromise = new Promise<never>((_, reject) => {
    timer = setTimeout(() => {
      reject(new Error(timeoutMessage));
    }, timeoutMs);
  });

  try {
    return await Promise.race([promise, timeoutPromise]);
  } finally {
    if (timer) {
      clearTimeout(timer);
    }
  }
};

const showLoginErrorMessage = (message: string) => {
  const finalMessage = message || "登录失败";

  // Toast 在部分端对长文本会截断，长提示改为无阻塞的自定义浮层。
  if (finalMessage.length > 10 || finalMessage.includes("超时")) {
    longToastMessage.value = finalMessage;
    showLongToast.value = true;

    if (longToastTimer) {
      clearTimeout(longToastTimer);
    }

    longToastTimer = setTimeout(() => {
      showLongToast.value = false;
      longToastTimer = null;
    }, 2600);
    return;
  }

  uni.showToast({
    title: finalMessage,
    icon: "none",
    duration: 2000,
  });
};

// 计算属性
const placeholderStyle = "color: #9ca3af; font-size: 16px;";

const canLogin = computed(() => {
  if (loginWay.value === LoginWayEnum.ACCOUNT) {
    return formData.username && formData.password && isCheckAgreement.value;
  } else {
    return formData.mobile && formData.code && isCheckAgreement.value;
  }
});

const showThirdPartyLogin = computed(() => {
  if (clientScene.value === ClientSceneEnum.H5) {
    return isWeixin.value;
  }
  if (clientScene.value === ClientSceneEnum.APP) {
    // APP 下受开关控制
    // return thirdLoginEnabled.value;
    return true;
  }
  return false;
});

// 切换登录方式的方法
const switchToAccount = () => {
  loginWay.value = LoginWayEnum.ACCOUNT;
  formData.scene = LoginTypeEnum.ACCOUNT;
  clearForm();
};

const switchToMobile = () => {
  loginWay.value = LoginWayEnum.MOBILE;
  formData.scene = LoginTypeEnum.MOBILE;
  clearForm();
};

const clearForm = () => {
  formData.username = "";
  formData.password = "";
  formData.mobile = "";
  formData.code = "";
};

// 其他方法保持不变...
// ...existing code...
const getTenantList = async () => {
  try {
    const { data } = await queryTenantList();
    tenantList.value = data.map((item: any) => ({
      text: item.name,
      id: item.id,
      subText: cache.getTenant() === item.id ? "当前" : "",
    }));
  } catch (error) {
    console.error("获取租户列表失败:", error);
  }
};

// const handleTenantClick = (index: number) => {
//   const tenant = tenantList.value[index];
//   cache.set("tenantId", tenant.id);
//   uni.showToast({
//     title: `已切换到：${tenant.text}`,
//     icon: "success",
//   });
// };

const codeChange = (text: string) => {
  codeTips.value = text;
};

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

const sendSms = async () => {
  if (!formData.mobile || formData.mobile.length !== 11) {
    uni.showToast({
      title: "请输入正确的手机号",
      icon: "none",
    });
    return;
  }

  const codeRef = uCodeRef.value as
    | { canGetCode?: boolean; start?: () => void }
    | undefined;

  if (!codeRef) {
    uni.showToast({
      title: "请稍后重试",
      icon: "none",
    });
    return;
  }

  if (smsCountdown.value > 0 || codeRef.canGetCode === false) {
    uni.showToast({
      title: "请稍后再试",
      icon: "none",
    });
    return;
  }

  if (needImageCaptcha.value) {
    if (!imageCaptcha.code.trim()) {
      uni.showToast({
        title: "请输入图形验证码",
        icon: "none",
      });
      return;
    }
    if (!imageCaptcha.randomStr) {
      getVerifyImageCode();
      uni.showToast({
        title: "验证码已刷新，请重新输入",
        icon: "none",
      });
      return;
    }
  }

  try {
    let params: any = {
      mobile: formData.mobile,
      code: imageCaptcha.code.trim(),
      randomStr: imageCaptcha.randomStr,
    };
    const result = await smsSend(params);
    if (result.code === 0) {
      uni.showToast({
        title: "验证码已发送",
        icon: "success",
      });
      codeRef.start?.();
      startSmsCountdown(60);
    } else {
      if (needImageCaptcha.value) {
        imageCaptcha.code = "";
        getVerifyImageCode();
      }
      throw new Error(result.msg || "发送失败，请重试");
    }
  } catch (error: any) {
    if (needImageCaptcha.value) {
      imageCaptcha.code = "";
      getVerifyImageCode();
    }
    uni.showToast({
      title: error?.message || "发送失败，请重试",
      icon: "none",
    });
  }
};

onUnmounted(() => {
  if (smsCountdownTimer) {
    clearInterval(smsCountdownTimer);
    smsCountdownTimer = null;
  }
});

const toggleAgreement = () => {
  if (!agreementInteractive.value || Date.now() < ignoreAgreementTapUntil) return;
  isCheckAgreement.value = !isCheckAgreement.value;
};

const navigateToAgreement = (type: string) => {
  if (type == "service") {
    uni.navigateTo({
      url: `/packages/pages/agreement/service_agreement`,
    });
    return;
  } else if (type == "privacy") {
    uni.navigateTo({
      url: `/packages/pages/agreement/privacy_agreement`,
    });
    return;
  }
};

const goHome = () => {
  uni.reLaunch({
    url: "/pages/select/index",
  });
};

const loginFun = async (scene: LoginTypeEnum) => {
  let errorMsg = "";
  try {
    if (!isCheckAgreement.value) {
      uni.showToast({
        title: "请同意服务协议和隐私协议",
        icon: "none",
      });
      return;
    }

    if (scene === LoginTypeEnum.ACCOUNT) {
      if (!formData.username) {
        uni.showToast({
          title: "请输入账号或手机号",
          icon: "none",
        });
        return;
      }
      if (!formData.password) {
        uni.showToast({
          title: "请输入密码",
          icon: "none",
        });
        return;
      }
    }

    if (scene === LoginTypeEnum.MOBILE) {
      if (!formData.mobile) {
        uni.showToast({
          title: "请输入手机号码",
          icon: "none",
        });
        return;
      }
      if (!formData.code) {
        uni.showToast({
          title: "请输入验证码",
          icon: "none",
        });
        return;
      }
    }

    uni.showLoading({
      title: "登录中...",
    });

    let data;
    switch (scene) {
      case LoginTypeEnum.MOBILE:
        data = await withTimeout(
          mobileLogin(formData),
          LOGIN_TIMEOUT_MS,
          "登录超时，请检查网络后重试"
        );
        break;
      default:
        data = await withTimeout(
          accountLogin(formData),
          LOGIN_TIMEOUT_MS,
          "登录超时，请检查网络后重试"
        );
        break;
    }
    // console.log("登录结果:", JSON.stringify(data));
    if (data) {
      await withTimeout(
        loginHandle(data),
        LOGIN_TIMEOUT_MS,
        "登录处理中超时，请重试"
      );
    }
  } catch (error: any) {
    // console.log("登录异常结果:", error);
    let errorMsg = error?.message || error || "";
    //只要app登陆失败，提示用户账号已注销
    // #ifdef APP-PLUS || APP-HARMONY
    if (error === "用户帐号已被锁定") {
      errorMsg = "该账号已注销";
    }
    // #endif
    if (LoginTypeEnum.MOBILE === scene) {
      errorMsg = "验证码验证失败";
    }
    showLoginErrorMessage(errorMsg || "登录失败");
  } finally {
    uni.hideLoading();
  }
};

const loginHandle = async (data: any) => {
  try {
    const { access_token } = data;
    userStore.login(access_token);
    await withTimeout(
      userStore.getUser(),
      LOGIN_TIMEOUT_MS,
      "获取用户信息超时，请重试"
    );

    uni.showToast({
      title: "登录成功",
      icon: "success",
    });

    setTimeout(() => {
      uni.reLaunch({
        url: "/pages/select/index",
      });
    }, 1500);
  } catch (error) {
    uni.showToast({
      title: data.msg,
      icon: "none",
    });
    throw error;
  }
};

const { lockFn: handleLogin } = useLockFn(loginFun);

// 微信小程序一键获取手机号登录
const { lockFn: handleMpPhoneLogin } = useLockFn(async (event: any) => {
  //   if (!isCheckAgreement.value) {
  //     uni.showToast({
  //       title: "请同意服务协议和隐私协议",
  //       icon: "none",
  //     });
  //     return;
  //   }

  // #ifdef MP-WEIXIN
  const detail = event?.detail || {};
  const { errMsg, iv, encryptedData, code: phoneCode } = detail;

  if (errMsg !== "getPhoneNumber:ok") {
    uni.showToast({
      title: "授权失败，请重试",
      icon: "none",
    });
    return;
  }

  if (!phoneCode && (!iv || !encryptedData)) {
    uni.showToast({
      title: "未获取到有效的手机号信息",
      icon: "none",
    });
    return;
  }

  try {
    uni.showLoading({
      title: "登录中...",
    });

    const { code: loginCode }: any = await uni.login({
      provider: "weixin",
    });

    const payload: Record<string, any> = { loginCode };
    if (phoneCode) {
      payload.phoneCode = phoneCode;
    }
    if (iv && encryptedData) {
      payload.iv = iv;
      payload.encryptedData = encryptedData;
    }
    //获取手机号，与openid绑定登录
    const phoneData = await getMiniPhone(payload.phoneCode);
    // console.log("获取到的手机号:", JSON.stringify(phoneData));
    if (phoneData.code == 0) {
      formData.mobile = phoneData.data.phoneNumber;
    }
    //获取openid，登录,同时绑定手机号
    const data = await mnpLogin(formData.mobile + "|" + loginCode);
    // console.log("小程序一键登录结果:", JSON.stringify(data));
    if (data) {
      loginHandle(data);
    }
  } catch (error: any) {
    uni.hideLoading();
    uni.showToast({
      title: error?.message || "登录失败",
      icon: "none",
    });
  }
  // #endif
});

// APP 一键登录预处理
const prepareAppUniverify = async () => {
  // #ifdef APP-PLUS || APP-HARMONY
  try {
    await uni.preLogin({
      provider: "univerify",
    });
    isSupportUniverify.value = true;
  } catch (error) {
    isSupportUniverify.value = false;
    console.warn("预登录失败:", error);
  }
  // #endif
};

// APP 一键手机号登录
const { lockFn: handleAppPhoneLogin } = useLockFn(async () => {
  if (!isCheckAgreement.value) {
    uni.showToast({
      title: "请同意服务协议和隐私协议",
      icon: "none",
    });
    return;
  }

  // #ifdef APP-PLUS || APP-HARMONY
  if (!isSupportUniverify.value) {
    uni.showToast({
      title: "暂不支持一键登录，请使用其他方式",
      icon: "none",
    });
    return;
  }

  try {
    uni.showLoading({
      title: "登录中...",
    });

    const res: any = await uni.login({
      provider: "univerify",
      univerifyStyle: {
        authButton: {
          title: "本机号码一键登录",
        },
        privacyTerms: {
          defaultCheckBoxState: true,
        },
      },
    });

    const { authResult } = res || {};
    if (!authResult) {
      uni.hideLoading();
      uni.showToast({
        title: "未获取到授权信息",
        icon: "none",
      });
      return;
    }

    const data = await appLogin(authResult);
    // console.log("一键登录结果:", JSON.stringify(data));
    if (data) {
      loginHandle(data);
    }
  } catch (error: any) {
    uni.hideLoading();
    const message = error?.message || error?.errMsg || "";
    if (message.includes("30002") || message.includes("cancel")) {
      uni.showToast({
        title: "已取消登录",
        icon: "none",
      });
    } else {
      uni.showToast({
        title: message || "登录失败",
        icon: "none",
      });
    }
  } finally {
    (uni as any).closeAuthView?.();
    await prepareAppUniverify();
  }
  // #endif
});

// 第三方登录方法
const { lockFn: wxLogin } = useLockFn(async () => {
  try {
    if (!isCheckAgreement.value) {
      uni.showToast({
        title: "请同意服务协议和隐私协议",
        icon: "none",
      });
      return;
    }

    // #ifdef MP-WEIXIN
    uni.showLoading({
      title: "微信登录中...",
    });

    const { code }: any = await uni.login({
      provider: "weixin",
    });
    // console.log("微信小程序登录code:", code);

    const data = await mnpLogin(code);
    loginData.value = data;
    const { access_token } = data;

    userStore.login(access_token);
    const res = await getUserCenter();

    if (!res.data.appUser.nickname) {
      uni.hideLoading();
      userStore.temToken = access_token;
      showLoginPopup.value = true;
      return;
    }

    loginHandle(data);
    // #endif
  } catch (error: any) {
    uni.hideLoading();
    uni.showToast({
      title: error.message || "登录失败",
      icon: "none",
    });
  }
});

// APP微信登录
const { lockFn: wechatAppLogin } = useLockFn(async () => {
  try {
    if (!isCheckAgreement.value) {
      uni.showToast({
        title: "请同意服务协议和隐私协议",
        icon: "none",
      });
      return;
    }

    // #ifdef APP-PLUS || APP-HARMONY
    uni.showLoading({
      title: "微信登录中...",
    });

    const timeoutPromise = new Promise<never>((_, reject) => {
      setTimeout(() => {
        reject(new Error("微信登录超时，请重试"));
      }, 10000);
    });

    const res: any = await Promise.race([
      uni.login({
        provider: "weixin",
        onlyAuthorize: true,
      }),
      timeoutPromise,
    ]);

    console.log("微信登录结果:", JSON.stringify(res));
    const loginOk = /login:ok|auth:ok/i.test(String(res?.errMsg || ""));
    if (!loginOk) {
      uni.hideLoading();
      uni.showToast({
        title: "微信登录失败，请重试",
        icon: "none",
      });
      return;
    }

    const code = String(
      res?.authResult?.code || res?.code || res?.result?.code || ""
    ).trim();
    if (!code) {
      uni.hideLoading();
      uni.showToast({
        title: "未获取到微信授权信息，请重试",
        icon: "none",
      });
      return;
    }

    const data = await Promise.race([
      wechatAppLoginApi({ code }),
      new Promise<never>((_, reject) => {
        setTimeout(() => {
          reject(new Error("微信登录超时，请重试"));
        }, 10000);
      }),
    ]);

    if (data) {
      await loginHandle(data);
    }
    // #endif
  } catch (error: any) {
    uni.hideLoading();
    const msg = error?.errMsg || error?.message || "";
    if (msg.includes("cancel") || msg.includes("auth deny")) {
      uni.showToast({
        title: "已取消登录",
        icon: "none",
      });
    } else {
      uni.showToast({
        title: error?.message || "微信登录失败",
        icon: "none",
      });
    }
  }
});

// QQ登录
const qqLogin = async () => {
  try {
    if (!isCheckAgreement.value) {
      uni.showToast({
        title: "请同意服务协议和隐私协议",
        icon: "none",
      });
      return;
    }

    // #ifdef APP-PLUS
    uni.showLoading({
      title: "QQ登录中...",
    });

    const res = await uni.login({
      provider: "qq",
      onlyAuthorize: true,
    });

    // console.log("QQ登录结果:", res);
    uni.hideLoading();
    uni.showToast({
      title: "QQ登录功能开发中",
      icon: "none",
    });
    // #endif
  } catch (error: any) {
    uni.hideLoading();
    uni.showToast({
      title: "QQ登录失败",
      icon: "none",
    });
  }
};

// 华为账号登录（仅鸿蒙）
const { lockFn: huaweiLogin } = useLockFn(async () => {
  if (!isCheckAgreement.value) {
    uni.showToast({
      title: "请同意服务协议和隐私协议",
      icon: "none",
    });
    return;
  }

  // #ifdef APP-HARMONY
  uni.showLoading({
    title: "华为账号登录中...",
  });
  try {
    const loginRes: any = await uni.login({
      provider: "huawei",
    });
    const authorizationCode = String(loginRes?.code || "").trim();
    const unionID = String(loginRes?.unionID || "").trim();
    console.log("华为授权码:", authorizationCode);
    console.log("华为登录结果:", JSON.stringify(loginRes));
    if (!authorizationCode) {
      uni.hideLoading();
      uni.showToast({
        title: "未获取到华为授权码，请重试",
        icon: "none",
      });
      return;
    }
    const data = await huaweiLoginApi({
      authorizationCode,
    });
    if (data) {
      await loginHandle(data);
    }
  } catch (error: any) {
    uni.hideLoading();
    const msg = error?.errMsg || error?.message || "";
    if (msg.includes("cancel") || msg.includes("取消")) {
      uni.showToast({
        title: "已取消登录",
        icon: "none",
      });
    } else {
      uni.showToast({
        title: msg || "华为账号登录失败",
        icon: "none",
      });
    }
  } finally {
    uni.hideLoading();
  }
  // #endif
});

// 苹果登录
const { lockFn: appleLogin } = useLockFn(async () => {
  if (!isCheckAgreement.value) {
    uni.showToast({
      title: "请同意服务协议和隐私协议",
      icon: "none",
    });
    return;
  }

  // #ifdef APP-PLUS || APP-HARMONY
  uni.showLoading({
    title: "Apple登录中...",
  });

  try {
    const res: any = await uni.login({
      provider: "apple",
      onlyAuthorize: true,
    });
    // console.log("Apple登录结果:", JSON.stringify(res));

    const { user, identityToken, email, fullName, realUserStatus } =
      res.appleInfo || {};

    if (res.errMsg !== "login:ok" || !identityToken) {
      uni.showToast({
        title: "未获取到授权信息，请重试",
        icon: "none",
      });
      return;
    }

    // 首次授权时苹果会返回姓名和邮箱，后续不再返回，需在此时持久化
    const givenName = fullName?.givenName || "";
    const familyName = fullName?.familyName || "";
    const nickname = `${givenName}${familyName}`.trim();
    // const email = userInfo?.email || "";

    const data = await appleLoginApi({ identityToken, user, nickname, email });
    console.log("Apple登录结果:", JSON.stringify(data));
    if (data) {
      await loginHandle(data);
    }
  } catch (error: any) {
    const msg = error?.errMsg || error?.message || "";
    // 用户主动取消授权
    if (
      msg.includes("cancel") ||
      msg.includes("12501") ||
      msg.includes("1001")
    ) {
      uni.showToast({
        title: "已取消登录",
        icon: "none",
      });
    } else {
      uni.showToast({
        title: "Apple登录失败，请重试",
        icon: "none",
      });
    }
  } finally {
    uni.hideLoading();
  }
  // #endif
});

// H5微信登录 - 前端直接拼接授权URL
const wechatH5Login = async () => {
  try {
    if (!isCheckAgreement.value) {
      uni.showToast({
        title: "请同意服务协议和隐私协议",
        icon: "none",
      });
      return;
    }

    // #ifdef H5
    if (!isWeixinClient()) {
      uni.showToast({
        title: "请在微信中打开",
        icon: "none",
      });
      return;
    }

    // 构建微信授权URL
    const appId =
      appStore.getWebsiteConfig?.wechatAppId || "wx41b809002e6b97dc";

    // 获取当前完整URL（包含协议、域名、路径，但不包含参数）
    const { protocol, host, pathname } = window.location;
    const currentUrl = `${protocol}//${host}${pathname}`;

    // 对redirect_uri进行URL编码
    const redirectUri = encodeURIComponent(currentUrl);
    const scope = "snsapi_userinfo"; // 或 snsapi_base
    const callbackState = "wechat_h5_login";

    const authUrl = `https://open.weixin.qq.com/connect/oauth2/authorize?appid=${appId}&redirect_uri=${redirectUri}&response_type=code&scope=${scope}&state=${callbackState}#wechat_redirect`;

    // 跳转到微信授权页面
    window.location.href = authUrl;
    // #endif
  } catch (error: any) {
    uni.showToast({
      title: error.message || "授权失败",
      icon: "none",
    });
  }
};

// 处理微信H5回调
const handleWechatH5Callback = async (code: string) => {
  try {
    // #ifdef H5
    uni.showLoading({
      title: "登录中...",
    });

    // 调用后端登录接口
    const data = await wechatH5LoginApi({ code });

    if (data) {
      loginHandle(data);
    }

    // 清除URL参数
    const cleanUrl = window.location.href.split("?")[0];
    window.history.replaceState({}, document.title, cleanUrl);
    // #endif
  } catch (error: any) {
    uni.hideLoading();
    uni.showToast({
      title: error.message || "登录失败",
      icon: "none",
    });

    // #ifdef H5
    const cleanUrl = window.location.href.split("?")[0];
    window.history.replaceState({}, document.title, cleanUrl);
    // #endif
  }
};

const handleUpdateUser = async (value: any) => {
  try {
    await userEdit(value);
    showLoginPopup.value = false;
    loginHandle(loginData.value);
  } catch (error) {
    uni.showToast({
      title: "更新用户信息失败",
      icon: "none",
    });
  }
};

// 提示用户勾选协议
const showAgreementTip = () => {
  uni.showToast({
    title: "请先阅读并同意服务协议和隐私协议",
    icon: "none",
    duration: 2000,
  });
};

const safeDecode = (value?: string) => {
  if (!value) return "";
  try {
    return decodeURIComponent(value);
  } catch {
    return value;
  }
};

const prefillLoginFromUrlParams = (options?: Record<string, any>) => {
  if (!options) return;

  const username = safeDecode(
    String(options.username || options.account || options.mobile || "")
  );
  const password = safeDecode(String(options.password || options.pwd || ""));

  if (!username && !password) return;

  loginWay.value = LoginWayEnum.ACCOUNT;
  formData.scene = LoginTypeEnum.ACCOUNT;
  formData.username = username;
  formData.password = password;

  // APP 场景下如果默认展示一键登录，自动切到传统登录表单
  if (clientScene.value === ClientSceneEnum.APP) {
    showTraditionalLogin.value = true;
  }
};

onHide(() => {
  agreementInteractive.value = false;
});

// 生命周期
onShow(async () => {
  agreementInteractive.value = true;
  ignoreAgreementTapUntil = Date.now() + 500;
  try {
    if (userStore.isLogin) {
      uni.showLoading({
        title: "验证登录状态...",
      });
      await userStore.getUser();
      uni.hideLoading();
      uni.navigateBack();
    }
  } catch (error: any) {
    uni.hideLoading();
    userStore.logout();
  }
});

// 在onLoad中检查是否有微信回调参数
onLoad(async (options?: Record<string, any>) => {
  // 获取系统信息
  getSystemInfo();

  // 清空用户信息
  userStore.logout();

  // #ifdef APP-PLUS || APP-HARMONY
  // 查询一键登录/第三方登录开关
  try {
    const res: any = await getVariableConfig("THIRD_LOGIN_CONTROL");
    const enabled = res?.data === "ON";
    // console.log("第三方登录开关状态:", enabled);
    thirdLoginEnabled.value = enabled;
    // 根据开关动态决定是否展示一键登录还是传统登录
    showTraditionalLogin.value = !enabled;
  } catch (e) {
    // 接口异常时默认关闭，避免误开启收费服务
    thirdLoginEnabled.value = false;
    showTraditionalLogin.value = true;
  }
  // #endif

  // #ifdef H5
  // 检查是否是微信H5登录回调
  if (isWeixinClient()) {
    const urlParams = new URLSearchParams(window.location.search);
    const code = urlParams.get("code");
    const state = urlParams.get("state");

    // console.log("页面加载时检测到URL参数:", { code, state });

    if (code && state === "wechat_h5_login") {
      //   console.log("检测到微信H5登录回调，开始处理...");
      await handleWechatH5Callback(code);
      return;
    }
  }
  // #endif

  if (clientScene.value === ClientSceneEnum.APP && thirdLoginEnabled.value) {
    await prepareAppUniverify();
  }

  prefillLoginFromUrlParams(options);

  if (userStore.isLogin) {
    uni.reLaunch({
      url: "/pages/select/index",
    });
    return;
  }
});
</script>

<style lang="scss" scoped>
.login-container {
  min-height: 100vh;
  background-color: #ffffff;
  display: flex;
  flex-direction: column;
}

.status-bar {
  background-color: #ffffff;
}

.app-home-entry {
  position: fixed;
  left: 16px;
  z-index: 1000;
  display: flex;
  align-items: center;
  //   gap: 6px;
  padding: 6px 10px;
  background: rgba(255, 255, 255, 0.92);
  //   border: 1px solid #e5e7eb;
  //   border-radius: 999px;
}

.app-home-text {
  font-size: 13px;
  color: #1f2937;
  line-height: 1;
}

.main-content {
  flex: 1;
  display: flex;
  flex-direction: column;
  padding: 24px 24px 20px;
  justify-content: space-between;
}

.header-section {
  text-align: center;
  padding-bottom: 20px;
}

.logo-container {
  margin-bottom: 16px;
}

.logo-image {
  width: 60px;
  height: 60px;
  border-radius: 12px;
}

.app-title {
  font-size: 28px;
  font-weight: 600;
  color: #1f2937;
  margin-bottom: 8px;
}

.app-subtitle {
  font-size: 16px;
  color: #6b7280;
}

.form-section {
  flex: 1;
  display: flex;
  flex-direction: column;
  justify-content: center;
  max-width: 400px;
  margin: 0 auto;
  width: 100%;
}

.login-tabs {
  display: flex;
  background-color: #f9fafb;
  border-radius: 12px;
  padding: 4px;
  margin-bottom: 32px;
}

.tab-item {
  flex: 1;
  text-align: center;
  padding: 12px;
  font-size: 16px;
  color: #6b7280;
  border-radius: 8px;
  transition: all 0.2s ease;

  &.active {
    background-color: #ffffff;
    color: #1f2937;
    font-weight: 500;
    box-shadow: 0 1px 3px rgba(0, 0, 0, 0.1);
  }
}

.login-form {
  margin-bottom: 24px;
}

.input-group {
  .input-item {
    display: flex;
    align-items: center;
    padding: 16px;
    border: 1px solid #e5e7eb;
    border-radius: 12px;
    margin-bottom: 16px;
    background-color: #ffffff;
    transition: border-color 0.2s ease;

    &:focus-within {
      border-color: #3b82f6;
      box-shadow: 0 0 0 3px rgba(59, 130, 246, 0.1);
    }

    &:last-child {
      margin-bottom: 0;
    }

    .form-input {
      flex: 1;
      min-width: 0;
      margin-left: 12px;
      font-size: 16px;
      color: #1f2937;
      background: transparent;
      border: none;
      outline: none;
    }

    .send-code-btn {
      flex-shrink: 0;
      margin-left: 12px;
      padding: 8px 16px;
      background-color: #f3f4f6;
      border-radius: 8px;
      min-width: 100px;
      text-align: center;
      position: relative;
      z-index: 2;

      &.disabled {
        opacity: 0.7;
      }

      .code-text {
        font-size: 14px;
        color: #6b7280;

        &.active {
          color: #3b82f6;
        }
      }
    }
  }
}

.login-btn-container {
  margin-bottom: 20px;
}

.login-btn {
  width: 100%;
  height: 48px;
  background-color: #1f2937;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 16px;
  font-weight: 500;
  color: #ffffff;
  transition: all 0.2s ease;

  &.disabled {
    background-color: #d1d5db;
    color: #9ca3af;
  }

  &:not(.disabled):active {
    transform: translateY(1px);
    background-color: #111827;
  }
}

.quick-login {
  justify-content: center;
  text-align: center;
}

.quick-login-title {
  font-size: 22px;
  font-weight: 600;
  color: #1f2937;
}

.quick-login-desc {
  margin-top: 8px;
  font-size: 14px;
  color: #6b7280;
}

.quick-login-btn {
  width: 100%;
  margin-top: 32px;
  height: 48px;
  line-height: 48px;
  background-color: #1f2937;
  border-radius: 12px;
  font-size: 16px;
  font-weight: 500;
  color: #ffffff;
  transition: all 0.2s ease;

  &.disabled {
    background-color: #d1d5db;
    color: #9ca3af;
  }
}

.quick-login-btn.app {
  display: flex;
  align-items: center;
  justify-content: center;
}

.quick-login-btn.mp {
  line-height: 48px;
}

button.quick-login-btn {
  border: none;
}

button.quick-login-btn::after {
  border: none;
}

.quick-login-tips {
  margin-top: 12px;
  font-size: 13px;
  color: #9ca3af;
}

.register-section {
  text-align: center;
}

.register-link {
  font-size: 14px;
  color: #3b82f6;
}

.third-party-section {
  margin: 24px 0;
}

.divider {
  display: flex;
  align-items: center;
  margin-bottom: 20px;

  .divider-line {
    flex: 1;
    height: 1px;
    background-color: #e5e7eb;
  }

  .divider-text {
    margin: 0 16px;
    font-size: 14px;
    color: #9ca3af;
  }
}

.third-party-list {
  display: flex;
  justify-content: center;
  align-items: center;
  flex-wrap: wrap;
  gap: 24px;
}

.third-party-item {
  display: flex;
  align-items: center;
  justify-content: center;

  .third-party-icon {
    width: 48px;
    height: 48px;
    background-color: #f9fafb;
    border: 1px solid #e5e7eb;
    border-radius: 12px;
    display: flex;
    align-items: center;
    justify-content: center;
    transition: all 0.2s ease;

    &:active {
      transform: scale(0.95);
      background-color: #f3f4f6;
    }
  }

  .iconfont {
    font-size: 24px;
  }

  .huawei-icon .iconfont {
    color: #cf0a2c;
  }

  .wechat-icon .iconfont {
    color: #07c160;
  }

  .qq-icon .iconfont {
    color: #12b7f5;
  }

  .apple-icon .iconfont {
    color: #000000;
  }
}

.agreement-section {
  padding-bottom: 20px;
}

.agreement-container {
  display: flex;
  align-items: flex-start;
  gap: 12px;
  justify-content: center;
}

.custom-checkbox {
  width: 20px;
  height: 20px;
  border: 2px solid #d1d5db;
  border-radius: 4px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  margin-top: 2px;
  transition: all 0.2s ease;

  &.checked {
    background-color: #3b82f6;
    border-color: #3b82f6;
  }
}

.agreement-text {
  font-size: 14px;
  color: #6b7280;
  line-height: 1.5;
  text-align: center;

  .agreement-link {
    color: #3b82f6;
  }
}

/* 响应式设计 - 小屏幕适配 */
@media (max-height: 700px) {
  .header-section {
    padding-top: 10px;
  }

  .logo-image {
    width: 50px;
    height: 50px;
  }

  .app-title {
    font-size: 24px;
  }

  .main-content {
    padding: 16px 24px;
  }
}

/* 大屏适配 */
@media (min-width: 768px) {
  .form-section {
    max-width: 360px;
  }
}

.quick-login-btn.mp {
  line-height: 48px;

  &.disabled {
    background-color: #d1d5db;
    color: #9ca3af;
    cursor: not-allowed;
  }
}

button.quick-login-btn {
  border: none;
  padding: 0;

  &::after {
    border: none;
  }
}

.hidden-phone-btn {
  display: none !important;
  position: absolute;
  opacity: 0;
  pointer-events: none;
}

.switch-login-btn {
  margin-top: 24px;
  text-align: center;
  padding: 12px;

  .switch-text {
    font-size: 14px;
    color: #3b82f6;
    text-decoration: underline;
  }
}

.long-toast-wrapper {
  position: fixed;
  left: 50%;
  top: 48%;
  transform: translate(-50%, -50%);
  max-width: 78%;
  background: rgba(0, 0, 0, 0.8);
  border-radius: 10px;
  padding: 10px 14px;
  z-index: 9999;
  pointer-events: none;
}

.long-toast-text {
  color: #ffffff;
  font-size: 14px;
  line-height: 1.45;
  text-align: center;
}

.captcha-image {
  width: 112px;
  height: 36px;
  margin-left: 12px;
  border-radius: 8px;
  border: 1px solid #e5e7eb;
  flex-shrink: 0;
}
</style>