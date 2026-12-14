import request from '@/utils/request'

export interface UserMessageDTO {
    id: number
    bizType: string
    bizId?: number
    title?: string
    content?: string
    payload?: string
    isRead?: number
    createdTime?: string
}

export interface UserMessageStateDTO {
    bizType: string
    unreadCount?: number
    cnt?: number
}

/**
 * 按业务类型获取站内信列表（page/size 由前端按可视高度计算）
 */
export function getMessageList(data: {
    bizType?: string
    page?: number
    current?: number
    size?: number
}) {
    return request.post({ url: '/message/list', data })
}

/**
 * 各类型未读数量；不传 bizType 时返回全部分组及 all 合计
 */
export function getMessageUnreadCount(bizType?: string) {
    return request.get({
        url: '/message/unread-count',
        data: bizType ? { bizType } : undefined,
    })
}

/**
 * 标记单条已读
 */
export function markMessageRead(id: number) {
    return request.post({ url: `/message/read/${id}` })
}

/**
 * 标记全部已读
 */
export function markAllMessagesRead() {
    return request.post({ url: '/message/read-all' })
}
