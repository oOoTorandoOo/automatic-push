package com.yshan.push.assets.fetch;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.yshan.push.assets.entity.ContentSource;
import com.yshan.push.enums.ProviderTypeEnum;
import com.yshan.push.translate.router.TranslatorRouter;
import com.yshan.push.translate.service.TranslateConfigService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 官方 API 的具体提供方。由 ContentProviderFactory 按 provider 定位。
 */
@Slf4j
@Component
public abstract class  ContentProviderSerivce {


    @Autowired
    private TranslatorRouter translatorRouter;
    @Autowired
    private TranslateConfigService translateConfigService;


    public abstract ProviderTypeEnum providerType();

    /**
     * 调用该提供方的官方 API，拉取条目。
     */
    public abstract FetchSnapshot fetch(ContentSource source);

    public JSONObject readConfig(ContentSource source) {
        String raw = source.getSourceConfig();
        if (raw == null || raw.trim().isEmpty()) {
            return new JSONObject();
        }
        try {
            JSONObject json = JSON.parseObject(raw);
            if (json == null) {
                throw new IllegalStateException("source_config不是合法JSON");
            }
            return json;
        }
        catch (IllegalStateException ex) {
            throw ex;
        }
        catch (Exception ex) {
            throw new IllegalStateException("source_config不是合法JSON", ex);
        }
    }


    /**
     * 把本批非中文纯文本合并成少量翻译请求，再按编号回写标题和正文。
     * 翻译失败的条目保留原文。
     */
//    public void applyMergedTranslation(List<FetchedItem> entries) {
//        if (entries == null || entries.isEmpty()) {
//            return;
//        }
//        TranslateConfig translateConfig = translateConfigService.getMaster();
//        if (translateConfig == null) {
//            log.info("未配置翻译厂商，Sorsa素材保留原文");
//            return;
//        }
//        Map<String, String> pending = new LinkedHashMap<String, String>();
//        for (int i = 0; i < entries.size(); i++) {
//            FetchedItem item = entries.get(i);
//            String plain = item.getPlainText();
//            if (plain == null || TranslateService.isChinese(item.getLanguage())) {
//                continue;
//            }
//            pending.put(String.valueOf(i), plain);
//        }
//        if (pending.isEmpty()) {
//            return;
//        }
//        Map<String, String> translated = translatorRouter.get(translateConfig.getCode())
//                .translateByChannel(translateConfig, pending);
//        for (Map.Entry<String, String> entry : translated.entrySet()) {
//            int index = Integer.parseInt(entry.getKey());
//            FetchedItem item = entries.get(index);
//            String article = entry.getValue(); // 翻译后的译文
//            String plain = item.getPlainText();
//            if (article == null || article.equals(plain)) {
//                continue;
//            }
//            String translatedTitle = HtmlUtils.title(article);
//            item.setTitle(translatedTitle);
//            item.setSummary(translatedTitle);
//            // item.setContent(replacePlainParagraph(item.getContent(), article));
//            item.setContent(HtmlUtils.toHtml(article, item.getMediaRefs()));
//            item.setLanguage("zh");
//        }
//    }






}
