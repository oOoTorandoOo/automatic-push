import request from '@/utils/request'

//首页数据
export function getIndex() {
    return request.get({ url: '/index/index' })
}

//首页文章
// ignoreCancel:true 防止相同 URL 的连续请求被 requestCancel 机制意外中止（鸿蒙 NEXT complete 回调异步触发的竞态问题）
export function getIndexArticles(data: any) {
    return request.post({ url: '/index/article/list', data }, { ignoreCancel: true })
}

// 装修页面
export function getDecorate(data: any) {
    return request.get({ url: '/index/decorate', data })
}

