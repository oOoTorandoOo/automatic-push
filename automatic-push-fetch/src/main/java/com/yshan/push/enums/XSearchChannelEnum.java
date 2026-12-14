package com.yshan.push.enums;

/**
 * X 热帖搜索渠道。和发布平台用的 ChannelTypeEnum 分开，避免两个模块里同名枚举互相覆盖。
 * code 写入内容源 provider，或写入 source_config.channel。
 */
public enum XSearchChannelEnum {

    OFFICIAL("Official", "x.com"),
    SORSA("Sorsa", "sorsa.io"),
    TWITTERAPI("TwitterAPI", "TwitterAPI.io"),
    APIFY("Apify", "Apify.com"),
    TWEETAPI("TweetAPI", "TweetAPI.io"),
    TWEXAPI("Twexapi", "twexapi.io"),
    GETXAPI("GetXAPI", "getxapi.com");

    private String code;
    private String desc;

    private XSearchChannelEnum(String code, String desc) {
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
