import { ConfigEnv, defineConfig, loadEnv, Plugin } from 'vite'
import path from 'node:path'
import uni from '@dcloudio/vite-plugin-uni'
import tailwindcss from 'tailwindcss'
import autoprefixer from 'autoprefixer'
import postcssRemToResponsivePixel from 'postcss-rem-to-responsive-pixel'
import postcssWeappTailwindcssRename from 'weapp-tailwindcss-webpack-plugin/postcss'
import vwt from 'weapp-tailwindcss-webpack-plugin/vite'

const viteConfig = defineConfig((mode: ConfigEnv) => {
    // 在 defineConfig 内部读取，确保 HBuilderX/uni-cli 已将 UNI_PLATFORM 注入环境
    const platform = process.env.UNI_PLATFORM || ''
    const isH5 = platform === 'h5'
    const isApp = platform.startsWith('app')   // 覆盖 app / app-harmony / app-plus 等所有 app 变体
    const isQuickapp = platform.startsWith('quickapp-webview')
    const weappTailwindcssDisabled = isH5 || isApp || isQuickapp

    const postcssPlugin = [autoprefixer(), tailwindcss()]
    if (!weappTailwindcssDisabled) {
        postcssPlugin.push(
            postcssRemToResponsivePixel({
                rootValue: 32,
                propList: ['*'],
                transformUnit: 'rpx'
            })
        )
        postcssPlugin.push(postcssWeappTailwindcssRename())
    }

    const env = loadEnv(mode.mode, process.cwd())

    // 非 H5 平台统一将 vue 指向 @dcloudio/uni-app-vue 的 runtime，
    // 该包导出了 uni-app 内部依赖的 isInSSRComponentSetup 等符号。
    // 对于 app 平台，@dcloudio/vite-plugin-uni 会在插件层面覆盖此 alias，不会冲突。
    const vueRuntime = path.resolve(
        mode.command === 'build'
            ? 'node_modules/@dcloudio/uni-app-vue/dist/vue.runtime.esm.prod.js'
            : 'node_modules/@dcloudio/uni-app-vue/dist/vue.runtime.esm.dev.js'
    )

    // 除微信小程序（原生支持 WXS）外，所有平台都补全 WXS 虚拟模块的 default 导出，
    // 避免 Rollup 报 "default is not exported" 错误（export null 后 typeof 检查为 false，无副作用）
    const fixWxsPlugin: Plugin | null = (platform !== 'mp-weixin')
        ? {
            name: 'fix-wxs-default-export',
            enforce: 'post',
            transform(code: string, id: string) {
                if ((id.includes('type=wxs') || id.includes('lang.wxs')) && !code.includes('export default')) {
                    return { code: code + '\nexport default null', map: null }
                }
            }
        }
        : null

    return {
        plugins: [uni(), fixWxsPlugin, weappTailwindcssDisabled ? undefined : vwt()],
        resolve: {
            alias: isH5 ? {} : { vue: vueRuntime }
        },
        // 小程序环境不压缩,方便调试
        // build: {
        //     minify: false
        // },
        css: {
            postcss: {
                plugins: postcssPlugin
            }
        },
        server: {
            port: 8090,
            hmr: true, // 启用热更新
            proxy: {
                '/api': {
                    target: env.VITE_APP_BASE_URL, // 目标服务器地址
                    changeOrigin: true, // 是否修改请求头中的 Origin 字段
                    rewrite: (path) => path.replace(/^\/api/, '')
                },
                '/mobile/api': {
                    target: env.VITE_APP_BASE_URL, // 目标服务器地址
                    changeOrigin: true, // 是否修改请求头中的 Origin 字段
                    rewrite: (path) => path.replace(/^\/mobile\/api/, '')
                }
            }
        }
    }
})

// https://vitejs.dev/config/
export default viteConfig
