package com.yshan.push.controller.api;

import com.yshan.common.core.util.R;
import com.yshan.common.security.annotation.Inner;
import com.yshan.push.dto.app.AiBindDTO;
import com.yshan.push.dto.app.AiConfigDTO;
import com.yshan.push.service.app.AiAppService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * /mine/ai-config 的别名，主路径请用 /mine/ai-config。
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/ai")
@Tag(description = "ai-config-alias", name = "AI 配置别名")
@SecurityRequirement(name = HttpHeaders.AUTHORIZATION)
public class AiConfigAliasController {

    private final AiAppService aiAppService;

    @Inner(value = false)
    @Operation(summary = "读取 AI 配置（别名，主路径 GET /mine/ai-config）")
    @GetMapping("/list")
    public R getList() {
        try {
            return R.ok(aiAppService.listModels());
        } catch (IllegalArgumentException | IllegalStateException e) {
            return AppApiSupport.failOnBusiness(e);
        }
    }

    @Operation(summary = "读取 AI 配置（别名，主路径 GET /mine/ai-config）")
    @GetMapping("/config")
    public R getConfig() {
        try {
            return R.ok(aiAppService.getConfig());
        } catch (IllegalArgumentException | IllegalStateException e) {
            return AppApiSupport.failOnBusiness(e);
        }
    }

    @Operation(summary = "绑定用户自己的 AI API Key，可按提供商分别保存")
    @PostMapping("/bind")
    public R bind(@RequestBody AiBindDTO dto) {
        try {
            return R.ok(aiAppService.bindUserKey(dto));
        } catch (IllegalArgumentException | IllegalStateException e) {
            return AppApiSupport.failOnBusiness(e);
        }
    }

    @Operation(summary = "保存 AI 配置（别名，主路径 PUT /mine/ai-config）")
    @PostMapping("/config")
    public R saveConfig(@RequestBody AiConfigDTO dto) {
        try {
            return R.ok(aiAppService.saveConfig(dto));
        } catch (IllegalArgumentException | IllegalStateException e) {
            return AppApiSupport.failOnBusiness(e);
        }
    }


}
