import request from '@/utils/request'

/**
 * 提交反馈
 */
export function submitFeedback(data: object) {
    return request.post({ url: '/push/feedback/add', data })
}

