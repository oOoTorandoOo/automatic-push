import { App } from 'vue'
import { applyLocale, getStoredLocale, i18n } from '@/locale'

export default (app: App) => {
    applyLocale(getStoredLocale())
    app.use(i18n)
}
