package com.yshan.push.translate.service.impl;

import com.alibaba.fastjson.JSONObject;
import com.yshan.push.translate.entity.TranslateConfig;
import com.yshan.push.translate.entity.TranslateUsage;
import com.yshan.push.translate.router.TranslatorRouter;
import com.yshan.push.translate.service.TranslateConfigService;
import com.yshan.push.translate.service.TranslateDispatchService;
import com.yshan.push.translate.service.TranslateService;
import com.yshan.push.translate.service.TranslateUsageService;
import com.yshan.push.utils.PushUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 每次翻译重新按 sort_order 和本月用量选厂商。
 * 表上没有“当前厂商”列，status 只表示启用或停用，切换成功后不改 status。
 * 同一轮翻译里，后一家一旦返回译文，剩下的文本都交给这一家。
 */
@Slf4j
@Service
public class TranslateDispatchServiceImpl implements TranslateDispatchService {

    private static final int MAX_PROVIDERS = 32;

    @Autowired
    private TranslateConfigService translateConfigService;
    @Autowired
    private TranslateUsageService translateUsageService;
    @Autowired
    private TranslatorRouter translatorRouter;

    @Override
    public boolean hasProvider(String channel) {
        String code = PushUtils.trimToNull(channel);
        if (code != null && translateConfigService.getByCode(code) != null) {
            return true;
        }
        return select(new HashSet<Integer>()) != null;
    }

    @Override
    public Map<String, String> translate(Map<String, String> texts) {
        Map<String, String> accepted = new LinkedHashMap<String, String>();
        if (texts == null || texts.isEmpty()) {
            return accepted;
        }
        Map<String, String> remaining = new LinkedHashMap<String, String>();
        for (Map.Entry<String, String> entry : texts.entrySet()) {
            if (entry.getKey() != null && PushUtils.trimToNull(entry.getValue()) != null) {
                remaining.put(entry.getKey(), entry.getValue());
            }
        }
        if (remaining.isEmpty()) {
            return accepted;
        }
        Set<Integer> skip = new HashSet<Integer>();
        while (!remaining.isEmpty() && skip.size() < MAX_PROVIDERS) {
            TranslateConfig config = select(skip);
            if (config == null || config.getId() == null) {
                log.info("没有可用翻译厂商，剩余{}条保留原文", remaining.size());
                break;
            }
            if (!skip.add(config.getId())) {
                break;
            }
            log.info("当前选用的翻译厂商为：{}，code={}", config.getName(), config.getCode());
            Map<String, String> part = invokeClient(config, remaining);
            for (Map.Entry<String, String> entry : part.entrySet()) {
                if (entry.getValue() != null && remaining.containsKey(entry.getKey())) {
                    accepted.put(entry.getKey(), entry.getValue());
                    remaining.remove(entry.getKey());
                }
            }
            if (remaining.isEmpty()) {
                break;
            }
            log.info("翻译未完成，切换下一家，code={}，剩余{}条", config.getCode(), remaining.size());
        }
        return accepted;
    }

    @Override
    public JSONObject translate(String text, String language, String channel) {
        if (PushUtils.trimToNull(text) == null || TranslateService.isChinese(language)) {
            return null;
        }
        Set<Integer> skip = new HashSet<Integer>();
        String code = PushUtils.trimToNull(channel);
        TranslateConfig preferred = code == null ? null : translateConfigService.getByCode(code);
        boolean preferredPending = preferred != null;
        while (skip.size() < MAX_PROVIDERS) {
            TranslateConfig config = preferredPending ? preferred : select(skip);
            preferredPending = false;
            if (config == null || config.getId() == null) {
                log.info("没有可用翻译厂商，单条文本保留原文");
                return null;
            }
            if (!skip.add(config.getId())) {
                return null;
            }
            log.info("选用翻译厂商，name={}，code={}", config.getName(), config.getCode());
            TranslateService client = clientOf(config);
            if (client == null) {
                continue;
            }
            try {
                JSONObject result = client.translateByChannel(config, text, language, false);
                if (result != null && PushUtils.trimToNull(result.getString("data")) != null) {
                    return result;
                }
            } catch (RuntimeException ex) {
                log.error("翻译厂商调用失败，code={}", config.getCode(), ex);
            }
            log.info("单条翻译失败，切换下一家，code={}", config.getCode());
        }
        return null;
    }

    /**
     * 免费轮优先：启用、is_free=1、本月未标尽、used_amount 小于 free_quota，sort_order 大的在前。
     * 没有免费候选时走付费轮：is_free=0，或 bill_after_free=1，且本月没有被厂商拒绝。
     * 厂商拒绝会把 exhausted 置 1，两个轮次都避开；本地只用超 free_quota 不改这个标记，
     * 所以 bill_after_free=1 的厂商仍可进入付费轮。同一次翻译里失败过的配置放在 skipIds 里。
     */
    private TranslateConfig select(Set<Integer> skipIds) {
        List<TranslateConfig> configs = translateConfigService.getAll();
        if (configs == null || configs.isEmpty()) {
            return null;
        }
        List<Integer> ids = new ArrayList<Integer>();
        for (TranslateConfig config : configs) {
            if (config.getId() != null) {
                ids.add(config.getId());
            }
        }
        Map<Integer, TranslateUsage> usageMap = translateUsageService.mapByPeriod(
                translateUsageService.currentPeriodKey(), ids);
        for (TranslateConfig config : configs) {
            if (skipped(config, skipIds) || !Integer.valueOf(1).equals(config.getIsFree())) {
                continue;
            }
            if (freeRemaining(config, usageMap.get(config.getId()))) {
                return config;
            }
        }
        for (TranslateConfig config : configs) {
            if (skipped(config, skipIds) || vendorExhausted(usageMap.get(config.getId()))) {
                continue;
            }
            if (Integer.valueOf(0).equals(config.getIsFree())
                    || Integer.valueOf(1).equals(config.getBillAfterFree())) {
                return config;
            }
        }
        return null;
    }

    private boolean skipped(TranslateConfig config, Set<Integer> skipIds) {
        return config.getId() != null && skipIds != null && skipIds.contains(config.getId());
    }

    private boolean vendorExhausted(TranslateUsage usage) {
        return usage != null && Integer.valueOf(1).equals(usage.getExhausted());
    }

    private boolean freeRemaining(TranslateConfig config, TranslateUsage usage) {
        if (vendorExhausted(usage)) {
            return false;
        }
        int used = usage == null || usage.getUsedAmount() == null ? 0 : usage.getUsedAmount().intValue();
        int quota = config.getFreeQuota() == null ? 0 : config.getFreeQuota().intValue();
        return used < quota;
    }

    private Map<String, String> invokeClient(TranslateConfig config, Map<String, String> remaining) {
        TranslateService client = clientOf(config);
        if (client == null) {
            return Collections.emptyMap();
        }
        try {
            Map<String, String> translated = client.translateByChannel(config, remaining);
            return translated == null ? Collections.<String, String>emptyMap() : translated;
        } catch (RuntimeException ex) {
            log.error("翻译厂商调用失败，code={}", config.getCode(), ex);
            return Collections.emptyMap();
        }
    }

    private TranslateService clientOf(TranslateConfig config) {
        try {
            return translatorRouter.get(config.getCode());
        } catch (IllegalStateException ex) {
            log.info("未注册翻译客户端，code={}", config.getCode());
            return null;
        }
    }
}
