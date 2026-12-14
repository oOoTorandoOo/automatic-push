package com.yshan.push.translate.vo;

import lombok.Data;

import java.util.Map;

@Data
public class ChunkResult {
    private Map<String, String> translated;
    private boolean rateLimited;

    public ChunkResult(Map<String, String> translated, boolean rateLimited) {
        this.rateLimited = rateLimited;
        this.translated = translated;
    }

}
