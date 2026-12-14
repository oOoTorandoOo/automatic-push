import { defineStore } from 'pinia'
import { themeColors, type ThemeType } from '@/theme'

export const useThemeStore = defineStore('theme', {
    state: () => ({
        currentTheme: 'default' as ThemeType,
        themeColors: themeColors.default
    }),

    actions: {
        // 切换主题
        setTheme(theme: ThemeType) {
            this.currentTheme = theme
            this.themeColors = themeColors[theme]

            // 持久化保存
            uni.setStorageSync('app_theme', theme)

            // 更新页面样式
            this.updatePageStyle()
        },

        // 初始化主题
        initTheme() {
            const savedTheme = uni.getStorageSync('app_theme') as ThemeType
            if (savedTheme && themeColors[savedTheme]) {
                this.setTheme(savedTheme)
            }
        },

        // 更新页面样式(用于动态修改CSS变量)
        updatePageStyle() {
            // H5端支持CSS变量
            // #ifdef H5
            const root = document.documentElement
            Object.entries(this.themeColors).forEach(([key, value]) => {
                root.style.setProperty(`--${key}`, value)
            })
            // #endif
        }
    }
})