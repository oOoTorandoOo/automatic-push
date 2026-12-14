// 主题配置
export const themeColors = {
    default: {
        name: '默认蓝',
        primary: '#f5b21b',
        primaryLight: '#f5b21b',
        primaryDark: '#1e53e5',
        success: '#52c41a',
        warning: '#ff9800',
        danger: '#f23645',
        info: '#2196f3',

        // 背景色
        bgPrimary: '#f5f7fa',
        bgSecondary: '#ffffff',
        bgTertiary: '#f8f9fd',

        // 文字色
        textPrimary: '#131722',
        textSecondary: '#787b86',
        textDisabled: '#b2b5be',

        // 边框色
        borderColor: '#e0e3eb',
        dividerColor: '#f0f2f5',
    },

    dark: {
        name: '暗黑模式',
        primary: '#3d5afe',
        primaryLight: '#7c8cff',
        primaryDark: '#304ffe',
        success: '#00e676',
        warning: '#ffab00',
        danger: '#ff1744',
        info: '#00b0ff',

        bgPrimary: '#1a1a1a',
        bgSecondary: '#2d2d2d',
        bgTertiary: '#242424',

        textPrimary: '#ffffff',
        textSecondary: '#b0b0b0',
        textDisabled: '#666666',

        borderColor: '#3d3d3d',
        dividerColor: '#333333',
    },

    green: {
        name: '清新绿',
        primary: '#00c853',
        primaryLight: '#69f0ae',
        primaryDark: '#00a048',
        success: '#4caf50',
        warning: '#ff9800',
        danger: '#f44336',
        info: '#00bcd4',

        bgPrimary: '#f1f8f4',
        bgSecondary: '#ffffff',
        bgTertiary: '#e8f5e9',

        textPrimary: '#1b5e20',
        textSecondary: '#558b2f',
        textDisabled: '#a5d6a7',

        borderColor: '#c8e6c9',
        dividerColor: '#e8f5e9',
    },

    purple: {
        name: '优雅紫',
        primary: '#9c27b0',
        primaryLight: '#ce93d8',
        primaryDark: '#7b1fa2',
        success: '#66bb6a',
        warning: '#ffa726',
        danger: '#ef5350',
        info: '#42a5f5',

        bgPrimary: '#faf5fc',
        bgSecondary: '#ffffff',
        bgTertiary: '#f3e5f5',

        textPrimary: '#4a148c',
        textSecondary: '#7b1fa2',
        textDisabled: '#ce93d8',

        borderColor: '#e1bee7',
        dividerColor: '#f3e5f5',
    }
}

export type ThemeType = keyof typeof themeColors