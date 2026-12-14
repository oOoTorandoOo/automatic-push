package com.yshan.push.assets.fetch;

import com.yshan.push.assets.vo.MediaRefVO;
import lombok.Data;

import java.util.Date;
import java.util.List;

/**
 * 一次拉取得到的一条素材，与具体来源协议无关。
 */
@Data
public class FetchedItem {

    private Integer type;//文章类型，1帖文，2文章
    private String guid;

    private String link;

    private String title;

    private String summary;

    private String content;
    private String orginl;//原文

    /**
     * 待翻译的纯文本。只在拉取过程中使用，不入库。
     */
    private String plainText;

    private String author;
    private String username;

    private String language;

    private String tags;
    /**
     * 回复数
     */
    private Integer replyCount;
    /**
     * 点赞数
     */
    private Integer likeCount;
    /**
     * 转发数
     */
    private Integer retweetCount;


    private Date publishedTime;

    /**
     * 正文指纹，用于租户内去重
     */
    private String contentHash;

    /**
     * 素材中的多媒体列表
     */
    private List<MediaRefVO> mediaRefs;
}
