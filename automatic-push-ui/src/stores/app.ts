import { defineStore } from 'pinia'
import { getConfig, getAppModeConfig } from '@/api/app'
import { APP_NAME, APP_VERSION } from '@/config/brand'

const AUDIT_MODE_CACHE_KEY = 'APP_MODE';
const CACHE_EXPIRE_TIME = 24 * 60 * 60 * 1000; // 1天
const BACKGROUND_CHECK_INTERVAL = 5 * 60 * 1000; // 后台检查间隔：5分钟

interface ConfigCache {
    appMode: boolean;
    timestamp: number;
    version: string;
}

interface AppSate {
    config: Record<string, any>
    isAuditMode: boolean
    isAuditModeLoaded: boolean
}

export const useAppStore = defineStore({
    id: 'appStore',
    state: (): AppSate => ({
        config: {},
        isAuditMode: false,
        isAuditModeLoaded: false
    }),
    getters: {
        getAppName: () => APP_NAME,
        getAppVersion: () => APP_VERSION,
        getWebsiteConfig: (state) => state.config.website || {},
        getLoginConfig: (state) => state.config.login || {},
        getTabbarConfig: (state) => state.config.tabbar || [],
        getStyleConfig: (state) => state.config.style || {},
        getH5Config: (state) => state.config.h5 || {}
    },
    actions: {
        getImageUrl(url: string) {
            const { VITE_APP_BASE_URL, VITE_IS_H5 } = import.meta.env
            if (url && url.startsWith('http')) {
                return url
            }
            // Otherwise, append VITE_APP_BASE_URL to the url
            return VITE_IS_H5 === 'true' ? `/api${url}` : `${VITE_APP_BASE_URL}${url}`
        },
        async getConfig() {
            const { data } = await getConfig()
            this.config = data

            console.log('底部导航加载成功:', JSON.stringify(this.config));
        },

        /**
         * 初始化非会员模式（优化版本 - 支持后台校验）
         */
        async initAuditMode(): Promise<void> {
            if (this.isAuditModeLoaded) {
                return;
            }

            try {
                // 1. 先读取本地缓存
                const cached = uni.getStorageSync(AUDIT_MODE_CACHE_KEY);
                const now = Date.now();
                let shouldBackgroundCheck = false;

                if (cached) {
                    const cacheData: ConfigCache = JSON.parse(cached);

                    // 2. 缓存有效期内先使用缓存（快速启动）
                    if (now - cacheData.timestamp < CACHE_EXPIRE_TIME) {
                        this.isAuditMode = cacheData.appMode;
                        this.isAuditModeLoaded = true;
                        console.log('使用缓存的非会员模式:', this.isAuditMode);

                        // 3. 如果距离上次检查超过5分钟，后台静默校验服务器状态
                        if (now - cacheData.timestamp > BACKGROUND_CHECK_INTERVAL) {
                            shouldBackgroundCheck = true;
                            console.log('后台检查非会员模式状态...');
                        }
                    }
                }

                // 4. 无缓存、缓存过期或需要后台检查，从服务器获取
                if (!this.isAuditModeLoaded || shouldBackgroundCheck) {
                    const response = await getAppModeConfig();
                    if (response.code === 0 && response.data) {
                        const appMode = response.data.appMode === "1";
                        const version = response.data.appModeVersion || Date.now().toString();

                        // 检测到状态变化
                        if (this.isAuditMode !== appMode) {
                            console.log(`非会员模式状态变化: ${this.isAuditMode} -> ${appMode}`);
                            this.isAuditMode = appMode;

                            // ⚠️ 特别处理：如果非会员模式关闭，立即通知用户
                            // if (!appMode) {
                            //     console.log('✅ 非会员模式已关闭，应用可正常使用');
                            //     // 可以在这里添加通知逻辑
                            //     uni.showToast({
                            //         title: '非会员已通过',
                            //         icon: 'success',
                            //         duration: 2000
                            //     });
                            // }
                        } else {
                            this.isAuditMode = appMode;
                        }

                        // 保存到缓存
                        const newCache: ConfigCache = {
                            appMode,
                            timestamp: Date.now(),
                            version
                        };
                        uni.setStorageSync(AUDIT_MODE_CACHE_KEY, JSON.stringify(newCache));
                    }
                }

                this.isAuditModeLoaded = true;
                console.log('非会员模式初始化完成:', this.isAuditMode);

            } catch (error) {
                console.error('非会员模式初始化失败:', error);
                // 出错时如果已有缓存则使用缓存，否则默认关闭非会员模式
                if (!this.isAuditModeLoaded) {
                    this.isAuditMode = false;
                }
                this.isAuditModeLoaded = true;
            }
        },

        /**
         * 手动刷新非会员模式状态（强制从服务器获取）
         */
        async refreshAuditMode(): Promise<boolean> {
            try {
                console.log('手动刷新非会员模式状态...');
                const response = await getAppModeConfig();

                if (response.code === 0 && response.data) {
                    const appMode = response.data.appMode === "1";
                    const version = response.data.appModeVersion || Date.now().toString();
                    const oldMode = this.isAuditMode;

                    this.isAuditMode = appMode;
                    this.isAuditModeLoaded = true;

                    // 更新缓存
                    const newCache: ConfigCache = {
                        appMode,
                        timestamp: Date.now(),
                        version
                    };
                    uni.setStorageSync(AUDIT_MODE_CACHE_KEY, JSON.stringify(newCache));

                    if (oldMode !== appMode) {
                        console.log(`非会员模式状态已更新: ${oldMode} -> ${appMode}`);
                    }

                    return appMode;
                }

                return this.isAuditMode;
            } catch (error) {
                console.error('刷新非会员模式失败:', error);
                return this.isAuditMode;
            }
        },

        /**
         * 清除非会员模式缓存（用于调试或强制更新）
         */
        clearAuditModeCache(): void {
            uni.removeStorageSync(AUDIT_MODE_CACHE_KEY);
            this.isAuditModeLoaded = false;
            console.log('非会员模式缓存已清除');
        }
    }
})
