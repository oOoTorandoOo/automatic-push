package com.yshan.push.translate.vo;

import com.yshan.push.entity.PublishJob;
import com.yshan.push.translate.service.TranslateService;
import lombok.Data;

@Data
public class Piece {
    private final String key;
    private final String separator;

    public Piece(String key, String separator) {
        this.key = key;
        this.separator = separator;
    }

    public Piece text(String key) {
        return new Piece(key, null);
    }

    public Piece separator(String separator) {
        return new Piece(null, separator);
    }

}
