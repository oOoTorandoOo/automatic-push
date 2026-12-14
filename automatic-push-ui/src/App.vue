<script setup lang="ts">
import { onLaunch, onShow } from "@dcloudio/uni-app";
import { useAppStore } from "./stores/app";
import { useUserStore } from "./stores/user";
import { bindPushCid } from "@/api/user";
import { APP_TITLE } from "@/config/brand";
const appStore = useAppStore();
const { getUser } = useUserStore();

// #ifdef MP-WEIXIN
declare const wx: any;
// #endif

function clearAppBadge() {
  // #ifdef APP-PLUS || APP-HARMONY
  // 鸿蒙 plus.runtime 未实现 setBadgeNumber，调用前需做能力检测
  const setBadgeNumber = plus?.runtime?.setBadgeNumber;
  if (typeof setBadgeNumber === "function") {
    setBadgeNumber.call(plus.runtime, 0);
  }
  // #endif
}

/**
 * 根据推送 payload 跳转到对应页面
 * 服务端推送时 payload 约定结构：
 *   { type: 'signal', id: 123 }         → 信号详情
 *   { type: 'signals', id: 123 }         → 强信号详情
 *   { type: 'strategy', id: 456 }       → 策略详情
 *   { type: 'news', id: 789 }           → 资讯详情
 *   { type: 'notice' }                  → 系统公告列表
 *   { type: 'url', path: '/pages/...' } → 任意页面（兜底）
 */
function navigateByPayload(payload: any) {
  if (!payload) return;
  const { type, id, path } = payload;
  const routeMap: Record<string, string> = {
    signal: `/packages/pages/signal/detail?type=2&id=${id}`,
    signals: `/packages/pages/signal/detail?type=1&id=${id}`,
    strategy: `/pages/strategy/detail?id=${id}`,
    news: `/pages/news/detail?id=${id}`,
    notice: `/packages/pages/notice/index`,
    url: path,
  };
  const targetUrl = routeMap[type];
  if (targetUrl) {
    uni.navigateTo({ url: targetUrl });
  }
}

// #ifdef APP-PLUS|| APP-HARMONY
onShow(() => {
  // 每次 App 从后台切换到前台，清除角标
  clearAppBadge();
});
// #endif

onLaunch(async () => {
  console.log("App Launch - Platform:", uni.getSystemInfoSync().platform);

  //加载底部导航，如果不使用自定义的底部导航，这里需要放开注释，需要从数据库获取tabbar数据
  //   await appStore.getConfig();

  // #ifdef APP-PLUS|| APP-HARMONY
  // APP 端初始化非会员模式
  appStore.initAuditMode().catch(() => {});
  // #endif

  // #ifdef MP-WEIXIN
  // 微信小程序端初始化非会员模式
  appStore.initAuditMode().catch(() => {});
  // #endif

  // #ifdef H5
  document.title = APP_TITLE;
  const { status, close, url } = appStore.getH5Config;
  if (status == 0) {
    if (close == 1) return (location.href = url);
    uni.reLaunch({ url: "/pages/empty/empty" });
  }
  // 在 H5 端禁用震动 API
  uni.vibrateShort = () => Promise.resolve();
  uni.vibrateLong = () => Promise.resolve();
  // #endif

  // #ifdef MP-WEIXIN
  // 微信小程序端禁用震动 API（可选）
  uni.vibrateShort = (options) => {
    wx.vibrateShort(options || {});
  };
  uni.vibrateLong = (options) => {
    wx.vibrateLong(options || {});
  };
  // #endif

  // ===== 推送初始化 =====
  // 获取 CID
  uni.getPushClientId({
    success: (res) => {
      const cid = res.cid;
      console.log("客户端推送标识cid:", cid);
      // 缓存到本地，登录后统一上报
      uni.setStorageSync("PUSH_CID", cid);

      // 如果用户已登录，立即上报
      const userStore = useUserStore();
      if (userStore.isLogin) {
        bindPushCid({ cid }).catch(console.error);
      }
    },
    fail(err) {
      console.log(err);
    },
  });

  // 监听推送消息（App 在前台时也能收到）
  uni.onPushMessage((res) => {
    console.log("收到推送:", res);
    // payload 由服务端推送时携带，结构约定：
    // { type: 'signal'|'strategy'|'news'|'notice', id?: number }
    const payload = res.data?.payload;

    if (res.type === "click") {
      // 用户点击通知栏 → 立即跳转
      // #ifdef APP-PLUS|| APP-HARMONY
      clearAppBadge();
      // #endif
      navigateByPayload(payload);
    } else if (res.type === "receive") {
      // App 在前台时收到消息 → 弹窗提示后跳转
      const title = res.data?.title || "新消息";
      const content = res.data?.content || "";
      uni.showModal({
        title,
        content,
        confirmText: "查看",
        cancelText: "忽略",
        success: (modal) => {
          if (modal.confirm) {
            navigateByPayload(payload);
          }
        },
      });
    }
  });
  // ===== 推送初始化结束 =====
});
</script>
<style lang="scss">
/* 注意要写在第一行，同时给style标签加入lang="scss"属性 */
@import "uview-plus/index.scss";
/* 项目自定义的icon图标， */
// @import url("https://at.alicdn.com/t/c/font_5010767_00npbghuu7t3.css");
@import "@/static/iconfont/iconfont.css";
</style>
