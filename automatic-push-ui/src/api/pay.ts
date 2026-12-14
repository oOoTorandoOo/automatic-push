import request from '@/utils/request'

/** 收银台订单参数存储 Key */
export const CASHIER_ORDER_PARAMS_KEY = 'CASHIER_ORDER_PARAMS_KEY'

/** 支付成功页上下文存储 Key */
export const PAY_SUCCESS_CONTEXT_KEY = 'PAY_SUCCESS_CONTEXT_KEY'

export const PAY_HOME_URL = '/pages/index/index'
export const PAY_USER_TAB_URL = '/packages2/pages/user/user'
export const PAY_PENDING_NAV_KEY = 'PAY_PENDING_NAV_KEY'

/** 自定义 Tab 页：reLaunch 后仍可通过底部导航离开 */
const PAY_TAB_PATHS = new Set([
    '/pages/index/index',
    '/pages/strategy/index',
    '/packages/pages/signal/index',
    '/packages2/pages/article/ArticleList',
    '/packages2/pages/user/user'
])

export type PayType = 'WECHAT' | 'ALIPAY'

export type PayScene =
    | 'MEMBERSHIP_SUBSCRIBE'
    | 'REPORT_SUBSCRIBE'
    | 'REPORT_ADDON'
    | 'ACCOUNT_RECHARGE'

export interface UnifiedOrderParams {
    planId: number;
    planCode: string;
    planName: string;
    period: 'monthly' | 'quarterly' | 'yearly';
    amount: number;
    originalAmount: number;
    discount: number;
    clientType: 'miniprogram' | 'h5' | 'app';
    payType: PayType;
    payCode: string;
    orderType: string;
    description: string;
}

/**
 * 收银台页面接收的订单参数（通过 storage 传递）
 */
export interface CashierOrderParams {
    planId: number;
    planCode: string;
    planName: string;
    /** 0试用 1创作者 2专业 3工作室 */
    planType?: number;
    period: string;
    amount: number;
    originalAmount: number;
    discount: number;
    orderType: string;
    description: string;
    /** 额外的业务参数，如 productCodes、expireDate 等 */
    extra?: Record<string, any>;
    /** 覆盖成功页返回的业务落地页 */
    returnUrl?: string;
    /** 覆盖成功页主按钮文案 */
    returnLabel?: string;
    /** 覆盖成功页说明文案 */
    successDesc?: string;
    /** 是否需要获取微信openid（H5微信浏览器支付） */
    needOpenId?: boolean;
    /** API前缀 */
    apiPrefix?: string;
}

export interface PaySuccessContext {
    scene: PayScene
    returnUrl: string
    returnLabel: string
    desc: string
    orderId?: string
}

export const PAY_SCENE_PRESETS: Record<PayScene, Omit<PaySuccessContext, 'scene' | 'orderId'>> = {
    MEMBERSHIP_SUBSCRIBE: {
        desc: '恭喜您成为会员，立即享受专属权益',
        returnLabel: '查看会员权益',
        returnUrl: '/pages/mine/plans'
    },
    REPORT_SUBSCRIBE: {
        desc: '感谢您的订阅，现在可以查看报告了',
        returnLabel: '查看订阅',
        returnUrl: '/packages2/pages/plan/subscribe'
    },
    REPORT_ADDON: {
        desc: '增购成功，已添加到您的订阅',
        returnLabel: '查看订阅',
        returnUrl: '/packages2/pages/plan/subscribe'
    },
    ACCOUNT_RECHARGE: {
        desc: '充值成功，余额已到账',
        returnLabel: '查看账户',
        returnUrl: '/packages2/pages/account/index'
    }
}

export interface PaymentResponse {
    data: {
        orderId?: string;
        orderNo?: string;
        // 小程序支付参数
        timeStamp?: string;
        nonceStr?: string;
        package?: string;
        signType?: string;
        paySign?: string;
        // H5支付参数
        mwebUrl?: string;
        payUrl?: string;
        // APP支付参数
        appid?: string;
        partnerid?: string;
        prepayid?: string;
        noncestr?: string;
        timestamp?: string;
        sign?: string;
    };
}

export function isPayScene(value: string | undefined | null): value is PayScene {
    return !!value && Object.prototype.hasOwnProperty.call(PAY_SCENE_PRESETS, value)
}

function isInternalPath(url: string): boolean {
    return typeof url === 'string' && url.startsWith('/') && !url.startsWith('//') && !url.includes('://')
}

export function buildPaySuccessContext(
    scene: string | undefined,
    overrides?: Partial<PaySuccessContext>
): PaySuccessContext {
    if (isPayScene(scene) || isPayScene(overrides?.scene)) {
        const resolvedScene: PayScene = isPayScene(scene) ? scene : overrides!.scene!
        const preset = PAY_SCENE_PRESETS[resolvedScene]
        const returnUrl = overrides?.returnUrl && isInternalPath(overrides.returnUrl)
            ? overrides.returnUrl
            : preset.returnUrl

        return {
            scene: resolvedScene,
            returnUrl,
            returnLabel: overrides?.returnLabel || preset.returnLabel,
            desc: overrides?.desc || preset.desc,
            orderId: overrides?.orderId
        }
    }

    return {
        scene: 'REPORT_SUBSCRIBE',
        returnUrl: overrides?.returnUrl && isInternalPath(overrides.returnUrl)
            ? overrides.returnUrl
            : PAY_HOME_URL,
        returnLabel: overrides?.returnLabel || '返回',
        desc: overrides?.desc || '支付已完成',
        orderId: overrides?.orderId
    }
}

export function savePaySuccessContext(ctx: PaySuccessContext) {
    uni.setStorageSync(PAY_SUCCESS_CONTEXT_KEY, JSON.stringify(ctx))
}

export function readPaySuccessContext(): PaySuccessContext | null {
    try {
        const stored = uni.getStorageSync(PAY_SUCCESS_CONTEXT_KEY)
        if (!stored) return null
        const parsed = typeof stored === 'string' ? JSON.parse(stored) : stored
        if (!parsed || !isPayScene(parsed.scene)) return null
        return buildPaySuccessContext(parsed.scene, parsed)
    } catch {
        return null
    }
}

export function clearPaySuccessContext() {
    uni.removeStorageSync(PAY_SUCCESS_CONTEXT_KEY)
}

/** 支付成功后进入统一成功页（替换收银台，避免返回到支付页） */
export function navigateToPaySuccess(
    scene: string | undefined,
    overrides?: Partial<PaySuccessContext>
) {
    const ctx = buildPaySuccessContext(scene, overrides)
    savePaySuccessContext(ctx)
    uni.removeStorageSync(CASHIER_ORDER_PARAMS_KEY)
    uni.redirectTo({
        url: '/packages2/pages/payment/success',
        fail: () => {
            uni.reLaunch({ url: '/packages2/pages/payment/success' })
        }
    })
}

function normalizePath(url: string): string {
    return url.split('?')[0]
}

export function isPayTabPath(url: string): boolean {
    return PAY_TAB_PATHS.has(normalizePath(url))
}

/**
 * 消费支付成功后的待跳转子页面。
 * 在「我的」onShow 中调用：先 reLaunch 到 Tab 页，再 navigateTo 业务页，保证返回栈有效。
 */
export function consumePayPendingNav() {
    try {
        const pending = uni.getStorageSync(PAY_PENDING_NAV_KEY)
        if (!pending || typeof pending !== 'string') return
        uni.removeStorageSync(PAY_PENDING_NAV_KEY)
        if (!isInternalPath(pending) || isPayTabPath(pending)) return
        setTimeout(() => {
            uni.navigateTo({
                url: pending,
                fail: (err) => {
                    console.error('支付后业务页跳转失败:', err)
                }
            })
        }, 50)
    } catch (error) {
        console.error('消费支付跳转失败:', error)
    }
}

/**
 * 从成功页进入业务模块。
 * Tab 页直接 reLaunch；普通子页面先落到「我的」，再打开目标页，避免成为栈底无法返回。
 */
export function navigateToBusiness(url?: string) {
    const target = url && isInternalPath(url) ? url : PAY_HOME_URL
    const path = normalizePath(target)

    if (isPayTabPath(path)) {
        uni.reLaunch({
            url: target,
            fail: () => uni.reLaunch({ url: PAY_HOME_URL })
        })
        return
    }

    uni.setStorageSync(PAY_PENDING_NAV_KEY, target)
    uni.reLaunch({
        url: PAY_USER_TAB_URL,
        fail: () => {
            uni.removeStorageSync(PAY_PENDING_NAV_KEY)
            uni.reLaunch({ url: PAY_HOME_URL })
        }
    })
}

/**
 * @description 获取最强交易信号列表
 * @return { Promise }
 */
export function unifiedorder(data: object) {
    return request.post({ url: '/pay/unifiedorder', data })
}

/**
 * 查询订单状态
 */
export function checkOrderStatus(orderId: string) {
    return request.get({ url: `/pay/order/${orderId}/status` });
};

/**
 * 苹果内购凭证验证（后端验证 receipt 并创建订单）
 */
export function appleIAPVerify(data: object) {
    return request.post({ url: '/pay/apple/iap/verify', data })
}
