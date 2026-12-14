'use strict';
const uniPush = uniCloud.getPushManager({ appId: "__UNI__4E70923" })

exports.main = async (event, context) => {
    // 兼容两种调用方式：
    // 1. HTTP URL化调用（Java后端 POST）：数据在 event.body（JSON字符串）
    // 2. 云函数直接调用（HBuilderX 测试）：数据直接在 event 上
    let params = event
    if (event.body) {
        try {
            params = typeof event.body === 'string' ? JSON.parse(event.body) : event.body
        } catch (e) {
            return { code: -1, message: 'body 解析失败: ' + e.message }
        }
    }

    const {
        cid,          // 目标设备 CID（必填）
        title,        // 通知标题（必填）
        content,      // 通知内容（必填）
        // payload 约定结构，前端会根据 type 路由到对应页面：
        //   信号详情: { type: 'signal',   id: 123 }
        //   策略详情: { type: 'strategy', id: 456 }
        //   资讯详情: { type: 'news',     id: 789 }
        //   系统公告: { type: 'notice' }
        //   任意页面: { type: 'url', path: '/pages/...' }
        payload = {}
    } = params

    if (!cid || !title || !content) {
        return { code: -1, message: `缺少必要参数: cid=${cid}, title=${title}, content=${content}` }
    }

    return await uniPush.sendMessage({
        "push_clientid": cid,
        "force_notification": true,
        "title": title,
        "content": content,
        "settings": {
            "ttl": 86400000
        },
        "payload": payload,
        "category": {
            "harmony": "MARKETING"
        }
    })
};