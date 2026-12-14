import { i18n } from '@/locale'

export const TAB_PAGES = [
  '/pages/select/index',
  '/pages/create/index',
  '/pages/publish/index',
  '/pages/mine/index'
]

export function switchXbgTab(url: string) {
  const pages = getCurrentPages()
  const cur = pages[pages.length - 1]
  const route = cur ? '/' + (cur as any).route : ''
  if (route === url) return
  const isTab = TAB_PAGES.includes(url)
  if (isTab) {
    uni.redirectTo({ url })
  } else {
    uni.navigateTo({ url })
  }
}

export function go(url: string) {
  uni.navigateTo({ url })
}

export function back() {
  const pages = getCurrentPages()
  console.log(pages)
  if (pages.length > 1) uni.navigateBack()
  else uni.redirectTo({ url: '/pages/select/index' })
}

export function toast(title: string) {
  uni.showToast({ title, icon: 'none' })
}

export function statusBarHeight() {
  try {
    return uni.getSystemInfoSync().statusBarHeight || 20
  } catch {
    return 20
  }
}

export function tabbarHeight() {
  try {
    const inset = uni.getSystemInfoSync().safeAreaInsets?.bottom || 0
    // 62px content + safe area, at least mock 84px feel
    return 62 + Math.max(inset, 16)
  } catch {
    return 84
  }
}

export function formatInTz(iso: string | null | undefined, tz = 'Asia/Shanghai', opt?: Intl.DateTimeFormatOptions) {
  if (!iso) return ''
  try {
    const d = new Date(iso)
    return new Intl.DateTimeFormat('zh-CN', {
      timeZone: tz,
      year: 'numeric',
      month: '2-digit',
      day: '2-digit',
      ...(opt || {})
    }).format(d)
  } catch {
    return iso
  }
}

export function formatDateTime(iso: string | null | undefined, tz = 'Asia/Shanghai') {
  if (!iso) return ''
  try {
    const d = new Date(iso)
    return new Intl.DateTimeFormat('zh-CN', {
      timeZone: tz,
      month: 'numeric',
      day: 'numeric',
      hour: '2-digit',
      minute: '2-digit',
      hour12: false
    }).format(d).replace(' ', ' · ')
  } catch {
    return iso
  }
}

export function t(key: string, values?: Record<string, any>) {
  return i18n.global.t(key, values as any)
}

/** 打开平台官方授权页。优先系统浏览器 / 新窗口，避免自造授权页。 */
export function openOfficialAuthUrl(url: string, title?: string) {
  if (!url) return
  const plus = typeof globalThis !== 'undefined' ? (globalThis as any).plus : null
  if (plus?.runtime?.openURL) {
    plus.runtime.openURL(url)
    return
  }
  if (typeof window !== 'undefined' && typeof window.open === 'function') {
    window.open(url, '_blank', 'noopener')
    return
  }
  uni.navigateTo({
    url: `/pages/webview/webview?url=${encodeURIComponent(url)}&title=${encodeURIComponent(title || '')}`
  })
}
