import { createSSRApp } from 'vue'
import App from './App.vue'
import plugins from './plugins'
import { setupRouter } from './router'
import './styles/index.scss'
import uviewPlus from 'uview-plus'
import PcLayout from '@/components/pc-layout/pc-layout.vue'
import Tabbar from '@/components/tabbar/tabbar.vue'
import NewsCard from '@/components/news-card/news-card.vue'

export function createApp() {
    const app = createSSRApp(App)

    Promise.resolve().then(() => {
        setupRouter()
    })
    app.use(plugins)
    app.use(uviewPlus)

    // 全局注册组件，确保在 app-harmony 等平台 easycom 不支持时仍能正常解析
    app.component('pc-layout', PcLayout)
    app.component('tabbar', Tabbar)
    app.component('news-card', NewsCard)

    return {
        app
    }
}
