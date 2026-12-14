package com.yshan.push.translate.service;

import com.alibaba.fastjson.JSONObject;

import java.util.Map;

/**
 * 按月度额度和排序选择翻译厂商，一家失败后换下一家。
 */
public interface TranslateDispatchService {

    /**
     * 是否还有可尝试的厂商。指定 channel 时，只要该编码存在也算有。
     *
     * @param channel 厂商编码，空则只看额度选择结果
     * @return 至少有一家可调用时返回 true
     */
    boolean hasProvider(String channel);

    /**
     * 把多条文本译成中文。已成功的 key 保留，失败的 key 换下一家，全部失败则不出现在结果里。
     *
     * @param texts key 为调用方编号，value 为原文
     * @return 成功译出的 key 与译文
     */
    Map<String, String> translate(Map<String, String> texts);

    /**
     * 翻译单条文本。channel 不为空时先用这一家，失败后再按额度选择其他厂商。
     *
     * @param text 原文
     * @param language 原文语言，已是中文时不请求接口
     * @param channel 指定厂商编码，可空
     * @return 译文放在 data；全部失败或无需翻译时返回 null
     */
    JSONObject translate(String text, String language, String channel);
}
