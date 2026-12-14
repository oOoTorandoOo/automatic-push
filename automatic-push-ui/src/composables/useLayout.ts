// composables/useLayout.ts
import { computed } from 'vue';
import { getPlatform } from '@/utils/platform';

// 内联类型
type DeviceType = 'mobile' | 'tablet' | 'desktop';

/**
 * 布局相关的组合式函数
 * 使用环境变量判断，避免条件编译不生效的问题
 */
export function useLayout() {

    // H5 环境，动态导入 layoutStore
    try {
        const { useLayoutStore } = require('@/stores/layout');
        const layoutStore = useLayoutStore();

        // 非 H5 环境，直接返回默认移动端配置
        // console.log("############layoutStore.isPC:", getPlatform());
        // if (import.meta.env.VITE_IS_H5 !== 'true') {
        if (getPlatform() !== 'h5') {
            return {
                deviceType: computed(() => 'mobile' as DeviceType),
                containerWidth: computed(() => 750),
                isPC: computed(() => false),
                isMobile: computed(() => true),
                isTablet: computed(() => false),
                isDesktop: computed(() => false),
                containerStyle: computed(() => ({})),
                containerClass: computed(() => 'device-mobile'),
            };
        }


        return {
            deviceType: computed(() => layoutStore.deviceType),
            containerWidth: computed(() => layoutStore.containerWidth),
            isPC: computed(() => layoutStore.isPC),
            isMobile: computed(() => layoutStore.isMobile),
            isTablet: computed(() => layoutStore.isTablet),
            isDesktop: computed(() => layoutStore.isDesktop),
            containerStyle: computed(() => {
                if (layoutStore.isMobile) {
                    return {};
                }
                return {
                    maxWidth: `${layoutStore.containerWidth}px`,
                    margin: '0 auto',
                };
            }),
            containerClass: computed(() => {
                return `device-${layoutStore.deviceType}`;
            }),
        };
    } catch {
        // 导入失败时返回默认值
        return {
            deviceType: computed(() => 'mobile' as DeviceType),
            containerWidth: computed(() => 750),
            isPC: computed(() => false),
            isMobile: computed(() => true),
            isTablet: computed(() => false),
            isDesktop: computed(() => false),
            containerStyle: computed(() => ({})),
            containerClass: computed(() => 'device-mobile'),
        };
    }
}
