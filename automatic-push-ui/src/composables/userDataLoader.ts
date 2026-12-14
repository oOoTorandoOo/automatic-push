import { ref, reactive } from "vue";
import type { Ref } from "vue";
import { positionApi } from "@/api/position";

interface LoadingStates {
    fundDetail: boolean;
    positionDetail: boolean;
    positionList: boolean;
}

export function useDataLoader(dataRefs: Record<string, Ref<any>>) {
    // 加载状态管理
    const loadingStates = reactive<LoadingStates>({
        fundDetail: false,
        positionDetail: false,
        positionList: false,
    });

    const globalLoading = ref(false);

    // 数据加载配置 - 按优先级分组
    const loadingConfig = {
        // 第一批：核心数据，用户最关心的
        priority1: [
            {
                key: 'fundDetail',
                api: () => positionApi.getFundDetail(),
                timeout: 3000,
            }
        ],
        // 第二批：持仓相关数据
        priority2: [
            {
                key: 'positionDetail',
                api: () => positionApi.getPositionDetail(),
                timeout: 8000,
            }
        ],
        // 第三批：持仓列表数据
        priority3: [
            {
                key: 'positionList',
                api: () => positionApi.getPositionList(),
                timeout: 8000,
            }
        ],

    };

    // 单个数据加载函数
    const loadSingleData = async (config: any) => {
        const { key, api, timeout = 10000 } = config;

        try {
            loadingStates[key as keyof LoadingStates] = true;

            // 添加超时控制
            const timeoutPromise = new Promise((_, reject) => {
                setTimeout(() => reject(new Error('请求超时')), timeout);
            });

            const result = await Promise.race([api(), timeoutPromise]);

            if (result.code === 0 && result.data) {
                dataRefs[key].value = result.data;
                console.log(`${key} 数据加载成功`);
            }
        } catch (error) {
            console.error(`${key} 数据加载失败:`, error);
            // 不阻断其他数据的加载
        } finally {
            loadingStates[key as keyof LoadingStates] = false;
        }
    };

    // 批次加载函数
    const loadBatch = async (configs: any[], showProgress = false) => {
        if (showProgress) {
            uni.showLoading({ title: '加载中...', mask: true });
        }

        // 并发加载同优先级的数据
        const promises = configs.map(config => loadSingleData(config));

        try {
            await Promise.allSettled(promises); // 使用 allSettled 确保不会因单个失败而中断
        } finally {
            if (showProgress) {
                uni.hideLoading();
            }
        }
    };

    // 分批次加载数据的主函数
    const loadDataWithProgress = async () => {
        globalLoading.value = true;

        try {
            // 显示加载提示
            // uni.showLoading({ title: '加载核心数据...', mask: true });

            // 第一批：优先加载核心数据
            await loadBatch(loadingConfig.priority1);

            // 更新加载提示
            // uni.showLoading({ title: '加载资金数据...', mask: false });

            // 第二批：延迟500ms加载，给用户看到第一批数据的时间
            setTimeout(async () => {
                await loadBatch(loadingConfig.priority2);

                // 第三批：再延迟800ms加载统计数据，避免一次性请求太多
                // setTimeout(async () => {
                //     await loadBatch(loadingConfig.priority3);
                //     uni.hideLoading();
                // }, 800);
            }, 500);

        } catch (error) {
            console.error('数据加载过程中出现错误:', error);
            uni.showToast({ title: '部分数据加载失败', icon: 'none' });
        } finally {
            globalLoading.value = false;
        }
    };

    // 刷新所有数据
    const refreshAllData = async () => {
        // 清空现有数据
        Object.keys(dataRefs).forEach(key => {
            if (dataRefs[key].value) {
                dataRefs[key].value = null;
            }
        });

        // 重新加载
        await loadDataWithProgress();
    };

    // 手动加载单个模块数据（用于用户点击重试）
    const reloadModule = async (moduleKey: string) => {
        const allConfigs = [
            ...loadingConfig.priority1,
            ...loadingConfig.priority2,
            // ...loadingConfig.priority3
        ];

        const config = allConfigs.find(c => c.key === moduleKey);
        if (config) {
            await loadSingleData(config);
        }
    };

    return {
        loadingStates,
        globalLoading,
        loadDataWithProgress,
        refreshAllData,
        reloadModule,
    };
}