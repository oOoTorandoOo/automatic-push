<template>
  <pc-layout>
    <view class="about-page" :class="containerClass">
      <!-- 导航栏 -->
      <u-navbar
        v-if="isH5"
        title="关于我们"
        :border="false"
        class="custom-navbar"
      />

      <scroll-view scroll-y class="scroll-container">
        <!-- 产品头部 -->
        <view class="product-header">
          <image
            class="app-logo"
            src="/static/images/logo/logo.png"
            mode="aspectFit"
          />
          <text class="app-name">{{ appName }}</text>
          <text class="app-slogan">智能信号 · 精准交易</text>
          <text class="app-version">V {{ appVersion }}</text>
        </view>

        <!-- 产品介绍 -->
        <view class="section">
          <view class="section-title">产品介绍</view>
          <view class="intro-text">
            {{
              appName
            }}是一款专业的期货交易辅助工具，通过多维度技术分析和实时行情监控，
            为交易者提供精准的买卖信号提醒，助力科学决策，提升交易胜率。
          </view>
        </view>

        <!-- 核心功能 -->
        <view class="section">
          <view class="section-title">核心功能</view>
          <view class="feature-grid">
            <view
              class="feature-item"
              v-for="(feature, index) in features"
              :key="index"
            >
              <text class="iconfont action-icon" :class="feature.icon"></text>
              <!-- <view class="feature-icon">{{ feature.icon }}</view> -->
              <text class="feature-name">{{ feature.name }}</text>
            </view>
          </view>
        </view>

        <!-- 数据统计 -->
        <!-- <view class="section">
        <view class="section-title">平台数据</view>
        <view class="stats-grid">
          <view
            class="stat-item"
            v-for="(stat, index) in statistics"
            :key="index"
          >
            <text class="stat-value">{{ stat.value }}</text>
            <text class="stat-label">{{ stat.label }}</text>
          </view>
        </view>
      </view> -->

        <!-- 风险提示 -->
        <view class="section warning-section">
          <view class="section-title">
            <u-icon name="error-circle-fill" color="#131722" size="24"></u-icon>
            <text style="margin-left: 8rpx">重要提示</text>
          </view>
          <view class="warning-content">
            <text class="warning-text">
              • 本系统仅提供交易信号参考，不构成投资建议\n •
              期货交易具有高风险，请谨慎决策\n • 历史数据不代表未来表现\n •
              请充分了解风险后再进行交易
            </text>
          </view>
        </view>

        <!-- 联系我们 -->
        <view class="section">
          <view class="section-title">联系我们</view>
          <view class="contact-list">
            <view class="contact-item" @click="copyContact('email')">
              <view class="contact-left">
                <u-icon name="email" color="#131722" size="24"></u-icon>
                <text class="contact-label">官方邮箱</text>
              </view>
              <text class="contact-value">service@signalhive.com.cn</text>
            </view>
            <view class="contact-item" @click="contactCustomerService">
              <view class="contact-left">
                <u-icon name="weixin-fill" color="#131722" size="24"></u-icon>
                <text class="contact-label">微信客服</text>
              </view>
              <view class="contact-right">
                <text class="contact-value">立即咨询</text>
                <u-icon name="arrow-right" color="#cccccc" size="20"></u-icon>
              </view>
            </view>
            <view class="contact-item">
              <view class="contact-left">
                <u-icon name="clock" color="#131722" size="24"></u-icon>
                <text class="contact-label">工作时间</text>
              </view>
              <text class="contact-value">工作日 9:00-18:00</text>
            </view>

            <view class="contact-item">
              <view class="contact-left" @click="bindQyWecaht">
                <text class="iconfont icon-QIYEWEIXIN icon-qy"></text>
                <text class="contact-label">微信公众号</text>
              </view>
              <!-- ✅ 点击放大，预览页长按可识别二维码 -->
              <image
                :show-menu-by-longpress="true"
                class="contact-value qrcode-img"
                :src="qrcodeSrc"
                mode="aspectFit"
                @click.stop="previewCorpQrcode(qrcodeSrc)"
                style="width: 160rpx; height: 160rpx; border-radius: 8rpx"
              />
              <!-- <image
                class="contact-value"
                src="http://static.signalhive.com.cn/static/wechat-corp-qrcode.png"
                mode="aspectFit"
                style="width: 160rpx; height: 160rpx; border-radius: 8rpx"
              /> -->
            </view>

            <view class="contact-item">
              <view class="contact-left" @click="bindQyWecaht">
                <text class="iconfont icon-QIYEWEIXIN icon-qy"></text>
                <text class="contact-label">企业微信</text>
              </view>
              <!-- ✅ 点击放大，预览页长按可识别二维码 -->
              <image
                :show-menu-by-longpress="true"
                class="contact-value qrcode-img"
                :src="corpQrcodeSrc"
                mode="aspectFit"
                @click.stop="previewCorpQrcode(corpQrcodeSrc)"
                style="width: 160rpx; height: 160rpx; border-radius: 8rpx"
              />
              <!-- <image
                class="contact-value"
                src="http://static.signalhive.com.cn/static/wechat-corp-qrcode.png"
                mode="aspectFit"
                style="width: 160rpx; height: 160rpx; border-radius: 8rpx"
              /> -->
            </view>
          </view>
          <!-- <view class="cs-action" @click="contactCustomerService">
            <u-icon name="weixin-fill" color="#ffffff" size="22"></u-icon>
            <text class="cs-action-text">联系微信客服</text>
          </view> -->
        </view>

        <!-- 其他链接 -->
        <view class="section">
          <view class="link-list">
            <view class="link-item" @click="navigateTo('privacy')">
              <view class="link-left">
                <u-icon name="lock" color="#666" size="24"></u-icon>
                <text class="link-text">隐私政策</text>
              </view>
              <u-icon name="arrow-right" color="#cccccc" size="20"></u-icon>
            </view>
            <view class="link-item" @click="navigateTo('terms')">
              <view class="link-left">
                <u-icon name="file-text" color="#666" size="24"></u-icon>
                <text class="link-text">用户协议</text>
              </view>
              <u-icon name="arrow-right" color="#cccccc" size="20"></u-icon>
            </view>
            <!-- <view class="link-item" @click="navigateTo('userLicense')">
              <view class="link-left">
                <u-icon name="list" color="#666" size="24"></u-icon>
                <text class="link-text">使用条款</text>
              </view>
              <u-icon name="arrow-right" color="#cccccc" size="20"></u-icon>
            </view> -->
            <view class="link-item" @click="checkUpdate">
              <view class="link-left">
                <u-icon name="reload" color="#666" size="24"></u-icon>
                <text class="link-text">检查更新</text>
              </view>
              <u-icon name="arrow-right" color="#cccccc" size="20"></u-icon>
            </view>
          </view>
        </view>

        <!-- 版权信息 -->
        <view class="copyright">
          <text class="copyright-text"
            >© 2025 {{ appName }} All Rights Reserved</text
          >
          <text class="copyright-text">技术支持：上海瑜山网络科技有限公司</text>
        </view>
      </scroll-view>
    </view>
  </pc-layout>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from "vue";
import {
  bindCpUser,
  getCpUserByEmployeeNo,
  getCpUserId,
  getAppVersion,
} from "@/api/app";
import PCLayout from "@/components/pc-layout/pc-layout.vue";
import { useLayout } from "@/composables/useLayout";
import { APP_VERSION } from "@/config/brand";
import { useAppStore } from "@/stores/app";
import { contactCustomerService } from "@/utils/customerService";
const appStore = useAppStore();
const appName = computed(() => appStore.getAppName);
const appVersion = computed(
  () => appStore.getAppVersion || APP_VERSION || "1.0.0"
);

// 企业微信二维码图片地址
const corpQrcodeSrc = "/static/images/wechat/corp-qrcode.png";
//微信公众号二维码图片地址
const qrcodeSrc = "/static/images/wechat/qrcode.jpg";
const { containerClass } = useLayout();
// #ifdef MP-WEIXIN
declare const wx: any;
// #endif

// const features = ref([
//   { icon: "chart-pie", name: "多策略分析", color: "#f5b21b" },
//   { icon: "bell", name: "实时信号", color: "#f093fb" },
//   { icon: "chart-line", name: "技术图形", color: "#4facfe" },
//   { icon: "map", name: "精准提醒", color: "#43e97b" },
//   { icon: "phone", name: "移动随时", color: "#fa709a" },
//   { icon: "lock", name: "安全可靠", color: "#30cfd0" },
// ]);

const features = ref([
  { icon: "icon-jiaoyicelve1", name: "多策略分析" },
  { icon: "icon-xinhao-green-copy", name: "实时信号" },
  { icon: "icon-fenxi", name: "技术图形" },
  { icon: "icon-tixing2", name: "精准提醒" },
  { icon: "icon-pptyidongshebei", name: "移动随时" },
  { icon: "icon-hudun2", name: "安全可靠" },
]);

const statistics = ref([
  { value: "10000+", label: "服务用户" },
  { value: "500万+", label: "累计信号" },
  { value: "50+", label: "期货品种" },
  { value: "365天", label: "持续运营" },
]);

// 复制联系方式
const copyContact = (type: string) => {
  let content = "";
  if (type === "email") {
    content = "service@signalhive.com.cn";
  }

  uni.setClipboardData({
    data: content,
    success: () => {
      uni.showToast({
        title: "已复制到剪贴板",
        icon: "success",
      });
    },
  });
};

const previewCorpQrcode = (qrcode: string) => {
  // 微信小程序：预览页长按会出现“识别图中二维码”
  uni.previewImage({
    urls: [qrcode],
    current: qrcode,
    success: (res) => {
      console.log("res", res);
    },
    fail: (err) => {
      console.log("err", err);
    },
  });
};

/**
 * 绑定企业微信
 */
const bindQyWecaht = () => {
  console.log("绑定企业微信");
  // #ifdef MP-WEIXIN
  //如果是企业微信打开的，需要登陆 绑定员工号，会有一个弹出层来让用户授权获取手机信息，
  const systemInfo = uni.getSystemInfoSync();
  console.log("系统信息:", systemInfo);
  if (systemInfo.environment === "wxwork") {
    console.log("企业微信环境");
    // uni.showToast({
    //   title: "企业微信环境，开始绑定",
    //   icon: "success",
    // });
    wx.qy.login({
      //   suiteId:'wwxxxxxx', //非必填，第三方应用的suiteid，自建应用不填。若第三方小程序绑定多个第三方应用时，建议填上该字段
      success: async function (qyres) {
        console.log("登录成功！" + qyres.code);
        if (qyres.code) {
          //发起网络请求
          await getCpUserId(qyres.code).then(async (res) => {
            //"获取到的用户ID的session:" "{"code":0,"msg":null,"data":{"sessionKey":"Q+TCYW2L2xNhcOVcyz5qBw==","userId":"admin","corpId":"ww3b1e7f9b268e4457"},"ok":true}"
            console.log("获取到的用户ID的session:", JSON.stringify(res));
            if (res.code === 0) {
              const employeeNo = res.data.userId;
              /**
               * 先从本地缓存获取用户信息
               */
              //判断用户是否绑定了手机号
              await getCpUserByEmployeeNo(employeeNo).then(
                (userRes) => {
                  console.log("绑定员工信息:", JSON.stringify(userRes));
                  if (userRes.code != 0) {
                    //根据员工号，判断该员工是否绑定了手机，如果没有则需要授权绑定
                    wx.qy.getMobile({
                      success: function (mobileRes) {
                        //"mobileRes" "{"iv":"sN9Qg29itq0QynQz/1iRrg==","errMsg":"qy__getMobile:ok","errCode":"0","encryptedData":"7Qm41ZcmAG7J+3RRI6KsbhBWTYrQEczdC0/yZntc8fN0Z2JCAgzRpntRMZ1lS88HY8VnGXqCUwyrJm0eTm6BaAd4jrdQjgsAZId3AcIAuPXfnX2OFT+eA+vLxunwz6u5"}"
                        console.log("mobileRes", JSON.stringify(mobileRes));
                        //授权成功
                        if (mobileRes.errMsg === "qy__getMobile:ok") {
                          uni.showToast({
                            title: "授权成功",
                            icon: "success",
                          });
                          const param = {
                            employeeNo: employeeNo,
                            sessionKey: res.data.sessionKey,
                            iv: mobileRes.iv,
                            encryptedData: mobileRes.encryptedData,
                          };
                          /**
                           * 绑定企业用户
                           */
                          bindCpUser(param)
                            .then((bindRes) => {
                              console.log(
                                "绑定企业用户结果:",
                                JSON.stringify(bindRes)
                              );
                              if (bindRes.code === 0) {
                                console.log("✅ 绑定企业用户成功");
                              } else {
                                console.error(
                                  "❌ 绑定企业用户失败:",
                                  bindRes.msg
                                );
                                uni.showToast({
                                  title:
                                    "绑定失败：无法获取手机号，\n请在小白鸽应用中通过发送 BD+手机号 的方式绑定",
                                  icon: "error",
                                  duration: 5000,
                                });
                              }
                            })
                            .catch((bindErr) => {
                              console.error("绑定企业用户异常:", bindErr);
                            });
                        }
                      },
                    });
                  } else {
                    console.error("用户已绑定手机号：", userRes.data);
                  }
                },
                (error) => {
                  console.error("获取用户信息异常:", error);
                }
              );
            } else {
              console.error("获取用户ID失败:", res.msg);
            }
          });
        } else {
          console.log("登录失败！" + qyres.errMsg);
        }
      },
    });
  } else {
    // uni.showToast({
    //   title: "非企业微信环境",
    //   icon: "none",
    // });
    console.log("非企业微信环境");
  }
  // #endif
};

// 页面导航,需要加一个使用条款，该条款为外部链接，点击后跳转到外部网页
const navigateTo = (page: string) => {
  if (page === "userLicense") {
    // webview打开
    uni.navigateTo({
      url: `/pages/webview/webview?url=${encodeURIComponent(
        "https://www.apple.com/legal/internet-services/itunes/dev/stdeula/"
      )}&title=${encodeURIComponent("使用条款")}`,
    });
    return;
  }
  const routes: Record<string, string> = {
    privacy: "/packages/pages/agreement/privacy_agreement",
    terms: "/packages/pages/agreement/service_agreement",
    changelog: "/packages/pages/about/changelog",
  };

  if (routes[page]) {
    uni.navigateTo({
      url: routes[page],
    });
  }
};

/** 版本信息接口返回结构 */
interface AppVersionInfo {
  version?: string;
  iosUrl?: string;
  androidUrl?: string;
  harmonyUrl?: string;
  updateTime?: string;
  updateContent?: string;
}

/** 规范化版本号，去掉 v/V 前缀及首尾空格，便于比对 */
const normalizeVersion = (version?: string) => {
  if (!version) return "";
  return String(version).trim().replace(/^[vV]/, "");
};

/** 当前运行端类型 */
type ClientPlatform = "ios" | "android" | "harmony" | "h5" | "mp" | "unknown";

const resolveClientPlatform = (): ClientPlatform => {
  // #ifdef APP-HARMONY
  return "harmony";
  // #endif

  // #ifdef APP-PLUS
  try {
    const systemInfo = uni.getSystemInfoSync();
    const platform = String(
      systemInfo.platform || systemInfo.osName || ""
    ).toLowerCase();
    if (platform.includes("ios")) return "ios";
    if (platform.includes("android")) return "android";
    if (platform.includes("harmony")) return "harmony";
  } catch (e) {
    console.error("获取系统信息失败:", e);
  }
  return "android";
  // #endif

  // #ifdef MP-WEIXIN
  return "mp";
  // #endif

  // #ifdef H5
  if (typeof navigator !== "undefined") {
    const ua = navigator.userAgent.toLowerCase();
    if (
      /\(i[^;]+;( u;)? cpu.+mac os x/.test(ua) ||
      ua.includes("iphone") ||
      ua.includes("ipad")
    ) {
      return "ios";
    }
    if (ua.includes("harmonyos") || ua.includes("openharmony")) {
      return "harmony";
    }
    if (ua.includes("android") || ua.includes("adr")) {
      return "android";
    }
  }
  return "h5";
  // #endif

  return "unknown";
};

/** 按端选择下载/跳转地址 */
const resolveDownloadUrl = (
  versionInfo: AppVersionInfo,
  platform: ClientPlatform
): string => {
  if (platform === "ios") return versionInfo.iosUrl || "";
  if (platform === "harmony") {
    return versionInfo.harmonyUrl || versionInfo.androidUrl || "";
  }
  if (platform === "android") return versionInfo.androidUrl || "";
  // H5 / 未知端：优先安卓安装包，其次鸿蒙、iOS
  return (
    versionInfo.androidUrl || versionInfo.harmonyUrl || versionInfo.iosUrl || ""
  );
};

/** 打开外部链接（各端兼容） */
const openExternalUrl = (url: string) => {
  if (!url) {
    uni.showToast({ title: "暂无可用下载地址", icon: "none" });
    return;
  }

  // #ifdef APP-PLUS || APP-HARMONY
  // iOS 直接跳转 App Store；Android/鸿蒙打开下载链接
  plus.runtime.openURL(url);
  return;
  // #endif

  // #ifdef H5
  window.open(url, "_blank");
  return;
  // #endif

  // #ifdef MP-WEIXIN
  uni.setClipboardData({
    data: url,
    success: () => {
      uni.showModal({
        title: "提示",
        content: "下载链接已复制，请到浏览器中打开完成更新",
        showCancel: false,
      });
    },
  });
  return;
  // #endif

  uni.showToast({ title: "当前端暂不支持跳转", icon: "none" });
};

/** 用户确认后执行更新跳转/下载 */
const performUpdate = (versionInfo: AppVersionInfo) => {
  const platform = resolveClientPlatform();

  // 小程序端由微信审核发布，不走 APK/商店下载
  if (platform === "mp") {
    uni.showModal({
      title: "提示",
      content: "小程序版本请通过微信更新，或前往应用商店下载 App",
      showCancel: false,
    });
    return;
  }

  const downloadUrl = resolveDownloadUrl(versionInfo, platform);
  if (!downloadUrl) {
    uni.showToast({ title: "暂无可用下载地址", icon: "none" });
    return;
  }

  // iOS：直接跳转苹果商店
  if (platform === "ios") {
    openExternalUrl(downloadUrl);
    return;
  }

  // Android / 鸿蒙 App：优先下载安装包；H5 则直接打开下载链接
  // #ifdef APP-PLUS || APP-HARMONY
  uni.showLoading({ title: "下载中...", mask: true });
  uni.downloadFile({
    url: downloadUrl,
    success: (res) => {
      uni.hideLoading();
      if (res.statusCode === 200 && res.tempFilePath) {
        // #ifdef APP-PLUS
        plus.runtime.install(
          res.tempFilePath,
          { force: true },
          () => {
            uni.showToast({ title: "安装完成", icon: "success" });
          },
          (err) => {
            console.error("安装失败:", err);
            // 安装失败时回退为系统打开下载链接
            openExternalUrl(downloadUrl);
          }
        );
        // #endif
        // #ifdef APP-HARMONY
        // 鸿蒙端若不支持 install，则打开下载地址
        openExternalUrl(downloadUrl);
        // #endif
      } else {
        openExternalUrl(downloadUrl);
      }
    },
    fail: (err) => {
      uni.hideLoading();
      console.error("下载失败:", err);
      openExternalUrl(downloadUrl);
    },
  });
  return;
  // #endif

  openExternalUrl(downloadUrl);
};

// 检查更新
const checkUpdate = async () => {
  uni.showLoading({ title: "检查中...", mask: true });
  try {
    const res: any = await getAppVersion();
    uni.hideLoading();

    const versionInfo: AppVersionInfo =
      res?.code === 0 ? res?.data || {} : res?.data || res || {};

    const remoteVersion = normalizeVersion(versionInfo.version);
    const localVersion = normalizeVersion(
      appVersion.value || APP_VERSION || ""
    );

    if (!remoteVersion) {
      uni.showToast({ title: "获取版本信息失败", icon: "none" });
      return;
    }

    if (remoteVersion <= localVersion) {
      uni.showToast({
        title: "已是最新版本",
        icon: "success",
      });
      return;
    }

    const updateContent =
      versionInfo.updateContent?.trim() || "发现新版本，是否立即更新？";
    const contentLines = [
      `最新版本：${versionInfo.version || remoteVersion}`,
      localVersion ? `当前版本：v${localVersion}` : "",
      versionInfo.updateTime ? `更新时间：${versionInfo.updateTime}` : "",
      "",
      "更新内容：",
      updateContent,
    ]
      .filter((line, index, arr) => {
        // 保留空行分隔，去掉首尾无意义空串
        if (line !== "") return true;
        return index > 0 && index < arr.length - 1;
      })
      .join("\n");

    uni.showModal({
      title: "发现新版本",
      content: contentLines,
      confirmText: "立即更新",
      cancelText: "稍后再说",
      success: (modalRes) => {
        if (modalRes.confirm) {
          performUpdate(versionInfo);
        }
      },
    });
  } catch (error) {
    uni.hideLoading();
    console.error("检查更新失败:", error);
    uni.showToast({
      title: "检查更新失败，请稍后重试",
      icon: "none",
    });
  }
};

// 平台判断
const isApp = ref(false);
const isH5 = ref(false);
const isWeChat = ref(false);

onMounted(async () => {
  const platform = uni.getDeviceInfo().platform;
  isApp.value = platform === "android" || platform === "ios";
  isH5.value = platform === "web";
  isWeChat.value = platform === "wechat";
});
</script>

<style lang="scss" scoped>
.about-page {
  min-height: 100vh;
  background: #f5f7fa;

  // #ifdef H5
  @media screen and (min-width: 768px) {
    &.device-tablet,
    &.device-desktop {
      padding: 16px;
    }
  }
  // #endif
}
.position-stop {
  display: flex;
  justify-content: center;
  align-items: center;
  height: 200px;
  font-size: 16px;
  color: #888;
}

/* 自定义导航栏样式 - 覆盖返回图标大小 */
.custom-navbar {
  :deep([class*="icon"]) {
    font-size: 18px !important;
  }
}
.scroll-container {
  height: calc(100vh - 88rpx);
  padding-bottom: 40rpx;
}

.product-header {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 60rpx 0;
  //   background: linear-gradient(135deg, #f5b21b 0%, #764ba2 100%);
  background: #131722;

  .app-logo {
    width: 160rpx;
    height: 160rpx;
    border-radius: 32rpx;
    background: #fff;
    margin-bottom: 24rpx;
  }

  .app-name {
    font-size: 40rpx;
    font-weight: bold;
    color: #ffffff;
    margin-bottom: 12rpx;
  }

  .app-slogan {
    font-size: 28rpx;
    color: rgba(255, 255, 255, 0.9);
    margin-bottom: 16rpx;
  }

  .app-version {
    font-size: 24rpx;
    color: rgba(255, 255, 255, 0.7);
    padding: 8rpx 20rpx;
    background: rgba(255, 255, 255, 0.2);
    border-radius: 24rpx;
  }
}

.action-icon {
  display: block;
  font-size: 50rpx;
  margin-bottom: 12rpx;
  color: #131722;
}

.action-text {
  font-size: 26rpx;
  color: #333;
}
.icon-qy {
  font-size: 36rpx;
  font-weight: normal;
  // top: 0px;
  color: #131722;
}
.section {
  margin: 24rpx 32rpx;
  background: #ffffff;
  border-radius: 16rpx;
  padding: 32rpx;

  .section-title {
    display: flex;
    align-items: center;
    font-size: 32rpx;
    font-weight: bold;
    color: #1a1a1a;
    margin-bottom: 24rpx;
  }
}

.intro-text {
  font-size: 28rpx;
  line-height: 44rpx;
  color: #666666;
}

.feature-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 24rpx;

  .feature-item {
    display: flex;
    flex-direction: column;
    align-items: center;
    padding: 24rpx;
    background: #f8f9fd;
    border-radius: 12rpx;

    .feature-icon-wrapper {
      margin-bottom: 12rpx;
    }

    .feature-name {
      font-size: 24rpx;
      color: #666666;
    }
  }
}

.stats-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 24rpx;

  .stat-item {
    display: flex;
    flex-direction: column;
    align-items: center;
    padding: 32rpx 0;
    background: #f5f7fa;
    border-radius: 12rpx;

    .stat-value {
      font-size: 40rpx;
      font-weight: bold;
      color: #131722;
      margin-bottom: 8rpx;
    }

    .stat-label {
      font-size: 24rpx;
      color: #999999;
    }
  }
}

.warning-section {
  border-left: 4rpx solid #131722;

  .warning-content {
    background: #fff5f5;
    padding: 24rpx;
    border-radius: 8rpx;

    .warning-text {
      font-size: 26rpx;
      line-height: 40rpx;
      color: #666666;
      white-space: pre-line;
    }
  }
}

.contact-list {
  .contact-item {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 24rpx 0;
    border-bottom: 1rpx solid #f0f0f0;

    &:last-child {
      border-bottom: none;
    }

    .contact-left {
      display: flex;
      align-items: center;
      gap: 16rpx;

      .contact-label {
        font-size: 28rpx;
        color: #333333;
      }
    }

    .contact-right {
      display: flex;
      align-items: center;
      gap: 8rpx;
    }

    .contact-value {
      font-size: 26rpx;
      color: #131722;
    }
  }
}

.cs-action {
  margin-top: 24rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 12rpx;
  height: 88rpx;
  background: #131722;
  border-radius: 12rpx;

  &:active {
    opacity: 0.88;
  }

  .cs-action-text {
    font-size: 30rpx;
    color: #ffffff;
    font-weight: 600;
  }
}

.link-list {
  .link-item {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 28rpx 0;
    border-bottom: 1rpx solid #f0f0f0;

    &:last-child {
      border-bottom: none;
    }

    .link-left {
      display: flex;
      align-items: center;
      gap: 16rpx;

      .link-text {
        font-size: 28rpx;
        color: #333333;
      }
    }
  }
}

.copyright {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 40rpx 0;
  gap: 12rpx;

  .copyright-text {
    font-size: 24rpx;
    color: #999999;
  }
}
</style>