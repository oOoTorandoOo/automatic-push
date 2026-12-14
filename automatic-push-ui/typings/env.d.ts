/// <reference types="vite/client" />

interface ImportMetaEnv {
    readonly VITE_APP_NAME?: string
    readonly VITE_APP_TITLE?: string
    readonly VITE_SERVICE_EMAIL?: string
    readonly VITE_CUSTOMER_WECHAT?: string
    /** 微信客服企业 ID */
    readonly VITE_WECHAT_KF_CORP_ID?: string
    /** 微信客服账号链接 */
    readonly VITE_WECHAT_KF_URL?: string
    readonly VITE_VERIFY_ENABLE?: string
    readonly VITE_VERIFY_IMAGE_ENABLE?: string
    /** App/H5 分享落地页域名，如 https://h5.signalhive.com.cn（不要末尾斜杠） */
    readonly VITE_H5_SHARE_BASE_URL?: string
}

interface ImportMeta {
    readonly env: ImportMetaEnv
}

declare module '*.vue' {
    import { DefineComponent } from 'vue'
    // eslint-disable-next-line @typescript-eslint/no-explicit-any, @typescript-eslint/ban-types
    const component: DefineComponent<{}, {}, any>
    export default component
}

declare interface Window {
    signLink: string
}

declare module 'uview-plus'
declare module 'weixin-js-sdk'
