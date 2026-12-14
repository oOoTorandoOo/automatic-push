package com.yshan.push.translate.vo;

import lombok.Data;

@Data
public class TextSlot {
    private String key;
    private String text;

    public TextSlot(String key, String text) {
        this.key = key;
        this.text = text;
    }
}
