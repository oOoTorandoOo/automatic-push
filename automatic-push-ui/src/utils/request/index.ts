import HttpRequest from './http'
import { merge } from 'lodash-es'
import { HttpRequestOptions, RequestHooks } from './type'
import { getToken } from '../auth'
import { RequestCodeEnum, RequestMethodsEnum } from '@/enums/requestEnums'
import { adaptationUrl } from '@/utils/util'
import { apiPath } from '@/api/xbg/config'
import cache from '@/utils/cache'
import { getPlatform } from '@/utils/platform'

const requestHooks: RequestHooks = {
    requestInterceptorsHook(options, config) {
        const { baseUrl, withToken } = config
        options.header = options.header ?? {}
        // 先做单体/微服务路径适配，再给业务接口加 /push 等网关前缀。
        // apiPath 会跳过 /auth/**（如 POST /auth/oauth2/token），且已带前缀的不重复添加。
        options.url = apiPath(adaptationUrl(options.url) || options.url || '')
        if (baseUrl) {
            options.url = `${baseUrl}${options.url}`
        }
        const token = getToken()

        // 添加token
        if (withToken && token) {
            options.header['Authorization'] = `Bearer ${options.header.token || token}`
        }

        // 添加终端类型
        const isToc = import.meta.env.VITE_IS_TOC;
        if (isToc === "true") {
            options.header['CLIENT-TOC'] = 'Y'
        }

        // 添加租户ID
        if (cache.getTenant()) {
            options.header['TENANT-ID'] = cache.getTenant()
        }

        return options
    },
    async responseInterceptorsHook(response) {
        const { statusCode, data } = response as any
        switch (statusCode) {
            case RequestCodeEnum.SUCCESS:
                return response.data
            case RequestCodeEnum.REQUEST_424_ERROR:
                uni.redirectTo({
                    url: '/packages/pages/login/login'
                })
                return Promise.reject()
            case RequestCodeEnum.REQUEST_CODE_ERROR:
            case RequestCodeEnum.REQUEST_401_ERROR:
                return Promise.reject(data.msg)
            case RequestCodeEnum.SYSTEM_ERROR:
                uni.$u.toast('系统错误')
                return Promise.reject(response.data)
            default:
                return data
        }
    },
    async responseInterceptorsCatchHook(options, error) {
        if (options.method?.toUpperCase() == RequestMethodsEnum.POST) {
            // uni.$u.toast('请求失败，请重试')
            console.log("请求失败，请重试");
        }
        return Promise.reject(error)
    }
}

/**
 * 获取请求的 baseUrl
 * 优化策略：
 * - H5平台 且 VITE_IS_H5=true：使用 '/api' 相对路径（开发时通过代理转发）
 * - 其他平台（小程序、APP）：必须使用完整的 URL
 */
function getBaseUrl(): string {
    const platform = getPlatform();
    const isH5Env = import.meta.env.VITE_IS_H5 === 'true';
    const baseUrl = import.meta.env.VITE_APP_BASE_URL || '';

    // 只有在真实的 H5 平台 且 配置为 H5 模式时，才使用相对路径
    if (platform === 'h5' && isH5Env) {
        console.log('🌐 [Request] H5平台使用相对路径: /api');
        return '/api';
    }

    // 小程序、APP 等其他平台必须使用完整 URL
    console.log(`📱 [Request] ${platform}平台使用完整URL: ${baseUrl}`);
    return baseUrl;
}

const defaultOptions: HttpRequestOptions = {
    requestOptions: {
        timeout: 10 * 1000
    },
    baseUrl: getBaseUrl(),
    // baseUrl: import.meta.env.VITE_IS_H5 === 'true' ? '/api' : `${import.meta.env.VITE_APP_BASE_URL}`,
    // baseUrl: `${import.meta.env.VITE_APP_BASE_URL}`,

    //是否返回默认的响应
    isReturnDefaultResponse: false,
    // 需要对返回数据进行处理
    isTransformResponse: true,
    // 忽略重复请求
    ignoreCancel: false,
    // 是否携带token
    withToken: true,
    isAuth: false,
    retryCount: 2,
    retryTimeout: 1000,
    requestHooks: requestHooks
}

function createRequest(opt?: HttpRequestOptions) {
    return new HttpRequest(
        // 深度合并
        merge(defaultOptions, opt || {})
    )
}
const request = createRequest()
export default request
