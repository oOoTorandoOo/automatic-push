package com.yshan.push.enums;

public enum ProviderTypeEnum {

    PROVIDER_X("X", "推特平台"),
    PROVIDER_HN("HN", "黑客新闻"),
    PROVIDER_HN_ALGOLIA("HN_ALGOLIA", "黑客新闻Algolia检索"),
    PROVIDER_MEDIUM("MEDIUM", "medium.com"),
    PROVIDER_APIFY("APIFY", "apify.com");

    /** 描述 */
    private String code;
    private String desc;

    private ProviderTypeEnum(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getDesc() {
        return desc;
    }

    public void setDesc(String desc) {
        this.desc = desc;
    }

}
