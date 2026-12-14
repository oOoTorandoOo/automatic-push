// utils/platform.ts

// 平台类型
export type Platform = 'app' | 'h5' | 'weixin' | 'alipay' | 'unknown';

// 检测运行平台
export function getPlatform(): Platform {
    // #ifdef APP-PLUS || APP-HARMONY
    return 'app'
    // #endif

    // #ifdef H5
    return 'h5'
    // #endif

    // #ifdef MP-WEIXIN
    return 'weixin'
    // #endif

    // #ifdef MP-ALIPAY
    return 'alipay'
    // #endif

    return 'unknown'
}

// WebSocket URL处理
export function getWebSocketUrl(baseUrl: string): string {
    const platform = getPlatform()

    switch (platform) {
        case 'weixin':
        case 'alipay':
            // 小程序需要wss协议
            return baseUrl.replace('ws://', 'wss://')
        case 'app':
            // APP可能需要特定配置
            return baseUrl
        case 'h5':
        default:
            return baseUrl
    }
}

// 网络状态监听
export function setupNetworkListener(callback: (isConnected: boolean) => void): void {
    const platform = getPlatform()

    if (platform === 'h5') {
        if (typeof window !== 'undefined') {
            window.addEventListener('online', () => callback(true))
            window.addEventListener('offline', () => callback(false))
        }
    } else {
        uni.onNetworkStatusChange((res: { isConnected: boolean }) => {
            callback(res.isConnected)
        })
    }
}

// 获取设备信息
export interface DeviceInfo {
    platform: Platform;
    system: string;
    version: string;
    model: string;
}

export async function getDeviceInfo(): Promise<DeviceInfo> {
    const platform = getPlatform()

    if (platform === 'h5') {
        return {
            platform,
            system: navigator.platform,
            version: navigator.userAgent,
            model: 'Browser'
        }
    } else {
        const systemInfo = await uni.getSystemInfo()
        return {
            platform,
            system: systemInfo.platform || 'unknown',
            version: systemInfo.system || 'unknown',
            model: systemInfo.model || 'unknown'
        }
    }
}