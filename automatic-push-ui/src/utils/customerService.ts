import { getVariableConfig } from "@/api/app";
import {
  CUSTOMER_WECHAT,
  WECHAT_KF_CORP_ID,
  WECHAT_KF_URL,
} from "@/config/brand";

/**
 * 后端变量配置 code。
 * 取值支持：
 * - JSON：{"ios":"ON","android":"OFF","harmony":"OFF"}
 * - 全局开关：ON / OFF
 *
 * Android / 鸿蒙未在开放平台审核上架前请保持 OFF，
 * 避免微信弹出 deeplink customerservice no permission。
 */
const WECHAT_KF_APP_REVIEW_CODE = "WECHAT_KF_APP_REVIEW";
const REVIEW_CACHE_TTL_MS = 5 * 60 * 1000;

type AppKfPlatform = "ios" | "android" | "harmony";

type ReviewCache = {
  value: unknown;
  expireAt: number;
};

let reviewConfigCache: ReviewCache | null = null;

const WORK_HOURS = "工作日 9:00-18:00";

type WxCustomerServiceApi = {
  openCustomerServiceChat: (options: {
    extInfo: { url: string };
    corpId: string;
    success?: (res: unknown) => void;
    fail?: (err: unknown) => void;
  }) => void;
};

const getWxApi = (): WxCustomerServiceApi | null => {
  const wxApi = (globalThis as { wx?: WxCustomerServiceApi }).wx;
  if (wxApi && typeof wxApi.openCustomerServiceChat === "function") {
    return wxApi;
  }
  return null;
};

const copyCustomerWechat = () => {
  uni.setClipboardData({
    data: CUSTOMER_WECHAT,
    success: () => {
      uni.showToast({
        title: "微信号已复制",
        icon: "success",
      });
    },
  });
};

const showFallbackModal = (extraTip = "") => {
  const content = [
    `客服微信：${CUSTOMER_WECHAT}`,
    "",
    `工作时间：${WORK_HOURS}`,
    extraTip,
  ]
    .filter((line, index, arr) => {
      if (line !== "") return true;
      return index > 0 && index < arr.length - 1;
    })
    .join("\n");

  uni.showModal({
    title: "联系客服",
    content,
    showCancel: true,
    confirmText: "复制微信号",
    cancelText: "关闭",
    success: (res) => {
      if (res.confirm) {
        copyCustomerWechat();
      }
    },
  });
};

const openWxCustomerServiceChat = (onFail: () => void) => {
  const wxApi = getWxApi();
  if (!wxApi) {
    onFail();
    return;
  }
  wxApi.openCustomerServiceChat({
    extInfo: { url: WECHAT_KF_URL },
    corpId: WECHAT_KF_CORP_ID,
    success: () => {
      console.log("打开微信客服会话成功");
    },
    fail: (err) => {
      console.error("打开微信客服会话失败", err);
      onFail();
    },
  });
};

const isWechatInstalled = (): boolean => {
  // #ifdef APP-PLUS
  try {
    const plusRuntime = (globalThis as any).plus;
    if (!plusRuntime?.runtime?.isApplicationExist) return true;
    const osName = String(plusRuntime.os?.name || "").toLowerCase();
    if (osName === "android") {
      return plusRuntime.runtime.isApplicationExist({ pname: "com.tencent.mm" });
    }
    if (osName === "ios") {
      return plusRuntime.runtime.isApplicationExist({ action: "weixin://" });
    }
  } catch (error) {
    console.warn("检测微信安装状态失败", error);
  }
  // #endif
  return true;
};

const openViaUniShare = (onFail: (err?: unknown) => void) => {
  uni.share({
    provider: "weixin",
    openCustomerServiceChat: true,
    corpid: WECHAT_KF_CORP_ID,
    customerUrl: WECHAT_KF_URL,
    success: () => {
      console.log("uni.share 打开微信客服成功");
    },
    fail: (err: unknown) => {
      console.error("uni.share 打开微信客服失败", err);
      onFail(err);
    },
  } as any);
};

const resolveAppKfPlatform = (): AppKfPlatform | null => {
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
    if (platform.includes("harmony")) return "harmony";
    return "android";
  } catch (error) {
    console.error("识别 App 平台失败:", error);
    return "android";
  }
  // #endif

  return null;
};

const isFlagOn = (raw: unknown, defaultOn: boolean): boolean => {
  if (raw == null || raw === "") return defaultOn;
  if (typeof raw === "boolean") return raw;
  if (typeof raw === "number") return raw === 1;
  const flag = String(raw).trim().toUpperCase();
  if (["ON", "1", "TRUE", "YES", "APPROVED"].includes(flag)) return true;
  if (["OFF", "0", "FALSE", "NO", "PENDING"].includes(flag)) return false;
  return defaultOn;
};

const parseReviewConfig = (raw: unknown): unknown => {
  if (typeof raw !== "string") return raw;
  const text = raw.trim();
  if (!text) return raw;
  if (text.startsWith("{") || text.startsWith("[")) {
    try {
      return JSON.parse(text);
    } catch (error) {
      console.warn("解析微信客服审核配置失败:", error);
    }
  }
  return text;
};

const isPlatformApproved = (raw: unknown, platform: AppKfPlatform): boolean => {
  // iOS 已上架默认允许跳转；Android / 鸿蒙未过审默认关闭
  const defaultOn = platform === "ios";
  const data = parseReviewConfig(raw);

  if (data && typeof data === "object" && !Array.isArray(data)) {
    const record = data as Record<string, unknown>;
    const platformValue =
      record[platform] ??
      record[platform.toUpperCase()] ??
      record[platform.toLowerCase()];
    return isFlagOn(platformValue, defaultOn);
  }

  return isFlagOn(data, defaultOn);
};

const fetchWechatKfReviewConfig = async (): Promise<unknown> => {
  const now = Date.now();
  if (reviewConfigCache && reviewConfigCache.expireAt > now) {
    return reviewConfigCache.value;
  }

  const res: any = await getVariableConfig(WECHAT_KF_APP_REVIEW_CODE);
  const value = res?.code === 0 ? res?.data : undefined;
  if (value != null && value !== "") {
    reviewConfigCache = {
      value,
      expireAt: now + REVIEW_CACHE_TTL_MS,
    };
  }
  return value;
};

const canOpenWechatKfOnCurrentApp = async (): Promise<boolean> => {
  const platform = resolveAppKfPlatform();
  if (!platform) return true;

  try {
    const config = await fetchWechatKfReviewConfig();
    return isPlatformApproved(config, platform);
  } catch (error) {
    console.error("获取微信客服审核配置失败:", error);
    // 接口失败时：Android / 鸿蒙不跳转，避免无权限提示
    return platform === "ios";
  }
};

const openAppCustomerService = async () => {
  const onFail = (extraTip?: string) => {
    showFallbackModal(extraTip || "未能打开微信客服，可复制微信号添加客服");
  };

  uni.showLoading({ title: "请稍候...", mask: true });
  let approved = false;
  try {
    approved = await canOpenWechatKfOnCurrentApp();
  } finally {
    uni.hideLoading();
  }

  if (!approved) {
    onFail("当前应用商店版本审核中，暂无法跳转微信客服，可复制微信号添加客服");
    return;
  }

  if (!isWechatInstalled()) {
    onFail("未检测到微信，请先安装微信后再试");
    return;
  }

  // #ifdef APP-PLUS
  const plusShare = (globalThis as any).plus?.share;
  if (plusShare && typeof plusShare.getServices === "function") {
    plusShare.getServices(
      (
        services: Array<{
          id?: string;
          openCustomerServiceChat?: (
            options: { corpid: string; url: string },
            success: () => void,
            fail: (err: unknown) => void
          ) => void;
        }>
      ) => {
        const weixin = (services || []).find((item) => item.id === "weixin");
        if (weixin && typeof weixin.openCustomerServiceChat === "function") {
          weixin.openCustomerServiceChat(
            {
              corpid: WECHAT_KF_CORP_ID,
              url: WECHAT_KF_URL,
            },
            () => {
              console.log("plus.share 打开微信客服成功");
            },
            (err: unknown) => {
              console.error("plus.share 打开微信客服失败", err);
              openViaUniShare(() => onFail());
            }
          );
          return;
        }
        openViaUniShare(() => onFail());
      },
      (err: unknown) => {
        console.error("获取微信分享服务失败", err);
        openViaUniShare(() => onFail());
      }
    );
    return;
  }
  // #endif

  openViaUniShare(() => onFail());
};

/**
 * 打开微信客服会话。
 * App 端通过微信 OpenSDK（WXOpenCustomerServiceChat）跳转到指定客服；
 * 小程序 / 微信内 H5 调用 wx.openCustomerServiceChat；
 * 失败时降级为复制客服微信号。
 *
 * @see https://developer.work.weixin.qq.com/document/path/94740
 * @see https://developers.weixin.qq.com/doc/oplatform/Mobile_App/APP_launch_wechat_customer_service.html
 */
export const contactCustomerService = async () => {
  // #ifdef MP-WEIXIN
  openWxCustomerServiceChat(() => showFallbackModal());
  return;
  // #endif

  // #ifdef APP-PLUS || APP-HARMONY
  await openAppCustomerService();
  return;
  // #endif

  // #ifdef H5
  const inWechatBrowser = /micromessenger/.test(
    navigator.userAgent.toLowerCase()
  );
  if (inWechatBrowser) {
    openWxCustomerServiceChat(() =>
      showFallbackModal("提示：您正在微信中浏览，复制微信号后可直接添加客服")
    );
    return;
  }
  showFallbackModal();
  return;
  // #endif

  showFallbackModal();
};
