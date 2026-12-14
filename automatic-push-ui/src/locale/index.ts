import { createI18n } from 'vue-i18n'
import zhHans from './zh-Hans'
import en from './en'

const LOCALE_KEY = 'xbg_locale'

export function getStoredLocale() {
  try {
    return uni.getStorageSync(LOCALE_KEY) || 'zh-Hans'
  } catch {
    return 'zh-Hans'
  }
}

export function setStoredLocale(locale: string) {
  uni.setStorageSync(LOCALE_KEY, locale)
}

export const i18n = createI18n({
  legacy: false,
  locale: 'zh-Hans',
  fallbackLocale: 'zh-Hans',
  messages: {
    'zh-Hans': zhHans,
    en
  }
})

export function applyLocale(locale: string) {
  const loc = locale === 'en' ? 'en' : 'zh-Hans'
  i18n.global.locale.value = loc as 'zh-Hans' | 'en'
  setStoredLocale(loc)
}
