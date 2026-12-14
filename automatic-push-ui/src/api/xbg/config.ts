/**
 * 业务接口经网关时加 VITE_PUSH_API_PREFIX（当前联调为 /push），不要使用 /trading。
 * 后端本身没有 context-path，端口 5001，Controller 在根路径
 * （/assets、/draft、/publish、/mine、/appuser、/appmobile、/login 等）。
 * /push 是网关识别小白鸽后端的前缀，网关再转发到 http://127.0.0.1:5001。
 *
 * 当前生效（走本机网关）：
 *   VITE_APP_BASE_URL=http://127.0.0.1:9999
 *   VITE_PUSH_API_PREFIX=/push
 *
 * 本机直连后端（备选，不是当前联调方式）：
 *   VITE_APP_BASE_URL=http://127.0.0.1:5001
 *   VITE_PUSH_API_PREFIX 保持空
 *
 * POST /auth/oauth2/token 以及其它独立 auth 服务路径（/auth/**）不加 /push，
 * 不要把 /push 设成全局所有请求的前缀，否则登录会打错服务。
 */
export const PUSH_API_PREFIX = String(import.meta.env.VITE_PUSH_API_PREFIX || '').replace(/\/$/, '')

/** 独立认证服务路径，不加业务前缀。 */
export function isAuthServicePath(url: string) {
  let path = url || ''
  const abs = path.match(/^https?:\/\/[^/]+(\/.*)?$/i)
  if (abs) path = abs[1] || '/'
  path = path.split('?')[0]
  if (!path.startsWith('/')) path = `/${path}`
  return (
    path === '/auth' ||
    path.startsWith('/auth/') ||
    path === '/api/auth' ||
    path.startsWith('/api/auth/')
  )
}

/**
 * 给业务路径加上网关前缀；已带前缀的不重复添加；独立 auth 路径原样返回。
 * 也支持传入绝对 URL（验证码图片等手动拼接的地址）。
 */
export function apiPath(path: string) {
  const prefix = PUSH_API_PREFIX
  if (!path || !prefix) return path

  let origin = ''
  let rest = path
  const abs = path.match(/^(https?:\/\/[^/?#]+)(\/.*)?$/i)
  if (abs) {
    origin = abs[1]
    rest = abs[2] || '/'
  }
  if (isAuthServicePath(rest)) return path
  const withSlash = rest.startsWith('/') ? rest : `/${rest}`
  if (
    withSlash === prefix ||
    withSlash.startsWith(`${prefix}/`) ||
    withSlash.startsWith(`${prefix}?`)
  ) {
    return `${origin}${withSlash}`
  }
  return `${origin}${prefix}${withSlash}`
}
