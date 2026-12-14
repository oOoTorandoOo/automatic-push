
import request from '@/utils/request'


/**
 * @description 信号首页，获取交易信号数据
 * @return { Promise }
 */
export function getSignalData(data: object) {
    return request.post({ url: '/signal/index', data })
}

/**
 * @description 获取交易信号列表
 * @return { Promise }
 */
export function getStrategySignalList(data: object) {
    return request.post({ url: '/signal/list', data })
}

/**
 * @description 获取用户策略执行日志
 * @return { Promise }
 */
export function getStrategySignalLogs(data: object) {
    return request.post({ url: '/signal/list/logs', data })
}

/**
 * @description 获取新信号数量
 * @return { Promise }
 */
export function countNewSignal() {
    return request.get({ url: '/signal/countNewSginal' })
}

/**
 * @description 根据策略id获取订单列表
 * @return { Promise }
 */
export function getOrderStrategyList(data: object) {
    return request.post({ url: '/order/strategy/list', data })
}

/**
 * @description 获取订单列表
 * @return { Promise }
 */
export function getOrderList(data: object) {
    return request.post({ url: '/order/list', data })
}

/**
 * @description 获取系统订单列表
 * @return { Promise }
 */
export function getSystemOrderList(data: object) {
    return request.post({ url: '/order/system/list', data })
}


/**
 * @description 获取订单统计信息
 * @return { Promise }
 */
export function getOrderStats(data: object) {
    return request.post({ url: '/order/stats', data })
}

/**
 * @description 获取系统订单统计信息
 * @return { Promise }
 */
export function getSystemOrderStats(data: object) {
    return request.post({ url: '/order/system/stats', data })
}

/**
 * @description 手动平仓
 * @return { Promise }
 */
export function getCloseOrder(orderId: number) {
    return request.get({ url: `/order/manual/close/${orderId}` })
}

/**
 * @description 手动开仓
 * @return { Promise }
 */
export function manualOpenOrder(data: object) {
    return request.post({ url: '/order/manual/open', data })
}
