export interface MembershipTier {
    id: number;
    name: string;
    level: 'VIP0' | 'VIP1' | 'VIP2';
    price: {
        monthly: number;
        quarterly: number;
        yearly: number;
    };
    features: MembershipFeature[];
    limits: MembershipLimits;
    color: string;
    badge: string;
}

export interface MembershipFeature {
    category: string;
    items: {
        name: string;
        enabled: boolean;
        description?: string;
    }[];
}

export interface MembershipLimits {
    strategiesBuildCount: number;  // 可创建策略数量
    strategiesCount: number;        // 可订阅策略数量
    signalsPerDay: number;          // 每日信号数量
    contractsCount: number;         // 可关注合约数量
    analysisReportsPerMonth: number; // 每月分析报告数量
    customAlerts: number;           // 自定义提醒数量
    aiConsultations: number;        // AI咨询次数/月
}

// 会员等级配置 - 调整为三个等级
export const MEMBERSHIP_TIERS: MembershipTier[] = [
    {
        id: 0,
        name: '普通会员',
        level: 'VIP0',
        price: { monthly: 0, quarterly: 0, yearly: 0 },
        color: '#909399',
        badge: '免费会员',
        limits: {
            strategiesBuildCount: 0,
            strategiesCount: 1,
            signalsPerDay: 10,
            contractsCount: 5,
            analysisReportsPerMonth: 0,
            customAlerts: 5,
            aiConsultations: 1,
        },
        features: [],
    },
    {
        id: 1,
        name: '标准会员',
        level: 'VIP1',
        price: { monthly: 399, quarterly: 1079, yearly: 3999 },
        color: '#52c41a',
        badge: '标准会员',
        limits: {
            strategiesBuildCount: 5,
            strategiesCount: 10,
            signalsPerDay: 100,
            contractsCount: 30,
            analysisReportsPerMonth: 20,
            customAlerts: 50,
            aiConsultations: 50,
        },
        features: [],
    },
    {
        id: 2,
        name: '专业会员',
        level: 'VIP2',
        price: { monthly: 799, quarterly: 2159, yearly: 7999 },
        color: '#1d9bf0',
        badge: '专业会员',
        limits: {
            strategiesBuildCount: 10,
            strategiesCount: -1,
            signalsPerDay: -1,
            contractsCount: -1,
            analysisReportsPerMonth: -1,
            customAlerts: -1,
            aiConsultations: -1,
        },
        features: [],
    },
];