import weixin from 'weixin-js-sdk'
import { getWxCodeUrl, OALogin } from '@/api/account'
import { isAndroid } from './client'
import { wxJsConfig } from '@/api/app'

const wechatOa = {
    getSignLink() {
        if (typeof window.signLink === 'undefined' || window.signLink === '') {
            window.signLink = location.href.split('#')[0]
        }
        return isAndroid() ? location.href.split('#')[0] : window.signLink
    },
    getUrl() {
        getWxCodeUrl().then((res) => {
            location.href = res.url
        })
    },
    config() {
        return new Promise((resolve, reject) => {

            wxJsConfig({
                url: this.getSignLink()
            }).then((res) => {
                console.log('weixin js config res:', JSON.stringify(res));

                const resolveConfigData = (raw: any) => {
                    if (raw && typeof raw === 'object' && raw.code === 0 && raw.data) {
                        return raw.data
                    }
                    return raw
                }

                const tryParseJson = (value: string) => {
                    try {
                        return JSON.parse(value)
                    } catch {
                        return null
                    }
                }

                const normalizeConfig = (rawConfig: any) => {
                    const config = rawConfig || {}
                    const appId =
                        config.appId ||
                        config.appid ||
                        config.appID ||
                        config.appid
                    const timestamp = config.timestamp || config.timeStamp
                    const nonceStr = config.nonceStr || config.noncestr
                    const signature = config.signature
                    const jsApiList =
                        config.jsApiList && Array.isArray(config.jsApiList)
                            ? config.jsApiList
                            : ['chooseWXPay']

                    return { appId, timestamp, nonceStr, signature, jsApiList }
                }

                let configData = resolveConfigData(res)

                if (typeof configData === 'string') {
                    const parsed = tryParseJson(configData)
                    if (parsed) {
                        configData = parsed
                    }
                }

                const config = normalizeConfig(configData)

                if (!config.appId || !config.timestamp || !config.nonceStr || !config.signature) {
                    reject('微信JS-SDK配置数据不完整')
                    return
                }

                weixin.config({
                    appId: config.appId, // 必填，公众号的唯一标识
                    timestamp: config.timestamp, // 必填，生成签名的时间戳
                    nonceStr: config.nonceStr, // 必填，生成签名的随机串
                    signature: config.signature, // 必填，签名
                    jsApiList: config.jsApiList
                })

                weixin.ready(() => {
                    resolve('success')
                })

                weixin.error((err: any) => {
                    reject(err || 'weixin config is fail')
                })
            })
        })
    },
    authLogin(code: string) {
        return new Promise((resolve, reject) => {
            OALogin({
                code
            })
                .then((res) => {
                    resolve(res)
                })
                .catch((err) => {
                    reject(err)
                })
        })
    },
    ready() {
        return new Promise((resolve) => {
            weixin.ready(() => {
                resolve('success')
            })
        })
    },
    pay(options: Record<any, any>) {
        return new Promise((resolve, reject) => {
            this.ready()
                .then(() => {
                    weixin.chooseWXPay({
                        timestamp: options.timeStamp,
                        nonceStr: options.nonceStr,
                        package: options.packageValue,
                        signType: options.signType,
                        paySign: options.paySign,
                        success: (res: any) => {
                            if (res.errMsg === 'chooseWXPay:ok') {
                                resolve(res)
                            } else {
                                reject(res.errMsg)
                            }
                        },
                        cancel: (res: any) => {
                            reject(res)
                        },
                        fail: (res: any) => {
                            reject(res)
                        }
                    })
                })
                .catch((err) => {
                    reject(err)
                })
        })
    },
    share(options: Record<any, any>) {
        this.ready().then(() => {
            const { shareTitle, shareLink, shareImage, shareDesc } = options
            weixin.updateTimelineShareData({
                title: shareTitle, // 分享标题
                link: shareLink, // 分享链接，该链接域名或路径必须与当前页面对应的公众号JS安全域名一致
                imgUrl: shareImage // 分享图标
            })
            // 发送给好友
            weixin.updateAppMessageShareData({
                title: shareTitle, // 分享标题
                link: shareLink, // 分享链接，该链接域名或路径必须与当前页面对应的公众号JS安全域名一致
                imgUrl: shareImage, // 分享图标
                desc: shareDesc
            })
            // 发送到tx微博
            weixin.onMenuShareWeibo({
                title: shareTitle, // 分享标题
                link: shareLink, // 分享链接，该链接域名或路径必须与当前页面对应的公众号JS安全域名一致
                imgUrl: shareImage, // 分享图标
                desc: shareDesc
            })
        })
    },
    getAddress() {
        return new Promise((reslove, reject) => {
            this.ready().then(() => {
                weixin.openAddress({
                    success: (res: any) => {
                        reslove(res)
                    },
                    fail: (res: any) => {
                        reject(res)
                    }
                })
            })
        })
    },
    getLocation() {
        return new Promise((reslove, reject) => {
            this.ready().then(() => {
                weixin.getLocation({
                    type: 'gcj02',
                    success: (res: any) => {
                        reslove(res)
                    },
                    fail: (res: any) => {
                        reject(res)
                    }
                })
            })
        })
    }
}

export default wechatOa
