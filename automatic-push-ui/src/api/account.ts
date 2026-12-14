import request from "@/utils/request";
import { encryption, encryptionBase64 } from "@/utils/util";
import qs from "qs";

const basicAuth =
    "Basic " + encryptionBase64(import.meta.env.VITE_OAUTH2_APP_CLIENT);


/**
 * 获取微信H5授权URL
 */
export const getWechatAuthUrl = (data: {
    redirectUri: string;
    state?: string;
}) => {
    return request.get({ url: '/api/auth/wechat/h5/url', data });
};

// 手机验证码登录
export function mobileLogin({ mobile, code }: Record<string, any>) {
    const form = {
        mobile: `APP-SMS@${mobile}`,
        code,
        grant_type: "mobile",
        scope: "server",
    };

    return request.post(
        {
            url: "/auth/oauth2/token?" + qs.stringify(form),
            header: {
                Authorization: basicAuth, //"mini:mini"
                "content-type": "application/x-www-form-urlencoded",
            },
        },
        { withToken: false }
    );
}

// 账号密码登录
export function accountLogin(data: Record<string, any>) {
    data.grant_type = 'password'
    data.scope = 'server'

    return request.post(
        {
            url: "/auth/oauth2/token?" + qs.stringify(data),
            header: {
                Authorization: basicAuth,
                "content-type": "application/x-www-form-urlencoded",
            },
        },
        { withToken: false }
    );
}

/**
 * 微信APP登录
 */
export const wechatAppLoginApi = (data: Record<string, any>) => {
    const form = {
        mobile: `WECHAT-APP@${data.code}`,
        code: data.code,
        grant_type: "mobile",
        scope: "server",
    };

    return request.post(
        {
            url: "/auth/oauth2/token?" + qs.stringify(form),
            header: {
                Authorization: basicAuth,
                "content-type": "application/x-www-form-urlencoded",
            },
        },
        { withToken: false }
    );
};

/**
 * 微信H5登录
 */
export const wechatH5LoginApi = (data: Record<string, any>) => {
    const form = {
        mobile: `WECHAT-H5@${data.code}`,
        code: data.code,
        grant_type: "mobile",
        scope: "server",
    };

    return request.post(
        {
            url: "/auth/oauth2/token?" + qs.stringify(form),
            header: {
                Authorization: basicAuth,
                "content-type": "application/x-www-form-urlencoded",
            },
        },
        { withToken: false }
    );
};

// 微信小程序登录
export function mnpLogin(code: string) {
    const form = {
        mobile: `APP-MINI@${code}`,
        code: code,
        grant_type: "mobile",
        scope: "server",
    };

    return request.post(
        {
            url: "/auth/oauth2/token?" + qs.stringify(form),
            header: {
                Authorization: basicAuth, //"mini:mini"
                "content-type": "application/x-www-form-urlencoded",
            },
        },
        { withToken: false }
    );
}

// 获取微信小程序手机号
export function getMiniPhone(code: string) {
    return request.post({ url: "/appsocial/miniapp/phone", data: { code } });
}

export function appLogin(code: string) {
    const form = {
        mobile: `APP-MINI@${code}`,
        code: code,
        grant_type: "mobile",
        scope: "server",
    };

    return request.post(
        {
            url: "/auth/oauth2/token?" + qs.stringify(form),
            header: {
                Authorization: basicAuth, //"mini:mini"
                "content-type": "application/x-www-form-urlencoded",
            },
        },
        { withToken: false }
    );
}

//注册
export function register(data: Record<string, any>) {
    return request.post({ url: "/appuser/register", data });
}

//忘记密码
export function forgotPassword(data: Record<string, any>) {
    return request.post({ url: "/login/forgotPassword", data });
}

//向微信请求code的链接
export function getWxCodeUrl() {
    return request.get({
        url: "/login/oaCodeUrl",
        data: { url: location.href },
    });
}

// 公众号登录
export function OALogin(p0: { code: string; }) {
    return;
}

/**
 * Apple 登录
 * @param identityToken Apple 返回的 JWT 身份令牌，用于后端验签
 * @param user          Apple 用户唯一标识（稳定不变）
 * @param nickname      用户姓名（仅首次授权时苹果才会返回）
 * @param email         用户邮箱（仅首次授权时苹果才会返回）
 */
export function appleLoginApi(data: {
    identityToken: string;
    user: string;
    nickname?: string;
    email?: string;
}) {
    const form = {
        mobile: `APPLE@${data.identityToken}`,
        code: data.identityToken,
        grant_type: 'mobile',
        scope: 'server',
        name: data.nickname || '',
        email: data.email || '',
    };

    console.log('Apple登录请求参数:', JSON.stringify(form));
    return request.post(
        {
            url: '/auth/oauth2/token?' + qs.stringify(form),
            header: {
                Authorization: basicAuth,
                'content-type': 'application/x-www-form-urlencoded',
            },
        },
        { withToken: false }
    );
}

/**
 * 华为账号登录。authorizationCode 为 uni.login 返回的授权码，由后端向华为换取用户标识。
 */
export function huaweiLoginApi(data: { authorizationCode: string }) {
    const form = {
        mobile: `HUAWEI@${data.authorizationCode}`,
        code: data.authorizationCode,
        grant_type: "mobile",
        scope: "server",
    };

    return request.post(
        {
            url: "/auth/oauth2/token?" + qs.stringify(form),
            header: {
                Authorization: basicAuth,
                "content-type": "application/x-www-form-urlencoded",
            },
        },
        { withToken: false }
    );
}

/**
 * @description 账户充值
 */
export function createRechargeOrder(data: { amount: number }) {
    return request.post({ url: '/account/recharge', data })
}

/**
 * @description 充值记录
 */
export function getRechargeRecords(data: object) {
    return request.post({ url: '/pay/order/list', data })
}

