const BLOCKED_VIDEO_HOSTS = ['video.twimg.com']

/** 这些地址在页面内嵌播放会被拒绝，需要在新标签直接打开。 */
export function isBlockedVideoUrl(src: string) {
  const raw = (src || '').trim()
  if (!raw || raw.startsWith('<')) return false
  try {
    const host = new URL(raw).hostname.toLowerCase()
    return BLOCKED_VIDEO_HOSTS.some((item) => host === item || host.endsWith(`.${item}`))
  } catch {
    return BLOCKED_VIDEO_HOSTS.some((item) => raw.toLowerCase().includes(item))
  }
}

export function openExternalVideo(src: string) {
  const url = (src || '').trim()
  if (!url || typeof window === 'undefined') return
  window.open(url, '_blank', 'noopener,noreferrer')
}
