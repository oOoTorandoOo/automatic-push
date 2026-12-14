// stores/layout.ts
import { defineStore } from 'pinia';
import { ref, computed } from 'vue';
import { getDeviceType, getContainerWidth, isPC as checkIsPC, type DeviceType } from '@/utils/responsive';

export const useLayoutStore = defineStore('layout', () => {
    // 状态
    const deviceType = ref<DeviceType>('mobile');
    const containerWidth = ref<number>(750);

    // 计算属性
    const isPC = computed(() => deviceType.value !== 'mobile');
    const isMobile = computed(() => deviceType.value === 'mobile');
    const isTablet = computed(() => deviceType.value === 'tablet');
    const isDesktop = computed(() => deviceType.value === 'desktop');

    // 方法
    function updateDeviceInfo() {
        deviceType.value = getDeviceType();
        containerWidth.value = getContainerWidth();
    }

    function init() {
        // 只在 H5 环境下初始化（使用环境变量判断，更安全）
        if (import.meta.env.VITE_IS_H5 !== 'true') {
            return;
        }

        try {
            updateDeviceInfo();

            // 监听窗口变化
            if (typeof window !== 'undefined') {
                window.addEventListener('resize', updateDeviceInfo);
            }
        } catch (e) {
            console.warn('Layout init failed:', e);
        }
    }

    return {
        deviceType,
        containerWidth,
        isPC,
        isMobile,
        isTablet,
        isDesktop,
        updateDeviceInfo,
        init,
    };
});
