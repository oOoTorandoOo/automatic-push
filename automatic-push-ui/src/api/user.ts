import request from '@/utils/request'

export function getUserCenter(header?: any) {
    return request.get({ url: '/appuser/home', header })
}

// 个人编辑
export function userEdit(data: any) {
    return request.put({ url: '/appuser/edit', data })
}

// 绑定手机
export function userBindMobile(data: any, header?: any) {
    return request.post({ url: '/user/bindMobile', data, header }, { isAuth: true })
}

export function userChangePwd(data: any) {
    return request.put({ url: '/appuser/edit', data })
}

// 绑定小程序
export function mnpAuthBind(data: any) {
    return request.post({ url: '/user/bindMnp', data })
}

// 绑定公众号
export function oaAuthBind(data: any) {
    return request.post({ url: '/user/bindOa', data })
}

//更新微信小程序头像昵称
export function updateUser(data: Record<string, any>, header: any) {
    return request.post({ url: '/user/updateUser', data, header })
}

// 上报推送 CID（将设备 CID 与用户账号绑定）
export function bindPushCid(data: { cid: string }) {
    return request.post({ url: '/appuser/bindCid', data })
}

// 用户注销
export function revokeUser() {
    return request.post({ url: '/appuser/revoke' })
}
