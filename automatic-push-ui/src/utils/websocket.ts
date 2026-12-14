// utils/websocket.ts
import { WebSocketMessage, SubscriptionRequest, WebSocketOptions, MessageHandler, ConnectionStatus, SubscriptionKey } from '@/types/websocket';
import { ref } from 'vue';
import { getToken } from './auth';

const WS_URL = import.meta.env?.VITE_QUOTE_WS_URL || `${import.meta.env.VITE_APP_BASE_URL}/ws/info`;

export class MarketDataWebSocket {
    private url: string;
    private socket: UniApp.SocketTask | null = null;
    private isConnected: boolean = false;
    private reconnectTimer: number | null = null;
    private heartbeatTimer: number | null = null;
    private stableConnectionTimer: number | null = null; // 稳定连接计时器
    private messageHandlers: Map<string, Set<MessageHandler>> = new Map();
    private reconnectAttempts: number = 0;
    private maxReconnectAttempts: number;
    private reconnectInterval: number;
    private heartbeatInterval: number;
    private onMaxReconnectReached?: () => void; // 达到重试上限的回调

    // private subscriptions: Set<string> = new Set();
    private subscriptions: Map<string, {
        subscriptionKey: string;
        pageId: string; // 新增：页面唯一标识
        timestamp: number;
    }> = new Map();

    // 连接状态响应式变量（可在Vue组件中使用）
    public connectionStatus = ref<ConnectionStatus>(ConnectionStatus.DISCONNECTED);

    constructor(options: WebSocketOptions) {
        this.url = WS_URL;
        // this.url = options.url || 'ws://your-server/ws/market';
        this.maxReconnectAttempts = options.maxReconnectAttempts || 5;
        this.reconnectInterval = options.reconnectInterval || 30000;
        this.heartbeatInterval = options.heartbeatInterval || 30000;
        this.onMaxReconnectReached = options.onMaxReconnectReached;

        // 注册默认消息处理器
        this.registerDefaultHandlers();
    }

    /**
     * 连接WebSocket
     */
    public connect(): Promise<void> {
        return new Promise((resolve, reject) => {
            if (this.isConnected) {
                resolve();
                return;
            }

            this.connectionStatus.value = ConnectionStatus.CONNECTING;

            try {
                const wsUrl = this.url;
                // console.log('----开始连接WebSocket----', wsUrl);

                this.socket = uni.connectSocket({
                    url: wsUrl,
                    success: () => {
                        console.log('WebSocket连接成功');
                    },
                    fail: (err) => {
                        console.error('WebSocket连接失败', err);
                        this.connectionStatus.value = ConnectionStatus.ERROR;
                        reject(err);
                    }
                });

                this.setupEventListeners();
                resolve();
            } catch (error) {
                this.connectionStatus.value = ConnectionStatus.ERROR;
                reject(error);
            }
        });
    }

    /**
     * 设置事件监听器
     */
    private setupEventListeners(): void {
        if (!this.socket) return;

        this.socket.onOpen(() => {
            console.log('WebSocket已打开');
            this.isConnected = true;
            this.connectionStatus.value = ConnectionStatus.CONNECTED;
            this.startHeartbeat();

            // 连接稳定10秒后才重置重试计数器（避免频繁短暂连接导致计数器被反复重置）
            this.clearStableConnectionTimer();
            this.stableConnectionTimer = setTimeout(() => {
                console.log('WebSocket连接已稳定，重置重试计数器');
                this.reconnectAttempts = 0;
            }, 10000) as unknown as number;

            // 重连后重新订阅
            this.resubscribe();
        });

        this.socket.onMessage((res: { data: string | ArrayBuffer }) => {
            try {
                const messageData = typeof res.data === 'string' ? res.data : '';
                const message: WebSocketMessage = JSON.parse(messageData);
                this.handleMessage(message);
            } catch (error) {
                console.error('解析WebSocket消息失败', error);
            }
        });

        this.socket.onClose(() => {
            console.log('WebSocket已关闭');
            this.isConnected = false;
            this.connectionStatus.value = ConnectionStatus.DISCONNECTED;
            this.stopHeartbeat();
            this.clearStableConnectionTimer();
            this.scheduleReconnect();
        });

        this.socket.onError((err: any) => {
            console.error('WebSocket错误', err);
            this.isConnected = false;
            this.connectionStatus.value = ConnectionStatus.ERROR;
        });
    }

    /**
     * 断开连接
     */
    public disconnect(): void {
        this.stopHeartbeat();
        this.clearReconnectTimer();
        this.clearStableConnectionTimer();

        if (this.socket) {
            this.socket.close({});
            this.socket = null;
        }

        this.isConnected = false;
        this.connectionStatus.value = ConnectionStatus.DISCONNECTED;
        this.subscriptions.clear();
    }

    /**
     * 订阅数据（新增 pageId 参数）
     */
    public subscribe(subscription: SubscriptionRequest, pageId: string): void {
        const normalizedSubscription = {
            ...subscription,
            contracts: Array.isArray(subscription.contracts)
                ? subscription.contracts
                : [subscription.contracts],
            indicators: Array.isArray(subscription.indicators)
                ? subscription.indicators
                : []
        };

        if (normalizedSubscription.contracts.length === 0) {
            console.warn('订阅时contracts不能为空');
            return;
        }

        const subscriptionKey = this.getSubscriptionKey(normalizedSubscription);
        const uniqueKey = `${pageId}:${subscriptionKey}`; // 页面级唯一key

        // console.log(`[订阅] 页面${pageId}订阅:`, subscriptionKey);

        if (!this.subscriptions.has(uniqueKey)) {
            this.subscriptions.set(uniqueKey, {
                subscriptionKey,
                pageId,
                timestamp: Date.now()
            });

            if (this.isConnected) {
                this.send({
                    type: 'subscribe',
                    data: normalizedSubscription,
                    timestamp: Date.now()
                });
            }
        }
    }

    /**
     * 取消订阅（只取消指定页面的订阅）
     */
    public unsubscribe(subscription: SubscriptionRequest, pageId: string): void {
        const normalizedSubscription = {
            ...subscription,
            contracts: Array.isArray(subscription.contracts)
                ? subscription.contracts
                : [subscription.contracts],
            indicators: Array.isArray(subscription.indicators)
                ? subscription.indicators
                : []
        };

        if (normalizedSubscription.contracts.length === 0) {
            console.warn('取消订阅时contracts不能为空');
            return;
        }

        const contractsToUnsubscribe = new Set(normalizedSubscription.contracts);
        const keysToDelete: string[] = [];

        // console.log(`[取消订阅] 页面${pageId}取消订阅:`, normalizedSubscription.contracts);

        // 只查找属于当前页面的订阅
        this.subscriptions.forEach((value, uniqueKey) => {
            if (value.pageId !== pageId) {
                return; // 跳过其他页面的订阅
            }

            const parsed = this.parseSubscriptionKey(value.subscriptionKey);

            if (parsed.topic === normalizedSubscription.topic &&
                parsed.timeframe === normalizedSubscription.timeframe) {
                const hasOverlap = parsed.contracts.some(c => contractsToUnsubscribe.has(c));

                if (hasOverlap) {
                    keysToDelete.push(uniqueKey);
                }
            }
        });

        // console.log(`[取消订阅] 页面${pageId}找到匹配的订阅:`, keysToDelete.length);

        // 删除订阅
        keysToDelete.forEach(uniqueKey => {
            const value = this.subscriptions.get(uniqueKey);
            this.subscriptions.delete(uniqueKey);

            // 检查该订阅是否还被其他页面使用
            const stillInUse = Array.from(this.subscriptions.values()).some(
                v => v.subscriptionKey === value?.subscriptionKey
            );

            // 只有没有其他页面使用时，才真正取消订阅
            if (!stillInUse && this.isConnected) {
                const parsed = this.parseSubscriptionKey(value!.subscriptionKey);
                this.send({
                    type: 'unsubscribe',
                    data: parsed,
                    timestamp: Date.now()
                });
                // console.log(`[取消订阅] 真正取消订阅:`, parsed.contracts);
            } else {
                console.log(`[取消订阅] 订阅仍被其他页面使用，保留`);
            }
        });
    }

    /**
     * 清空指定页面的所有订阅
     */
    public unsubscribeAllByPage(pageId: string): void {
        console.log(`[清空订阅] 清空页面${pageId}的所有订阅`);

        const keysToDelete: string[] = [];
        this.subscriptions.forEach((value, uniqueKey) => {
            if (value.pageId === pageId) {
                keysToDelete.push(uniqueKey);
            }
        });

        keysToDelete.forEach(uniqueKey => {
            const value = this.subscriptions.get(uniqueKey);
            this.subscriptions.delete(uniqueKey);

            const stillInUse = Array.from(this.subscriptions.values()).some(
                v => v.subscriptionKey === value?.subscriptionKey
            );

            if (!stillInUse && this.isConnected) {
                const parsed = this.parseSubscriptionKey(value!.subscriptionKey);
                this.send({
                    type: 'unsubscribe',
                    data: parsed,
                    timestamp: Date.now()
                });
            }
        });

        console.log(`[清空订阅] 页面${pageId}订阅已清空，剩余订阅:`, this.subscriptions.size);
    }

    /**
     * 发送消息
     */
    public send(message: WebSocketMessage): void {
        if (this.isConnected && this.socket) {
            try {
                this.socket.send({
                    data: JSON.stringify(message)
                });
            } catch (error) {
                console.error('发送WebSocket消息失败', error);
            }
        }
    }

    /**
     * 注册消息处理器
     */
    public on(messageType: string, handler: MessageHandler): void {
        if (!this.messageHandlers.has(messageType)) {
            this.messageHandlers.set(messageType, new Set());
        }
        this.messageHandlers.get(messageType)!.add(handler);
    }

    /**
     * 取消注册消息处理器
     */
    public off(messageType: string, handler: MessageHandler): void {
        const handlers = this.messageHandlers.get(messageType);
        if (handlers) {
            handlers.delete(handler);
        }
    }

    /**
     * 处理消息
     */
    private handleMessage(event: any): void {
        try {
            const message: WebSocketMessage = typeof event === 'string'
                ? JSON.parse(event)
                : event;

            // console.log('[WebSocket] 收到消息:', message);

            // 特殊处理心跳消息
            if (message.type === 'pong' || message.type === 'ping') {
                const handlers = this.messageHandlers.get(message.type);
                if (handlers) {
                    handlers.forEach(handler => handler(message));
                }
                return;
            }

            // 优先使用 topic，其次使用 type
            const messageType = message.topic || message.type;

            if (!messageType) {
                console.warn('[WebSocket] 消息缺少 topic/type 字段:', message);
                return;
            }

            // 触发对应类型的处理器
            const handlers = this.messageHandlers.get(messageType);
            if (handlers && handlers.size > 0) {
                handlers.forEach(handler => {
                    try {
                        handler(message);
                    } catch (err) {
                        console.error(`[WebSocket] 处理器执行出错:`, err);
                    }
                });
            } else {
                console.warn(`[WebSocket] 未找到 ${messageType} 的处理器`);
            }

            // 触发通用消息处理器
            const allHandlers = this.messageHandlers.get('*');
            if (allHandlers) {
                allHandlers.forEach(handler => handler(message));
            }
        } catch (error) {
            console.error('[WebSocket] 消息处理失败:', error);
        }
    }

    /**
     * 开始心跳
     */
    private startHeartbeat(): void {
        this.heartbeatTimer = setInterval(() => {
            if (this.isConnected) {
                this.send({
                    type: 'ping',
                    timestamp: 0,
                    data: undefined
                });
            }
        }, this.heartbeatInterval) as unknown as number;
    }

    /**
     * 停止心跳
     */
    private stopHeartbeat(): void {
        if (this.heartbeatTimer) {
            clearInterval(this.heartbeatTimer);
            this.heartbeatTimer = null;
        }
    }

    /**
     * 清除稳定连接计时器
     */
    private clearStableConnectionTimer(): void {
        if (this.stableConnectionTimer) {
            clearTimeout(this.stableConnectionTimer);
            this.stableConnectionTimer = null;
        }
    }

    /**
     * 重新连接
     */
    private scheduleReconnect(): void {
        if (this.reconnectAttempts >= this.maxReconnectAttempts) {
            console.error(`WebSocket重连次数已达上限(${this.maxReconnectAttempts}次)，停止重连`);
            this.connectionStatus.value = ConnectionStatus.ERROR;

            // 触发回调通知
            if (this.onMaxReconnectReached) {
                this.onMaxReconnectReached();
            }

            return;
        }

        this.clearReconnectTimer();

        const delay = Math.min(1000 * Math.pow(2, this.reconnectAttempts), this.reconnectInterval);
        this.reconnectAttempts++;

        console.log(`WebSocket ${delay}ms后重连，尝试次数: ${this.reconnectAttempts}`);
        this.connectionStatus.value = ConnectionStatus.RECONNECTING;

        this.reconnectTimer = setTimeout(() => {
            this.connect().catch(error => {
                console.error('WebSocket重连失败', error);
            });
        }, delay) as unknown as number;
    }

    /**
     * 清理重连定时器
     */
    private clearReconnectTimer(): void {
        if (this.reconnectTimer) {
            clearTimeout(this.reconnectTimer);
            this.reconnectTimer = null;
        }
    }

    /**
     * 重新订阅
     */
    private resubscribe(): void {
        this.subscriptions.forEach(subscriptionKey => {
            const subscription = this.parseSubscriptionKey(subscriptionKey);
            this.send({
                type: 'subscribe',
                data: subscription,
                timestamp: 0
            });
        });
    }

    /**
 * 生成订阅键（确保一致性）
 */
    private getSubscriptionKey(subscription: SubscriptionRequest): string {
        // 确保 contracts 和 indicators 都是数组
        const contracts = Array.isArray(subscription.contracts)
            ? subscription.contracts
            : [subscription.contracts];

        const indicators = Array.isArray(subscription.indicators)
            ? subscription.indicators
            : [];

        const key: SubscriptionKey = {
            topic: subscription.topic,
            c: [...contracts].sort(),  // 确保是新数组，避免修改原数组
            t: subscription.timeframe,
            i: [...indicators].sort()
        };

        const keyStr = JSON.stringify(key);
        // console.log('[订阅键] 生成:', keyStr, '原始数据:', subscription);
        return keyStr;
    }


    /**
     * 解析订阅键
     */
    /**
 * 解析订阅键
 */
    private parseSubscriptionKey(subscriptionKey: string | SubscriptionKey): {
        topic: string;
        contracts: string[];
        timeframe: string;
        indicators: string[];
    } {
        try {
            // ✅ 如果已经是对象，直接返回
            if (typeof subscriptionKey === 'object') {
                return {
                    topic: subscriptionKey.topic,
                    contracts: subscriptionKey.c || [],
                    timeframe: subscriptionKey.t,
                    indicators: subscriptionKey.i || []
                };
            }

            // ✅ 如果是字符串，尝试解析
            const parsed = JSON.parse(subscriptionKey);
            return {
                topic: parsed.topic,
                contracts: parsed.c || [],
                timeframe: parsed.t,
                indicators: parsed.i || []
            };
        } catch (error) {
            console.error('[WebSocket] 解析订阅键失败:', subscriptionKey, error);
            // ✅ 返回默认值，避免崩溃
            return {
                topic: '',
                contracts: [],
                timeframe: '',
                indicators: []
            };
        }
    }

    /**
     * 注册默认消息处理器
     */
    private registerDefaultHandlers(): void {
        this.on('pong', () => {
            console.log('收到pong');
        });

        this.on('error', (message: WebSocketMessage) => {
            console.error('WebSocket错误:', JSON.stringify(message));
        });

        this.on('connected', (message: WebSocketMessage) => {
            console.log('WebSocket连接已确认:', message);
            // 可以在这里处理服务端发来的连接确认信息
        });

        this.on('connection', (message: WebSocketMessage) => {
            console.log('WebSocket连接状态:', JSON.stringify(message));
        });
    }

    /**
     * 获取当前连接状态
     */
    public getConnectionStatus(): ConnectionStatus {
        return this.connectionStatus.value;
    }

    /**
     * 检查是否已连接
     */
    public getIsConnected(): boolean {
        return this.isConnected;
    }

    /**
     * 获取订阅数量
     */
    public getSubscriptionCount(): number {
        return this.subscriptions.size;
    }

    /**
     * 清理所有订阅
     */
    public clearSubscriptions(): void {
        this.subscriptions.clear();
    }

    /**
     * 重置重试计数器（用于手动重试）
     */
    public resetReconnectAttempts(): void {
        console.log('重置WebSocket重试计数器');
        this.reconnectAttempts = 0;
        if (this.connectionStatus.value === ConnectionStatus.ERROR) {
            this.connectionStatus.value = ConnectionStatus.DISCONNECTED;
        }
    }

    /**
     * 手动重试连接（会重置重试计数）
     */
    public retryConnect(): Promise<void> {
        console.log('手动重试WebSocket连接');
        this.resetReconnectAttempts();
        this.clearReconnectTimer();
        return this.connect();
    }

    /**
     * 获取当前重试次数
     */
    public getReconnectAttempts(): number {
        return this.reconnectAttempts;
    }

    /**
     * 获取最大重试次数
     */
    public getMaxReconnectAttempts(): number {
        return this.maxReconnectAttempts;
    }

    /**
     * 设置重连达到上限的回调
     */
    public setOnMaxReconnectReached(callback: () => void): void {
        this.onMaxReconnectReached = callback;
    }

    /**
     * 销毁实例
     */
    public destroy(): void {
        this.disconnect();
        this.messageHandlers.clear();
        this.subscriptions.clear();
        this.onMaxReconnectReached = undefined;
    }
}

// 创建全局实例
export const marketWebSocket = new MarketDataWebSocket({
    url: WS_URL,
    maxReconnectAttempts: 5,
    reconnectInterval: 30000,
    heartbeatInterval: 30000
});

export default marketWebSocket;