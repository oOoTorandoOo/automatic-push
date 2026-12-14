package com.yshan.push.assets.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Schema(description = "选品列表/详情")
public class ContentAssetVO {

    private Integer id;
    private Integer assetsId;
    private Integer sourceId;
    private String sourceName;
    private String title;
    private String summary;
    @Schema(description = "详情才返回正文")
    private String content;
    private String contentType;
    private String sourceUrl;
    private String authorId;
    private String authorUsername;
    private String authorName;
    private String profileImageUrl;
    private String language;
    private Integer replyCount;
    private Integer likeCount;
    private Integer retweetCount;
    private String tags;
    private LocalDateTime publishedTime;
    private LocalDateTime fetchedTime;
    @Schema(description = "当前租户待选状态：1待选 0已丢弃，未写入状态表则为待选")
    private Integer ingestStatus;
    @Schema(description = "当前用户是否已将此素材选入作品池")
    private Boolean selected;
    @Schema(description = "已选择时对应的草稿ID")
    private Integer draftId;
    private Integer type; // 1帖文（无标题和摘要），2文章

//    private AssetAuthorVo assetAuthorVo;
}
