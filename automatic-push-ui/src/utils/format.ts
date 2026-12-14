
/**
 * 判断是否为交易时间段
 * @returns 当前是否在交易时间内
 */
export function isTradingHours() {
    const now = new Date();
    const day = now.getDay(); // 0-6 (0=周日, 1=周一, ..., 6=周六)
    const hours = now.getHours();
    const minutes = now.getMinutes();
    const timeInMinutes = hours * 60 + minutes;

    // 周一到周五
    if (day >= 1 && day <= 5) {
        // 上午9:00-11:30
        if (timeInMinutes >= 9 * 60 && timeInMinutes <= 11 * 60 + 30) {
            return true;
        }
        // 下午13:00-15:00
        if (timeInMinutes >= 13 * 60 && timeInMinutes <= 15 * 60) {
            return true;
        }
        // 晚上21:00-次日2:30
        if (
            (timeInMinutes >= 21 * 60 && timeInMinutes <= 24 * 60) ||
            (timeInMinutes >= 0 && timeInMinutes <= 2 * 60 + 30)
        ) {
            return true;
        }
    }

    return false;
};

/**
 * 格式化金额
 */
export const formatAmount = (amount: number): string => {
    if (amount === 0 || amount === null || amount === undefined) return "0";
    const absAmount = Math.abs(amount);
    const sign = amount > 0 ? "+" : "-";

    if (absAmount >= 10000) {
        return `${sign}${(absAmount / 10000).toFixed(2)}万`;
    }
    return `${sign}${absAmount.toFixed(2)}`;
};

/**
 * 格式化日期时间
 */
export const formatDateTime = (dateStr: string): string => {
    const date = new Date(dateStr);
    return `${date.getMonth() + 1}-${date.getDate()} ${date
        .getHours()
        .toString()
        .padStart(2, "0")}:${date.getMinutes().toString().padStart(2, "0")}`;
};

/**
 * 格式化日期中文时间
 */
export const formatChineseTime = (timeStr: string): string => {
    try {
        const normalized = (() => {
            const trimmed = timeStr.trim();
            if (!trimmed) return "";
            if (trimmed.includes("T")) return trimmed;
            if (trimmed.includes("-")) return trimmed.replace(/-/g, "/");
            return trimmed;
        })();

        let date = normalized ? new Date(normalized) : new Date(timeStr);
        if (Number.isNaN(date.getTime()) && normalized) {
            const isoCandidate = normalized.replace(/\//g, "-").replace(" ", "T");
            date = new Date(isoCandidate);
        }
        const timestamp = date.getTime();
        const diff = Date.now() - timestamp;

        if (diff < 60000) return '刚刚'
        if (diff < 3600000) return `${Math.floor(diff / 60000)}分钟前`
        if (diff < 86400000) return `${Math.floor(diff / 3600000)}小时前`
        if (diff < 2592000000) return `${Math.floor(diff / 86400000)}天前`

        return date.toLocaleDateString('zh-CN')
    } catch (error) {
        return timeStr;
    }
};


/**
 * 格式化日期中文时间
 * @param timestamp 时间戳
 * @returns 
 */
// export const formatChineseTime = (timeStr: string): string => {
//     const date = new Date(timeStr)
//     const now = new Date()
//     const diff = now.getTime() - date.getTime()

//     if (diff < 60000) return '刚刚'
//     if (diff < 3600000) return `${Math.floor(diff / 60000)}分钟前`
//     if (diff < 86400000) return `${Math.floor(diff / 3600000)}小时前`
//     if (diff < 2592000000) return `${Math.floor(diff / 86400000)}天前`

//     return date.toLocaleDateString('zh-CN')
// }

export const formatTime = (
    timeStr: string,
    format: "relative" | "date" = "relative"
): string => {
    try {
        const normalized = (() => {
            const trimmed = timeStr.trim();
            if (!trimmed) return "";
            if (trimmed.includes("T")) return trimmed;
            if (trimmed.includes("-")) return trimmed.replace(/-/g, "/");
            return trimmed;
        })();

        let date = normalized ? new Date(normalized) : new Date(timeStr);
        if (Number.isNaN(date.getTime()) && normalized) {
            const isoCandidate = normalized.replace(/\//g, "-").replace(" ", "T");
            date = new Date(isoCandidate);
        }
        const timestamp = date.getTime();
        if (Number.isNaN(timestamp)) return timeStr;

        const diff = Date.now() - timestamp;

        if (format === "relative") {
            if (diff < 60000) return "刚刚";
            if (diff < 3600000) return `${Math.floor(diff / 60000)}分钟前`;
            if (diff < 86400000) return `${Math.floor(diff / 3600000)}小时前`;
        }

        const month = String(date.getMonth() + 1).padStart(2, "0");
        const day = String(date.getDate()).padStart(2, "0");
        const hours = String(date.getHours()).padStart(2, "0");
        const minutes = String(date.getMinutes()).padStart(2, "0");
        return `${month}-${day} ${hours}:${minutes}`;
    } catch (error) {
        return timeStr;
    }
}

/**
 * 获取盈亏颜色类
 */
export const getProfitClass = (value: number): string => {
    if (value > 0) return "profit-positive";
    if (value < 0) return "profit-negative";
    return "";
};

/**
 * 获取当前日期字符串
 */
export const getCurrentDateString = (): string => {
    const now = new Date();
    const year = now.getFullYear();
    const month = String(now.getMonth() + 1).padStart(2, "0");
    const day = String(now.getDate()).padStart(2, "0");
    return `${year}-${month}-${day}`;
};

export const formatCount = (count: number) => {
    if (!count) return "0";

    if (count >= 10000) {
        return (count / 10000).toFixed(1) + "w";
    } else if (count >= 1000) {
        return (count / 1000).toFixed(1) + "k";
    }
    return count.toString();
};


//计算持仓时长
export const calculateHoldingDuration = (
    openTimeStr: string,
    closeTimeStr: string
) => {
    if (!openTimeStr) return "--";
    try {
        const openTime = new Date(openTimeStr);
        const closeTime = closeTimeStr ? new Date(closeTimeStr) : new Date();
        const diffMs = closeTime.getTime() - openTime.getTime();

        const diffDays = Math.floor(diffMs / (1000 * 60 * 60 * 24));
        const diffHours = Math.floor((diffMs / (1000 * 60 * 60)) % 24);
        const diffMinutes = Math.floor((diffMs / (1000 * 60)) % 60);

        let durationStr = "";
        if (diffDays > 0) durationStr += `${diffDays}天 `;
        if (diffHours > 0) durationStr += `${diffHours}小时 `;
        if (diffMinutes > 0) durationStr += `${diffMinutes}分钟`;

        return durationStr.trim() || "0分钟";
    } catch {
        return "--";
    }
};

// 新增安全解析日期函数并替换 
export const parseDateSafe = (
    input: string | number | Date | null | undefined
): Date => {
    if (input === null || input === undefined) return new Date(NaN);

    // 数字时间戳
    if (typeof input === "number") return new Date(input);

    // 字符串处理
    if (typeof input === "string") {
        let s = input.trim();

        // 常见 yyyy-MM-dd HH:mm[:ss] => 转为 yyyy/MM/dd HH:mm[:ss]
        if (/^\d{4}-\d{2}-\d{2}(?:[ T]\d{2}:\d{2}(?::\d{2})?)?$/.test(s)) {
            // 把 - 换成 /（iOS 支持 yyyy/MM/dd HH:mm:ss）
            s = s.replace(/-/g, "/");

            // 如果只有到分钟，补全秒
            if (/^\d{4}\/\d{2}\/\d{2} \d{2}:\d{2}$/.test(s)) {
                s = s + ":00";
            }
            const d = new Date(s);
            if (!isNaN(d.getTime())) return d;
        }

        // 尝试 ISO：把空格改为 T
        if (s.indexOf(" ") > 0 && /^\d{4}-\d{2}-\d{2} /.test(s)) {
            const iso = s.replace(" ", "T");
            const d2 = new Date(iso);
            if (!isNaN(d2.getTime())) return d2;
        }

        // 最后兜底：把所有 - 换 / 再试一次
        const fallback = new Date(s.replace(/-/g, "/"));
        return fallback;
    }

    // 其他类型直接尝试 new Date
    return new Date(input);
};