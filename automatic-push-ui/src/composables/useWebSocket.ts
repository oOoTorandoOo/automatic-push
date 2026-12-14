import { webSocketManager } from '@/utils/websocket-manager';
import type { SubscriptionRequest, WebSocketMessage } from '@/types/websocket';

type MessageHandler = (msg: WebSocketMessage) => void;

export function useWebSocket(pageId?: string) {
    // 自动生成唯一 pageId
    const currentPageId = pageId || `page_${Date.now()}_${Math.random().toString(36).substr(2, 9)}`;

    const subscribe = (subscription: SubscriptionRequest) => {
        webSocketManager.subscribe(subscription, currentPageId);
    };

    const unsubscribe = (subscription: SubscriptionRequest) => {
        webSocketManager.unsubscribe(subscription, currentPageId);
    };

    const unsubscribeAll = () => {
        webSocketManager.unsubscribeAllByPage(currentPageId);
    };

    const onMessage = (type: string, handler: MessageHandler) => {
        webSocketManager.on(type, handler);
    };

    const offMessage = (type: string, handler: MessageHandler) => {
        webSocketManager.off(type, handler);
    };

    const connect = () => webSocketManager.connect();
    const disconnect = () => webSocketManager.disconnect();

    return {
        subscribe,
        unsubscribe,
        unsubscribeAll,
        onMessage,
        offMessage,
        connect,
        disconnect,
        isConnected: webSocketManager.isConnected,
        pageId: currentPageId,
    };
}