import request from '@/utils/request'

/**
 * @description 获取文章分类
 * @return { Promise }
 */
export function getArticleCate() {
    return request.get({ url: '/api/articleCategory/list' })
}
/**
 * 获取所有文章分类，不分是否显示
 * @returns 
 */
export function getAllArticleCate() {
    return request.get({ url: '/api/articleCategory/all' })
}

/**
 * @description 获取文章列表
 * @return { Promise }
 */
export function getArticleList(data: Record<string, any>) {
    return request.get({ url: '/api/article/list', data: data })
}

/**
 * @description 获取相关文章列表
 * @return { Promise }
 */
export function getRelatedArticleList(data: Record<string, any>) {
    return request.get({ url: '/api/article/related', data: data })
}



/**
 * @description 获取文章详情
 * @return { Promise }
 * @param data
 */
export function getArticleDetail(data: { id: string; userId: string }) {
    return request.post({
        url: '/api/article/details',
        data: data
    })
}


/**
 * @description 发布文章
 * @return { Promise }
 * @param data
 */
export function publishArticle(data: any) {
    return request.post({ url: '/api/article/publish', data: data })
}

/**
 * @description 加入收藏
 * @return { Promise }
 * @param data
 */
export function addCollect(data: { articleId: string }) {
    return request.post({ url: '/collect', data: data })
}

/**
 * @description 取消收藏
 * @return { Promise }
 * @param data
 */
export function cancelCollectByArticleId(data: { articleId: string }) {
    return request.delete({ url: '/collect/' + data.articleId })
}

/**
 * @description 取消收藏
 * @return { Promise }
 * @param data
 */
export function cancelCollect(data: { id: string }) {
    return request.delete({ url: '/collect', data: [data.id] })
}

/**
 * @description 获取收藏列表
 * @return { Promise }
 */
export function getCollect(pageNo: number, pageSize: number) {
    const data = { current: pageNo, size: pageSize }
    return request.get({ url: '/collect/page', data: data })
}
// ...existing code...

// 获取评论列表
export const getComments = (data: any) => {
    return request.post({ url: '/appArticle/comments', data });
};

// 添加评论
export const addComment = (data: any) => {
    return request.post({ url: '/appArticle/comments', data });
};

// 点赞评论
export const likeComment = (data: any) => {
    return request.post({ url: '/appArticle/comments/like', data });
};