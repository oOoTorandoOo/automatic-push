// utils/responsive.ts

/**
 * 设备类型
 */
export type DeviceType = 'mobile' | 'tablet' | 'desktop';

/**
 * 响应式断点
 */
export const BREAKPOINTS = {
    mobile: 768,
    tablet: 1024,
    desktop: 1280,
    wide: 1920,
} as const;

/**
 * PC 端容器最大宽度 - 调整为更窄，增加两边留白
 */
export const PC_MAX_WIDTH = {
    small: 600,    // 平板：更窄，接近大手机尺寸
    medium: 800,   // 小屏PC：稍宽一点
    large: 1000,    // 大屏PC：最大宽度，仍然保持紧凑
} as const;

/**
 * 安全检测是否为 H5 环境
 * 避免在 APP 环境中访问 window 导致崩溃
 */
function isH5Environment(): boolean {
    // 使用环境变量判断，这是最安全的方式
    if (import.meta.env.VITE_IS_H5 !== 'true') {
        return false;
    }
    // 双重检查：确保 window 存在
    try {
        return typeof window !== 'undefined' && typeof window.innerWidth === 'number';
    } catch {
        return false;
    }
}

/**
 * 检测当前设备类型
 */
export function getDeviceType(): DeviceType {
    // 只在 H5 环境下检测设备类型
    if (isH5Environment()) {
        try {
            const width = window.innerWidth;
            if (width < BREAKPOINTS.mobile) {
                return 'mobile';
            } else if (width < BREAKPOINTS.desktop) {
                return 'tablet';
            }
            return 'desktop';
        } catch {
            return 'mobile';
        }
    }

    // 非H5环境（APP、小程序）默认为移动端
    return 'mobile';
}

/**
 * 判断是否为PC端
 */
export function isPC(): boolean {
    // 只在 H5 环境下判断
    if (isH5Environment()) {
        try {
            const width = window.innerWidth;
            return width >= BREAKPOINTS.tablet;
        } catch {
            return false;
        }
    }

    return false;
}

/**
 * 判断是否为移动端
 */
export function isMobile(): boolean {
    return !isPC();
}

/**
 * 获取适配后的容器宽度
 */
export function getContainerWidth(): number {
    // 只在 H5 环境下计算
    if (isH5Environment()) {
        try {
            const width = window.innerWidth;
            if (width < BREAKPOINTS.mobile) {
                return width; // 移动端全宽
            } else if (width < BREAKPOINTS.desktop) {
                return PC_MAX_WIDTH.small; // 平板使用移动端宽度
            } else if (width < BREAKPOINTS.wide) {
                return PC_MAX_WIDTH.medium; // 普通PC
            }
            return PC_MAX_WIDTH.large; // 大屏PC
        } catch {
            return PC_MAX_WIDTH.small;
        }
    }

    return PC_MAX_WIDTH.small;
}

/**
 * 监听窗口大小变化
 */
export function onResize(callback: (deviceType: DeviceType) => void): () => void {
    // 只在 H5 环境下监听
    if (isH5Environment()) {
        try {
            const handler = () => {
                callback(getDeviceType());
            };
            window.addEventListener('resize', handler);
            return () => window.removeEventListener('resize', handler);
        } catch {
            return () => { };
        }
    }

    return () => { };
}

/**
 * 根据设备类型返回不同的值
 */
export function responsive<T>(config: {
    mobile: T;
    tablet?: T;
    desktop?: T;
}): T {
    const deviceType = getDeviceType();

    switch (deviceType) {
        case 'desktop':
            return config.desktop || config.tablet || config.mobile;
        case 'tablet':
            return config.tablet || config.mobile;
        case 'mobile':
        default:
            return config.mobile;
    }
}
