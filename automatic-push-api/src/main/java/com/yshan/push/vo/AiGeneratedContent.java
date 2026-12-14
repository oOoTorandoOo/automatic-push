package com.yshan.push.vo;

import lombok.Data;

@Data
public class AiGeneratedContent {

    private String title;
    private String body;
    private String modelCode;
    private boolean usedOwnKey;

    public static AiGeneratedContent of(String title, String body) {
        AiGeneratedContent content = new AiGeneratedContent();
        content.setTitle(title);
        content.setBody(body);
        return content;
    }
}
