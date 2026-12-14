import { ref } from 'vue';
import { MarketDataWebSocket } from '@/utils/websocket';
import type { SubscriptionRequest, WebSocketMessage } from '@/types/websocket';

type MessageHandler = (msg: WebSocketMessage) => void;

class WebSocketManager {
    private socket: MarketDataWebSocket;
    private subscriptionQueue: Map<string, SubscriptionRequest[]> = new Map();
    public isConnected = ref(false);

    constructor() {
        // ✅ 从环境变量或配置中获取 WebSocket URL
        // const wsUrl = import.meta.env.VITE_WS_URL || 'ws://localhost:8080/ws';
        const wsUrl = import.meta.env?.VITE_QUOTE_WS_URL || `${import.meta.env.VITE_APP_BASE_URL}/ws/info`;

        // ✅ 传递 URL 和选项给 MarketDataWebSocket
        this.socket = new MarketDataWebSocket(wsUrl);
        // If needed, set options on this.socket here after construction

        // 监听连接状态
        this.socket.on('connected', () => {
            console.log('[WebSocketManager] WebSocket 已连接');
            this.isConnected.value = true;
            this.processPendingSubscriptions();
        });

        this.socket.on('disconnected', () => {
            console.log('[WebSocketManager] WebSocket 已断开');
            this.isConnected.value = false;
        });

        // ✅ 自动连接
        this.socket.connect();
    }

    subscribe(subscription: SubscriptionRequest, pageId: string) {
        if (this.isConnected.value) {
            this.socket.subscribe(subscription, pageId);
        } else {
            // 加入队列
            if (!this.subscriptionQueue.has(pageId)) {
                this.subscriptionQueue.set(pageId, []);
            }
            this.subscriptionQueue.get(pageId)!.push(subscription);
            // console.log(`[WebSocketManager] 订阅已加入队列 (${pageId}):`, subscription);

            // ✅ 如果未连接，触发连接
            if (!this.socket.connectionStatus.value || this.socket.connectionStatus.value === 'disconnected') {
                console.log('[WebSocketManager] WebSocket 未连接，开始连接...');
                this.socket.connect();
            }
        }
    }

    unsubscribe(subscription: SubscriptionRequest, pageId: string) {
        this.socket.unsubscribe(subscription, pageId);
    }

    unsubscribeAllByPage(pageId: string) {
        this.socket.unsubscribeAllByPage(pageId);
    }

    on(type: string, handler: MessageHandler) {
        this.socket.on(type, handler);
    }

    off(type: string, handler: MessageHandler) {
        this.socket.off(type, handler);
    }

    connect() {
        this.socket.connect();
    }

    disconnect() {
        this.socket.disconnect();
    }

    private processPendingSubscriptions() {
        console.log(`[WebSocketManager] 处理队列中的订阅，共 ${this.subscriptionQueue.size} 个页面`);
        this.subscriptionQueue.forEach((subscriptions, pageId) => {
            subscriptions.forEach(sub => {
                this.socket.subscribe(sub, pageId);
            });
        });
        this.subscriptionQueue.clear();
    }
}

export const webSocketManager = new WebSocketManager();