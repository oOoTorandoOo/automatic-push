package com.yshan.push.translate.router;

import com.yshan.push.translate.service.TranslateService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 按厂商编码找到翻译客户端。具体用哪一家配置由调用方每次现算，不在这里读库。
 */
@Slf4j
@Component
public class TranslatorRouter {

    private final Map<String, TranslateService> transLates;

    /**
     * 用客户端自己的厂商编码建索引。构造时不访问数据库。
     *
     * @param translateServices 已注册的翻译客户端
     */
    public TranslatorRouter(List<TranslateService> translateServices) {
        Map<String, TranslateService> mapping = new HashMap<String, TranslateService>();
        if (translateServices != null) {
            for (TranslateService service : translateServices) {
                if (service.translatorType() == null || service.translatorType().getCode() == null) {
                    continue;
                }
                String code = service.translatorType().getCode();
                TranslateService previous = mapping.put(code, service);
                if (previous != null) {
                    log.info("翻译客户端编码重复，code={}，使用 {}", code, service.getClass().getSimpleName());
                }
            }
        }
        this.transLates = mapping;
    }

    /**
     * 按 tb_translate_config.code 取客户端。
     *
     * @param translatorType 厂商编码
     * @return 对应客户端
     */
    public TranslateService get(String translatorType) {
        TranslateService translateService = transLates.get(translatorType);
        if (translateService == null) {
            throw new IllegalStateException("未支持的 翻译 提供方：" + translatorType);
        }
        return translateService;
    }

}
