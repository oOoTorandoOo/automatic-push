package com.yshan.push.controller.api;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yshan.common.core.util.R;
import com.yshan.push.dto.app.DraftConfirmDTO;
import com.yshan.push.dto.app.DraftGenerateDTO;
import com.yshan.push.dto.app.DraftManualDTO;
import com.yshan.push.dto.app.DraftSaveDTO;
import com.yshan.push.service.UserDraftService;
import com.yshan.push.service.app.DraftAppService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 创作：作品池、编辑润色、确认保存、手动添加。
 */
@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/draft")
@Tag(description = "draft", name = "创作作品池")
@SecurityRequirement(name = HttpHeaders.AUTHORIZATION)
public class DraftAppController {

    private final DraftAppService draftAppService;
    private final UserDraftService userDraftService;

    @Operation(summary = "作品池列表")
    @GetMapping("/pool/list")
    public R pool(Page page,
                  @RequestParam(value = "status", required = false) Integer status,
                  @RequestParam(value = "uncreatedOnly", required = false) Boolean uncreatedOnly) {
        try {
            return R.ok(draftAppService.pagePool(page, status, uncreatedOnly));
        } catch (IllegalArgumentException | IllegalStateException e) {
            return R.failed(e.getMessage());
        }
    }

    @Operation(summary = "草稿详情")
    @GetMapping("/{id}")
    public R detail(@PathVariable Integer id) {
        try {
            return R.ok(draftAppService.detail(id));
        } catch (IllegalArgumentException | IllegalStateException e) {
            return R.failed(e.getMessage());
        }
    }

    @Operation(summary = "保存或润色草稿")
    @PutMapping("/{id}")
    public R save(@PathVariable Integer id, @RequestBody DraftSaveDTO dto) {
        try {
            return R.ok(draftAppService.save(id, dto));
        } catch (IllegalArgumentException | IllegalStateException e) {
            return R.failed(e.getMessage());
        }
    }

    @Operation(summary = "确认草稿，写入确认人/确认时间后才可进入发布队列")
    @PostMapping("/{id}/confirm")
    public R confirm(@PathVariable Integer id, @RequestBody(required = false) DraftConfirmDTO dto) {
        try {
            return R.ok(draftAppService.confirm(id, dto));
        } catch (IllegalArgumentException | IllegalStateException e) {
            return R.failed(e.getMessage());
        }
    }

    @Operation(summary = "手动添加作品池项，不可提交空内容；is_public 未传默认为1")
    @PostMapping("/manual")
    public R manual(@RequestBody DraftManualDTO dto) {
        try {
            return R.ok(draftAppService.createManual(dto));
        } catch (IllegalArgumentException | IllegalStateException e) {
            return R.failed(e.getMessage());
        }
    }

    @Operation(summary = "根据源素材生成正文，需已保存 AI 配置；成功返回 generated=true 及 title/body")
    @PostMapping("/{id}/generate")
    public R generate(@PathVariable Integer id, @RequestBody(required = false) DraftGenerateDTO dto) {
        try {
            return R.ok(draftAppService.generate(id, dto));
        } catch (IllegalArgumentException | IllegalStateException e) {
            return AppApiSupport.failOnBusiness(e);
        }
    }

    @Operation(summary = "从作品池取消")
    @PostMapping("/{id}/cancel")
    public R cancel(@PathVariable Integer id) {
        try {
            draftAppService.cancel(id);
            return R.ok();
        } catch (IllegalArgumentException | IllegalStateException e) {
            return R.failed(e.getMessage());
        }
    }

}
