package com.yshan.push.controller.api;


import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSONObject;
import com.yshan.common.core.util.R;
import com.yshan.common.security.annotation.Inner;
import com.yshan.push.assets.fetch.rss.ContentFetchResult;
import com.yshan.push.assets.param.ContentAssetsParam;
import com.yshan.push.assets.service.ContentAssetsService;
import com.yshan.push.assets.service.ContentSourceService;
import com.yshan.push.translate.service.TranslateDispatchService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/content" )
@Tag(description = "content" , name = "RSS订阅文章管理" )
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
@SecurityRequirement(name = HttpHeaders.AUTHORIZATION)
public class ContentController {

    private final ContentAssetsService contentAssetsService;
    private final TranslateDispatchService translateDispatchService;
    private final ContentSourceService contentSourceService;

    /**
     * 文章拉取
     * @return
     */
//    @Inner(value = false)
    @Operation(summary = "文章拉取", description = "文章拉取")
    @GetMapping("/fetch" )
    public R fetch(String sourceId) {
        ContentFetchResult result;
        if (StrUtil.isBlank(sourceId)) {
            result = contentAssetsService.fetchDueSources();
        }
        else {
            result = contentAssetsService.fetchSource(Integer.valueOf(sourceId));
        }
        String message = String.format("拉取完成，新增素材%d条，成功源%d个，失败源%d个",
                result.getInserted(), result.getSuccessSources(), result.getFailedSources());

        return R.ok(message);
    }

    @Inner(value = false)
    @Operation(summary = "翻译接口", description = "翻译接口")
    @GetMapping("/translate" )
    public R translate(String text, String channel) {

        JSONObject jsonObject = translateDispatchService.translate(text, "en", channel);
        if (jsonObject == null && !translateDispatchService.hasProvider(channel)) {
            return R.failed("未配置翻译厂商");
        }
        return R.ok(jsonObject);
    }

    @Operation(summary = "可选内容源（用于列表过滤）")
    @GetMapping("/list")
    public R sources() {
        try {
            return R.ok(contentSourceService.listSources());
        } catch (IllegalArgumentException | IllegalStateException e) {
            return R.failed(e.getMessage());
        }
    }

    @Inner
    @Operation(summary = "素材列表，支持按源过滤、分页")
    @PostMapping("/list")
    public R list(@RequestBody ContentAssetsParam contentAssetsParam) {
        try {
            return R.ok(contentAssetsService.getListByParam(contentAssetsParam));
        } catch (IllegalArgumentException | IllegalStateException e) {
            return R.failed(e.getMessage());
        }
    }




}
