package com.yshan.push.enums;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 来源类型枚举，1RSS,2官方API,3爬虫
 *
 * @author liu
 */
public enum SourceTypeEnum {

    SOURCE_RSS(1, "RSS"),
    SOURCE_API(2, "API"),
    SOURCE_SPIDER(3, "SPIDER");

    /** 描述 */
    private Integer code;
    private String desc;

    private SourceTypeEnum(Integer code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public Integer getCode() {
        return code;
    }

    public void setCode(Integer code) {
        this.code = code;
    }

    public String getDesc() {
        return desc;
    }

    public void setDesc(String desc) {
        this.desc = desc;
    }
}
