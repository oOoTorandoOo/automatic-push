package com.yshan.push.enums;

public enum ChannelTypeEnum {

    CHANNEL_X("X", "X"),
    CHANNEL_INSTAGRAM("INSTAGRAM", "Instagram"),
    CHANNEL_TOUTIAO("TOUTIAO", "今日头条"),
    CHANNEL_DOUYIN("DOUYIN", "抖音"),
    CHANNEL_XIAOHONGSHU("XIAOHONGSHU", "小红书"),
    CHANNEL_MEDIUM("MEDIUM", "MEDIUM.COM");

    /** 描述 */
    private String code;
    private String desc;

    private ChannelTypeEnum(String code, String desc) {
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
