package com.yshan.push.assets.vo;

import lombok.Data;

@Data
public class MediaRefVO {
    private String kind;
    private String src;
    private String poster;

    public MediaRefVO(String kind, String src, String poster) {
        this.kind = kind;
        this.src = src;
        this.poster = poster;
    }
}
