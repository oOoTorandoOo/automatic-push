const FALLBACK_APP_NAME = "小白鸽";
const FALLBACK_APP_VERSION = "1.0.6";
const FALLBACK_SERVICE_EMAIL = "service@signalhive.com.cn";
const FALLBACK_DEVELOPER_NAME = "上海瑜山网络科技有限公司";
const FALLBACK_CUSTOMER_WECHAT = "xiaobaige_cs";
const FALLBACK_WECHAT_KF_CORP_ID = "ww3b1e7f9b268e4457";
const FALLBACK_WECHAT_KF_URL =
    "https://work.weixin.qq.com/kfid/kfcc2542d3a37711bab";

export const APP_NAME = import.meta.env.VITE_APP_NAME || FALLBACK_APP_NAME;
export const APP_VERSION = import.meta.env.VITE_APP_VERSION || FALLBACK_APP_VERSION;
export const APP_TITLE = import.meta.env.VITE_APP_TITLE || APP_NAME;
export const SERVICE_EMAIL =
    import.meta.env.VITE_SERVICE_EMAIL || FALLBACK_SERVICE_EMAIL;
export const DEVELOPER_NAME =
    import.meta.env.VITE_DEVELOPER_NAME || FALLBACK_DEVELOPER_NAME;
export const CUSTOMER_WECHAT =
    import.meta.env.VITE_CUSTOMER_WECHAT || FALLBACK_CUSTOMER_WECHAT;
/** 企业微信 / 微信客服企业 ID */
export const WECHAT_KF_CORP_ID =
    import.meta.env.VITE_WECHAT_KF_CORP_ID || FALLBACK_WECHAT_KF_CORP_ID;
/** 微信客服账号链接（在微信外接入场景下复制） */
export const WECHAT_KF_URL =
    import.meta.env.VITE_WECHAT_KF_URL || FALLBACK_WECHAT_KF_URL;
