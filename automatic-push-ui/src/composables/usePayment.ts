/**
 * 支付相关公共逻辑
 * 统一处理微信支付、支付宝支付，支持小程序、H5、APP等多种环境
 */
import { ref } from 'vue'
import request from '@/utils/request'
import wechatOa from '@/utils/wechat'
import { navigateToPaySuccess } from '@/api/pay'

// 支付环境类型
export type PaymentEnvironment = 'miniprogram' | 'h5' | 'app'

// 支付类型
export type PaymentType = 'WECHAT' | 'ALIPAY'

// 客户端类型
export type ClientType = 'alipay' | 'wechat' | 'ios' | 'android' | 'pc'

// 支付回调函数类型
export interface PaymentCallbacks {
    onSuccess?: (orderId?: string) => void
    onFail?: (error: any) => void
    onCancel?: () => void
}

// 订单参数接口
export interface OrderParams {
    [key: string]: any
}

export function usePayment() {
    // 微信 openid（用于H5微信浏览器支付）
    const WECHAT_PAY_OPENID_KEY = 'WECHAT_PAY_OPENID'
    const WECHAT_PAY_OAUTH_REDIRECT_AT_KEY = 'WECHAT_PAY_OAUTH_REDIRECT_AT'

    const wechatOpenId = ref<string>(uni.getStorageSync(WECHAT_PAY_OPENID_KEY) || '')

    // 支付处理中标志
    const isPaymentProcessing = ref(false)

    /**
     * 获取支付环境
     * 支持微信小程序、H5、Android/iOS App、鸿蒙 App
     */
    const getPaymentEnvironment = (): PaymentEnvironment => {
        // #ifdef MP-WEIXIN
        return 'miniprogram'
        // #endif
        // #ifdef H5
        return 'h5'
        // #endif
        // #ifdef APP-PLUS
        return 'app'
        // #endif
        // #ifdef APP-HARMONY
        return 'app'
        // #endif
        return 'h5'
    }

    /**
     * 检查是否在微信浏览器中
     */
    const isWechatBrowser = (): boolean => {
        // #ifdef H5
        if (typeof window !== 'undefined' && window.navigator) {
            const ua = window.navigator.userAgent.toLowerCase()
            return ua.indexOf('micromessenger') > -1
        }
        // #endif
        return false
    }

    /**
     * 检查是否在支付宝浏览器中
     */
    const isAlipayBrowser = (): boolean => {
        // #ifdef H5
        if (typeof window !== 'undefined' && window.navigator) {
            const ua = window.navigator.userAgent.toLowerCase()
            return ua.includes('alipay')
        }
        // #endif
        return false
    }

    /**
     * 获取客户端类型
     */
    const getClientType = (): ClientType => {
        // #ifdef APP-HARMONY
        return 'android' // 鸿蒙原生 App，支付行为与 Android 一致
        // #endif
        // #ifdef H5
        if (typeof window !== 'undefined' && window.navigator) {
            const ua = window.navigator.userAgent.toLowerCase()

            if (ua.includes('alipay')) {
                return 'alipay'
            }
            if (ua.indexOf('micromessenger') > -1) {
                return 'wechat'
            }
            if (/\(i[^;]+;( u;)? cpu.+mac os x/.test(ua)) {
                return 'ios'
            }
            if (ua.indexOf('android') > -1 || ua.indexOf('adr') > -1 || ua.includes('harmonyos')) {
                return 'android'
            }
        }
        // #endif
        return 'pc'
    }

    /**
     * 获取支付类型代码
     * 微信支付：小程序/APP使用JSAPI，微信浏览器使用JSAPI，非微信浏览器使用MWEB
     * 支付宝支付：APP使用alipay_app，H5使用alipay_h5，支付宝浏览器使用alipay_jsapi
     */
    const getPayTypeCode = (payType: PaymentType): string => {
        const env = getPaymentEnvironment()

        if (payType === 'ALIPAY') {
            if (env === 'app') {
                return 'alipay_app'
            }
            if (env === 'h5') {
                return isAlipayBrowser() ? 'alipay_jsapi' : 'alipay_h5'
            }
            return 'alipay'
        }

        if (payType === 'WECHAT') {
            if (env === 'app') {
                // H5环境，根据浏览器判断
                return 'APP'
            } else if (env === 'h5') {
                // H5环境，根据浏览器判断
                return isWechatBrowser() ? 'JSAPI' : 'MWEB'
            } else {
                // 小程序和APP都使用JSAPI
                return 'JSAPI'
            }
        }

        return 'JSAPI'
    }

    /**
     * 获取微信openid（用于H5微信浏览器支付）
     */
    const getWechatOpenId = async (apiPrefix: string = '/plan'): Promise<string> => {
        // #ifdef H5
        // 先从本地缓存读取，避免页面刷新/支付失败回到页面后反复授权
        if (!wechatOpenId.value) {
            const cachedOpenId = uni.getStorageSync(WECHAT_PAY_OPENID_KEY)
            if (cachedOpenId) {
                wechatOpenId.value = cachedOpenId
            }
        }

        // 检查是否已有openid
        if (wechatOpenId.value) {
            return wechatOpenId.value
        }

        const parseHashQuery = (): URLSearchParams => {
            const hash = window.location.hash || ''
            const idx = hash.indexOf('?')
            if (idx === -1) return new URLSearchParams()
            return new URLSearchParams(hash.slice(idx + 1))
        }

        const getWxAuthParams = (): { code: string | null; state: string | null } => {
            const searchParams = new URLSearchParams(window.location.search)
            const codeFromSearch = searchParams.get('code')
            const stateFromSearch = searchParams.get('state')
            if (codeFromSearch) {
                return { code: codeFromSearch, state: stateFromSearch }
            }

            // 兼容 hash 路由：/#/path?code=...&state=...
            const hashParams = parseHashQuery()
            return {
                code: hashParams.get('code'),
                state: hashParams.get('state')
            }
        }

        const removeWxAuthParamsFromUrl = () => {
            const url = new URL(window.location.href)
            url.searchParams.delete('code')
            url.searchParams.delete('state')

            const hash = url.hash || ''
            const qIdx = hash.indexOf('?')
            if (qIdx !== -1) {
                const hashPath = hash.slice(0, qIdx)
                const hashParams = new URLSearchParams(hash.slice(qIdx + 1))
                hashParams.delete('code')
                hashParams.delete('state')
                const newHashQuery = hashParams.toString()
                url.hash = newHashQuery ? `${hashPath}?${newHashQuery}` : hashPath
            }

            window.history.replaceState({}, document.title, url.toString())
        }

        const buildRedirectUri = (): string => {
            // redirect_uri 需要保留 hash 路由，但去掉 code/state，避免回跳后再次触发授权
            const url = new URL(window.location.href)
            url.searchParams.delete('code')
            url.searchParams.delete('state')

            const hash = url.hash || ''
            const qIdx = hash.indexOf('?')
            if (qIdx !== -1) {
                const hashPath = hash.slice(0, qIdx)
                const hashParams = new URLSearchParams(hash.slice(qIdx + 1))
                hashParams.delete('code')
                hashParams.delete('state')
                const newHashQuery = hashParams.toString()
                url.hash = newHashQuery ? `${hashPath}?${newHashQuery}` : hashPath
            }

            return encodeURIComponent(url.toString())
        }

        const { code, state } = getWxAuthParams()

        if (code && state === 'wechat_pay') {
            // 有code，调用后端换取openid
            try {
                const url = apiPrefix + "/wechat/h5/getopenid";
                console.log('URL参数:', apiPrefix)
                const response = await request.post({
                    url: `${apiPrefix}/wechat/h5/getopenid`,
                    data: { code }
                })

                if (response.code === 0 && response.data) {
                    wechatOpenId.value = response.data
                    uni.setStorageSync(WECHAT_PAY_OPENID_KEY, wechatOpenId.value)
                    // 清除URL中的code/state参数，避免重复使用（兼容 hash 路由）
                    removeWxAuthParamsFromUrl()
                    return wechatOpenId.value
                }
            } catch (error) {
                console.error('获取openid失败:', error)
            }
        }

        // 没有openid，需要发起微信授权
        // 防止授权失败/被拦截时的死循环：短时间内不重复跳转
        const lastRedirectAt = Number(uni.getStorageSync(WECHAT_PAY_OAUTH_REDIRECT_AT_KEY) || 0)
        const now = Date.now()
        if (lastRedirectAt && now - lastRedirectAt < 12_000) {
            throw new Error('微信授权未完成，请稍后重试')
        }

        const redirectUri = buildRedirectUri()

        // 调用后端获取微信授权URL
        try {
            const response = await request.post({
                url: `${apiPrefix}/wechat/h5/authurl`,
                data: {
                    redirectUri,
                    state: 'wechat_pay'
                }
            })

            if (response.code === 0 && response.data) {
                // 跳转到微信授权页面
                uni.setStorageSync(WECHAT_PAY_OAUTH_REDIRECT_AT_KEY, Date.now())
                window.location.href = response.data
                throw new Error('redirecting') // 中断当前流程
            }
        } catch (error) {
            console.error('获取微信授权URL失败:', error)
            throw error
        }

        throw new Error('无法获取openid')
        // #endif
        // #ifndef H5
        return ''
        // #endif
    }

    /**
     * 处理微信小程序支付
     */
    const handleMiniprogramPayment = async (
        paymentData: any,
        callbacks?: PaymentCallbacks
    ): Promise<void> => {
        return new Promise((resolve, reject) => {
            // 支持多种可能的字段名称
            const paymentParams = {
                timeStamp: paymentData.timeStamp || paymentData.timestamp,
                nonceStr: paymentData.nonceStr || paymentData.noncestr,
                package: paymentData.package || paymentData.packageStr || paymentData.packageValue,
                signType: paymentData.signType || 'MD5',
                paySign: paymentData.paySign || paymentData.sign
            }

            console.log('后端返回的支付数据:', paymentData)
            console.log('小程序支付参数:', paymentParams)

            uni.requestPayment(
                {
                    provider: 'wxpay',
                    ...paymentParams, // 小程序：直接展开参数
                    success: (res: any) => {
                        console.log('支付成功:', res)
                        callbacks?.onSuccess?.(paymentData.orderId || paymentData.orderNo)
                        resolve()
                    },
                    fail: (err: any) => {
                        console.error('支付失败:', err)
                        if (err.errMsg?.includes('cancel')) {
                            callbacks?.onCancel?.()
                        } else {
                            callbacks?.onFail?.(err)
                        }
                        reject(err)
                    }
                } as any
            )
        })
    }

    /**
     * 处理H5支付
     */
    const handleH5Payment = async (
        paymentData: any,
        callbacks?: PaymentCallbacks
    ): Promise<void> => {
        //H5支付分为微信浏览器和非微信浏览器两种情况，非微信浏览器的时候会返回mweb_url，微信浏览器则返回payUrl
        console.log('后端返回的H5支付数据:', paymentData)

        // #ifdef H5
        if (isWechatBrowser()) {
            const paymentParams = {
                timeStamp: paymentData.timeStamp || paymentData.timestamp,
                nonceStr: paymentData.nonceStr || paymentData.noncestr,
                packageValue:
                    paymentData.package || paymentData.packageStr || paymentData.packageValue,
                signType: paymentData.signType || 'MD5',
                paySign: paymentData.paySign || paymentData.sign
            }

            const hasJsapiParams =
                paymentParams.timeStamp &&
                paymentParams.nonceStr &&
                paymentParams.packageValue &&
                paymentParams.paySign

            if (hasJsapiParams) {
                try {
                    await wechatOa.config()
                    await wechatOa.pay(paymentParams)
                    callbacks?.onSuccess?.(paymentData.orderId || paymentData.orderNo)
                    return
                } catch (err: any) {
                    const errMsg = err?.errMsg || err?.message || String(err)
                    if (errMsg.includes('cancel')) {
                        callbacks?.onCancel?.()
                    } else {
                        callbacks?.onFail?.(err)
                    }
                    throw err
                }
            }

            if (paymentData.payUrl) {
                window.location.href = paymentData.payUrl
                return
            }

            throw new Error('未获取到微信JSAPI支付参数')
        }

        const orderString = paymentData.orderString || paymentData.orderInfo
        if (typeof orderString === 'string' && orderString.trim()) {
            const html = orderString.trim()
            if (html.startsWith('<')) {
                document.open()
                document.write(html)
                document.close()
                return
            }
            if (/^https?:\/\//.test(html)) {
                window.location.href = html
                return
            }
        }

        const mwebUrl = paymentData.mwebUrl || paymentData.mweb_url
        if (mwebUrl) {
            window.location.href = mwebUrl
        } else if (paymentData.payUrl) {
            window.location.href = paymentData.payUrl
        } else {
            throw new Error('未获取到H5支付链接')
        }
        // #endif

        // #ifndef H5
        throw new Error('当前环境不支持H5支付')
        // #endif
    }

    /**
     * 处理APP支付（微信 + 支付宝）
     */
    const handleAppPayment = async (
        paymentData: any,
        payType: PaymentType = 'WECHAT',
        callbacks?: PaymentCallbacks
    ): Promise<void> => {
        if (payType === 'ALIPAY') {
            return handleAlipayAppPayment(paymentData, callbacks)
        }
        return handleWxAppPayment(paymentData, callbacks)
    }

    /**
     * 处理APP微信支付
     */
    const handleWxAppPayment = async (
        paymentData: any,
        callbacks?: PaymentCallbacks
    ): Promise<void> => {
        return new Promise((resolve, reject) => {
            console.log('后端返回的APP微信支付数据:', paymentData)

            const paymentParams = {
                appid: paymentData.appid,
                partnerid: paymentData.partnerid,
                prepayid: paymentData.prepayid,
                package: paymentData.package || 'Sign=WXPay',
                noncestr: paymentData.noncestr || paymentData.nonceStr,
                timestamp: paymentData.timestamp || paymentData.timeStamp,
                sign: paymentData.sign || paymentData.paySign
            }

            console.log('APP微信支付参数:', paymentParams)

            uni.requestPayment(
                {
                    provider: 'wxpay',
                    orderInfo: paymentParams,
                    success: (res: any) => {
                        console.log('微信支付成功:', res)
                        callbacks?.onSuccess?.(paymentData.orderNo || paymentData.orderId)
                        resolve()
                    },
                    fail: (err: any) => {
                        console.error('微信支付失败:', err)
                        err._handled = true
                        if (err.errMsg?.includes('cancel')) {
                            callbacks?.onCancel?.()
                        } else {
                            callbacks?.onFail?.(err)
                        }
                        reject(err)
                    }
                } as any
            )
        })
    }

    /**
     * 处理APP支付宝支付
     */
    const handleAlipayAppPayment = async (
        paymentData: any,
        callbacks?: PaymentCallbacks
    ): Promise<void> => {
        return new Promise((resolve, reject) => {
            // console.log('后端返回的APP支付宝支付数据:', paymentData)

            // 支付宝APP支付：后端返回 orderInfo（签名字符串）
            const orderInfo = paymentData.orderInfo || paymentData.orderString || paymentData.payUrl || ''

            if (!orderInfo) {
                const err = new Error('未获取到支付宝支付参数')
                callbacks?.onFail?.(err)
                reject(err)
                return
            }

            // console.log('支付宝APP支付 orderInfo:' + orderInfo)

            // #ifdef APP-HARMONY
            // 鸿蒙原生 App：优先使用 plus.payment API（兼容性更好）
            plus.payment.getChannels(
                (channels: any[]) => {
                    const alipayChannel = channels.find((c: any) => c.id === 'alipay')
                    if (!alipayChannel) {
                        const err = new Error('当前设备不支持支付宝支付，请确认已安装支付宝客户端')
                        callbacks?.onFail?.(err)
                        reject(err)
                        return
                    }
                    // 将 orderInfo 包装为 plus.payment 需要的格式
                    alipayChannel.requestOrder(
                        orderInfo,
                        (result: any) => {
                            console.log('支付宝支付成功（plus.payment）:', result)
                            callbacks?.onSuccess?.(paymentData.orderNo || paymentData.orderId)
                            resolve()
                        },
                        (err: any) => {
                            console.error('支付宝支付失败（plus.payment）:', err)
                            err._handled = true
                            const errMsg = typeof err === 'string' ? err : (err?.message || err?.errMsg || '')
                            if (errMsg.includes('cancel') || err?.code === -2) {
                                callbacks?.onCancel?.()
                                resolve()
                            } else {
                                callbacks?.onFail?.(err)
                                reject(err)
                            }
                        }
                    )
                },
                (err: any) => {
                    console.error('获取支付渠道失败:', err)
                    callbacks?.onFail?.(new Error('获取支付渠道失败'))
                    reject(err)
                }
            )
            // #endif

            // #ifndef APP-HARMONY
            // Android/iOS APP：使用 uni.requestPayment
            uni.requestPayment(
                {
                    provider: 'alipay',
                    orderInfo: orderInfo,
                    success: (res: any) => {
                        console.log('支付宝支付成功:', res)
                        callbacks?.onSuccess?.(paymentData.orderNo || paymentData.orderId)
                        resolve()
                    },
                    fail: (err: any) => {
                        console.error('支付宝支付失败:', err)
                        err._handled = true
                        if (err.errMsg?.includes('cancel')) {
                            callbacks?.onCancel?.()
                        } else {
                            callbacks?.onFail?.(err)
                        }
                        reject(err)
                    }
                } as any
            )
            // #endif
        })
    }

    /**
     * 检查是否为 iOS 原生 App
     */
    const isIOSNativeApp = (): boolean => {
        // #ifdef APP-PLUS
        return (plus.os.name || '').toLowerCase() === 'ios'
        // #endif
        // #ifndef APP-PLUS
        return false
        // #endif
    }

    /**
     * 处理苹果内购（Apple IAP）
     * 流程：调用 uni.requestPayment(provider:'appleiap') → 获取 receipt → 发送后端验证
     * @param productId 苹果内购产品 ID
     * @param verifyApi 后端凭证验证接口（负责创建订单并验证 receipt）
     * @param orderParams 订单业务参数（tier、period 等）
     * @param callbacks 支付回调
     */
    const handleAppleIAPPayment = async (
        productId: string,
        verifyApi: (params: any) => Promise<any>,
        orderParams: OrderParams,
        callbacks?: PaymentCallbacks
    ): Promise<void> => {
        // #ifdef APP-PLUS
        return new Promise((resolve, reject) => {
            // 使用 plus.payment 底层 API，分两步：先获取商品信息，再发起购买
            // 相比 uni.requestPayment 报错信息更准确，兼容性更好

            // getChannels + requestOrder 耗时 2-3 秒，先给用户反馈，避免页面无响应
            uni.showLoading({ title: '正在加载支付...', mask: true })

            plus.payment.getChannels(
                (channels: any[]) => {
                    const iapChannel = channels.find((c: any) => c.id === 'appleiap')
                    if (!iapChannel) {
                        uni.hideLoading()
                        const err = new Error('当前设备不支持苹果内购')
                        callbacks?.onFail?.(err)
                        reject(err)
                        return
                    }

                    console.log('获取到 appleiap 渠道，开始请求商品信息:', productId)

                    // 第一步：从 Apple 服务器拉取商品信息（同时验证 productId 是否有效）
                    iapChannel.requestOrder(
                        [productId],
                        (orderList: any[]) => {
                            if (!orderList || orderList.length === 0) {
                                uni.hideLoading()
                                const err = new Error('未找到对应的内购商品，请检查 Product ID 配置')
                                callbacks?.onFail?.(err)
                                reject(err)
                                return
                            }

                            const iapOrder = orderList[0]
                            console.log('商品信息获取成功:', JSON.stringify(iapOrder))

                            // 第二步：发起购买
                            // 注意1：成功回调不能使用 async，否则原生层无法处理返回的 Promise
                            // 注意2：使用顶层 plus.payment.request(channel, order) 而非 channel.request(order)，
                            //        部分 DCloud 版本 channel.request 会抛同步异常 {}
                            // 注意3：必须在调用 plus.payment.request 之前隐藏 loading，
                            //        否则 iOS 系统支付弹框会被 loading 遮罩挡住无法弹出
                            uni.hideLoading()
                            console.log('正在调用 plus.payment.request，等待 Apple 支付弹窗...')
                            try {
                                plus.payment.request(
                                    iapChannel,
                                    iapOrder,
                                    (payment: any) => {
                                        // console.log('苹果内购成功，原始数据:', JSON.stringify(payment))

                                        const receipt =
                                            payment?.receipt ||
                                            payment?.transactionReceipt ||
                                            ''
                                        const transactionId =
                                            payment?.transactionIdentifier ||
                                            payment?.payment?.transactionIdentifier ||
                                            ''
                                        // 首次购买 originalTransactionId == transactionId
                                        // 续费/升级时 originalTransactionId 为首次购买的 ID
                                        const originalTransactionId =
                                            payment?.originalTransactionIdentifier ||
                                            payment?.payment?.originalTransactionIdentifier ||
                                            transactionId

                                        uni.showLoading({ title: '正在验证订单...' })
                                        verifyApi({
                                            ...orderParams,
                                            productId,
                                            receipt,
                                            transactionId,
                                            originalTransactionId,
                                            payType: 'APPLE_IAP',
                                            orderType: orderParams.orderType || 'MEMBERSHIP_SUBSCRIBE'
                                        }).then((response: any) => {
                                            uni.hideLoading()
                                            console.log('苹果内购订单验证响应:', JSON.stringify(response))
                                            if (response.code === 0) {
                                                // 后端验证成功后才 finish 事务，否则保持 pending 让 Apple 下次重放
                                                iapChannel.finishTransaction(
                                                    payment,
                                                    () => console.log('苹果内购 finishTransaction 成功'),
                                                    (e: any) => console.warn('苹果内购 finishTransaction 失败（不影响结果）:', JSON.stringify(e))
                                                )
                                                callbacks?.onSuccess?.(
                                                    response.data?.orderId || response.data?.orderNo
                                                )
                                                resolve()
                                            } else {
                                                // 后端失败：不 finish 事务，下次重试时 Apple 会重放同一笔
                                                console.warn('后端验证失败，保留未完成事务以便重试:', response.msg)
                                                const err = new Error(response.msg || '苹果内购订单验证失败')
                                                callbacks?.onFail?.(err)
                                                reject(err)
                                            }
                                        }).catch((err: any) => {
                                            uni.hideLoading()
                                            // 网络异常：同样不 finish，保留事务
                                            console.error('苹果内购凭证验证失败（保留事务）:', err)
                                            callbacks?.onFail?.(err)
                                            reject(err)
                                        })
                                    },
                                    (err: any) => {
                                        console.error('苹果内购 request 失败:', JSON.stringify(err))
                                        // SKErrorDomain Code=2 = SKErrorPaymentCancelled（用户点了取消）
                                        // DCloud 层面有时用 code=-2 表示取消
                                        const isCancelled =
                                            err.code === -2 ||
                                            String(err.message).includes('cancel') ||
                                            String(err.message).includes('SKErrorDomain Code=2')
                                        if (isCancelled) {
                                            callbacks?.onCancel?.()
                                            resolve()
                                        } else {
                                            callbacks?.onFail?.(err)
                                            reject(err)
                                        }
                                    }
                                )
                                console.log('plus.payment.request 已调用，等待用户操作...')
                            } catch (syncErr: any) {
                                uni.hideLoading()
                                console.error('plus.payment.request 同步异常:', JSON.stringify(syncErr))
                                callbacks?.onFail?.(syncErr)
                                reject(syncErr)
                            }
                        },
                        (err: any) => {
                            // requestOrder 失败说明 productId 在 Apple 服务器上不存在或未生效
                            uni.hideLoading()
                            console.error('获取苹果商品信息失败（productId可能未生效）:', JSON.stringify(err))
                            callbacks?.onFail?.(
                                new Error(`商品信息获取失败（${err.message || err.code}），Product ID 可能还在缓存中，请稍后再试`)
                            )
                            reject(err)
                        }
                    )
                },
                (err: any) => {
                    uni.hideLoading()
                    console.error('获取支付渠道失败:', JSON.stringify(err))
                    callbacks?.onFail?.(new Error('获取支付渠道失败: ' + (err.message || err.code)))
                    reject(err)
                }
            )
        })
        // #endif
        // #ifndef APP-PLUS
        throw new Error('苹果内购仅支持 iOS App 环境')
        // #endif
    }

    /**
     * 统一支付处理
     * @param paymentData 支付数据
     * @param payType 支付类型（WECHAT/ALIPAY），用于APP环境区分
     * @param callbacks 回调函数
     */
    const handlePayment = async (
        paymentData: any,
        payType: PaymentType = 'WECHAT',
        callbacks?: PaymentCallbacks
    ): Promise<void> => {
        const env = getPaymentEnvironment()
        console.log('支付环境:', env, '支付类型:', payType)

        switch (env) {
            case 'miniprogram':
                await handleMiniprogramPayment(paymentData, callbacks)
                break
            case 'h5':
                await handleH5Payment(paymentData, callbacks)
                break
            case 'app':
                await handleAppPayment(paymentData, payType, callbacks)
                break
            default:
                throw new Error('不支持的支付环境')
        }
    }

    /**
     * 创建订单并支付
     * @param orderApi 创建订单的API函数
     * @param orderParams 订单参数
     * @param callbacks 支付回调
     * @param needOpenId 是否需要获取openid（H5微信浏览器支付）
     * @param apiPrefix API前缀，用于获取openid
     * @param payType 支付类型（WECHAT/ALIPAY），默认WECHAT
     */
    const createOrderAndPay = async (
        orderApi: (params: any) => Promise<any>,
        orderParams: OrderParams,
        callbacks?: PaymentCallbacks,
        needOpenId: boolean = true,
        apiPrefix: string = '/plan',
        payType: PaymentType = 'WECHAT'
    ): Promise<void> => {
        if (isPaymentProcessing.value) {
            uni.showToast({ title: '支付处理中，请稍候', icon: 'none' })
            return
        }

        try {
            isPaymentProcessing.value = true

            // #ifdef H5
            // 如果是H5环境且在微信浏览器中，需要先获取openid
            if (needOpenId && getPaymentEnvironment() === 'h5' && isWechatBrowser()) {
                try {
                    uni.showLoading({ title: '正在获取授权...' })
                    await getWechatOpenId(apiPrefix)
                    // 如果成功获取openid，添加到订单参数
                    if (wechatOpenId.value) {
                        orderParams.openId = wechatOpenId.value
                    }
                } catch (error: any) {
                    if (error.message === 'redirecting') {
                        // 正在跳转授权，不显示错误
                        return
                    }
                    uni.hideLoading()
                    uni.showModal({
                        title: '提示',
                        content: '获取微信授权失败，请重试',
                        showCancel: false
                    })
                    return
                }
            }
            // #endif

            uni.showLoading({ title: '正在创建订单...' })

            // console.log('创建订单参数:', orderParams)
            const response = await orderApi(orderParams)
            // console.log('创建订单响应:', response)

            uni.hideLoading()

            if (response.code !== 0 || !response.data) {
                throw new Error(response.msg || '获取支付信息失败')
            }

            // 处理支付
            await handlePayment(response.data, payType, callbacks)
        } catch (error: any) {
            uni.hideLoading()
            console.error('支付处理失败:', error)

            // 各支付 handler 内部已调用 callbacks.onFail，
            // 此处不再重复调用，避免双重弹窗。
            // 仅处理未传 callbacks 或 handler 未调用 onFail 的边缘情况：
            // 检查 error._handled 标志，若未标记则调用 onFail
            if (!error._handled && callbacks?.onFail) {
                callbacks.onFail(error)
            }
        } finally {
            isPaymentProcessing.value = false
        }
    }

    /**
     * 初始化：检查是否从微信授权回调返回
     */
    const initWechatAuth = async (apiPrefix: string = '/plan'): Promise<void> => {
        // #ifdef H5
        const urlParams = new URLSearchParams(window.location.search)
        const codeFromSearch = urlParams.get('code')
        const stateFromSearch = urlParams.get('state')

        const hash = window.location.hash || ''
        const idx = hash.indexOf('?')
        const hashParams = idx === -1 ? new URLSearchParams() : new URLSearchParams(hash.slice(idx + 1))
        const codeFromHash = hashParams.get('code')
        const stateFromHash = hashParams.get('state')

        const code = codeFromSearch || codeFromHash
        const state = (codeFromSearch ? stateFromSearch : stateFromHash)

        if (code && state === 'wechat_pay' && isWechatBrowser()) {
            // 静默获取openid
            try {
                await getWechatOpenId(apiPrefix)
                console.log('微信授权回调，已获取openid')
            } catch (error) {
                console.error('获取openid失败:', error)
            }
        }
        // #endif
    }

    return {
        // 状态
        wechatOpenId,
        isPaymentProcessing,

        // 环境检测
        getPaymentEnvironment,
        isWechatBrowser,
        isAlipayBrowser,
        isIOSNativeApp,
        getClientType,
        getPayTypeCode,

        // 微信相关
        getWechatOpenId,
        initWechatAuth,

        // 支付处理
        handleMiniprogramPayment,
        handleH5Payment,
        handleAppPayment,
        handleAppleIAPPayment,
        handlePayment,

        // 统一接口
        createOrderAndPay,
        navigateToPaySuccess
    }
}
