// types/websocket.ts

// WebSocket消息类型
export interface WebSocketMessage {
    type: string;
    topic?: string;
    data?: any;
    timestamp?: number;
}

// 订阅请求类型
export interface SubscriptionRequest {
    topic: string;
    contracts: string[];
    timeframe: string;
    indicators: string[];
    period?: number; // 周期
}

// WebSocket配置选项
export interface WebSocketOptions {
    url: string;
    reconnectInterval?: number;
    maxReconnectAttempts?: number;
    heartbeatInterval?: number;
    onMaxReconnectReached?: () => void; // 达到重试上限的回调
}

// 消息处理器类型
export type MessageHandler = (message: WebSocketMessage) => void;

// 连接状态类型
export enum ConnectionStatus {
    CONNECTING = 'connecting',
    CONNECTED = 'connected',
    DISCONNECTED = 'disconnected',
    RECONNECTING = 'reconnecting',
    ERROR = 'error'
}

// 订阅键类型
export interface SubscriptionKey {
    topic: string; // topic
    c: string[];  // contracts
    t: string;    // timeframe
    i: string[];  // indicators
}


// K线数据
export interface KlineData {
    timestamp: number;
    endTime: string;
    openPrice: number;
    highPrice: number;
    lowPrice: number;
    closePrice: number;
    volume: number;
    openInterest: number;
    tradingDay: string;
    instrumentId: string;
}

// 指标数据
export interface IndicatorData {
    indicatorName: string;
    value?: number | object;
    strength?: string;
    description?: string;
}

// 合约概要信息
export interface ContractSummary {
    contractCode: string;
    lastPrice: number;
    change: number;
    changePercent: number;
    volume: number;
    openInterest: number;
    indicators: Record<string, IndicatorData>;
}

// 订阅配置
export interface SubscriptionConfig {
    contractCode: string;
    timeframe?: string;
    // ktype?: number;
    // kvalue?: number;
    topic: 'KLINE' | 'INDICATOR' | 'SUMMARY' | 'ALL';
    indicators?: string[];
}
