import request from '@/utils/request'

/**
 * @description 获取用户订阅合约列表
 * @return { Promise }
 */
export function getTopList() {
    return request.get({ url: '/contract/index' })
}


/**
 * 获取K线数据
 * @param {Object} params - 查询参数
 * @param {string} params.symbol - 合约代码
 * @param {string} params.period - 时间级别 (1m, 5m, 15m, 1h, 4h, 1d)
 * @param {number} params.limit - 数据条数
 */
export function getKLineData(data: object) {
    return request.post({ url: '/contract/kline', data })
}

/**
 * 获取指标数据
 * @param {Object} params - 查询参数
 * @param {string} params.symbol - 合约代码
 * @param {string} params.period - 时间级别 (1m, 5m, 15m, 1h, 4h, 1d)
 * @param {number} params.limit - 数据条数
 */
export function getIndicatorData(data: object) {
    return request.post({ url: '/contract/indicator', data })
}

/**
 * 获取系统合约列表
 * @param data 
 * @returns 
 */
export function getSystemContractList(data: object) {
    return request.post({ url: '/contract/system/list', data })
}

/**
 * 获取用户订阅的合约列表
 * @param data 
 * @returns 
 */
export function getContractList(data: object) {
    return request.post({ url: '/contract/user/list', data })
}

export function getContractDetail(symbol: string) {
    return request.post({ url: `/contract/detail/${symbol}` })
}
export function getCategoryList(type: number) {
    return request.post({ url: `/contract/category/list/${type}` })
}

/**
 * 订阅合约
 * @param {object} data - 合约代码
 */
export function subscriptionContract(data: object) {
    return request.post({ url: `/subscribe/add`, data })
}

/**
 * 获取合约下拉列表
 * @returns 
 */
export function getContractSelectList() {
    return request.post({ url: `/contract/list/select`, data: {} })
}
/**
 * 获取所有合约下拉列表
 * @returns 
 */
export function getContractSelectAllList() {
    return request.post({ url: `/contract/list/selectAll`, data: {} })
}


/**
 * 获取评分合约列表
 * @param data 查询参数
 * @returns 
 */
export function getScoreContractList(data: object) {
    return request.post({ url: `/score/result/list`, data })
}
/**
 * 获取评分合约详情
 * @param data 查询参数
 * @returns 
 */
export function getScoreDetailList(data: object) {
    return request.post({ url: `/score/result/detail`, data })
}

/**
 * 获取榜单列表
 * @param data 查询参数
 * @returns 
 */
export function getRankBoardList(data: object) {
    return request.post({ url: '/inst/rank/list', data })
}

/**
 * 获取机构统计数据
 * @param data 查询参数
 * @returns 
 */
export function getMemberStat(data: object) {
    return request.post({ url: '/inst/stat/detail', data })
}

/**
 * 获取机构历史统计数据
 * @param data 查询参数
 * @returns 
 */
export function getMemberHistory(data: object) {
    return request.post({ url: '/inst/stat/history', data })
}

/**
 * 获取机构列表
 * @param data 查询参数
 * @returns 
 */
export function getMemberList() {
    return request.post({ url: '/inst/list', data: {} })
}

/**
 * 获取机构合约排名
 * @param data 查询参数
 * @returns 
 */
export function getMemberContractRank(data: object) {
    return request.post({ url: '/inst/contract/rank', data })
}

/**
 * 获取交易日期
 * @param data 查询参数
 * @returns 
 */
export function getTradeDate() {
    return request.post({ url: '/inst/getDate', data: {} })
}

/**
 * 获取合约保证金和手续费列表
 */
export function getContractCommissionList(data: object) {
    return request.post({ url: '/contract/commission/list', data })
}

/**
 * 获取单个合约的保证金和手续费（按最新价计算一手金额）
 */
export function getContractCommission(instrumentId: string) {
    return request.get({ url: `/contract/commission/${instrumentId}` })
}


