package com.yshan.push.enums;

/**
 * 翻译厂商。code 与 tb_translate_config.code 一致，使用小写。
 */
public enum TranslatorTypeEnum {

    /** 智谱 GLM。 */
    ZHIPU("zhipu", "智谱"),
    /** DeepL。 */
    DEEPL("deepl", "deepl.com"),
    /** Groq。 */
    GROQ("groq", "groq.io"),
    /** Google Cloud Translation。 */
    GOOGLE("google", "google.com"),
    /** 彩云小译。 */
    CAIYUN("caiyun", "彩云小译"),
    /** 百度机器翻译。 */
    BAIDU("baidu", "百度机翻"),
    /** 阿里云机器翻译。 */
    ALIYUN("aliyun", "阿里云机翻"),
    /** 豆包机器翻译。 */
    DOUBAO_MACHINE("doubao_machine", "豆包机器翻译"),
    /** 豆包，火山方舟对话接口。 */
    DOUBAO("doubao", "豆包"),
    /** 通义千问。 */
    QWEN("qwen", "千问");

    private String code;
    private String desc;

    private TranslatorTypeEnum(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public String getCode() {
        return code;
    }

    public String getDesc() {
        return desc;
    }

}
